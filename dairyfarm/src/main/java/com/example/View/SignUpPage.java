package com.example.View;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.io.File;
import java.net.URL;
import java.time.Instant;

public class SignUpPage extends Application {

    private static final String FOREST_DARK = "#0c2d20";
    private static final String FOREST_MAIN = "#16523a";
    private static final String GOLD_ACCENT = "#d49b4b";
    private static final String GOLD_LIGHT = "#f8e3b8";
    private static final String TEXT_DARK = "#1a2420";
    private static final String TEXT_MUTED = "#5f6e67";

    private static final String BG_PATH = "/assete/backgroundimage.jpeg";
    private static final String BG_FILE = "src/main/resources/assete/backgroundimage.jpeg";
    private static final String LOGO_PATH = "/assete/logo.jpeg";
    private static final String LOGO_FILE = "src/main/resources/assete/logo.jpeg";

    private final String initialRole;
    private Stage ownerStage;
    private HomePage homePageRef;
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private ComboBox<String> roleBox;
    private TextField nameField;
    private TextField contactField;
    private PasswordField passwordField;
    private TextField passwordVisibleField;
    private Button toggleShowBtn;
    private Button signUpBtn;
    private boolean passwordShown = false;

    public SignUpPage() {
        this("Farmer", null, null);
    }

    public SignUpPage(String initialRole, Stage ownerStage, HomePage homePageRef) {
        this.initialRole = (initialRole == null || initialRole.isBlank()) ? "Farmer" : initialRole;
        this.ownerStage = ownerStage;
        this.homePageRef = homePageRef;
    }

    @Override
    public void start(Stage stage) {
        this.ownerStage = stage;
        stage.setScene(createSignUpScene());
        stage.setTitle("My Dairy Farm - Sign Up");
        stage.setMaximized(true);
        stage.show();
    }

    public Scene createSignUpScene() {
        StackPane rootStack = new StackPane();
        rootStack.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0c2d20, #16523a, #1e6b4c);" +
                        "-fx-font-family: 'Poppins', 'Segoe UI', sans-serif;"
        );

        Image bgImg = loadImage(BG_PATH, BG_FILE);
        if (bgImg != null && !bgImg.isError()) {
            ImageView bgView = new ImageView(bgImg);
            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(rootStack.widthProperty());
            bgView.fitHeightProperty().bind(rootStack.heightProperty());
            rootStack.getChildren().add(bgView);
        }

