package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.io.File;
import java.net.URL;
import java.time.Instant;
import java.util.Optional;

public class CollectionDetailsPage {

    private static final String COLLECTION_NAME = "collection_requests";
    private static final String CLOUDINARY_FOLDER = "dairyfarm/collections";

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final ImageUploadController imageUploader = new ImageUploadController();

    private final String requestId;
    private final Runnable onBack;

    private Label statusBadge;
    private Label slotLabel;
    private Label syncStatusLabel;
    private StackPane photoBox;
    private String farmPhotoUrl = "/images/farm_location.jpg";
    private String farmPhotoPublicId = "";

    public CollectionDetailsPage() {
        this("REQ-001", null);
    }

    public CollectionDetailsPage(String requestId, Runnable onBack) {
        this.requestId = (requestId == null || requestId.isBlank()) ? "REQ-001" : requestId.trim();
        this.onBack = onBack;
    }

    public ScrollPane getContent() {
        // Top action bar
        Button backBtn = new Button("← Back to Requests");
        backBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;");
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Button rejectBtn = outlineButton("Reject", "#fee2e2", "#991b1b", "#fca5a5");
        Button rescheduleBtn = outlineButton("Reschedule", "white", "#114e3e", "#cbd8cf");
        Button acceptBtn = primaryButton("Accept & Schedule");

        rejectBtn.setOnAction(e -> updateRequestStatus("Rejected", null));
        acceptBtn.setOnAction(e -> updateRequestStatus("Scheduled", null));
        rescheduleBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("13 Mar 2025, 08:30 AM");
            dialog.setTitle("Reschedule Collection");
            dialog.setHeaderText("Select new collection slot for #" + requestId);
            dialog.setContentText("Slot:");
            Optional<String> result = dialog.showAndWait();
            result.filter(s -> !s.isBlank()).ifPresent(slot -> updateRequestStatus("Rescheduled", slot.trim()));
        });

        HBox topActions = new HBox(10, backBtn, topSpacer, rejectBtn, rescheduleBtn, acceptBtn);
        topActions.setAlignment(Pos.CENTER_LEFT);

        // Title + status badge
        Label title = new Label("Collection Request #" + requestId);
        title.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #114e3e;");

        statusBadge = new Label("Pending");
        applyStatusBadgeStyle("Pending");

        syncStatusLabel = new Label("Ready");
        syncStatusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

        VBox titleStack = new VBox(3, new HBox(14, title, statusBadge), syncStatusLabel);
        ((HBox) titleStack.getChildren().get(0)).setAlignment(Pos.CENTER_LEFT);

        // Middle 3-card row: Farmer Info | Collection Details | Farm Photo
        VBox farmerCard = createFarmerCard();
        VBox detailsCard = createDetailsCard();
        VBox photoCard = createFarmPhotoCard();

        HBox.setHgrow(farmerCard, Priority.ALWAYS);
        HBox.setHgrow(detailsCard, Priority.ALWAYS);
        HBox.setHgrow(photoCard, Priority.ALWAYS);

        HBox middleRow = new HBox(16, farmerCard, detailsCard, photoCard);

        // Bottom 2-card row: Quality Test Records | Notes & Actual Quantity
        VBox qualityCard = createQualityCard();
        VBox notesCard = createNotesCard();

        HBox.setHgrow(qualityCard, Priority.ALWAYS);
        HBox.setHgrow(notesCard, Priority.ALWAYS);

        HBox bottomRow = new HBox(16, qualityCard, notesCard);

        VBox content = new VBox(20, topActions, titleStack, middleRow, bottomRow);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f8faf6;");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");

        loadRequestFromFirestore();
        return scrollPane;
    }

    private VBox createFarmerCard() {
        Text heading = sectionHeading("Farmer Information");

        Label name = new Label("Ramesh Patel");
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1c2b24;");

        Label phone = new Label("+91 98765 43210");
        phone.setStyle("-fx-font-size: 13px; -fx-text-fill: #5f7067;");

        Label address = new Label("Rampur Village, Block A, Tehsil - Kheda");
        address.setWrapText(true);
        address.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10;" +
                "-fx-font-size: 12.5px;" +
                "-fx-text-fill: #3f5248;");

        Button callBtn = outlineButton("Call Authorized Contact", "#ebf9f5", "#114e3e", "#B7E4D2");
        callBtn.setMaxWidth(Double.MAX_VALUE);
        callBtn.setOnAction(e -> syncStatusLabel.setText("Contact: +91 98765 43210"));

        VBox card = whiteCard(14, heading, name, phone, address, callBtn);
        card.setPrefWidth(290);
        return card;
    }

    private VBox createDetailsCard() {
        Text heading = sectionHeading("Collection Details");

        HBox row1 = new HBox(
                12,
                miniInfoBox("Requested Qty (Locked)", "200 Litres", "#e3edeb"),
                miniInfoBox("Milk Type", "Cow Milk", "#ebf9f5"));

        HBox row2 = new HBox(
                12,
                miniInfoBox("Agreed Price (Read-Only)", "₹42 / Litre", "#f8faf6"),
                miniInfoBox("Expected Amt (Read-Only)", "₹8,400", "#f8faf6"));

        slotLabel = new Label("Collection Slot:  12 Mar 2025, 08:00 AM");
        slotLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #334139;");

        Label pickup = new Label("Pickup Point:  Rampur Village, House No. 12");
        pickup.setWrapText(true);
        pickup.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #334139;");

        VBox card = whiteCard(12, heading, row1, row2, slotLabel, pickup);
        card.setPrefWidth(360);
        return card;
    }

    private VBox createFarmPhotoCard() {
        Text heading = sectionHeading("Farmer Location");

        photoBox = new StackPane();
        photoBox.setPrefHeight(175);
        photoBox.setStyle(
                "-fx-background-color: #e3edeb;" +
                "-fx-border-color: #B7E4D2;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        renderPhotoBox(farmPhotoUrl);

        Button uploadBtn = outlineButton("Upload Location Photo", "#ebf9f5", "#114e3e", "#B7E4D2");
        uploadBtn.setMaxWidth(Double.MAX_VALUE);
        uploadBtn.setOnAction(e -> uploadFarmPhotoToCloudinary());

        Label caption = new Label("Direct farm collection point • Rampur");
        caption.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

        VBox card = whiteCard(10, heading, photoBox, uploadBtn, caption);
        card.setPrefWidth(300);
        return card;
    }

    private void renderPhotoBox(String source) {
        photoBox.getChildren().clear();
        Image image = loadLocationImage(source);
        if (image != null && !image.isError()) {
            ImageView iv = new ImageView(image);
            iv.setPreserveRatio(true);
            iv.setFitWidth(280);
            iv.setFitHeight(170);
            photoBox.getChildren().add(iv);
        } else {
            Label placeholder = new Label("Farm Location Photo\n(Add farm_location.jpg in resources/images)");
            placeholder.setStyle("-fx-font-size: 12px; -fx-text-fill: #3f5248; -fx-text-alignment: center;");
            photoBox.getChildren().add(placeholder);
        }
    }

    private Image loadLocationImage(String source) {
        if (source == null || source.isBlank()) return null;
        try {
            if (source.startsWith("http://") || source.startsWith("https://") || source.startsWith("file:")) {
                return new Image(source, 280, 170, true, true, true);
            }
            URL imgUrl = getClass().getResource(source);
            if (imgUrl != null) {
                return new Image(imgUrl.toExternalForm(), 280, 170, true, true, true);
            }
            File f = new File(source);
            if (f.exists()) {
                return new Image(f.toURI().toString(), 280, 170, true, true, true);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void uploadFarmPhotoToCloudinary() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Farm Location Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        Stage owner = (photoBox != null && photoBox.getScene() != null)
                ? (Stage) photoBox.getScene().getWindow()
                : null;
        File file = chooser.showOpenDialog(owner);
        if (file == null) return;

        renderPhotoBox(file.toURI().toString());
        syncStatusLabel.setText("Uploading location photo to Cloudinary...");

        Task<ImageUploadController.UploadResult> task = new Task<>() {
            @Override
            protected ImageUploadController.UploadResult call() {
                return imageUploader.uploadImage(file, CLOUDINARY_FOLDER);
            }
        };

        task.setOnSucceeded(ev -> {
            ImageUploadController.UploadResult res = task.getValue();
            if (res != null && res.ok()) {
                farmPhotoUrl = res.secureUrl();
                farmPhotoPublicId = res.publicId();
                renderPhotoBox(farmPhotoUrl);
                savePhotoToFirestore(farmPhotoUrl, farmPhotoPublicId);
            } else {
                String msg = (res != null && res.message() != null) ? res.message() : "Upload failed.";
                syncStatusLabel.setText(msg);
            }
        });

        task.setOnFailed(ev -> syncStatusLabel.setText("Cloudinary upload error."));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void savePhotoToFirestore(String url, String publicId) {
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("photoUrl", FirestoreProductService.strVal(url))
                        .put("imageUrl", FirestoreProductService.strVal(url))
                        .put("photoPublicId", FirestoreProductService.strVal(publicId))
                        .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                return firestoreService.patchDocument(COLLECTION_NAME, requestId, fields);
            }
        };

        task.setOnSucceeded(ev -> syncStatusLabel.setText(
                Boolean.TRUE.equals(task.getValue())
                        ? "Photo uploaded & synced to Firestore."
                        : "Photo uploaded; Firestore sync pending."
        ));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void loadRequestFromFirestore() {
        Task<JSONObject> task = new Task<>() {
            @Override
            protected JSONObject call() {
                return firestoreService.getDocument(COLLECTION_NAME, requestId);
            }
        };

        task.setOnSucceeded(ev -> {
            JSONObject doc = task.getValue();
            if (doc == null) return;
            JSONObject f = doc.optJSONObject("fields");
            if (f == null) return;

            String status = FirestoreProductService.getStr(f, "status");
            if (!status.isBlank()) {
                statusBadge.setText(status);
                applyStatusBadgeStyle(status);
            }

            String slot = FirestoreProductService.getStr(f, "slot");
            if (!slot.isBlank() && slotLabel != null) {
                slotLabel.setText("Collection Slot:  " + slot);
            }

            String url = FirestoreProductService.getStr(f, "photoUrl");
            if (url.isBlank()) url = FirestoreProductService.getStr(f, "imageUrl");
            if (!url.isBlank()) {
                farmPhotoUrl = url;
                renderPhotoBox(farmPhotoUrl);
            }
            syncStatusLabel.setText("Synced #" + requestId + " from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void updateRequestStatus(String newStatus, String newSlot) {
        syncStatusLabel.setText("Updating status...");
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("status", FirestoreProductService.strVal(newStatus))
                        .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                if (newSlot != null && !newSlot.isBlank()) {
                    fields.put("slot", FirestoreProductService.strVal(newSlot));
                }
                String uid = AuthController.Session.getUid();
                if (uid != null && !uid.isBlank()) {
                    fields.put("updatedByUid", FirestoreProductService.strVal(uid));
                }
                return firestoreService.patchDocument(COLLECTION_NAME, requestId, fields);
            }
        };

        task.setOnSucceeded(ev -> {
            statusBadge.setText(newStatus);
            applyStatusBadgeStyle(newStatus);
            if (newSlot != null && !newSlot.isBlank() && slotLabel != null) {
                slotLabel.setText("Collection Slot:  " + newSlot);
            }
            syncStatusLabel.setText(Boolean.TRUE.equals(task.getValue())
                    ? "Status updated to " + newStatus + " in Firestore."
                    : "Status updated locally to " + newStatus + ".");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void applyStatusBadgeStyle(String status) {
        String bg = "#fef3c7";
        String fg = "#92400e";
        if ("Scheduled".equalsIgnoreCase(status)) {
            bg = "#dcfce7";
            fg = "#166534";
        } else if ("Rejected".equalsIgnoreCase(status)) {
            bg = "#fee2e2";
            fg = "#991b1b";
        } else if ("Rescheduled".equalsIgnoreCase(status)) {
            bg = "#e0f2fe";
            fg = "#075985";
        }
        statusBadge.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 12 5 12;" +
                "-fx-background-radius: 999px;");
    }

    private VBox createQualityCard() {
        Text heading = sectionHeading("Quality Test Records (If Available)");

        HBox boxes = new HBox(
                12,
                miniInfoBox("Fat Content", "3.8%", "#f8faf6"),
                miniInfoBox("SNF", "8.5%", "#f8faf6"),
                miniInfoBox("Test Date", "11 Mar 2025", "#f8faf6"),
                miniInfoBox("Status", "Good", "#dcfce7"));

        VBox card = whiteCard(14, heading, boxes);
        card.setPrefWidth(540);
        return card;
    }

    private VBox createNotesCard() {
        Text heading = sectionHeading("Notes & Actual Quantity");

        Label farmerNote = new Label("Farmer Note: Please collect in clean cans. Milk is fresh and cooled.");
        farmerNote.setWrapText(true);
        farmerNote.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10;" +
                "-fx-font-size: 12.5px;" +
                "-fx-text-fill: #3f5248;");

        TextField actualQtyField = new TextField();
        actualQtyField.setPromptText("Actual collected quantity in L");
        actualQtyField.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 8 10 8 10;");

        Button saveQtyBtn = primaryButton("Save Actual Qty");
        saveQtyBtn.setOnAction(e -> {
            String raw = actualQtyField.getText().trim();
            if (raw.isEmpty()) {
                syncStatusLabel.setText("Enter actual collected quantity first.");
                return;
            }
            double qty;
            try {
                qty = Double.parseDouble(raw);
            } catch (NumberFormatException ex) {
                syncStatusLabel.setText("Enter a valid number for actual quantity.");
                return;
            }

            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    JSONObject fields = new JSONObject()
                            .put("actualQtyLitres", FirestoreProductService.numVal(qty))
                            .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                    return firestoreService.patchDocument(COLLECTION_NAME, requestId, fields);
                }
            };
            task.setOnSucceeded(ev -> syncStatusLabel.setText(
                    Boolean.TRUE.equals(task.getValue())
                            ? "Saved actual qty (" + qty + " L) to Firestore."
                            : "Saved actual qty locally."
            ));
            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });

        HBox qtyRow = new HBox(10, actualQtyField, saveQtyBtn);
        HBox.setHgrow(actualQtyField, Priority.ALWAYS);
        qtyRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = whiteCard(12, heading, farmerNote, qtyRow);
        card.setPrefWidth(410);
        return card;
    }

    private VBox miniInfoBox(String label, String value, String bgColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle("-fx-font-size: 11px; -fx-fill: #5f7067;");

        Text tValue = new Text(value);
        tValue.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-fill: #114e3e;");

        VBox box = new VBox(4, tLabel, tValue);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private VBox whiteCard(double spacing, javafx.scene.Node... children) {
        VBox box = new VBox(spacing, children);
        box.setPadding(new Insets(18));
        box.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return box;
    }

    private Text sectionHeading(String text) {
        Text t = new Text(text);
        t.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: #064E3B;");
        return t;
    }

    private Button primaryButton(String text) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(9, 16, 9, 16));
        btn.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        return btn;
    }

    private Button outlineButton(String text, String bg, String fg, String border) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(8, 14, 8, 14));
        btn.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + border + ";" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;");
        return btn;
    }
}