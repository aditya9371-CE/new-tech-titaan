package com.example.View.Farmer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;

public class FarmerProfile {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "#f7faf8";
    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";
    private static final String BLUE_ACCENT = "#1d6fa5";
    private static final String PURPLE_ACCENT = "#6b3fa0";
    private static final String TEAL_ACCENT = "#147d73";

    private static final String ASSET_PHOTO_PATH = "assets/farmer_profile_photo.jpg";

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final ImageUploadController imageUploadController = new ImageUploadController();

    private StackPane avatarContainer;
    private ImageView avatarImageView;
    private Label avatarFallbackLabel;
    private Label photoStatusBadge;
    private Label profileNameDisplay;
    private Label profileRoleDisplay;
    private Label profileEmailDisplay;
    private Label statusLabel;

    private TextField nameField;
    private TextField emailField;
    private TextField phoneField;
    private TextField farmNameField;
    private TextField addressField;
    private TextField roleField;
    private Button saveButton;
    private Button refreshButton;
    private Button uploadPhotoButton;

    private String currentDocId = "";
    private String savedPhotoUrl = "";
    private String savedPhotoPublicId = "";
    private String savedPhotoPath = ASSET_PHOTO_PATH;

    public ScrollPane getContent() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 32, 36, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        Label eyebrow = new Label("MY DAIRY FARM  •  FARMER PORTAL");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 13;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #a9dec6;" +
                "-fx-border-radius: 20;"
        );

        Label heading = new Label("Farmer Profile");
        heading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 32px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        statusLabel = new Label("●  Ready");
        statusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        VBox titleBox = new VBox(6, eyebrow, heading, statusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        refreshButton = new Button("↻   Refresh");
        applyPopButton(
                refreshButton,
                "linear-gradient(to right, " + BLUE_ACCENT + ", #2b8bc9)", "#ffffff",
                "linear-gradient(to right, #15527a, " + BLUE_ACCENT + ")", "#ffffff",
                "#9cc9e8"
        );
        refreshButton.setOnAction(e -> loadProfileFromFirestore());

        HBox headerBox = new HBox(18, titleBox, headerSpacer, refreshButton);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(24, 30, 24, 30));
        attachPopCardStyle(
                headerBox,
                "linear-gradient(to right, #cdeee0 0%, #dff2fc 52%, #eee6fa 100%)",
                "#a8d5c2",
                "#197a57",
                18
        );

        HBox contentRow = new HBox(22);
        contentRow.setAlignment(Pos.TOP_LEFT);

        VBox identityCard = new VBox(14);
        identityCard.setAlignment(Pos.CENTER);
        identityCard.setPadding(new Insets(30, 26, 30, 26));
        identityCard.setMinWidth(300);
        identityCard.setPrefWidth(330);
        attachPopCardStyle(
                identityCard,
                "linear-gradient(to bottom, #dff4ea, #eef7fc, #f4eefc)",
                "#b7d8cb",
                BLUE_ACCENT,
                20
        );

        double avatarSize = 96.0;
        avatarFallbackLabel = new Label("F");
        avatarFallbackLabel.setAlignment(Pos.CENTER);
        avatarFallbackLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 38px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;"
        );

        avatarImageView = new ImageView();
        avatarImageView.setFitWidth(avatarSize);
        avatarImageView.setFitHeight(avatarSize);
        avatarImageView.setPreserveRatio(false);
        avatarImageView.setSmooth(true);
        avatarImageView.setClip(new Circle(avatarSize / 2.0, avatarSize / 2.0, avatarSize / 2.0));

        avatarContainer = new StackPane(avatarFallbackLabel, avatarImageView);
        avatarContainer.setAlignment(Pos.CENTER);
        avatarContainer.setPrefSize(avatarSize, avatarSize);
        avatarContainer.setMinSize(avatarSize, avatarSize);
        avatarContainer.setMaxSize(avatarSize, avatarSize);
        setAvatarDeepStyle(false, "#d6e9f7");

        uploadPhotoButton = new Button("📷   Upload Photo");
        applyPopButton(
                uploadPhotoButton,
                "linear-gradient(to right, #e7f2fc, #d3e8fa)", BLUE_ACCENT,
                "linear-gradient(to right, #d3e8fa, #bddbf7)", GREEN_DARK,
                "#9cc9e8"
        );
        uploadPhotoButton.setOnAction(e -> handleUploadPhoto());

        photoStatusBadge = new Label("Local / Default Photo");
        photoStatusBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE_ACCENT + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-padding: 3 10;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #b7d6f2;" +
                "-fx-border-radius: 12;"
        );

        profileNameDisplay = new Label("Farmer");
        profileNameDisplay.setWrapText(true);
        profileNameDisplay.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        profileRoleDisplay = new Label("FARMER");
        profileRoleDisplay.setPadding(new Insets(5, 16, 5, 16));
        profileRoleDisplay.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;" +
                "-fx-background-color: linear-gradient(to right, " + TEAL_ACCENT + ", " + GREEN_MID + ");" +
                "-fx-background-radius: 20;"
        );

        profileEmailDisplay = new Label("farmer@mydairyfarm.com");
        profileEmailDisplay.setWrapText(true);
        profileEmailDisplay.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + BLUE_ACCENT + ";"
        );

        Region cardDivider = new Region();
        cardDivider.setPrefHeight(1.4);
        cardDivider.setMaxWidth(Double.MAX_VALUE);
        cardDivider.setStyle("-fx-background-color: #cde0d8;");

        Label activeBadge = new Label("●  Active Farmer Session");
        activeBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEAL_ACCENT + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-padding: 7 16;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #a9dec6;" +
                "-fx-border-radius: 14;"
        );

        identityCard.getChildren().addAll(
                avatarContainer,
                uploadPhotoButton,
                photoStatusBadge,
                profileNameDisplay,
                profileRoleDisplay,
                profileEmailDisplay,
                cardDivider,
                activeBadge
        );

        VBox formCard = new VBox(20);
        formCard.setPadding(new Insets(26, 28, 28, 28));
        attachPopCardStyle(
                formCard,
                "linear-gradient(to bottom right, #ffffff, #f5faf7, #f5f2fc)",
                "#c5d8d0",
                PURPLE_ACCENT,
                20
        );
        HBox.setHgrow(formCard, Priority.ALWAYS);

        Label formTitle = new Label("Personal Information");
        formTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Region formDivider = new Region();
        formDivider.setPrefHeight(1.4);
        formDivider.setStyle("-fx-background-color: linear-gradient(to right, #197a57, #1d6fa5, #6b3fa0);");

        nameField = styledTextField("Enter full name", "#197a57");
        emailField = styledTextField("Farmer email", "#1d6fa5");
        emailField.setEditable(false);
        emailField.setStyle(readOnlyFieldStyle("#e9f3fa", BLUE_ACCENT, "#b3d3ea"));

        phoneField = styledTextField("Enter mobile number", "#6b3fa0");
        farmNameField = styledTextField("Enter dairy farm name", "#147d73");
        addressField = styledTextField("Enter village / farm address", "#155e75");

        roleField = styledTextField("FARMER", "#147d73");
        roleField.setEditable(false);
        roleField.setStyle(readOnlyFieldStyle("#e5f5f3", TEAL_ACCENT, "#a9dcd6"));

        GridPane formGrid = new GridPane();
        formGrid.setHgap(18);
        formGrid.setVgap(16);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setHgrow(Priority.ALWAYS);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setHgrow(Priority.ALWAYS);
        formGrid.getColumnConstraints().addAll(col1, col2);

        formGrid.add(coloredFieldBox("Full Name", nameField, "#e6f6ee", "#197a57", "#b5dfc9"), 0, 0);
        formGrid.add(coloredFieldBox("Email Address", emailField, "#e7f2fc", "#1d6fa5", "#b7d6f2"), 1, 0);
        formGrid.add(coloredFieldBox("Mobile Number", phoneField, "#f2ebfc", "#6b3fa0", "#d4c1f0"), 0, 1);
        formGrid.add(coloredFieldBox("Dairy Farm Name", farmNameField, "#e4f5f3", "#147d73", "#b2ded9"), 1, 1);

        VBox addressGroup = coloredFieldBox("Farm / Village Address", addressField, "#eaf5fb", "#155e75", "#b9d9ea");
        VBox roleGroup = coloredFieldBox("Role", roleField, "#e4f5f3", "#147d73", "#b2ded9");

        Button resetButton = new Button("↺   Reset");
        applyPopButton(
                resetButton,
                "linear-gradient(to right, #eee7fa, #dfd3f5)", PURPLE_ACCENT,
                "linear-gradient(to right, #dfd3f5, #ccb8f0)", GREEN_DARK,
                "#b8a0e3"
        );
        resetButton.setOnAction(e -> populateFromSession());

        saveButton = new Button("✓   Save Profile");
        applyPopButton(
                saveButton,
                "linear-gradient(to right, " + GREEN_MID + ", #239c70)", "#ffffff",
                "linear-gradient(to right, " + GREEN_DARK + ", " + GREEN_MID + ")", "#ffffff",
                "#a8dec8"
        );
        saveButton.setOnAction(e -> saveProfileToFirestore());

        HBox buttonBar = new HBox(14, resetButton, saveButton);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.setPadding(new Insets(6, 0, 0, 0));

        formCard.getChildren().addAll(
                formTitle,
                formDivider,
                formGrid,
                addressGroup,
                roleGroup,
                buttonBar
        );

        contentRow.getChildren().addAll(identityCard, formCard);
        page.getChildren().addAll(headerBox, contentRow);

        populateFromSession();
        loadProfilePhotoFromAssets(ASSET_PHOTO_PATH);
        loadProfileFromFirestore();

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: " + PAGE_BG + "; -fx-background-color: " + PAGE_BG + "; -fx-border-color: transparent;");
        return scrollPane;
    }

    private void handleUploadPhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Farmer Profile Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.jpeg", "*.png", "*.webp")
        );

        File selected = chooser.showOpenDialog(avatarContainer.getScene().getWindow());
        if (selected == null) return;

        Image localPreview = new Image(selected.toURI().toString(), 240, 240, false, true);
        if (!localPreview.isError()) {
            avatarImageView.setImage(localPreview);
            avatarFallbackLabel.setVisible(false);
        }
        setAvatarDeepStyle(true, "#f59e0b");
        photoStatusBadge.setText("⏳ Uploading...");

        String uidForUpload = (currentDocId != null && !currentDocId.isBlank())
                ? currentDocId
                : AuthController.Session.getUid();

        uploadPhotoButton.setDisable(true);
        saveButton.setDisable(true);
        statusLabel.setText("●  Uploading photo to Cloudinary...");

        Task<ImageUploadController.UploadResult> uploadTask = new Task<>() {
            @Override
            protected ImageUploadController.UploadResult call() {
                return imageUploadController.uploadProfileAvatar(selected, uidForUpload);
            }
        };

        uploadTask.setOnSucceeded(e -> {
            uploadPhotoButton.setDisable(false);
            saveButton.setDisable(false);

            ImageUploadController.UploadResult res = uploadTask.getValue();
            if (res == null || !res.ok() || res.secureUrl() == null || res.secureUrl().isBlank()) {
                String msg = (res != null && res.message() != null)
                        ? res.message()
                        : "Cloudinary upload failed.";
                setAvatarDeepStyle(false, "#d6e9f7");
                photoStatusBadge.setText("Upload Failed");
                statusLabel.setText("●  " + msg);
                showAlert(msg);
                return;
            }

            savedPhotoUrl = res.secureUrl();
            savedPhotoPublicId = res.publicId() == null ? "" : res.publicId();

            loadAvatarFromUrl(savedPhotoUrl);
            statusLabel.setText("●  Photo uploaded to Cloudinary. Saving to Firestore...");

            String docId = (currentDocId != null && !currentDocId.isBlank())
                    ? currentDocId
                    : AuthController.Session.getUid();
            if (docId != null && !docId.isBlank()) {
                currentDocId = docId;
                saveProfileToFirestore();
            }
        });

        uploadTask.setOnFailed(e -> {
            uploadPhotoButton.setDisable(false);
            saveButton.setDisable(false);
            setAvatarDeepStyle(false, "#d6e9f7");
            photoStatusBadge.setText("Upload Error");
            statusLabel.setText("●  Error uploading photo to Cloudinary.");
            showAlert("Error uploading photo to Cloudinary.");
        });

        Thread worker = new Thread(uploadTask);
        worker.setDaemon(true);
        worker.start();
    }

    private void setAvatarDeepStyle(boolean deep, String borderHex) {
        if (avatarContainer == null) return;
        double width = deep ? 4.5 : 3.0;
        avatarContainer.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + GREEN_DARK + ", " + PURPLE_ACCENT + ");" +
                "-fx-background-radius: 48;" +
                "-fx-border-color: " + borderHex + ";" +
                "-fx-border-width: " + width + ";" +
                "-fx-border-radius: 48;"
        );

        DropShadow glow = new DropShadow();
        glow.setRadius(deep ? 22 : 10);
        glow.setOffsetY(deep ? 6 : 3);
        glow.setColor(Color.web(borderHex, deep ? 0.45 : 0.15));
        avatarContainer.setEffect(glow);
    }

    private void loadAvatarFromUrl(String url) {
        if (url == null || url.isBlank()) return;
        String cacheBustedUrl = url + (url.contains("?") ? "&" : "?") + "t=" + System.currentTimeMillis();
        Image img = new Image(cacheBustedUrl, 240, 240, false, true);
        img.errorProperty().addListener((obs, wasErr, isErr) -> {
            if (Boolean.TRUE.equals(isErr)) {
                loadProfilePhotoFromAssets(savedPhotoPath);
            }
        });
        avatarImageView.setImage(img);
        avatarFallbackLabel.setVisible(false);
        setAvatarDeepStyle(true, GREEN_MID);
        if (photoStatusBadge != null) {
            photoStatusBadge.setText("✓ Cloudinary Live");
        }
    }

    private void loadProfilePhotoFromAssets(String candidatePath) {
        String target = (candidatePath == null || candidatePath.isBlank()) ? ASSET_PHOTO_PATH : candidatePath.trim();
        Path[] candidates = {
                Paths.get(target),
                Paths.get(ASSET_PHOTO_PATH),
                Paths.get("src/main/resources/" + ASSET_PHOTO_PATH)
        };

        for (Path path : candidates) {
            if (Files.exists(path)) {
                Image img = new Image(path.toUri().toString(), 192, 192, false, true);
                if (!img.isError()) {
                    avatarImageView.setImage(img);
                    avatarFallbackLabel.setVisible(false);
                    return;
                }
            }
        }

        InputStream stream = getClass().getResourceAsStream("/" + ASSET_PHOTO_PATH);
        if (stream != null) {
            Image img = new Image(stream, 192, 192, false, true);
            if (!img.isError()) {
                avatarImageView.setImage(img);
                avatarFallbackLabel.setVisible(false);
                return;
            }
        }

        avatarImageView.setImage(null);
        avatarFallbackLabel.setVisible(true);
    }

    private VBox coloredFieldBox(String labelText, TextField field,
                                 String boxBg, String labelColor, String borderColor) {
        Label lbl = new Label(labelText);
        lbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + labelColor + ";"
        );

        VBox box = new VBox(7, lbl, field);
        box.setPadding(new Insets(14, 16, 14, 16));
        attachPopCardStyle(box, boxBg, borderColor, labelColor, 14);
        return box;
    }

    private TextField styledTextField(String prompt, String focusColor) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(42);
        field.setMaxWidth(Double.MAX_VALUE);
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-border-color: #c8dbd3;" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 6 13;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;";
        String focused =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-border-color: " + focusColor + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 6 13;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;";
        field.setStyle(base);
        field.focusedProperty().addListener((obs, oldV, newV) -> field.setStyle(newV ? focused : base));
        return field;
    }

    private String readOnlyFieldStyle(String bg, String textColor, String borderColor) {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: " + bg + ";" +
               "-fx-text-fill: " + textColor + ";" +
               "-fx-border-color: " + borderColor + ";" +
               "-fx-border-width: 1.3;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-padding: 6 13;" +
               "-fx-font-size: 13.5px;" +
               "-fx-font-weight: bold;";
    }

    private void attachPopCardStyle(Region box, String bg, String borderColor, String glowHex, int radius) {
        String base =
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: " + radius + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: " + radius + ";";
        String popHover =
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: " + radius + ";" +
                "-fx-border-color: " + glowHex + ";" +
                "-fx-border-width: 2.0;" +
                "-fx-border-radius: " + radius + ";";

        box.setStyle(base);
        box.setEffect(softShadow());

        Color glowColor = Color.web(glowHex, 0.25);
        DropShadow popShadow = new DropShadow();
        popShadow.setRadius(18);
        popShadow.setOffsetY(7);
        popShadow.setColor(glowColor);

        box.setOnMouseEntered(e -> {
            box.setStyle(popHover);
            box.setEffect(popShadow);
            box.setTranslateY(-4);
            box.setScaleX(1.01);
            box.setScaleY(1.01);
        });
        box.setOnMouseExited(e -> {
            box.setStyle(base);
            box.setEffect(softShadow());
            box.setTranslateY(0);
            box.setScaleX(1.0);
            box.setScaleY(1.0);
        });
    }

    private void applyPopButton(Button btn,
                              String baseBg, String baseText,
                              String hoverBg, String hoverText,
                              String borderColor) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + baseText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + GREEN_DARK + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setEffect(softShadow());
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(hover);
                btn.setTranslateY(-3);
                btn.setScaleX(1.03);
                btn.setScaleY(1.03);
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(base);
            btn.setTranslateY(0);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(16, 56, 40, 0.07));
        return shadow;
    }

    private void populateFromSession() {
        String name = AuthController.Session.getName();
        String email = AuthController.Session.getEmail();
        String uid = AuthController.Session.getUid();

        String displayName = (name != null && !name.isBlank()) ? name : "Farmer";
        String displayEmail = (email != null && !email.isBlank()) ? email : "farmer@mydairyfarm.com";
        if (uid != null && !uid.isBlank() && currentDocId.isBlank()) {
            currentDocId = uid;
        }

        nameField.setText(displayName);
        emailField.setText(displayEmail);
        roleField.setText("FARMER");
        updateSummaryCard(displayName, displayEmail, "FARMER");
    }

    private void updateSummaryCard(String name, String email, String role) {
        String safeName = (name == null || name.isBlank()) ? "Farmer" : name.trim();
        avatarFallbackLabel.setText(String.valueOf(Character.toUpperCase(safeName.charAt(0))));
        profileNameDisplay.setText(safeName);
        profileEmailDisplay.setText((email == null || email.isBlank()) ? "-" : email.trim());
        profileRoleDisplay.setText((role == null || role.isBlank()) ? "FARMER" : role.trim().toUpperCase());
    }

    private void loadProfileFromFirestore() {
        if (statusLabel != null) {
            statusLabel.setText("●  Syncing profile from Firestore...");
        }

        String sessionUid = AuthController.Session.getUid();
        String sessionEmail = AuthController.Session.getEmail();

        Task<JSONObject> task = new Task<>() {
            @Override
            protected JSONObject call() {
                JSONArray users = firestoreService.fetchUsers();
                if (users == null) return null;

                for (int i = 0; i < users.length(); i++) {
                    JSONObject doc = users.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject fields = doc.optJSONObject("fields");
                    if (fields == null) continue;

                    String docId = FirestoreProductService.extractDocId(doc.optString("name", ""), "");
                    String uid = FirestoreProductService.getStr(fields, "uid");
                    String email = FirestoreProductService.getStr(fields, "email");

                    boolean matchesUid = sessionUid != null && !sessionUid.isBlank()
                            && (sessionUid.equals(uid) || sessionUid.equals(docId));
                    boolean matchesEmail = sessionEmail != null && !sessionEmail.isBlank()
                            && sessionEmail.equalsIgnoreCase(email);

                    if (matchesUid || matchesEmail) {
                        return new JSONObject().put("docId", docId).put("fields", fields);
                    }
                }
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            JSONObject result = task.getValue();
            if (result == null) {
                statusLabel.setText("●  Showing active session details.");
                return;
            }

            currentDocId = result.optString("docId", currentDocId);
            JSONObject f = result.optJSONObject("fields");
            if (f != null) {
                String name = FirestoreProductService.getStr(f, "name");
                String email = FirestoreProductService.getStr(f, "email");
                String phone = FirestoreProductService.getStr(f, "phone");
                String farmName = FirestoreProductService.getStr(f, "farmName");
                String address = FirestoreProductService.getStr(f, "address");
                String role = FirestoreProductService.getStr(f, "role");
                String photoUrl = FirestoreProductService.getStr(f, "photoUrl");
                String photoPublicId = FirestoreProductService.getStr(f, "photoPublicId");
                String photoPath = FirestoreProductService.getStr(f, "photoLocalPath");

                if (!name.isBlank()) nameField.setText(name);
                if (!email.isBlank()) emailField.setText(email);
                phoneField.setText(phone);
                farmNameField.setText(farmName);
                addressField.setText(address);
                roleField.setText(role.isBlank() ? "FARMER" : role.toUpperCase());

                if (!photoUrl.isBlank()) {
                    savedPhotoUrl = photoUrl;
                    savedPhotoPublicId = photoPublicId;
                    loadAvatarFromUrl(photoUrl);
                } else if (!photoPath.isBlank()) {
                    savedPhotoPath = photoPath;
                    loadProfilePhotoFromAssets(photoPath);
                }

                updateSummaryCard(nameField.getText(), emailField.getText(), roleField.getText());
            }
            statusLabel.setText("●  Profile synced with Firestore.");
        });

        task.setOnFailed(e -> statusLabel.setText("●  Could not sync profile from Firestore."));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void saveProfileToFirestore() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String farmName = farmNameField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Please enter your full name.");
            return;
        }

        if (currentDocId == null || currentDocId.isBlank()) {
            currentDocId = AuthController.Session.getUid();
        }

        if (currentDocId == null || currentDocId.isBlank()) {
            showAlert("No active farmer document ID found.");
            return;
        }

        saveButton.setDisable(true);
        statusLabel.setText("●  Saving profile to Firestore...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("name", FirestoreProductService.strVal(name))
                        .put("email", FirestoreProductService.strVal(emailField.getText().trim()))
                        .put("phone", FirestoreProductService.strVal(phone))
                        .put("farmName", FirestoreProductService.strVal(farmName))
                        .put("address", FirestoreProductService.strVal(address))
                        .put("photoUrl", FirestoreProductService.strVal(savedPhotoUrl))
                        .put("photoPublicId", FirestoreProductService.strVal(savedPhotoPublicId))
                        .put("photoLocalPath", FirestoreProductService.strVal(savedPhotoPath))
                        .put("role", FirestoreProductService.strVal("farmer"))
                        .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                return firestoreService.patchDocument("users", currentDocId, fields);
            }
        };

        task.setOnSucceeded(e -> {
            saveButton.setDisable(false);
            if (Boolean.TRUE.equals(task.getValue())) {
                updateSummaryCard(name, emailField.getText(), roleField.getText());
                statusLabel.setText("●  Profile saved successfully.");
                showAlert("Farmer profile updated in Firestore.");
            } else {
                statusLabel.setText("●  Failed to save profile (check Firestore rules or auth token).");
                showAlert("Could not update farmer profile in Firestore.");
            }
        });

        task.setOnFailed(e -> {
            saveButton.setDisable(false);
            statusLabel.setText("●  Error saving profile.");
            showAlert("Error saving profile to Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Farmer Profile");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}