        Region overlay = new Region();
        overlay.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, rgba(10, 35, 25, 0.35), rgba(15, 23, 20, 0.55));"
        );
        rootStack.getChildren().add(overlay);

        HBox layout = new HBox(30, createLeftBrandCard(), createSignUpCard());
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        rootStack.getChildren().add(layout);

        return new Scene(rootStack);
    }

    private VBox createLeftBrandCard() {
        StackPane logoBadge = createLogoBadge(44);

        Label title = new Label("My Dairy Farm");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #fffdf8;");

        Label tagline = new Label("PURE  •  FRESH  •  FARM TO HOME");
        tagline.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + GOLD_LIGHT + ";");

        Label info = new Label("Create your account to access your dedicated dairy portal.");
        info.setWrapText(true);
        info.setAlignment(Pos.CENTER);
        info.setStyle("-fx-font-size: 13.5px; -fx-text-fill: rgba(245, 240, 230, 0.88); -fx-text-alignment: center;");

        VBox card = new VBox(14, logoBadge, title, tagline, info);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(38, 32, 36, 32));
        card.setPrefWidth(390);
        card.setMaxWidth(420);
        card.setStyle(
                "-fx-background-color: rgba(12, 38, 28, 0.78); -fx-background-radius: 26px;" +
                        "-fx-border-color: rgba(212, 155, 75, 0.50); -fx-border-width: 1.5; -fx-border-radius: 26px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.42), 30, 0, 0, 12);"
        );
        return card;
    }

    private VBox createSignUpCard() {
        Label heading = new Label("Create Account");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label roleLabel = new Label("Select Role");
        roleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        roleBox = new ComboBox<>(FXCollections.observableArrayList(
                "Farmer", "Customer", "Transport Manager", "Admin"
        ));
        roleBox.setValue(initialRole);
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.setPrefHeight(43);
        styleInput(roleBox);

        Label nameLabel = new Label("Full Name");
        nameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        nameField = new TextField();
        nameField.setPromptText("Enter full name");
        nameField.setPrefHeight(43);
        styleInput(nameField);

        Label contactLabel = new Label("Email");
        contactLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        contactField = new TextField();
        contactField.setPromptText("Enter your email address");
        contactField.setPrefHeight(43);
        styleInput(contactField);

        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        passwordField = new PasswordField();
        passwordField.setPromptText("Create password (6+ characters)");
        passwordField.setPrefHeight(43);
        styleInput(passwordField);
        HBox.setHgrow(passwordField, Priority.ALWAYS);

        passwordVisibleField = new TextField();
        passwordVisibleField.setPromptText("Create password (6+ characters)");
        passwordVisibleField.setPrefHeight(43);
        styleInput(passwordVisibleField);
        passwordVisibleField.setManaged(false);
        passwordVisibleField.setVisible(false);
        HBox.setHgrow(passwordVisibleField, Priority.ALWAYS);

        passwordField.textProperty().bindBidirectional(passwordVisibleField.textProperty());

        toggleShowBtn = new Button("Show");
        toggleShowBtn.setPrefHeight(43);
        toggleShowBtn.setMinWidth(68);
        toggleShowBtn.setStyle(
                "-fx-background-color: #f6f4ee; -fx-text-fill: " + FOREST_MAIN + ";" +
                        "-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-border-color: #dcd6c8;" +
                        "-fx-border-radius: 11px; -fx-background-radius: 11px; -fx-cursor: hand;"
        );
        toggleShowBtn.setOnAction(e -> togglePasswordVisibility());

        HBox passwordRow = new HBox(8, passwordField, passwordVisibleField, toggleShowBtn);
        passwordRow.setAlignment(Pos.CENTER_LEFT);

        signUpBtn = new Button("Create Account");
        signUpBtn.setMaxWidth(Double.MAX_VALUE);
        signUpBtn.setPrefHeight(46);
        signUpBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #0c2d20, #16523a, #1f6f4f);" +
                        "-fx-text-fill: #fffdf8; -fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-background-radius: 12px; -fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(12, 45, 32, 0.35), 14, 0, 0, 4);"
        );
        signUpBtn.setOnAction(e -> handleSignUp());

        Label haveAccount = new Label("Already have an account?");
        haveAccount.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

        Hyperlink loginLink = new Hyperlink("Back to Login");
        loginLink.setStyle("-fx-text-fill: #b87e28; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-underline: true;");
        loginLink.setOnAction(e -> navigateAfterSignUp(roleBox.getValue(), null, false));

        HBox bottomRow = new HBox(4, haveAccount, loginLink);
        bottomRow.setAlignment(Pos.CENTER);

        VBox card = new VBox(
                10, heading,
                roleLabel, roleBox,
                nameLabel, nameField,
                contactLabel, contactField,
                passLabel, passwordRow,
                signUpBtn, bottomRow
        );
        card.setPadding(new Insets(30, 36, 30, 36));
        card.setPrefWidth(500);
        card.setMaxWidth(540);
        card.setStyle(
                "-fx-background-color: rgba(255, 253, 248, 0.94); -fx-background-radius: 26px;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.88); -fx-border-width: 1.5; -fx-border-radius: 26px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.30), 30, 0, 0, 12);"
        );
        return card;
    }

    private void togglePasswordVisibility() {
        passwordShown = !passwordShown;
        passwordVisibleField.setManaged(passwordShown);
        passwordVisibleField.setVisible(passwordShown);
        passwordField.setManaged(!passwordShown);
        passwordField.setVisible(!passwordShown);
        toggleShowBtn.setText(passwordShown ? "Hide" : "Show");
    }

    private void handleSignUp() {
        String role = roleBox.getValue();
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String contact = contactField.getText() == null ? "" : contactField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();

        if (role == null || name.isEmpty() || contact.isEmpty() || pass.isEmpty()) {
            showInfo("Missing Details", "Please fill Role, Full Name, Email, and Password.");
            return;
        }
        if (!contact.contains("@")) {
            showInfo("Invalid Email", "Please enter a valid email address for Firebase sign up.");
            return;
        }

        String normalizedRole = role.trim().toLowerCase().replace(" ", "_");

        signUpBtn.setDisable(true);
        signUpBtn.setText("Creating Account...");

        AuthController authController = new AuthController();
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                boolean ok = authController.signUp(contact, pass);
                if (!ok) return false;

                String uid = AuthController.Session.getUid();
                String idToken = AuthController.Session.getIdToken();

                AuthController.Session.set(uid, contact, name, normalizedRole, idToken);

                if (uid != null && !uid.isBlank()) {
                    JSONObject fields = new JSONObject()
                            .put("uid", FirestoreProductService.strVal(uid))
                            .put("name", FirestoreProductService.strVal(name))
                            .put("email", FirestoreProductService.strVal(contact))
                            .put("role", FirestoreProductService.strVal(normalizedRole))
                            .put("active", FirestoreProductService.boolVal(true))
                            .put("createdAt", FirestoreProductService.strVal(Instant.now().toString()));
                    firestoreService.patchDocument("users", uid, fields);
                }

                AuthController.Session.clear();
                return true;
            }
        };

        task.setOnSucceeded(ev -> {
            signUpBtn.setDisable(false);
            signUpBtn.setText("Create Account");
            if (Boolean.TRUE.equals(task.getValue())) {
                showInfo("Account Created", role + " account created for " + name + ". Please log in to continue.");
                navigateAfterSignUp(role, contact, true);
            } else {
                showInfo("Sign Up Failed", "Could not create account. Check email, password (6+ chars), or console output.");
            }
        });

        task.setOnFailed(ev -> {
            signUpBtn.setDisable(false);
            signUpBtn.setText("Create Account");
            Throwable ex = task.getException();
            showInfo("Auth Error", ex != null ? ex.getMessage() : "Authentication request failed.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void navigateAfterSignUp(String role, String prefillEmail, boolean afterSuccess) {
        if (ownerStage == null) {
            return;
        }
        try {
            BaseRoleLogin loginApp = switch (role == null ? "Farmer" : role) {
                case "Customer" -> new CustomerLogin();
                case "Transport Manager" -> new TransportLogin();
                case "Admin" -> new AdminLogin();
                default -> new FarmerLogin();
            };
            loginApp.start(ownerStage);
            if (prefillEmail != null && !prefillEmail.isBlank()) {
                ownerStage.setScene(loginApp.createLoginScene(prefillEmail));
            }
        } catch (Exception ex) {
            if (afterSuccess && homePageRef != null) {
                backToHome(prefillEmail, role);
            } else {
                showInfo("Navigation Error", "Could not open login page: " + ex.getMessage());
            }
        }
    }

    private void backToHome(String prefillContact, String selectedRole) {
        try {
            if (homePageRef != null && ownerStage != null) {
                ownerStage.setTitle("My Dairy Farm");
                ownerStage.setScene(homePageRef.createHomeScene());
                homePageRef.selectRole(selectedRole);
                homePageRef.setLoginIdentifier(prefillContact);
            } else if (ownerStage != null) {
                HomePage home = new HomePage();
                home.start(ownerStage);
                home.selectRole(selectedRole);
                home.setLoginIdentifier(prefillContact);
            }
        } catch (Exception ex) {
            showInfo("Navigation Error", "Could not return to HomePage: " + ex.getMessage());
        }
    }

    private StackPane createLogoBadge(double radius) {
        StackPane logoBadge = new StackPane();
        Circle outerRing = new Circle(radius);
        outerRing.setFill(Color.web("rgba(212, 155, 75, 0.18)"));
        outerRing.setStroke(Color.web(GOLD_ACCENT));
        outerRing.setStrokeWidth(2.4);

        Image logoImg = loadImage(LOGO_PATH, LOGO_FILE);
        if (logoImg != null && !logoImg.isError()) {
            double size = (radius - 4) * 2;
            ImageView logoView = new ImageView(logoImg);
            logoView.setFitWidth(size);
            logoView.setFitHeight(size);
            logoView.setPreserveRatio(false);
            logoView.setSmooth(true);
            logoView.setClip(new Circle(size / 2, size / 2, size / 2));
            logoBadge.getChildren().addAll(outerRing, logoView);
        } else {
            Label fallbackIcon = new Label("🐄");
            fallbackIcon.setStyle("-fx-font-size: 32px;");
            logoBadge.getChildren().addAll(outerRing, fallbackIcon);
        }
        return logoBadge;
    }

    private Image loadImage(String resourcePath, String fallbackFilePath) {
        try {
            URL url = getClass().getResource(resourcePath);
            if (url != null) return new Image(url.toExternalForm());
            File f = new File(fallbackFilePath);
            if (f.exists()) return new Image(f.toURI().toString());
        } catch (Exception ignored) {
        }
        return null;
    }

    private void styleInput(Control control) {
        String defaultStyle =
                "-fx-background-color: #f8f6f0; -fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-border-color: #dcd6c8; -fx-border-radius: 11px; -fx-background-radius: 11px;" +
                        "-fx-font-size: 13.5px; -fx-padding: 8 14 8 14;";
        String focusedStyle =
                "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";" +
                        "-fx-border-color: " + GOLD_ACCENT + "; -fx-border-width: 1.8;" +
                        "-fx-border-radius: 11px; -fx-background-radius: 11px;" +
                        "-fx-font-size: 13.5px; -fx-padding: 8 14 8 14;";
        control.setStyle(defaultStyle);
        control.focusedProperty().addListener((obs, oldVal, newVal) ->
                control.setStyle(newVal ? focusedStyle : defaultStyle));
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}