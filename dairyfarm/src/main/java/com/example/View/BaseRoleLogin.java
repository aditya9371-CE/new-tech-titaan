package com.example.View;

import com.example.Controller.AuthController;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public abstract class BaseRoleLogin extends Application {

    protected static final String FOREST_DARK = "#0c2d20";
    protected static final String FOREST_MAIN = "#16523a";
    protected static final String GOLD_ACCENT = "#d49b4b";
    protected static final String GOLD_LIGHT = "#f8e3b8";
    protected static final String TEXT_DARK = "#1a2420";

    private static final String DEFAULT_BG = "/assete/backgroundimage.jpeg";
    private static final String DEFAULT_BG_FILE = "src/main/resources/assete/backgroundimage.jpeg";

    protected Stage stage;
    private TextField emailField;
    private PasswordField passwordField;
    private TextField passwordVisibleField;
    private Button toggleShowBtn;
    private Button loginBtn;
    private boolean passwordShown = false;

    protected abstract String getRoleName();

    protected abstract String getRoleIcon();

    protected abstract String getWelcomeMessage();

    protected abstract String getBackgroundFileName();

    protected abstract Application createTargetDashboard();

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        primaryStage.setScene(createLoginScene(null));
        primaryStage.setTitle("My Dairy Farm - " + getRoleName() + " Login");
        // primaryStage.setMinWidth(1000);
        // primaryStage.setMinHeight(660);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public Scene createLoginScene(String prefillEmail) {
        passwordShown = false;

        StackPane rootStack = new StackPane();
        rootStack.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0c2d20, #16523a, #1e6b4c);" +
                        "-fx-font-family: 'Poppins', 'Segoe UI', sans-serif;");

        // Role-Specific Background Image with subtle Gaussian Blur
        Image bgImg = loadRoleBackground(getBackgroundFileName());
        if (bgImg == null || bgImg.isError()) {
            bgImg = loadImage(DEFAULT_BG, DEFAULT_BG_FILE);
        }
        if (bgImg != null && !bgImg.isError()) {
            ImageView bgView = new ImageView(bgImg);
            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(rootStack.widthProperty());
            bgView.fitHeightProperty().bind(rootStack.heightProperty());
            bgView.setEffect(new GaussianBlur(6));
            rootStack.getChildren().add(bgView);
        }

        // Soft cinematic overlay
        Region overlay = new Region();
        overlay.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(10, 30, 22, 0.18), rgba(10, 28, 20, 0.42));");
        rootStack.getChildren().add(overlay);

        // Single Transparent Glass Login Card aligned to the RIGHT side
        VBox singleLoginCard = createSingleLoginCard(prefillEmail);
        StackPane.setAlignment(singleLoginCard, Pos.CENTER_RIGHT);
        StackPane.setMargin(singleLoginCard, new Insets(30, 80, 30, 30));
        rootStack.getChildren().add(singleLoginCard);

        return new Scene(rootStack);
    }

    private VBox createSingleLoginCard(String prefillEmail) {
        // Top Row: Back to Home button + Role Portal Tag
        Button backBtn = new Button("← Back to Home");
        String backBase = "-fx-background-color: rgba(255, 255, 255, 0.14); -fx-text-fill: #fffdf8;" +
                "-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-padding: 6 14 6 14;" +
                "-fx-background-radius: 10px; -fx-border-color: rgba(248, 227, 184, 0.45);" +
                "-fx-border-radius: 10px; -fx-cursor: hand;";
        String backHover = "-fx-background-color: rgba(212, 155, 75, 0.30); -fx-text-fill: white;" +
                "-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-padding: 6 14 6 14;" +
                "-fx-background-radius: 10px; -fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-radius: 10px; -fx-cursor: hand;";
        backBtn.setStyle(backBase);
        backBtn.setOnMouseEntered(e -> backBtn.setStyle(backHover));
        backBtn.setOnMouseExited(e -> backBtn.setStyle(backBase));
        backBtn.setOnAction(e -> goBackToHome());

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Label roleTag = new Label(getRoleName().toUpperCase() + " PORTAL");
        roleTag.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";" +
                        "-fx-background-color: linear-gradient(to right, #d49b4b, #e7be76);" +
                        "-fx-padding: 5 12 5 12; -fx-background-radius: 16px;");

        HBox topRow = new HBox(backBtn, topSpacer, roleTag);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label heading = new Label(getRoleIcon() + "  " + getRoleName() + " Login");
        heading.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #fffdf8;");
        VBox.setMargin(heading, new Insets(8, 0, 0, 0));

        Label subHeading = new Label("Sign in with your registered " + getRoleName().toLowerCase() + " account.");
        subHeading.setStyle("-fx-font-size: 13px; -fx-text-fill: rgba(242, 245, 243, 0.84);");

        Label emailLabel = new Label("Email or Phone");
        emailLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + GOLD_LIGHT + ";");
        VBox.setMargin(emailLabel, new Insets(6, 0, 0, 0));

        emailField = new TextField();
        emailField.setPromptText("Enter your email address");
        emailField.setPrefHeight(45);
        styleInput(emailField);
        if (prefillEmail != null && !prefillEmail.isBlank()) {
            emailField.setText(prefillEmail);
        }

        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + GOLD_LIGHT + ";");

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(45);
        styleInput(passwordField);
        HBox.setHgrow(passwordField, Priority.ALWAYS);

        passwordVisibleField = new TextField();
        passwordVisibleField.setPromptText("Enter your password");
        passwordVisibleField.setPrefHeight(45);
        styleInput(passwordVisibleField);
        passwordVisibleField.setManaged(false);
        passwordVisibleField.setVisible(false);
        HBox.setHgrow(passwordVisibleField, Priority.ALWAYS);

        passwordField.textProperty().bindBidirectional(passwordVisibleField.textProperty());

        toggleShowBtn = new Button("Show");
        toggleShowBtn.setPrefHeight(45);
        toggleShowBtn.setMinWidth(68);
        toggleShowBtn.setStyle(
                "-fx-background-color: rgba(255, 253, 248, 0.88); -fx-text-fill: " + FOREST_DARK + ";" +
                        "-fx-font-weight: bold; -fx-font-size: 12.5px; -fx-border-color: rgba(248, 227, 184, 0.65);" +
                        "-fx-border-radius: 11px; -fx-background-radius: 11px; -fx-cursor: hand;");
        toggleShowBtn.setOnAction(e -> togglePasswordVisibility());

        HBox passwordRow = new HBox(8, passwordField, passwordVisibleField, toggleShowBtn);
        passwordRow.setAlignment(Pos.CENTER_LEFT);

        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setStyle("-fx-text-fill: rgba(242, 245, 243, 0.90); -fx-font-size: 12.5px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Hyperlink forgotLink = new Hyperlink("Forgot Password?");
        forgotLink.setStyle("-fx-text-fill: " + GOLD_LIGHT + "; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        forgotLink.setOnAction(
                e -> showInfo("Forgot Password", "Password reset for " + getRoleName() + " can be wired here."));

        HBox optionsRow = new HBox(rememberMe, spacer, forgotLink);
        optionsRow.setAlignment(Pos.CENTER_LEFT);

        loginBtn = new Button("Login as " + getRoleName());
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(48);
        String loginBase = "-fx-background-color: linear-gradient(to right, #d49b4b, #e6ba6e);" +
                "-fx-text-fill: " + FOREST_DARK + "; -fx-font-size: 15px; -fx-font-weight: bold;" +
                "-fx-background-radius: 12px; -fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(212, 155, 75, 0.40), 14, 0, 0, 4);";
        String loginHover = "-fx-background-color: linear-gradient(to right, #e6ba6e, #f2cf8c);" +
                "-fx-text-fill: " + FOREST_DARK + "; -fx-font-size: 15px; -fx-font-weight: bold;" +
                "-fx-background-radius: 12px; -fx-cursor: hand; -fx-translate-y: -1;" +
                "-fx-effect: dropshadow(gaussian, rgba(242, 207, 140, 0.55), 18, 0, 0, 6);";
        loginBtn.setStyle(loginBase);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(loginHover));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(loginBase));
        loginBtn.setOnAction(e -> handleLogin());

        Label noAccount = new Label("Don't have an account?");
        noAccount.setStyle("-fx-text-fill: rgba(242, 245, 243, 0.88); -fx-font-size: 13px;");

        Hyperlink signUpLink = new Hyperlink("Sign Up");
        signUpLink.setStyle("-fx-text-fill: " + GOLD_LIGHT
                + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-underline: true;");
        signUpLink.setOnAction(e -> openSignUp());

        HBox signUpRow = new HBox(4, noAccount, signUpLink);
        signUpRow.setAlignment(Pos.CENTER);

        VBox card = new VBox(
                12,
                topRow,
                heading,
                subHeading,
                emailLabel,
                emailField,
                passLabel,
                passwordRow,
                optionsRow,
                loginBtn,
                signUpRow);
        card.setPadding(new Insets(30, 36, 32, 36));
        card.setMaxWidth(490);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setStyle(
                "-fx-background-color: rgba(12, 38, 28, 0.62); -fx-background-radius: 26px;" +
                        "-fx-border-color: rgba(248, 227, 184, 0.45); -fx-border-width: 1.5; -fx-border-radius: 26px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.42), 34, 0, 0, 12);");
        return card;
    }

    private void handleLogin() {
        String identifier = emailField.getText() == null ? "" : emailField.getText().trim();
        String pass = passwordField.getText() == null ? "" : passwordField.getText();

        if (identifier.isEmpty() || pass.isEmpty()) {
            showInfo("Missing Details", "Please enter Email and Password.");
            return;
        }
        if (!identifier.contains("@")) {
            showInfo("Invalid Email", "Please enter your registered email address.");
            return;
        }

        loginBtn.setDisable(true);
        loginBtn.setText("Signing In...");

        AuthController authController = new AuthController();
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return authController.signIn(identifier, pass);
            }
        };

        task.setOnSucceeded(ev -> {
            loginBtn.setDisable(false);
            loginBtn.setText("Login as " + getRoleName());
            if (!Boolean.TRUE.equals(task.getValue())) {
                showInfo("Login Failed", "Invalid email or password.");
                return;
            }
            try {
                Application dashboard = createTargetDashboard();
                Stage targetStage = new Stage();
                dashboard.start(targetStage);
                if (stage != null)
                    stage.close();
            } catch (Exception ex) {
                showInfo("Navigation Error", "Could not open " + getRoleName() + " Dashboard: " + ex.getMessage());
            }
        });

        task.setOnFailed(ev -> {
            loginBtn.setDisable(false);
            loginBtn.setText("Login as " + getRoleName());
            Throwable ex = task.getException();
            showInfo("Auth Error", ex != null ? ex.getMessage() : "Authentication failed.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void openSignUp() {
        SignUpPage signUpPage = new SignUpPage(getRoleName(), stage, null);
        stage.setTitle("My Dairy Farm - Sign Up");
        stage.setScene(signUpPage.createSignUpScene());
    }

    private void goBackToHome() {
        try {
            HomePage home = new HomePage();
            home.start(stage);
        } catch (Exception ex) {
            showInfo("Error", "Could not open HomePage: " + ex.getMessage());
        }
    }

    private void togglePasswordVisibility() {
        passwordShown = !passwordShown;
        passwordVisibleField.setManaged(passwordShown);
        passwordVisibleField.setVisible(passwordShown);
        passwordField.setManaged(!passwordShown);
        passwordField.setVisible(!passwordShown);
        toggleShowBtn.setText(passwordShown ? "Hide" : "Show");
    }

    private Image loadRoleBackground(String baseFileName) {
        String nameWithoutExt = baseFileName.contains(".")
                ? baseFileName.substring(0, baseFileName.lastIndexOf('.'))
                : baseFileName;
        String[] extensions = { ".jpeg", ".jpg", ".png" };
        for (String ext : extensions) {
            Image img = loadImage("/assete/" + nameWithoutExt + ext,
                    "src/main/resources/assete/" + nameWithoutExt + ext);
            if (img != null && !img.isError()) {
                return img;
            }
        }
        return null;
    }

    private Image loadImage(String resourcePath, String fallbackFilePath) {
        try {
            URL url = getClass().getResource(resourcePath);
            if (url != null)
                return new Image(url.toExternalForm());
            File f = new File(fallbackFilePath);
            if (f.exists())
                return new Image(f.toURI().toString());
        } catch (Exception ignored) {
        }
        return null;
    }

    private void styleInput(Control control) {
        String defaultStyle = "-fx-background-color: rgba(255, 253, 248, 0.88); -fx-text-fill: " + TEXT_DARK + ";" +
                "-fx-border-color: rgba(248, 227, 184, 0.55); -fx-border-radius: 11px; -fx-background-radius: 11px;" +
                "-fx-font-size: 13.5px; -fx-padding: 8 14 8 14;";
        String focusedStyle = "-fx-background-color: white; -fx-text-fill: " + TEXT_DARK + ";" +
                "-fx-border-color: " + GOLD_ACCENT + "; -fx-border-width: 2;" +
                "-fx-border-radius: 11px; -fx-background-radius: 11px;" +
                "-fx-font-size: 13.5px; -fx-padding: 8 14 8 14;";
        control.setStyle(defaultStyle);
        control.focusedProperty()
                .addListener((obs, oldVal, newVal) -> control.setStyle(newVal ? focusedStyle : defaultStyle));
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}