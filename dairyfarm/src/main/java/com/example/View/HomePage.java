package com.example.View;

import com.example.Controller.AuthController;
import com.example.View.Admin.Admin;
import com.example.View.Customer.customer;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public class HomePage extends Application {

    public Stage primaryStage;
    public Scene assigscene;

    private static final String GOLD_ACCENT = "#d49b4b";
    private static final String GOLD_LIGHT = "#f8e3b8";

    private static final String BG_IMAGE_PATH = "/assete/backgroundimage.jpeg";
    private static final String BG_FALLBACK_FILE = "src/main/resources/assete/backgroundimage.jpeg";
    private static final String LOGO_IMAGE_PATH = "/assete/logo.jpeg";
    private static final String LOGO_FALLBACK_FILE = "src/main/resources/assete/logo.jpeg";

    private String selectedRole = "Farmer";
    private String prefillIdentifier = "";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        Scene sc = createHomeScene();
        this.assigscene = sc;

        stage.setScene(sc);
        // stage.setTitle("My Dairy Farm - Select Portal");
        // stage.setMinWidth(1000);
        // stage.setMinHeight(660);
        stage.setMaximized(true);
        stage.show();
    }

    public Scene createHomeScene() {
        StackPane rootStack = new StackPane();
        rootStack.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0c2d20, #16523a, #1e6b4c);" +
                        "-fx-font-family: 'Poppins', 'Segoe UI', sans-serif;"
        );

        Image bgImg = loadImage(BG_IMAGE_PATH, BG_FALLBACK_FILE);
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

        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(30));
        container.setMaxWidth(960);

        StackPane logoBadge = createLogoBadge(48);

        Label title = new Label("My Dairy Farm");
        title.setStyle(
                "-fx-font-size: 36px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #fffdf8;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 14, 0, 0, 3);"
        );

        Label tagline = new Label("PURE  •  FRESH  •  FARM TO HOME");
        tagline.setStyle(
                "-fx-font-size: 12.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GOLD_LIGHT + ";" +
                        "-fx-background-color: rgba(12, 45, 32, 0.65);" +
                        "-fx-padding: 6 18 6 18;" +
                        "-fx-background-radius: 20px;" +
                        "-fx-border-color: rgba(212, 155, 75, 0.55);" +
                        "-fx-border-radius: 20px;"
        );

        Label prompt = new Label("Choose your portal to sign in or open its dedicated login page");
        prompt.setStyle("-fx-font-size: 14.5px; -fx-text-fill: rgba(255, 253, 248, 0.90);");

        GridPane grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(22);
        grid.setAlignment(Pos.CENTER);
        VBox.setMargin(grid, new Insets(8, 0, 0, 0));

        grid.add(createPortalBox(
                "Farmer", "🧑‍🌾",
                "Manage milk production, dairy products, orders & earnings.",
                "#10b981", "rgba(16, 185, 129, 0.35)",
                () -> handlePortalClick("Farmer")
        ), 0, 0);

        grid.add(createPortalBox(
                "Customer", "👥",
                "Order fresh farm milk, paneer, ghee & track daily deliveries.",
                "#3b82f6", "rgba(59, 130, 246, 0.35)",
                () -> handlePortalClick("Customer")
        ), 1, 0);

        grid.add(createPortalBox(
                "Transport Manager", "🚚",
                "Coordinate delivery routes, vehicles & timely dispatch.",
                "#f59e0b", "rgba(245, 158, 11, 0.35)",
                () -> handlePortalClick("Transport Manager")
        ), 0, 1);

        grid.add(createPortalBox(
                "Admin", "🛡️",
                "Monitor farms, users, analytics & complete system control.",
                "#a855f7", "rgba(168, 85, 247, 0.35)",
                () -> handlePortalClick("Admin")
        ), 1, 1);

        container.getChildren().addAll(logoBadge, title, tagline, prompt, grid);
        rootStack.getChildren().add(container);

        return new Scene(rootStack);
    }

    public void selectRole(String role) {
        if (role != null && !role.isBlank()) {
            selectedRole = role.trim();
        }
    }

    public void setLoginIdentifier(String contact) {
        prefillIdentifier = contact == null ? "" : contact.trim();
    }

    private void handlePortalClick(String role) {
        selectedRole = role;
        try {
            BaseRoleLogin loginApp = createRoleLogin(role);
            if (primaryStage != null) {
                loginApp.start(primaryStage);
                if (prefillIdentifier != null && !prefillIdentifier.isBlank()) {
                    primaryStage.setScene(loginApp.createLoginScene(prefillIdentifier));
                }
            }
        } catch (Exception ex) {
            showQuickAuthDialog(role);
        }
    }

    private BaseRoleLogin createRoleLogin(String role) {
        return switch (role) {
            case "Customer" -> new CustomerLogin();
            case "Transport Manager" -> new TransportLogin();
            case "Admin" -> new AdminLogin();
            default -> new FarmerLogin();
        };
    }

    private void showQuickAuthDialog(String role) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(role + " Login");
        dialog.setHeaderText("Sign in to " + role + " Portal");

        ButtonType loginType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginType, ButtonType.CANCEL);

        TextField emailField = new TextField(prefillIdentifier);
        emailField.setPromptText("Registered email");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        TextField passVisibleField = new TextField();
        passVisibleField.setPromptText("Password");
        passVisibleField.setManaged(false);
        passVisibleField.setVisible(false);
        passField.textProperty().bindBidirectional(passVisibleField.textProperty());
        HBox.setHgrow(passField, Priority.ALWAYS);
        HBox.setHgrow(passVisibleField, Priority.ALWAYS);

        Button toggleBtn = new Button("Show");
        toggleBtn.setOnAction(e -> {
            boolean show = !passVisibleField.isVisible();
            passVisibleField.setManaged(show);
            passVisibleField.setVisible(show);
            passField.setManaged(!show);
            passField.setVisible(!show);
            toggleBtn.setText(show ? "Hide" : "Show");
        });

        HBox passRow = new HBox(6, passField, passVisibleField, toggleBtn);
        passRow.setAlignment(Pos.CENTER_LEFT);

        CheckBox rememberBox = new CheckBox("Remember me");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Hyperlink forgotLink = new Hyperlink("Forgot Password?");
        forgotLink.setOnAction(e -> triggerPasswordReset(emailField.getText()));

        Hyperlink signUpLink = new Hyperlink("Create Account");
        signUpLink.setOnAction(e -> {
            dialog.close();
            openSignUpPage(role);
        });

        VBox content = new VBox(10,
                new Label("Email"), emailField,
                new Label("Password"), passRow,
                new HBox(rememberBox, spacer, forgotLink),
                signUpLink
        );
        content.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(content);

        Button loginButton = (Button) dialog.getDialogPane().lookupButton(loginType);
        loginButton.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            String email = emailField.getText() == null ? "" : emailField.getText().trim();
            String password = passField.getText() == null ? "" : passField.getText();
            if (email.isEmpty() || password.isEmpty() || !email.contains("@")) {
                showInfo("Invalid Input", "Please enter a valid registered email and password.");
                return;
            }
            prefillIdentifier = email;
            authenticateAndOpenDashboard(role, email, password, loginButton, dialog);
        });

        dialog.showAndWait();
    }

    private void authenticateAndOpenDashboard(
            String role,
            String email,
            String password,
            Button loginButton,
            Dialog<ButtonType> dialog
    ) {
        String expectedRole = mapExpectedRole(role);
        loginButton.setDisable(true);
        loginButton.setText("Signing In...");

        AuthController authController = new AuthController();
        Task<AuthController.AuthResult> task = new Task<>() {
            @Override
            protected AuthController.AuthResult call() {
                return authController.loginWithRoleCheck(email, password, expectedRole);
            }
        };

        task.setOnSucceeded(ev -> {
            loginButton.setDisable(false);
            loginButton.setText("Login");

            AuthController.AuthResult result = task.getValue();
            if (result == null || !result.ok()) {
                showInfo("Login Failed", result != null ? result.message() : "Invalid email or password.");
                return;
            }

            dialog.close();
            openRoleDashboard(role);
        });

        task.setOnFailed(ev -> {
            loginButton.setDisable(false);
            loginButton.setText("Login");
            Throwable ex = task.getException();
            showInfo("Auth Error", ex != null ? ex.getMessage() : "Authentication request failed.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void triggerPasswordReset(String email) {
        String trimmed = email == null ? "" : email.trim();
        if (trimmed.isEmpty() || !trimmed.contains("@")) {
            showInfo("Forgot Password", "Please enter your registered email address first.");
            return;
        }

        AuthController authController = new AuthController();
        Task<AuthController.AuthResult> task = new Task<>() {
            @Override
            protected AuthController.AuthResult call() {
                return authController.sendPasswordReset(trimmed);
            }
        };

        task.setOnSucceeded(ev -> {
            AuthController.AuthResult res = task.getValue();
            showInfo("Password Reset", res != null ? res.message() : "Could not send reset email.");
        });
        task.setOnFailed(ev -> showInfo("Password Reset", "Failed to send reset email."));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void openSignUpPage(String role) {
        SignUpPage signUpPage = new SignUpPage(role, primaryStage, this);
        Scene signUpScene = signUpPage.createSignUpScene();
        if (primaryStage != null) {
            primaryStage.setTitle("My Dairy Farm - Sign Up");
            primaryStage.setScene(signUpScene);
        }
    }

    private void openRoleDashboard(String role) {
        try {
            switch (role) {
                case "Farmer" -> openApplication(new com.example.View.Farmer.Farmer());
                case "Customer" -> openApplication(new customer());
                case "Transport Manager" -> openApplication(new com.example.View.TransportWorkspace.TransportDashboard());
                case "Admin" -> openApplication(new Admin());
                default -> showInfo("Role", "Unsupported role: " + role);
            }
        } catch (Exception ex) {
            showInfo("Navigation Pending",
                    "Selected Role: " + role + "\nTarget class could not open (" + ex.getClass().getSimpleName() + ").");
        }
    }

    private String mapExpectedRole(String uiRole) {
        return switch (uiRole) {
            case "Transport Manager" -> "transport";
            case "Admin" -> "admin";
            case "Farmer" -> "farmer";
            case "Customer" -> "customer";
            default -> uiRole.toLowerCase().replace(" ", "_");
        };
    }

    private void openApplication(Application app) throws Exception {
        Stage targetStage = new Stage();
        app.start(targetStage);
        if (primaryStage != null) {
            primaryStage.close();
        }
    }

    private VBox createPortalBox(
            String role, String icon, String desc,
            String accentHex, String glowColor, Runnable onClick) {

        Label iconBadge = new Label(icon);
        iconBadge.setAlignment(Pos.CENTER);
        iconBadge.setMinSize(54, 54);
        iconBadge.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-background-color: " + glowColor + ";" +
                        "-fx-background-radius: 16px;" +
                        "-fx-border-color: " + accentHex + ";" +
                        "-fx-border-radius: 16px;"
        );

        Label roleTitle = new Label(role);
        roleTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #fffdf8;");

        Label roleDesc = new Label(desc);
        roleDesc.setWrapText(true);
        roleDesc.setStyle("-fx-font-size: 12.5px; -fx-text-fill: rgba(242, 245, 243, 0.82);");

        Label openHint = new Label("Open " + role + " Login  →");
        openHint.setStyle(
                "-fx-font-size: 12.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GOLD_LIGHT + ";" +
                        "-fx-padding: 4 0 0 0;"
        );

        VBox textCol = new VBox(5, roleTitle, roleDesc, openHint);
        HBox.setHgrow(textCol, Priority.ALWAYS);

        HBox row = new HBox(18, iconBadge, textCol);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(row);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(22, 24, 22, 24));
        box.setPrefWidth(420);
        box.setMinHeight(138);

        String baseStyle =
                "-fx-background-color: rgba(12, 38, 28, 0.78);" +
                        "-fx-background-radius: 22px;" +
                        "-fx-border-color: rgba(212, 155, 75, 0.42);" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 22px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.38), 22, 0, 0, 8);";

        String hoverStyle =
                "-fx-background-color: rgba(16, 52, 38, 0.92);" +
                        "-fx-background-radius: 22px;" +
                        "-fx-border-color: " + GOLD_ACCENT + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 22px;" +
                        "-fx-cursor: hand;" +
                        "-fx-translate-y: -4;" +
                        "-fx-effect: dropshadow(gaussian, " + glowColor + ", 28, 0, 0, 10);";

        box.setStyle(baseStyle);
        box.setOnMouseEntered(e -> box.setStyle(hoverStyle));
        box.setOnMouseExited(e -> box.setStyle(baseStyle));
        box.setOnMouseClicked(e -> onClick.run());

        return box;
    }

    private StackPane createLogoBadge(double radius) {
        StackPane logoBadge = new StackPane();
        Circle outerRing = new Circle(radius);
        outerRing.setFill(Color.web("rgba(212, 155, 75, 0.18)"));
        outerRing.setStroke(Color.web(GOLD_ACCENT));
        outerRing.setStrokeWidth(2.4);

        Image logoImg = loadImage(LOGO_IMAGE_PATH, LOGO_FALLBACK_FILE);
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