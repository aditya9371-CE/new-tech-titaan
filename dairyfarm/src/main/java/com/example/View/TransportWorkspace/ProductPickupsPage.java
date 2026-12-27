package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ProductPickupsPage {

    private static final String CLOUDINARY_FOLDER = "dairyfarm/pickups";

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final ImageUploadController imageUploader = new ImageUploadController();
    private final List<PickupItem> pickupItems = new ArrayList<>();

    private Text kpiTotal;
    private Text kpiAwaiting;
    private Text kpiChilled;
    private Text kpiPickedUp;

    private Label syncStatusLabel;
    private TextField searchField;
    private ComboBox<String> productBox;
    private ComboBox<String> statusBox;
    private GridPane grid;

    public ScrollPane getContent() {
        Label title = new Label("Farmer Product Pickup Requests");
        title.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #114e3e;");

        Label subTitle = new Label("Collect finished dairy products from farmers with cold-chain handling instructions.");
        subTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #5f7067;");

        syncStatusLabel = new Label("Syncing pickups from Firestore...");
        syncStatusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        VBox titleBox = new VBox(4, title, subTitle, syncStatusLabel);

        kpiTotal = new Text("4");
        kpiAwaiting = new Text("2");
        kpiChilled = new Text("3");
        kpiPickedUp = new Text("1");

        HBox kpiRow = new HBox(
                16,
                createKpiCard("Total Pickups", kpiTotal, "#e3edeb"),
                createKpiCard("Awaiting Pickup", kpiAwaiting, "#ebf9f5"),
                createKpiCard("Chilled Items", kpiChilled, "#daf3ec"),
                createKpiCard("Picked Up", kpiPickedUp, "#e3edeb"));

        searchField = new TextField();
        searchField.setPromptText("Search by product, farmer or batch ID...");
        searchField.setPrefWidth(270);
        searchField.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 8 12 8 12;" +
                "-fx-font-size: 13px;");

        productBox = new ComboBox<>();
        productBox.getItems().addAll("All Products", "Paneer", "Curd", "Ghee", "Buttermilk");
        productBox.setValue("All Products");
        productBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");

        statusBox = new ComboBox<>();
        statusBox.getItems().addAll("All Status", "Awaiting Pickup", "Assigned", "Picked Up");
        statusBox.setValue("All Status");
        statusBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");

        searchField.textProperty().addListener((obs, o, n) -> renderGrid());
        productBox.valueProperty().addListener((obs, o, n) -> renderGrid());
        statusBox.valueProperty().addListener((obs, o, n) -> renderGrid());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.setPadding(new Insets(9, 14, 9, 14));
        refreshBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        refreshBtn.setOnAction(e -> fetchPickupsFromFirestore());

        Button scheduleBtn = new Button("+ Schedule Pickup");
        scheduleBtn.setPadding(new Insets(9, 16, 9, 16));
        scheduleBtn.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        scheduleBtn.setOnAction(e -> openScheduleDialog());

        HBox filterBar = new HBox(10, searchField, productBox, statusBox, spacer, refreshBtn, scheduleBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(14));
        filterBar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        loadSamplePickups();
        updateKpis();
        renderGrid();

        VBox content = new VBox(20, titleBox, kpiRow, filterBar, grid);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f8faf6;");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");

        fetchPickupsFromFirestore();
        return scrollPane;
    }

    private void loadSamplePickups() {
        pickupItems.clear();
        pickupItems.add(new PickupItem(
                "PR-001", "Fresh Malai Paneer", "PB-910 • 20 kg (500g Vacuum)",
                "Suresh Kumar • Rampur Hub", "City Hub - Kothrud • 08:30 AM",
                "Chilled (2-4°C)", true, "Stack max 3 crates high",
                "Reefer Van #2", "Awaiting Pickup", "/images/prod_paneer.jpg", "", "PN", 0.0
        ));
        pickupItems.add(new PickupItem(
                "PR-002", "A2 Cow Ghee", "PB-912 • 15 kg (500ml Glass)",
                "Geeta Devi • Bhavani Farm Rd", "City Hub - Baner • 09:00 AM",
                "Ambient (Cool & Dry)", false, "Fragile glass - padded box",
                "Pickup Van #1", "Assigned", null, "", "GH", 0.0
        ));
        pickupItems.add(new PickupItem(
                "PR-003", "Matka Curd (Dahi)", "PB-915 • 50 kg (400g Clay Pot)",
                "Ramesh Patel • Kheda Point", "City Hub - Hadapsar • 08:15 AM",
                "Chilled (4°C)", true, "Keep clay pots upright",
                "Reefer Van #2", "Picked Up", "/images/prod_curd.jpg", "", "CD", 0.0
        ));
        pickupItems.add(new PickupItem(
                "PR-004", "Spiced Buttermilk", "PB-918 • 40 btls (250ml PET)",
                "Anita Sharma • Rampur Shed #4", "City Hub - Wakad • 10:00 AM",
                "Chilled (2-5°C)", true, "Use insulated ice packs",
                "Unassigned", "Awaiting Pickup", null, "", "BM", 0.0
        ));
    }

    private void fetchPickupsFromFirestore() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("Syncing pickups from Firestore...");
        }

        Task<List<PickupItem>> task = new Task<>() {
            @Override
            protected List<PickupItem> call() {
                JSONArray docs = firestoreService.listDocuments("pickups");
                List<PickupItem> loaded = new ArrayList<>();
                if (docs == null) return loaded;

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject f = doc.optJSONObject("fields");
                    if (f == null) continue;

                    String docId = FirestoreProductService.extractDocId(
                            doc.optString("name", ""),
                            "PR-" + (100 + i)
                    );
                    String id = FirestoreProductService.getStr(f, "pickupId");
                    if (id.isBlank()) id = docId;

                    String product = FirestoreProductService.getStr(f, "productName");
                    if (product.isBlank()) product = "Dairy Product";

                    String batchInfo = FirestoreProductService.getStr(f, "batchInfo");
                    if (batchInfo.isBlank()) batchInfo = "Batch • Standard Pack";

                    String farmer = FirestoreProductService.getStr(f, "farmerLocation");
                    if (farmer.isBlank()) farmer = "Farm Hub";

                    String dest = FirestoreProductService.getStr(f, "destinationSlot");
                    if (dest.isBlank()) dest = "City Hub - Pune";

                    String temp = FirestoreProductService.getStr(f, "storageTemp");
                    if (temp.isBlank()) temp = "Chilled (2-4°C)";

                    boolean chilled = FirestoreProductService.getBool(f, "chilled", true);
                    String note = FirestoreProductService.getStr(f, "handlingNote");
                    if (note.isBlank()) note = "Handle with care";

                    String vehicle = FirestoreProductService.getStr(f, "vehicle");
                    if (vehicle.isBlank()) vehicle = "Reefer Van #1";

                    String status = FirestoreProductService.getStr(f, "status");
                    if (status.isBlank()) status = "Awaiting Pickup";

                    String imagePath = FirestoreProductService.getStr(f, "imageUrl");
                    if (imagePath.isBlank()) {
                        imagePath = FirestoreProductService.getStr(f, "imagePath");
                    }
                    String publicId = FirestoreProductService.getStr(f, "photoPublicId");

                    double litres = FirestoreProductService.getNum(f, "litres");
                    String fallback = product.length() >= 2
                            ? product.substring(0, 2).toUpperCase()
                            : "PK";

                    loaded.add(new PickupItem(
                            id, product, batchInfo, farmer, dest,
                            temp, chilled, note, vehicle, status,
                            imagePath, publicId, fallback, litres
                    ));
                }
                return loaded;
            }
        };

        task.setOnSucceeded(ev -> {
            List<PickupItem> remote = task.getValue();
            if (remote != null && !remote.isEmpty()) {
                pickupItems.clear();
                pickupItems.addAll(remote);
                syncStatusLabel.setText("Synced " + remote.size() + " pickups from Firestore.");
            } else {
                loadSamplePickups();
                syncStatusLabel.setText("No Firestore pickups found — showing sample schedule.");
            }
            updateKpis();
            renderGrid();
        });

        task.setOnFailed(ev -> {
            loadSamplePickups();
            syncStatusLabel.setText("Offline / fallback mode — showing local pickups.");
            updateKpis();
            renderGrid();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void openScheduleDialog() {
        Dialog<PickupItem> dialog = new Dialog<>();
        dialog.setTitle("Schedule Product Pickup");
        dialog.setHeaderText("Add a new farmer product pickup");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        TextField idField = new TextField("PR-" + (200 + pickupItems.size() + 1));
        TextField productField = new TextField("Fresh Malai Paneer");
        TextField batchField = new TextField("PB-920 • 25 kg");
        TextField farmerField = new TextField("Farmer Hub • Pune");
        TextField destField = new TextField("City Hub - Kothrud • 09:30 AM");
        TextField vehicleField = new TextField("Reefer Van #2");
        TextField litresField = new TextField("25");
        CheckBox chilledCheck = new CheckBox("Chilled / Cold-Chain");
        chilledCheck.setSelected(true);

        AtomicReference<File> chosenPhotoRef = new AtomicReference<>();
        Label photoStatusLbl = new Label("No photo selected");
        photoStatusLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5f7067;");
        Button choosePhotoBtn = new Button("Choose Photo");
        choosePhotoBtn.setOnAction(ev -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Pickup Photo");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
            );
            Stage owner = (grid != null && grid.getScene() != null)
                    ? (Stage) grid.getScene().getWindow()
                    : null;
            File file = chooser.showOpenDialog(owner);
            if (file != null) {
                chosenPhotoRef.set(file);
                photoStatusLbl.setText(file.getName());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(16));
        form.addRow(0, new Label("Pickup ID:"), idField);
        form.addRow(1, new Label("Product:"), productField);
        form.addRow(2, new Label("Batch Info:"), batchField);
        form.addRow(3, new Label("From:"), farmerField);
        form.addRow(4, new Label("To:"), destField);
        form.addRow(5, new Label("Vehicle:"), vehicleField);
        form.addRow(6, new Label("Litres / Qty:"), litresField);
        form.addRow(7, new Label("Photo:"), new HBox(8, choosePhotoBtn, photoStatusLbl));
        form.add(chilledCheck, 1, 8);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            double litres = 0.0;
            try {
                litres = Double.parseDouble(litresField.getText().trim());
            } catch (Exception ignored) {
            }
            String prod = productField.getText().trim();
            String fallback = prod.length() >= 2 ? prod.substring(0, 2).toUpperCase() : "PK";
            File file = chosenPhotoRef.get();
            String initialImage = file != null ? file.toURI().toString() : null;
            return new PickupItem(
                    idField.getText().trim(),
                    prod,
                    batchField.getText().trim(),
                    farmerField.getText().trim(),
                    destField.getText().trim(),
                    chilledCheck.isSelected() ? "Chilled (2-4°C)" : "Ambient (Cool & Dry)",
                    chilledCheck.isSelected(),
                    chilledCheck.isSelected() ? "Cold-chain crate required" : "Standard handling",
                    vehicleField.getText().trim(),
                    "Awaiting Pickup",
                    initialImage,
                    "",
                    fallback,
                    litres
            );
        });

        dialog.showAndWait().ifPresent(item -> {
            if (item.id.isBlank() || item.productName.isBlank()) return;

            File photoToUpload = chosenPhotoRef.get();
            if (photoToUpload != null && syncStatusLabel != null) {
                syncStatusLabel.setText("Uploading pickup photo to Cloudinary...");
            }

            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    String imageUrl = item.imagePath == null ? "" : item.imagePath;
                    String publicId = item.photoPublicId == null ? "" : item.photoPublicId;

                    if (photoToUpload != null) {
                        ImageUploadController.UploadResult up =
                                imageUploader.uploadImage(photoToUpload, CLOUDINARY_FOLDER);
                        if (up != null && up.ok()) {
                            imageUrl = up.secureUrl();
                            publicId = up.publicId();
                            item.imagePath = imageUrl;
                            item.photoPublicId = publicId;
                        }
                    }

                    JSONObject fields = new JSONObject()
                            .put("pickupId", FirestoreProductService.strVal(item.id))
                            .put("productName", FirestoreProductService.strVal(item.productName))
                            .put("batchInfo", FirestoreProductService.strVal(item.batchInfo))
                            .put("farmerLocation", FirestoreProductService.strVal(item.farmerLocation))
                            .put("destinationSlot", FirestoreProductService.strVal(item.destinationSlot))
                            .put("storageTemp", FirestoreProductService.strVal(item.storageTemp))
                            .put("chilled", FirestoreProductService.boolVal(item.isChilled))
                            .put("handlingNote", FirestoreProductService.strVal(item.handlingNote))
                            .put("vehicle", FirestoreProductService.strVal(item.vehicle))
                            .put("status", FirestoreProductService.strVal(item.status))
                            .put("imageUrl", FirestoreProductService.strVal(imageUrl))
                            .put("imagePath", FirestoreProductService.strVal(imageUrl))
                            .put("photoPublicId", FirestoreProductService.strVal(publicId))
                            .put("litres", FirestoreProductService.numVal(item.litres))
                            .put("createdAt", FirestoreProductService.strVal(Instant.now().toString()));
                    return firestoreService.patchDocument("pickups", item.id, fields);
                }
            };

            task.setOnSucceeded(ev -> {
                pickupItems.add(0, item);
                updateKpis();
                renderGrid();
                syncStatusLabel.setText(Boolean.TRUE.equals(task.getValue())
                        ? "Scheduled " + item.id + " in Firestore."
                        : "Added locally.");
            });

            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });
    }

    private void confirmPickup(PickupItem item, Button actionBtn) {
        actionBtn.setDisable(true);
        actionBtn.setText("Saving...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("status", FirestoreProductService.strVal("Picked Up"))
                        .put("pickedUpAt", FirestoreProductService.strVal(Instant.now().toString()));
                String uid = AuthController.Session.getUid();
                if (uid != null && !uid.isBlank()) {
                    fields.put("confirmedByUid", FirestoreProductService.strVal(uid));
                }
                return firestoreService.patchDocument("pickups", item.id, fields);
            }
        };

        task.setOnSucceeded(ev -> {
            item.status = "Picked Up";
            updateKpis();
            renderGrid();
            syncStatusLabel.setText(Boolean.TRUE.equals(task.getValue())
                    ? "Confirmed pickup " + item.id + " in Firestore."
                    : "Confirmed pickup " + item.id + " locally.");
        });

        task.setOnFailed(ev -> {
            item.status = "Picked Up";
            updateKpis();
            renderGrid();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void updateKpis() {
        int total = pickupItems.size();
        int awaiting = 0;
        int chilled = 0;
        int pickedUp = 0;

        for (PickupItem p : pickupItems) {
            if ("Awaiting Pickup".equalsIgnoreCase(p.status)) awaiting++;
            if (p.isChilled) chilled++;
            if ("Picked Up".equalsIgnoreCase(p.status)) pickedUp++;
        }

        if (kpiTotal != null) kpiTotal.setText(String.valueOf(total));
        if (kpiAwaiting != null) kpiAwaiting.setText(String.valueOf(awaiting));
        if (kpiChilled != null) kpiChilled.setText(String.valueOf(chilled));
        if (kpiPickedUp != null) kpiPickedUp.setText(String.valueOf(pickedUp));
    }

    private void renderGrid() {
        if (grid == null) return;
        grid.getChildren().clear();

        String query = (searchField != null && searchField.getText() != null)
                ? searchField.getText().trim().toLowerCase()
                : "";
        String prodFilter = productBox != null ? productBox.getValue() : "All Products";
        String statusFilter = statusBox != null ? statusBox.getValue() : "All Status";

        List<PickupItem> filtered = new ArrayList<>();
        for (PickupItem item : pickupItems) {
            boolean matchesQuery = query.isEmpty()
                    || item.id.toLowerCase().contains(query)
                    || item.productName.toLowerCase().contains(query)
                    || item.batchInfo.toLowerCase().contains(query)
                    || item.farmerLocation.toLowerCase().contains(query);

            boolean matchesProd = prodFilter == null || "All Products".equals(prodFilter)
                    || item.productName.toLowerCase().contains(prodFilter.toLowerCase());

            boolean matchesStatus = statusFilter == null || "All Status".equals(statusFilter)
                    || item.status.equalsIgnoreCase(statusFilter);

            if (matchesQuery && matchesProd && matchesStatus) {
                filtered.add(item);
            }
        }

        for (int i = 0; i < filtered.size(); i++) {
            grid.add(createProductCard(filtered.get(i)), i % 2, i / 2);
        }
    }

    private VBox createKpiCard(String label, Text tValue, String bgColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle("-fx-font-size: 13px; -fx-fill: #3f5248;");

        tValue.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-fill: #114e3e;");

        VBox card = new VBox(5, tLabel, tValue);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: #B7E4D2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private HBox createProductCard(PickupItem item) {
        StackPane thumb = new StackPane();
        thumb.setPrefSize(120, 120);
        thumb.setMinSize(120, 120);
        thumb.setStyle(
                "-fx-background-color: " + (item.isChilled ? "#e0f2fe" : "#fef3c7") + ";" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-radius: 10px;");

        Image image = loadPickupImage(item.imagePath);
        if (image != null && !image.isError()) {
            ImageView iv = new ImageView(image);
            iv.setFitWidth(118);
            iv.setFitHeight(118);
            iv.setPreserveRatio(true);
            thumb.getChildren().add(iv);
        } else {
            Label shortLbl = new Label(item.fallbackText);
            shortLbl.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");
            thumb.getChildren().add(shortLbl);
        }

        Label nameLbl = new Label(item.productName);
        nameLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1c2b24;");

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Label statusBadge = makeStatusBadge(item.status);
        HBox headerRow = new HBox(8, nameLbl, topSpacer, statusBadge);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label metaLbl = new Label(item.id + " • " + item.batchInfo);
        metaLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

        Label storagePill = new Label(item.storageTemp);
        storagePill.setStyle(
                "-fx-background-color: " + (item.isChilled ? "#e0f2fe" : "#fef3c7") + ";" +
                "-fx-text-fill: " + (item.isChilled ? "#075985" : "#92400e") + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 9 3 9;" +
                "-fx-background-radius: 999px;");

        Label fromLbl = new Label("From: " + item.farmerLocation);
        fromLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #334139;");

        Label toLbl = new Label("To: " + item.destinationSlot);
        toLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #334139;");

        Label noteLbl = new Label("Handling: " + item.handlingNote);
        noteLbl.setWrapText(true);
        noteLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5f7067;");

        Label vehicleLbl = new Label("Resource: " + item.vehicle);
        vehicleLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        Region footSpacer = new Region();
        HBox.setHgrow(footSpacer, Priority.ALWAYS);

        boolean done = "Picked Up".equalsIgnoreCase(item.status);
        Button actionBtn = new Button(done ? "Confirmed" : "Confirm Pickup");
        actionBtn.setDisable(done);
        actionBtn.setPadding(new Insets(6, 12, 6, 12));
        if (done) {
            actionBtn.setStyle(
                    "-fx-background-color: #f1f5f9;" +
                    "-fx-text-fill: #64748b;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 6px;");
        } else {
            actionBtn.setStyle(
                    "-fx-background-color: #114e3e;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 6px;" +
                    "-fx-cursor: hand;");
            actionBtn.setOnAction(e -> confirmPickup(item, actionBtn));
        }

        HBox footer = new HBox(8, vehicleLbl, footSpacer, actionBtn);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox details = new VBox(6, headerRow, metaLbl, storagePill, fromLbl, toLbl, noteLbl, footer);
        HBox.setHgrow(details, Priority.ALWAYS);

        HBox card = new HBox(14, thumb, details);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.TOP_LEFT);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return card;
    }

    private Image loadPickupImage(String path) {
        if (path == null || path.isBlank()) return null;
        try {
            if (path.startsWith("http://") || path.startsWith("https://") || path.startsWith("file:")) {
                return new Image(path, 118, 118, true, true, true);
            }
            URL res = getClass().getResource(path);
            if (res != null) {
                return new Image(res.toExternalForm(), 118, 118, true, true, true);
            }
            File file = new File(path);
            if (file.exists()) {
                return new Image(file.toURI().toString(), 118, 118, true, true, true);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private Label makeStatusBadge(String status) {
        String bg = "#f1f5f9";
        String fg = "#334155";

        if ("Awaiting Pickup".equals(status)) {
            bg = "#fef3c7";
            fg = "#92400e";
        } else if ("Assigned".equals(status)) {
            bg = "#e0f2fe";
            fg = "#075985";
        } else if ("Picked Up".equals(status)) {
            bg = "#dcfce7";
            fg = "#166534";
        }

        Label badge = new Label(status);
        badge.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999px;");
        return badge;
    }

    private static class PickupItem {
        final String id;
        final String productName;
        final String batchInfo;
        final String farmerLocation;
        final String destinationSlot;
        final String storageTemp;
        final boolean isChilled;
        final String handlingNote;
        final String vehicle;
        String status;
        String imagePath;
        String photoPublicId;
        final String fallbackText;
        final double litres;

        PickupItem(
                String id, String productName, String batchInfo,
                String farmerLocation, String destinationSlot,
                String storageTemp, boolean isChilled, String handlingNote,
                String vehicle, String status, String imagePath,
                String photoPublicId, String fallbackText, double litres
        ) {
            this.id = id;
            this.productName = productName;
            this.batchInfo = batchInfo;
            this.farmerLocation = farmerLocation;
            this.destinationSlot = destinationSlot;
            this.storageTemp = storageTemp;
            this.isChilled = isChilled;
            this.handlingNote = handlingNote;
            this.vehicle = vehicle;
            this.status = status;
            this.imagePath = imagePath;
            this.photoPublicId = photoPublicId;
            this.fallbackText = fallbackText;
            this.litres = litres;
        }
    }
}