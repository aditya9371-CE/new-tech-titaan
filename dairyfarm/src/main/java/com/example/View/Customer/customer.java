package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.View.HomePage;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class customer extends Application {

    private BorderPane root;
    private Stage primaryStage;

    private static final String GREEN = "#114e3e";
    private static final String LIGHT_GREEN = "#37a987";

    private final FirestoreProductService firestoreService =
            new FirestoreProductService();

    private final Deque<String> navigationHistory = new ArrayDeque<>();
    private String currentPage = "Dashboard";
    private Button backButton;

    private Label productsCountLabel;
    private Label cartCountLabel;
    private Label ordersCountLabel;
    private VBox recentOrdersBox;
    private Label syncStatusLabel;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        root = new BorderPane();
        root.setLeft(createSidebar());
        openPage("Dashboard", false);

        Scene scene = new Scene(root);

        stage.setTitle("My Dairy Farm - Customer");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    // SIDEBAR
    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(25, 15, 20, 15));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: " + GREEN + ";");

        Label logo = new Label("🥛 My Dairy Farm");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logo.setTextFill(Color.WHITE);

        String sessionName = AuthController.Session.getName();
        String panelText = (sessionName != null && !sessionName.isBlank())
                ? "CUSTOMER • " + sessionName
                : "CUSTOMER PANEL";
        Label panel = new Label(panelText);
        panel.setWrapText(true);
        panel.setTextFill(Color.LIGHTGRAY);

        backButton = createButton("← Back");
        backButton.setOnAction(e -> openHomePage());

        sidebar.getChildren().addAll(logo, panel, backButton, new Separator());

        addButton(sidebar, "Dashboard");
        addButton(sidebar, "Browse Products");
        addButton(sidebar, "My Cart");
        addButton(sidebar, "My Orders");
        addButton(sidebar, "Payments");
        addButton(sidebar, "My Profile");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = createButton("Logout");
        logout.setOnAction(e -> handleLogout());

        sidebar.getChildren().addAll(spacer, logout);
        return sidebar;
    }

    private void openHomePage() {
        try {
            if (primaryStage != null) {
                navigationHistory.clear();
                HomePage home = new HomePage();
                home.start(primaryStage);
                home.selectRole("Customer");
                return;
            }
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("My Dairy Farm");
            alert.setHeaderText("Could not open Home Page");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Dairy Farm");
        alert.setHeaderText(null);
        alert.setContentText("Primary stage is not available.");
        alert.showAndWait();
    }

    private void handleLogout() {
        AuthController.Session.clear();
        navigationHistory.clear();
        try {
            if (primaryStage != null) {
                HomePage home = new HomePage();
                home.start(primaryStage);
                return;
            }
        } catch (Exception ignored) {
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Dairy Farm");
        alert.setHeaderText(null);
        alert.setContentText("Logged out successfully!");
        alert.showAndWait();
    }

    private void addButton(VBox sidebar, String name) {
        Button button = createButton(name);
        button.setOnAction(e -> navigate(name));
        sidebar.getChildren().add(button);
    }

    private Button createButton(String name) {
        Button button = new Button(name);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12));

        String baseStyle =
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-background-color: " + LIGHT_GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;";

        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));
        button.setOnMouseExited(e -> button.setStyle(baseStyle));
        return button;
    }

    // NAVIGATION
    private void navigate(String page) {
        if (page.equals(currentPage)) {
            if ("Dashboard".equals(page)) {
                showDashboard();
            }
            return;
        }
        navigationHistory.push(currentPage);
        openPage(page, true);
    }

    private void openPage(String page, boolean recordHistory) {
        currentPage = page;
        Node centerView;

        switch (page) {
            case "Browse Products":
                centerView = new BrowseProducts().getContent();
                root.setCenter(centerView);
                break;
            case "My Cart":
                centerView = new MyCart().getContent();
                root.setCenter(centerView);
                break;
            case "My Orders":
                centerView = new MyOrders().getContent();
                root.setCenter(centerView);
                break;
            case "Payments":
                centerView = new Payments().getContent();
                root.setCenter(centerView);
                break;
            case "My Profile":
                centerView = new CustomerProfilePage().getContent();
                root.setCenter(centerView);
                break;
            case "Dashboard":
            default:
                currentPage = "Dashboard";
                showDashboard();
                break;
        }
    }

    // DASHBOARD
    private void showDashboard() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f4f7f5;");

        Button dashBackBtn = new Button("← Back to Home");
        dashBackBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + GREEN + ";" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #cfe0d5;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );
        dashBackBtn.setOnAction(e -> openHomePage());

        String sessionName = AuthController.Session.getName();
        String greeting = (sessionName != null && !sessionName.isBlank())
                ? "Welcome, " + sessionName + "!"
                : "Welcome to My Dairy Farm!";

        Label title = new Label(greeting);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.web(GREEN));

        HBox headerRow = new HBox(15, dashBackBtn, title);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label subtitle = new Label("Fresh and pure dairy products at your doorstep.");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #777777;");

        syncStatusLabel = new Label("Syncing dashboard stats from Firestore...");
        syncStatusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        productsCountLabel = new Label("8");
        cartCountLabel = new Label("0");
        ordersCountLabel = new Label("0");

        HBox cards = new HBox(20);
        cards.getChildren().addAll(
                createCard("Available Products", productsCountLabel, "🥛"),
                createCard("My Cart", cartCountLabel, "🛒"),
                createCard("My Orders", ordersCountLabel, "📦")
        );

        recentOrdersBox = new VBox(12);
        recentOrdersBox.setPadding(new Insets(20));
        recentOrdersBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        Label recentTitle = new Label("Recent Orders");
        recentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        Label empty = new Label("Loading recent orders...");
        empty.setStyle("-fx-text-fill: #777777;");
        recentOrdersBox.getChildren().addAll(recentTitle, empty);

        Button browse = new Button("Browse Products");
        browse.setStyle(
                "-fx-background-color: " + LIGHT_GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-padding: 12 20;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );
        browse.setOnAction(e -> navigate("Browse Products"));

        Button refresh = new Button("↻ Refresh");
        refresh.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + GREEN + ";" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #cfe0d5;" +
                "-fx-padding: 12 18;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );
        refresh.setOnAction(e -> fetchDashboardData());

        HBox actions = new HBox(12, browse, refresh);

        content.getChildren().addAll(
                headerRow,
                subtitle,
                syncStatusLabel,
                cards,
                recentOrdersBox,
                actions
        );

        root.setCenter(content);
        fetchDashboardData();
    }

    private record DashboardSnapshot(
            int productsCount,
            int cartCount,
            int ordersCount,
            List<String> recentOrderLines
    ) {}

    private void fetchDashboardData() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("Syncing products, cart & orders...");
        }

        String sessionUid = AuthController.Session.getUid();

        Task<DashboardSnapshot> task = new Task<>() {
            @Override
            protected DashboardSnapshot call() {
                JSONArray productsDocs = firestoreService.listDocuments("products");
                JSONArray cartDocs = firestoreService.fetchCartItems();
                JSONArray ordersDocs = firestoreService.fetchOrders();

                int prodCount = productsDocs != null ? productsDocs.length() : 8;
                int cartCount = cartDocs != null ? cartDocs.length() : 0;

                int orderCount = 0;
                List<String> lines = new ArrayList<>();

                if (ordersDocs != null) {
                    for (int i = 0; i < ordersDocs.length(); i++) {
                        JSONObject doc = ordersDocs.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject fields = doc.optJSONObject("fields");
                        if (fields == null) continue;

                        String customerUid = FirestoreProductService.getStr(fields, "customerUid");
                        if (sessionUid != null && !sessionUid.isBlank()
                                && !customerUid.isBlank()
                                && !sessionUid.equals(customerUid)) {
                            continue;
                        }

                        orderCount++;
                        String orderId = FirestoreProductService.getStr(fields, "orderId");
                        if (orderId.isBlank()) {
                            orderId = FirestoreProductService.extractDocId(doc.optString("name", ""), "ORD");
                        }
                        String summary = FirestoreProductService.getStr(fields, "summary");
                        double total = FirestoreProductService.getNum(fields, "totalAmount");
                        String status = FirestoreProductService.getStr(fields, "orderStatus");
                        if (status.isBlank()) status = "Pending";

                        if (lines.size() < 5) {
                            lines.add(orderId + " • " + (summary.isBlank() ? "Dairy Order" : summary)
                                    + " • ₹" + String.format("%.2f", total) + " • " + status);
                        }
                    }
                }

                return new DashboardSnapshot(prodCount, cartCount, orderCount, lines);
            }
        };

        task.setOnSucceeded(ev -> {
            DashboardSnapshot snap = task.getValue();
            if (snap == null) return;

            productsCountLabel.setText(String.valueOf(snap.productsCount()));
            cartCountLabel.setText(String.valueOf(snap.cartCount()));
            ordersCountLabel.setText(String.valueOf(snap.ordersCount()));

            Label recentTitle = new Label("Recent Orders");
            recentTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
            recentOrdersBox.getChildren().setAll(recentTitle);

            if (snap.recentOrderLines().isEmpty()) {
                Label empty = new Label("No orders available yet.");
                empty.setStyle("-fx-text-fill: #777777;");
                recentOrdersBox.getChildren().add(empty);
            } else {
                for (String line : snap.recentOrderLines()) {
                    Label row = new Label("• " + line);
                    row.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #24312a;");
                    recentOrdersBox.getChildren().add(row);
                }
            }

            syncStatusLabel.setText("Synced with Firestore.");
        });

        task.setOnFailed(ev -> {
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("Offline / fallback mode.");
            }
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    // DASHBOARD CARD
    private VBox createCard(String title, Label numberLabel, String emoji) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        Label icon = new Label(emoji);
        icon.setFont(Font.font(28));

        numberLabel.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        numberLabel.setTextFill(Color.web(LIGHT_GREEN));

        Label name = new Label(title);

        card.getChildren().addAll(icon, numberLabel, name);
        return card;
    }

    public static void main(String[] args) {
        launch(args);
    }
}