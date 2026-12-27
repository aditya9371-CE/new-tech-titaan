package com.example.View.Farmer;

import com.example.Controller.AuthController;
import com.example.Controller.ImageUploadController;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductManufacturing {

    // Warm Golden-Sage Luxury Organic Palette + Stylish Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String FOREST_MID = "#145038";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#445c50";
    private static final String FIELD_BORDER = "#c5d9cc";
    private static final String CLOUDINARY_FOLDER = "dairyfarm/batches";

    // Same Firebase project & key pattern as FirestoreProductService
    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String COLLECTION_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents/manufacturing_batches";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ImageUploadController imageUploader = new ImageUploadController();

    private VBox batchList;

    private TextField farmerField;
    private TextField milkField;
    private TextField quantityField;
    private TextField costField;
    private TextField batchField;

    private ComboBox<String> productBox;
    private ComboBox<String> qualityBox;
    private ComboBox<String> processBox;

    private DatePicker manufactureDate;
    private DatePicker expiryDate;

    private TextArea ingredientsArea;
    private TextArea processArea;

    private CheckBox qualityVerified;
    private Label photoLabel;
    private ImageView previewImageView;
    private Label formMessage;
    private Button saveButton;
    private Button clearButton;

    private File selectedPhoto;

    public Parent getContent() {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setMaxWidth(1280);
        page.setStyle("-fx-background-color: transparent; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. RICH GOLDEN-SAGE HERO HEADER =====
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(28, 32, 28, 32));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #b6e0ca, #d3ece0, #f1dfb4);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        header.setEffect(softGoldShadow());

        VBox heading = new VBox(7);

        Label eyebrow = new Label("✦  MY DAIRY FARM  •  FARMER PORTAL");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f6e4bc;" +
                "-fx-text-fill: #7d5514;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("Product Manufacturing");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label subtitle = new Label("From fresh milk to quality dairy products — log every batch with full transparency.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        heading.getChildren().addAll(eyebrow, title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        VBox headerBadge = new VBox(4);
        headerBadge.setAlignment(Pos.CENTER);
        headerBadge.setPadding(new Insets(14, 22, 14, 22));
        headerBadge.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #fff8e6, #f5e3b8);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 16;"
        );

        Label badgeIcon = new Label("✦");
        badgeIcon.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #a8751d;");

        Label badgeText = new Label("QUALITY FIRST");
        badgeText.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        headerBadge.getChildren().addAll(badgeIcon, badgeText);
        header.getChildren().addAll(heading, headerSpacer, headerBadge);

        // ===== 2. RICHER COLORFUL SUMMARY CARDS =====
        HBox stats = new HBox(20);
        stats.getChildren().addAll(
                statCard("🥛", "RAW MILK", "Milk Tracking",
                        "Record exact milk used per batch",
                        "linear-gradient(to bottom right, #b3e8ce, #8fdcb7)",
                        "#dff7eb", "#0b4f31"),
                statCard("🧀", "PRODUCTION", "Batch Management",
                        "Track product quantities & yield",
                        "linear-gradient(to bottom right, #f7dca0, #efc874)",
                        "#fdf1d2", "#7a4906"),
                statCard("✓", "TRANSPARENCY", "Quality Records",
                        "Keep verified supporting evidence",
                        "linear-gradient(to bottom right, #b6dbff, #92c6fb)",
                        "#e2f1ff", "#0e447a")
        );

        // ===== 3. COLORFUL FORM CARD =====
        VBox formCard = new VBox(22);
        formCard.setPadding(new Insets(28, 30, 28, 30));
        stylePanelCard(formCard, "linear-gradient(to bottom right, #d9eee2, #e8f4ed, #f2e6cd)");

        HBox formHeader = new HBox(12);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        VBox formHeading = new VBox(4);
        Label formTitle = headingLabel("Create Manufacturing Batch");
        formTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label formSub = mutedLabel("Enter the actual details of the dairy product you manufacture.");
        formSub.setWrapText(true);
        formHeading.getChildren().addAll(formTitle, formSub);

        Region formSpacer = new Region();
        HBox.setHgrow(formSpacer, Priority.ALWAYS);

        Label requiredBadge = new Label("* REQUIRED FIELDS");
        requiredBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f6e0ae;" +
                "-fx-text-fill: #7a4c08;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 7 15;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        formHeader.getChildren().addAll(formHeading, formSpacer, requiredBadge);

        // 01. PRODUCT INFORMATION
        VBox basicSection = section("01", "Product Information", "#b5e6cd", "#0b4f31");

        productBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Paneer", "Ghee", "Curd", "Butter",
                        "Cheese", "Buttermilk", "Fresh Milk", "Other"
                )
        );
        productBox.setPromptText("Select product");
        productBox.setMaxWidth(Double.MAX_VALUE);

        batchField = new TextField(newBatchId());
        batchField.setEditable(false);

        farmerField = new TextField();
        farmerField.setPromptText("Farmer / farm name");

        milkField = new TextField();
        milkField.setPromptText("e.g. 10");

        quantityField = new TextField();
        quantityField.setPromptText("e.g. 2.5");

        costField = new TextField();
        costField.setPromptText("e.g. 450");

        GridPane basicGrid = grid();
        addField(basicGrid, 0, 0, "Product Name *", productBox);
        addField(basicGrid, 1, 0, "Unique Batch ID", batchField);
        addField(basicGrid, 0, 1, "Farm / Farmer Name *", farmerField);
        addField(basicGrid, 1, 1, "Milk Used (Litres) *", milkField);
        addField(basicGrid, 0, 2, "Quantity Produced (kg/L) *", quantityField);
        addField(basicGrid, 1, 2, "Production Cost (₹)", costField);

        // 02. DATES
        VBox dateSection = section("02", "Production Timeline", "#f5d795", "#7a4906");

        manufactureDate = new DatePicker(LocalDate.now());
        manufactureDate.setMaxWidth(Double.MAX_VALUE);

        expiryDate = new DatePicker(LocalDate.now().plusDays(7));
        expiryDate.setMaxWidth(Double.MAX_VALUE);

        GridPane dateGrid = grid();
        addField(dateGrid, 0, 0, "Manufacturing Date *", manufactureDate);
        addField(dateGrid, 1, 0, "Expiry / Best Before Date *", expiryDate);

        // 03. INGREDIENTS AND PROCESS
        VBox detailsSection = section("03", "Ingredients & Process", "#b6dbff", "#0e447a");

        processBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Traditional Method",
                        "Machine-assisted Process",
                        "Other"
                )
        );
        processBox.setPromptText("Select process type");
        processBox.setMaxWidth(Double.MAX_VALUE);

        ingredientsArea = new TextArea();
        ingredientsArea.setPromptText("Enter actual ingredients used...");
        ingredientsArea.setWrapText(true);
        ingredientsArea.setPrefRowCount(3);
        styleArea(ingredientsArea);

        processArea = new TextArea();
        processArea.setPromptText("Describe the actual manufacturing steps followed...");
        processArea.setWrapText(true);
        processArea.setPrefRowCount(4);
        styleArea(processArea);

        GridPane detailsGrid = grid();
        addField(detailsGrid, 0, 0, "Process Type", processBox);
        addField(detailsGrid, 1, 0, "Ingredients Used *", ingredientsArea);

        VBox processField = fieldBox("Manufacturing Process Details", processArea);

        // 04. QUALITY
        VBox qualitySection = section("04", "Quality & Authenticity", "#d7c2fa", "#4d1e7a");

        qualityBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Not Tested", "Test Pending", "Passed", "Failed"
                )
        );
        qualityBox.setValue("Not Tested");
        qualityBox.setMaxWidth(Double.MAX_VALUE);

        qualityVerified = new CheckBox("I have supporting evidence for this quality status");
        qualityVerified.setWrapText(true);
        qualityVerified.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-text-fill: " + FOREST_DARK + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;"
        );

        Label qualityNote = new Label("Only select Passed when a real quality test supports that result.");
        qualityNote.setWrapText(true);
        qualityNote.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: #85550c; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        GridPane qualityGrid = grid();
        addField(qualityGrid, 0, 0, "Quality Test Status", qualityBox);

        VBox qualityInfo = new VBox(8, qualityVerified, qualityNote);
        qualityInfo.setPadding(new Insets(6, 0, 0, 0));
        addField(qualityGrid, 1, 0, "Verification", qualityInfo);

        // 05. PHOTO UPLOAD
        VBox photoSection = section("05", "Manufacturing Photos", "#b5e6cd", "#0b4f31");

        photoLabel = mutedLabel("No photo selected");
        photoLabel.setWrapText(true);

        previewImageView = new ImageView();
        previewImageView.setFitWidth(104);
        previewImageView.setFitHeight(78);
        previewImageView.setPreserveRatio(true);
        previewImageView.setVisible(false);
        previewImageView.setManaged(false);

        Button uploadButton = new Button("＋  Upload Batch Photo");
        uploadButtonStyle(uploadButton);
        uploadButton.setOnAction(e -> choosePhoto());

        HBox uploadBox = new HBox(16);
        uploadBox.setAlignment(Pos.CENTER_LEFT);
        uploadBox.setPadding(new Insets(18, 20, 18, 20));
        uploadBox.setStyle(
                "-fx-background-color: rgba(255, 250, 240, 0.72);" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-style: dashed;" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 14;" +
                "-fx-background-radius: 14;"
        );
        uploadBox.getChildren().addAll(uploadButton, previewImageView, photoLabel);

        // ===== COLORFUL ACTION BUTTONS =====
        saveButton = new Button("✓   Save Manufacturing Batch");
        primaryButton(saveButton);

        clearButton = new Button("↺   Clear Form");
        clearButtonStyle(clearButton);

        HBox actions = new HBox(14, clearButton, saveButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        formMessage = new Label();
        formMessage.setWrapText(true);
        formMessage.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold;");

        saveButton.setOnAction(e -> saveBatch());
        clearButton.setOnAction(e -> clearForm());

        formCard.getChildren().addAll(
                formHeader,
                goldDivider(),
                basicSection, basicGrid,
                goldDivider(),
                dateSection, dateGrid,
                goldDivider(),
                detailsSection, detailsGrid, processField,
                goldDivider(),
                qualitySection, qualityGrid,
                goldDivider(),
                photoSection, uploadBox,
                goldDivider(),
                actions, formMessage
        );

        // ===== 4. COLORFUL BATCH HISTORY CARD =====
        VBox historyCard = new VBox(16);
        historyCard.setPadding(new Insets(26, 28, 26, 28));
        stylePanelCard(historyCard, "linear-gradient(to bottom right, #d6e9fb, #e7f2fd, #f3e8d2)");

        HBox historyHeader = new HBox(12);
        historyHeader.setAlignment(Pos.CENTER_LEFT);

        VBox historyHeading = new VBox(4);
        Label historyTitle = headingLabel("Recent Manufacturing Batches");
        historyTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");
        Label historySubtitle = mutedLabel("Synced live from Firestore (manufacturing_batches).");
        historyHeading.getChildren().addAll(historyTitle, historySubtitle);

        Region historySpacer = new Region();
        HBox.setHgrow(historySpacer, Priority.ALWAYS);

        Button syncBtn = new Button("↻   Sync Batches");
        syncButtonStyle(syncBtn);
        syncBtn.setOnAction(e -> loadBatchesFromFirestore());

        historyHeader.getChildren().addAll(historyHeading, historySpacer, syncBtn);

        batchList = new VBox(14);

        Label emptyLabel = new Label("Loading batches from backend...");
        emptyLabel.setPadding(new Insets(20));
        emptyLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
        batchList.getChildren().add(emptyLabel);

        historyCard.getChildren().addAll(
                historyHeader,
                goldDivider(),
                batchList
        );

        page.getChildren().addAll(header, stats, formCard, historyCard);

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle(
                "-fx-background: transparent;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;"
        );

        root.setCenter(scroll);
        loadBatchesFromFirestore();
        return root;
    }

    // ===== FIRESTORE BACKEND =====
    private void loadBatchesFromFirestore() {
        Task<List<BatchRecord>> task = new Task<>() {
            @Override
            protected List<BatchRecord> call() throws Exception {
                HttpRequest.Builder builder = HttpRequest.newBuilder()
                        .uri(URI.create(COLLECTION_BASE + "?key=" + API_KEY))
                        .GET();
                addAuthHeader(builder);

                HttpResponse<String> response =
                        httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() != 200) {
                    throw new RuntimeException("Firestore load failed (HTTP " + response.statusCode() + ")");
                }

                JSONObject root = new JSONObject(response.body());
                JSONArray docs = root.optJSONArray("documents");
                List<BatchRecord> records = new ArrayList<>();
                if (docs == null) {
                    return records;
                }

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject f = doc.optJSONObject("fields");
                    if (f == null) continue;

                    records.add(new BatchRecord(
                            str(f, "batchId"),
                            str(f, "product"),
                            str(f, "farmer"),
                            num(f, "milkUsed"),
                            num(f, "quantityProduced"),
                            num(f, "productionCost"),
                            str(f, "manufactureDate"),
                            str(f, "expiryDate"),
                            str(f, "processType"),
                            str(f, "ingredients"),
                            str(f, "processNotes"),
                            str(f, "qualityStatus"),
                            bool(f, "qualityVerified"),
                            str(f, "photoName"),
                            str(f, "photoUrl"),
                            str(f, "photoPublicId"),
                            "Synced with Firestore"
                    ));
                }
                return records;
            }
        };

        task.setOnSucceeded(e -> {
            List<BatchRecord> records = task.getValue();
            batchList.getChildren().clear();
            if (records == null || records.isEmpty()) {
                Label empty = new Label("No batches found in Firestore yet.");
                empty.setPadding(new Insets(20));
                empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
                batchList.getChildren().add(empty);
                return;
            }
            for (int i = 0; i < records.size(); i++) {
                batchList.getChildren().add(buildBatchCard(records.get(i), i));
            }
        });

        task.setOnFailed(e -> {
            batchList.getChildren().clear();
            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null)
                    ? ex.getMessage()
                    : "Could not load batches from Firestore.";
            Label err = new Label(msg);
            err.setPadding(new Insets(20));
            err.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #B42318;");
            batchList.getChildren().add(err);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private boolean upsertBatchToFirestore(BatchRecord r) throws Exception {
        JSONObject fields = new JSONObject()
                .put("batchId", new JSONObject().put("stringValue", r.batchId))
                .put("product", new JSONObject().put("stringValue", r.product))
                .put("farmer", new JSONObject().put("stringValue", r.farmer))
                .put("milkUsed", new JSONObject().put("doubleValue", r.milkUsed))
                .put("quantityProduced", new JSONObject().put("doubleValue", r.quantityProduced))
                .put("productionCost", new JSONObject().put("doubleValue", r.productionCost))
                .put("manufactureDate", new JSONObject().put("stringValue", r.manufactureDate))
                .put("expiryDate", new JSONObject().put("stringValue", r.expiryDate))
                .put("processType", new JSONObject().put("stringValue", r.processType))
                .put("ingredients", new JSONObject().put("stringValue", r.ingredients))
                .put("processNotes", new JSONObject().put("stringValue", r.processNotes))
                .put("qualityStatus", new JSONObject().put("stringValue", r.qualityStatus))
                .put("qualityVerified", new JSONObject().put("booleanValue", r.qualityVerified))
                .put("photoName", new JSONObject().put("stringValue", r.photoName))
                .put("photoUrl", new JSONObject().put("stringValue", r.photoUrl))
                .put("photoPublicId", new JSONObject().put("stringValue", r.photoPublicId))
                .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString()));

        JSONObject body = new JSONObject().put("fields", fields);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(COLLECTION_BASE + "/" + r.batchId + "?key=" + API_KEY))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));
        addAuthHeader(builder);

        HttpResponse<String> response =
                httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            System.out.println("Firestore Batch Error: " + response.body());
            return false;
        }
        return true;
    }

    private void addAuthHeader(HttpRequest.Builder builder) {
        String idToken = AuthController.Session.getIdToken();
        if (idToken != null && !idToken.isBlank()) {
            builder.header("Authorization", "Bearer " + idToken);
        }
    }

    private String str(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        return o == null ? "" : o.optString("stringValue", "");
    }

    private double num(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return 0.0;
        if (o.has("doubleValue")) return o.optDouble("doubleValue", 0.0);
        if (o.has("integerValue")) return o.optLong("integerValue", 0L);
        return 0.0;
    }

    private boolean bool(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        return o != null && o.optBoolean("booleanValue", false);
    }

    // ===== RICHER COLORFUL SUMMARY CARD =====
    private VBox statCard(String icon, String category, String title,
                          String description, String cardGradient, String iconBg, String accentColor) {

        Label iconLabel = new Label(icon);
        iconLabel.setAlignment(Pos.CENTER);
        iconLabel.setPrefSize(48, 48);
        iconLabel.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 14;"
        );

        Label cat = new Label(category);
        cat.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label heading = new Label(title);
        heading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label desc = new Label(description);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #2f473b;");

        HBox top = new HBox(12, iconLabel, new VBox(2, cat, heading));
        top.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10, top, desc);
        card.setPadding(new Insets(22, 24, 22, 24));
        card.setPrefWidth(300);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        String baseStyle =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.3;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";

        card.setStyle(baseStyle);
        card.setEffect(softShadow());
        card.setOnMouseEntered(e -> {
            card.setStyle(hoverStyle);
            card.setEffect(hoverGoldShadow());
            card.setTranslateY(-3);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(baseStyle);
            card.setEffect(softShadow());
            card.setTranslateY(0);
        });
        return card;
    }

    // ===== COLORFUL SECTION HEADERS (01 - 05) =====
    private VBox section(String number, String title, String badgeBg, String badgeText) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        Label num = new Label(number);
        num.setMinSize(40, 40);
        num.setAlignment(Pos.CENTER);
        num.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + badgeText + ";" +
                "-fx-background-color: " + badgeBg + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;"
        );

        row.getChildren().addAll(num, headingLabel(title));
        return new VBox(row);
    }

    private Region goldDivider() {
        Region div = new Region();
        div.setPrefHeight(1.3);
        div.setStyle("-fx-background-color: linear-gradient(to right, rgba(227,203,152,0.9), rgba(227,203,152,0.22));");
        return div;
    }

    private GridPane grid() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(18);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(c1, c2);
        return grid;
    }

    private void addField(GridPane grid, int col, int row, String title, javafx.scene.Node control) {
        grid.add(fieldBox(title, control), col, row);
    }

    private VBox fieldBox(String title, javafx.scene.Node control) {
        Label label = new Label(title);
        label.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        if (control instanceof TextField f) {
            f.setPrefHeight(45);
            styleControl(f);
        } else if (control instanceof ComboBox<?> c) {
            c.setPrefHeight(45);
            styleControl(c);
        } else if (control instanceof DatePicker d) {
            d.setPrefHeight(45);
            styleControl(d);
        } else if (control instanceof TextArea a) {
            styleArea(a);
        }

        return new VBox(7, label, control);
    }

    private void styleArea(TextArea area) {
        area.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-control-inner-background: #fffdf8;" +
                "-fx-background-color: #fffdf8;" +
                "-fx-border-color: " + FIELD_BORDER + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;" +
                "-fx-padding: 6;" +
                "-fx-font-size: 13.5px;"
        );
    }

    private void styleControl(javafx.scene.Node node) {
        node.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fffdf8;" +
                "-fx-border-color: " + FIELD_BORDER + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;" +
                "-fx-padding: 6 10;" +
                "-fx-font-size: 13.5px;"
        );
    }

    private void stylePanelCard(VBox card, String bgGradient) {
        card.setStyle(
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 22;"
        );
        card.setEffect(softGoldShadow());
    }

    private Label headingLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");
        label.setWrapText(true);
        return label;
    }

    private Label mutedLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
        return label;
    }

    // ===== COLORFUL BUTTON STYLES =====
    private void primaryButton(Button button) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0f6342, #1c9665);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 13 26;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #147a52, #23b078);" +
                "-fx-text-fill: #fff8e6;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 13 26;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        button.setStyle(base);
        button.setEffect(softShadow());
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
    }

    private void clearButtonStyle(Button button) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f5d898, #ecc26c);" +
                "-fx-text-fill: #5c3705;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 13 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f0cc7c, #e5b352);" +
                "-fx-text-fill: #3d2302;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 13 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
    }

    private void uploadButtonStyle(Button button) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #b8dcff, #94c8fc);" +
                "-fx-text-fill: #0d3e70;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #9ecdfc, #7ab9fa);" +
                "-fx-text-fill: #082d54;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
    }

    private void syncButtonStyle(Button button) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #dccafd, #c7aef9);" +
                "-fx-text-fill: #441a70;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #ccb3fa, #b694f6);" +
                "-fx-text-fill: #2f0f52;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        button.setStyle(base);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
    }

    private void choosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Manufacturing Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        Stage stage = (batchList.getScene() != null) ? (Stage) batchList.getScene().getWindow() : null;
        selectedPhoto = chooser.showOpenDialog(stage);

        if (selectedPhoto != null) {
            photoLabel.setText(selectedPhoto.getName());
            previewImageView.setImage(new Image(selectedPhoto.toURI().toString(), 104, 78, true, true));
            previewImageView.setVisible(true);
            previewImageView.setManaged(true);
        }
    }

    private void saveBatch() {
        String product = productBox.getValue();
        String farmer = farmerField.getText().trim();
        String milk = milkField.getText().trim();
        String quantity = quantityField.getText().trim();
        String ingredients = ingredientsArea.getText().trim();

        if (product == null || farmer.isEmpty()
                || milk.isEmpty() || quantity.isEmpty()
                || ingredients.isEmpty()
                || manufactureDate.getValue() == null
                || expiryDate.getValue() == null) {
            message("Please complete all required fields.", "#B42318");
            return;
        }

        double milkValue;
        double quantityValue;
        double costValue = 0;

        try {
            milkValue = Double.parseDouble(milk);
            quantityValue = Double.parseDouble(quantity);
            if (!costField.getText().trim().isEmpty()) {
                costValue = Double.parseDouble(costField.getText().trim());
            }
            if (milkValue <= 0 || quantityValue <= 0 || costValue < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            message("Enter valid positive milk and quantity values. Cost cannot be negative.", "#B42318");
            return;
        }

        if (expiryDate.getValue().isBefore(manufactureDate.getValue())) {
            message("Expiry date cannot be earlier than manufacturing date.", "#B42318");
            return;
        }

        if ("Passed".equals(qualityBox.getValue()) && !qualityVerified.isSelected()) {
            message("Confirm supporting evidence before selecting Passed.", "#B42318");
            return;
        }

        if ("Failed".equals(qualityBox.getValue()) && qualityVerified.isSelected()) {
            message("A failed test cannot be marked as passed/verified.", "#B42318");
            return;
        }

        final String batchId = batchField.getText();
        final String processType = processBox.getValue() == null ? "Not specified" : processBox.getValue();
        final String processNotes = processArea.getText().trim();
        final String qualityStatus = qualityBox.getValue();
        final boolean verified = qualityVerified.isSelected();
        final File photoToUpload = selectedPhoto;
        final double finalCost = costValue;

        setSubmitting(true);
        message(photoToUpload != null ? "Uploading photo to Cloudinary..." : "Saving batch to Firestore...", FOREST_MID);

        Task<BatchRecord> task = new Task<>() {
            @Override
            protected BatchRecord call() throws Exception {
                String photoName = "";
                String photoUrl = "";
                String photoPublicId = "";

                if (photoToUpload != null) {
                    ImageUploadController.UploadResult up =
                            imageUploader.uploadImage(photoToUpload, CLOUDINARY_FOLDER);
                    if (!up.ok()) {
                        throw new RuntimeException(up.message());
                    }
                    photoName = photoToUpload.getName();
                    photoUrl = up.secureUrl();
                    photoPublicId = up.publicId();
                }

                BatchRecord record = new BatchRecord(
                        batchId,
                        product,
                        farmer,
                        milkValue,
                        quantityValue,
                        finalCost,
                        manufactureDate.getValue().toString(),
                        expiryDate.getValue().toString(),
                        processType,
                        ingredients,
                        processNotes,
                        qualityStatus,
                        verified,
                        photoName,
                        photoUrl,
                        photoPublicId,
                        "Saved to Firestore"
                );

                boolean saved = upsertBatchToFirestore(record);
                if (!saved) {
                    throw new RuntimeException("Failed to save batch to Firestore.");
                }
                return record;
            }
        };

        task.setOnSucceeded(e -> {
            setSubmitting(false);
            BatchRecord savedRecord = task.getValue();
            if (batchList.getChildren().size() == 1
                    && batchList.getChildren().get(0) instanceof Label) {
                batchList.getChildren().clear();
            }
            batchList.getChildren().add(0, buildBatchCard(savedRecord, 0));
            message("Manufacturing batch saved to Firestore.", "#166534");
            batchField.setText(newBatchId());
        });

        task.setOnFailed(e -> {
            setSubmitting(false);
            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null)
                    ? ex.getMessage()
                    : "Unknown error";
            message(msg, "#B42318");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private VBox buildBatchCard(BatchRecord r, int index) {
        String[][] themes = {
                {"linear-gradient(to bottom right, #c9f0dc, #b3e6cc)", "#0b5435", "#dff7eb"},
                {"linear-gradient(to bottom right, #cce5fe, #b3d6fb)", "#104782", "#e2f1ff"},
                {"linear-gradient(to bottom right, #fae5b5, #f4d694)", "#7a4a07", "#fdf3d9"},
                {"linear-gradient(to bottom right, #e2d2fc, #cfb8fa)", "#4c1e7d", "#f1e8ff"}
        };
        String[] theme = themes[index % themes.length];

        VBox card = new VBox(12);
        card.setPadding(new Insets(18, 22, 18, 22));
        String base =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;" +
                "-fx-background-radius: 16;";
        String hover =
                "-fx-background-color: linear-gradient(to bottom right, #f7ecd5, #efe0bd);" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 16;" +
                "-fx-background-radius: 16;";
        card.setStyle(base);
        card.setEffect(softShadow());
        card.setOnMouseEntered(e -> card.setStyle(hover));
        card.setOnMouseExited(e -> card.setStyle(base));

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label productLabel = new Label(r.product);
        productLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + theme[1] + ";");

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Label badge = new Label(r.batchId);
        badge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + theme[2] + ";" +
                "-fx-text-fill: " + theme[1] + ";" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 6 12;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
        );

        header.getChildren().addAll(productLabel, gap, badge);

        Label details = new Label(
                "Farm: " + r.farmer
                + "\nMilk used: " + r.milkUsed + " L   •   Quantity produced: " + r.quantityProduced
                + "\nManufacturing date: " + r.manufactureDate + "   •   Expiry date: " + r.expiryDate
                + "\nProduction cost: ₹" + r.productionCost + "   •   Process: " + r.processType
                + "\nIngredients: " + r.ingredients
                + "\nQuality status: " + r.qualityStatus
                + (r.processNotes == null || r.processNotes.isBlank() ? "" : "\nProcess notes: " + r.processNotes)
        );
        details.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        details.setWrapText(true);

        HBox body = new HBox(16);
        body.setAlignment(Pos.TOP_LEFT);

        if (r.photoUrl != null && !r.photoUrl.isBlank()) {
            ImageView iv = new ImageView(new Image(r.photoUrl, 140, 105, true, true));
            iv.setPreserveRatio(true);
            body.getChildren().add(iv);
        }
        body.getChildren().add(details);

        Label photo = mutedLabel(
                r.photoUrl != null && !r.photoUrl.isBlank()
                        ? "Photo: " + r.photoUrl
                        : (r.photoName.isEmpty() ? "Photo: Not uploaded" : "Photo: " + r.photoName)
        );
        photo.setWrapText(true);

        Label notice = new Label("✓  " + r.statusText);
        notice.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #0b5435;");

        card.getChildren().addAll(header, goldDivider(), body, photo, notice);
        return card;
    }

    private void setSubmitting(boolean submitting) {
        if (saveButton != null) saveButton.setDisable(submitting);
        if (clearButton != null) clearButton.setDisable(submitting);
    }

    private void clearForm() {
        productBox.setValue(null);
        farmerField.clear();
        milkField.clear();
        quantityField.clear();
        costField.clear();

        manufactureDate.setValue(LocalDate.now());
        expiryDate.setValue(LocalDate.now().plusDays(7));

        ingredientsArea.clear();
        processArea.clear();
        processBox.setValue(null);
        qualityBox.setValue("Not Tested");
        qualityVerified.setSelected(false);

        selectedPhoto = null;
        photoLabel.setText("No photo selected");
        if (previewImageView != null) {
            previewImageView.setImage(null);
            previewImageView.setVisible(false);
            previewImageView.setManaged(false);
        }
        batchField.setText(newBatchId());

        message("Form cleared.", FOREST_MID);
    }

    private String newBatchId() {
        return "MDF-" + LocalDate.now().toString().replace("-", "")
                + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
    }

    private void message(String text, String color) {
        formMessage.setText(text);
        formMessage.setTextFill(Color.web(color));
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(17, 61, 45, 0.14));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.30));
        return shadow;
    }

    private DropShadow hoverGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(214, 188, 133, 0.48));
        return shadow;
    }

    private record BatchRecord(
            String batchId,
            String product,
            String farmer,
            double milkUsed,
            double quantityProduced,
            double productionCost,
            String manufactureDate,
            String expiryDate,
            String processType,
            String ingredients,
            String processNotes,
            String qualityStatus,
            boolean qualityVerified,
            String photoName,
            String photoUrl,
            String photoPublicId,
            String statusText
    ) { }
}