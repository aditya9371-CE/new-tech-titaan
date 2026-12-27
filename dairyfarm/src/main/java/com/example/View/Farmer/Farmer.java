package com.example.View.Farmer;

import com.example.Controller.FirestoreProductService;
import com.example.View.Customer.BrowseProducts;
import com.example.View.HomePage;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Farmer extends Application {

    private final BorderPane root = new BorderPane();
    private Button selectedButton;
    private Stage primaryStage;

    // Luxury Organic + Light Champagne Gold Palette
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String SIDEBAR_TOP = "#113d2d";
    private static final String SIDEBAR_BOT = "#19523c";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String CHAMPAGNE_TEXT = "#f9eccd";
    private static final String DASHBOARD_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#4d6357";

    private final FirestoreProductService productService = new FirestoreProductService();

    private Label totalProductsVal;
    private Label totalStockVal;
    private Label totalOrdersVal;
    private Label totalEarningsVal;
    private Label syncStatusLabel;
    private VBox activityFeedBox;
    private VBox ordersBox;
    private VBox activityCard;
    private VBox ordersCard;

    private final List<ActivityEntry> activityLog = new ArrayList<>();
    private final List<LiveOrder> liveOrders = new ArrayList<>();
    private boolean listenersAttached = false;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm:ss a");

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        attachBackendListeners();

        root.setLeft(createSideNav());
        root.setCenter(getDashboardPage());
        root.setStyle("-fx-background-color: " + DASHBOARD_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ChatBot chatBot = new ChatBot(this::openPage, this::farmSnapshot);
        StackPane appRoot = new StackPane(root, chatBot);
        StackPane.setAlignment(chatBot, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(chatBot, new Insets(0, 24, 24, 0));

        Scene scene = new Scene(appRoot, 1280, 800);
        primaryStage.setTitle("My Dairy Farm — Farmer Dashboard");
        primaryStage.setMaximized(true);
        primaryStage.setScene(scene);
        primaryStage.show();

        syncFromFirestore();
    }

    // Lets the chatbot switch pages exactly like a sidebar click
    private void openPage(String pageName) {
        for (javafx.scene.Node node : ((VBox) root.getLeft()).getChildren()) {
            if (node instanceof Button button && button.getText().endsWith("  " + pageName)) {
                button.fire();
                return;
            }
        }
    }

    // Farm figures for the chatbot (called on a background thread)
    private String farmSnapshot() {
        Map<String, AddProduct.Product> all = new LinkedHashMap<>();
        try {
            for (AddProduct.Product p : productService.fetchAllProducts()) {
                all.put(productKey(p), p);
            }
        } catch (Exception ignored) {
            // offline: use local products only
        }
        for (AddProduct.Product p : new ArrayList<>(AddProduct.getProducts())) {
            all.put(productKey(p), p);
        }

        StringBuilder text = new StringBuilder("Products: " + all.size() + ".");
        for (AddProduct.Product p : all.values()) {
            text.append("\n").append(p.getName()).append(": ").append(formatMoney(p.getQuantity()))
                .append(" ").append(p.getQuantityUnit()).append(" at ₹").append(formatMoney(p.getPrice()));
        }
        List<LiveOrder> orders = new ArrayList<>(liveOrders);
        double total = orders.stream().mapToDouble(LiveOrder::amount).sum();
        text.append("\nOrders this session: ").append(orders.size()).append(", worth ₹").append(formatMoney(total)).append(".");
        return text.toString();
    }

    private void attachBackendListeners() {
        if (listenersAttached) {
            return;
        }
        listenersAttached = true;

        AddProduct.getProducts().addListener((ListChangeListener<AddProduct.Product>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (AddProduct.Product p : change.getAddedSubList()) {
                        addActivity("PRODUCT ADDED", p.getName() + " (" + p.getQuantity() + " " + p.getQuantityUnit() + ")");
                    }
                }
            }
            Platform.runLater(this::refreshDashboardStats);
        });

        BrowseProducts.cartItems.addListener((ListChangeListener<BrowseProducts.CartItem>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (BrowseProducts.CartItem item : change.getAddedSubList()) {
                        String orderId = "#ORD-" + (1001 + liveOrders.size());
                        String desc = item.getName() + " x " + item.getQuantity() + " (" + item.getPack() + ")";
                        liveOrders.add(0, new LiveOrder(orderId, desc, item.getTotal(), LocalTime.now().format(TIME_FMT)));
                        addActivity("CUSTOMER ORDER", orderId + " • " + desc + " • ₹" + formatMoney(item.getTotal()));
                    }
                }
            }
            Platform.runLater(this::refreshDashboardStats);
        });
    }

    private void syncFromFirestore() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing live farm data...");
        }

        Task<List<AddProduct.Product>> task = new Task<>() {
            @Override
            protected List<AddProduct.Product> call() {
                return productService.fetchAllProducts();
            }
        };

        task.setOnSucceeded(e -> {
            List<AddProduct.Product> remote = task.getValue();
            Map<String, AddProduct.Product> merged = new LinkedHashMap<>();

            if (remote != null) {
                for (AddProduct.Product p : remote) {
                    merged.put(productKey(p), p);
                }
            }
            for (AddProduct.Product p : AddProduct.getProducts()) {
                merged.put(productKey(p), p);
            }

            int productCount = merged.size();
            double totalStock = 0;
            for (AddProduct.Product p : merged.values()) {
                totalStock += p.getQuantity();
            }

            if (totalProductsVal != null) {
                totalProductsVal.setText(String.format("%02d", productCount));
            }
            if (totalStockVal != null) {
                totalStockVal.setText(formatMoney(totalStock));
            }
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Live Synced at " + LocalTime.now().format(TIME_FMT) + "  •  " + productCount + " Products");
            }
            addActivity("SYNCED", productCount + " products loaded ");
            refreshDashboardStats();
        });

        task.setOnFailed(e -> {
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Offline Mode  •  Local Products & Orders");
            }
            refreshDashboardStats();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void refreshDashboardStats() {
        int localCount = AddProduct.getProducts().size();
        if (totalProductsVal != null && (totalProductsVal.getText().equals("00") || localCount > 0)) {
            totalProductsVal.setText(String.format("%02d", localCount));
        }

        double localStock = 0;
        for (AddProduct.Product p : AddProduct.getProducts()) {
            localStock += p.getQuantity();
        }
        if (totalStockVal != null && localCount > 0) {
            totalStockVal.setText(formatMoney(localStock));
        }

        double earnings = 0;
        for (LiveOrder o : liveOrders) {
            earnings += o.amount;
        }
        if (totalOrdersVal != null) {
            totalOrdersVal.setText(String.format("%02d", liveOrders.size()));
        }
        if (totalEarningsVal != null) {
            totalEarningsVal.setText("₹" + formatMoney(earnings));
        }

        if (ordersBox != null && ordersCard != null) {
            ordersBox.getChildren().clear();
            if (liveOrders.isEmpty()) {
                ordersCard.setStyle(panelCardStyle("linear-gradient(to bottom right, #eaf3fc, #f3f8fe)", LIGHT_GOLD, 1.5));
                ordersBox.getChildren().add(emptyStateBox("🛒", "No Customer Orders Yet", "Incoming customer orders will appear here with colorful highlights.", "#e2effc", "#b8d6f5", "#18538c"));
            } else {
                ordersCard.setStyle(panelCardStyle("linear-gradient(to bottom right, #e2f0fe, #f0f7ff)", LIGHT_GOLD_GLOW, 2.0));
                for (int i = 0; i < Math.min(liveOrders.size(), 6); i++) {
                    LiveOrder o = liveOrders.get(i);
                    ordersBox.getChildren().add(orderRow(o.id, o.summary, "₹" + formatMoney(o.amount), o.timestamp, i));
                }
            }
        }

        if (activityFeedBox != null && activityCard != null) {
            activityFeedBox.getChildren().clear();
            if (activityLog.isEmpty()) {
                activityCard.setStyle(panelCardStyle("linear-gradient(to bottom right, #e6f6ee, #f2fbf6)", LIGHT_GOLD, 1.5));
                activityFeedBox.getChildren().add(emptyStateBox("🕒", "No Recent Activity", "Your farm updates and live sync logs will appear here.", "#ddf2e7", "#b0dfc7", "#116140"));
            } else {
                activityCard.setStyle(panelCardStyle("linear-gradient(to bottom right, #dff4e9, #effaf4)", LIGHT_GOLD_GLOW, 2.0));
                for (int i = 0; i < Math.min(activityLog.size(), 8); i++) {
                    ActivityEntry entry = activityLog.get(i);
                    activityFeedBox.getChildren().add(activityRow(entry));
                }
            }
        }
    }

    private void addActivity(String type, String detail) {
        activityLog.add(0, new ActivityEntry(type, detail, LocalTime.now().format(TIME_FMT)));
    }

    private String productKey(AddProduct.Product p) {
        String name = p.getName() == null ? "" : p.getName().trim().toLowerCase();
        return name + "|" + p.getPrice();
    }

    private String formatMoney(double val) {
        return (val == (long) val) ? String.format("%,d", (long) val) : String.format("%,.2f", val);
    }

    // ================= SIDEBAR (WITH PROFILE, LIGHT GOLD ACCENTS) =================

    private VBox createSideNav() {
        Label logoBadge = new Label("🐄");
        logoBadge.setAlignment(Pos.CENTER);
        logoBadge.setPrefSize(48, 48);
        logoBadge.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-background-color: rgba(227, 203, 152, 0.20);" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 14;" +
                "-fx-background-radius: 14;"
        );

        Label heading = new Label("My Dairy Farm");
        heading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label subtitle = new Label("FARMER PORTAL");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: " + CHAMPAGNE_TEXT + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-letter-spacing: 1.6px;");

        HBox brand = new HBox(12, logoBadge, new VBox(2, heading, subtitle));
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 0, 14, 2));

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: linear-gradient(to right, rgba(227,203,152,0.6), rgba(227,203,152,0.08));");

        Label menuHeading = new Label("MAIN MENU");
        menuHeading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: rgba(249, 236, 205, 0.72); -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-padding: 10 0 4 10;");

        Button dashboard = navButton("▦", "Dashboard");
        Button profile = navButton("👤", "Profile");
        Button guide = navButton("🎬", "Milk Guide");
        Button milk = navButton("🥛", "Milk Production");
        Button product = navButton("📦", "My Product");
        Button addProduct = navButton("＋", "Add product");
        Button order = navButton("🛒", "My order");
        Button earning = navButton("₹", "Earning");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("↪   Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setMinHeight(46);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(10, 16, 10, 16));
        String logoutBase = "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: rgba(215, 70, 70, 0.24); -fx-text-fill: #ffe6e4; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-color: rgba(255, 175, 165, 0.35); -fx-border-radius: 12; -fx-cursor: hand;";
        String logoutHover = "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: rgba(215, 70, 70, 0.48); -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-border-color: " + LIGHT_GOLD + "; -fx-border-radius: 12; -fx-cursor: hand;";
        logout.setStyle(logoutBase);
        logout.setOnMouseEntered(e -> logout.setStyle(logoutHover));
        logout.setOnMouseExited(e -> logout.setStyle(logoutBase));
        logout.setOnAction(e -> confirmLogout());

        VBox sideNav = new VBox(9, brand, divider, menuHeading, dashboard, profile, guide, milk, product, addProduct, order, earning, spacer, logout);
        sideNav.setPadding(new Insets(24, 16, 20, 16));
        sideNav.setPrefWidth(265);
        sideNav.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + SIDEBAR_TOP + ", " + SIDEBAR_BOT + ");" +
                "-fx-border-color: transparent " + LIGHT_GOLD + " transparent transparent;" +
                "-fx-border-width: 0 1.8 0 0;" +
                "-fx-font-family: " + FONT_FAMILY + ";"
        );

        selectButton(dashboard);
        return sideNav;
    }

    private String navIdleStyle() {
        return "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: transparent; -fx-text-fill: #e3f2ea; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-cursor: hand;";
    }

    private String navHoverStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: rgba(227, 203, 152, 0.14);" +
               "-fx-text-fill: " + CHAMPAGNE_TEXT + ";" +
               "-fx-font-size: 15px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 12;" +
               "-fx-border-color: rgba(227, 203, 152, 0.35);" +
               "-fx-border-radius: 12;" +
               "-fx-cursor: hand;";
    }

    private String navSelectedLightGoldStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: linear-gradient(to right, rgba(237, 216, 170, 0.28), rgba(227, 203, 152, 0.12));" +
               "-fx-text-fill: " + CHAMPAGNE_TEXT + ";" +
               "-fx-font-size: 15px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 12;" +
               "-fx-border-color: " + LIGHT_GOLD + ";" +
               "-fx-border-width: 1.4;" +
               "-fx-border-radius: 12;" +
               "-fx-cursor: hand;";
    }

    private Button navButton(String icon, String pageName) {
        Button button = new Button(icon + "    " + pageName);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(46);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 15, 10, 15));
        button.setStyle(navIdleStyle());

        button.setOnMouseEntered(e -> {
            if (button != selectedButton) {
                button.setStyle(navHoverStyle());
            }
        });
        button.setOnMouseExited(e -> {
            if (button != selectedButton) {
                button.setStyle(navIdleStyle());
            }
        });
        button.setOnMousePressed(e -> button.setStyle(navSelectedLightGoldStyle()));
        button.setOnAction(e -> {
            navigate(pageName);
            selectButton(button);
        });
        return button;
    }

    private void selectButton(Button button) {
        if (selectedButton != null) {
            selectedButton.setStyle(navIdleStyle());
        }
        selectedButton = button;
        selectedButton.setStyle(navSelectedLightGoldStyle());
    }

    private void navigate(String pageName) {
        switch (pageName) {
            case "Dashboard" -> root.setCenter(getDashboardPage());
            case "Profile" -> root.setCenter(new FarmerProfile().getContent());
            case "Milk Guide", "My animal" -> root.setCenter(new MilkProductGuide().getContent());
            case "Milk Production" -> root.setCenter(new ProductManufacturing().getContent());
            case "My Product" -> root.setCenter(new MyProduct().getContent());
            case "Add product" -> root.setCenter(new AddProduct().getContent());
            case "My order" -> root.setCenter(new MyOrder().getContent());
            case "Earning" -> root.setCenter(new Earning().getContent());
            default -> { }
        }
    }

    private void goToHomePage() {
        try {
            HomePage homePage = new HomePage();
            Stage homeStage = new Stage();
            homePage.start(homeStage);
            if (primaryStage != null) {
                primaryStage.close();
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
        }
    }

    private void confirmLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "You will exit the Farmer Dashboard.");
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                goToHomePage();
            }
        });
    }

    // ================= PREMIUM COLORFUL DASHBOARD =================

    private ScrollPane getDashboardPage() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 32, 32, 32));
        page.setStyle("-fx-background-color: " + DASHBOARD_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        Label badge = new Label("✦  MY DAIRY FARM  •  FARMER DASHBOARD");
        badge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f8ecd2;" +
                "-fx-text-fill: #8c6423;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label welcome = new Label("Good Morning, Farmer! 👋");
        welcome.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #123c2b;");

        Label tagline = new Label("Manage your fresh dairy products, live stock, and customer orders effortlessly.");
        tagline.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #3d5c4e;");

        VBox heroLeft = new VBox(8, badge, welcome, tagline);

        syncStatusLabel = new Label("●  Waiting for Firestore sync...");
        syncStatusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #145038;" +
                "-fx-background-color: rgba(255, 253, 247, 0.85);" +
                "-fx-padding: 10 18;" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 22;"
        );

        Button profileBtn = new Button("👤  Profile");
        profileBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #113d2d;" +
                "-fx-text-fill: " + CHAMPAGNE_TEXT + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 18;" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 22;" +
                "-fx-cursor: hand;"
        );
        profileBtn.setOnAction(e -> openPage("Profile"));

        HBox heroRight = new HBox(10, syncStatusLabel, profileBtn);
        heroRight.setAlignment(Pos.CENTER_RIGHT);

        Region heroSpacer = new Region();
        HBox.setHgrow(heroSpacer, Priority.ALWAYS);

        HBox heroBanner = new HBox(18, heroLeft, heroSpacer, heroRight);
        heroBanner.setAlignment(Pos.CENTER_LEFT);
        heroBanner.setPadding(new Insets(26, 32, 26, 32));
        heroBanner.setStyle(
                "-fx-background-color: linear-gradient(to right, #cde8da, #e3f2e9, #f4ead2);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        heroBanner.setEffect(softGoldShadow());

        GridPane kpiGrid = new GridPane();
        kpiGrid.setHgap(20);
        kpiGrid.setVgap(20);

        VBox c1 = colorfulKpiCard(
                "📦", "Total Products", "00", "Active Dairy Catalog",
                "linear-gradient(to bottom right, #d3f2e3, #bce9d3)",
                "#e7f9f0", "#0e5938"
        );
        totalProductsVal = (Label) c1.getUserData();

        VBox c2 = colorfulKpiCard(
                "🥛", "Total Stock", "0", "Fresh Available Units",
                "linear-gradient(to bottom right, #fae9c3, #f5dca8)",
                "#fdf5e3", "#8a560b"
        );
        totalStockVal = (Label) c2.getUserData();

        VBox c3 = colorfulKpiCard(
                "🛒", "Total Orders", "00", "Live Customer Orders",
                "linear-gradient(to bottom right, #d4eaff, #bdddf9)",
                "#ebf5ff", "#14518c"
        );
        totalOrdersVal = (Label) c3.getUserData();

        VBox c4 = colorfulKpiCard(
                "₹", "Total Earnings", "₹0", "Total Farm Revenue",
                "linear-gradient(to bottom right, #e8dcff, #d9c5fc)",
                "#f5efff", "#5a2787"
        );
        totalEarningsVal = (Label) c4.getUserData();

        kpiGrid.add(c1, 0, 0);
        kpiGrid.add(c2, 1, 0);
        kpiGrid.add(c3, 2, 0);
        kpiGrid.add(c4, 3, 0);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            col.setHgrow(Priority.ALWAYS);
            kpiGrid.getColumnConstraints().add(col);
        }

        activityCard = new VBox(14);
        activityCard.setPadding(new Insets(0, 0, 20, 0));
        activityCard.setStyle(panelCardStyle("linear-gradient(to bottom right, #e6f6ee, #f2fbf6)", LIGHT_GOLD, 1.5));
        activityCard.setEffect(softShadow());
        HBox.setHgrow(activityCard, Priority.ALWAYS);

        HBox actHeader = panelHeader(
                "🕒", "Recent Activity", "Live product & Firestore sync updates",
                "linear-gradient(to right, #ccebd9, #dff4e8)",
                "#0f5739"
        );
        activityFeedBox = new VBox(10);
        activityFeedBox.setPadding(new Insets(6, 20, 0, 20));
        activityCard.getChildren().addAll(actHeader, activityFeedBox);

        ordersCard = new VBox(14);
        ordersCard.setPadding(new Insets(0, 0, 20, 0));
        ordersCard.setStyle(panelCardStyle("linear-gradient(to bottom right, #eaf3fc, #f3f8fe)", LIGHT_GOLD, 1.5));
        ordersCard.setEffect(softShadow());
        HBox.setHgrow(ordersCard, Priority.ALWAYS);

        HBox ordHeader = panelHeader(
                "🛒", "Customer Orders", "Real-time incoming customer purchases",
                "linear-gradient(to right, #cfe5fb, #e2f0fe)",
                "#144f8a"
        );
        ordersBox = new VBox(10);
        ordersBox.setPadding(new Insets(6, 20, 0, 20));
        ordersCard.getChildren().addAll(ordHeader, ordersBox);

        HBox bottomRow = new HBox(22, activityCard, ordersCard);

        page.getChildren().addAll(heroBanner, kpiGrid, bottomRow);

        refreshDashboardStats();

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scrollPane;
    }

    private VBox colorfulKpiCard(String icon, String label, String value, String subtitle,
                                 String cardGradient, String iconBg, String accentColor) {
        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(48, 48);
        iconLbl.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 14;"
        );

        Label titleLbl = new Label(label);
        titleLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        HBox topRow = new HBox(12, iconLbl, titleLbl);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label subLbl = new Label(subtitle);
        subLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: rgba(255, 255, 255, 0.65);" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: rgba(227, 203, 152, 0.55);" +
                "-fx-border-radius: 12;"
        );

        VBox card = new VBox(12, topRow, valLbl, subLbl);
        card.setPadding(new Insets(22, 24, 22, 24));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setUserData(valLbl);

        String baseStyle =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";

        String tapChampagneStyle =
                "-fx-background-color: linear-gradient(to bottom right, #f7efe0, #efe2c6);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #d6bc85;" +
                "-fx-border-width: 2.2;" +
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
        card.setOnMousePressed(e -> {
            card.setStyle(tapChampagneStyle);
            card.setTranslateY(0);
        });
        card.setOnMouseReleased(e -> {
            if (card.isHover()) {
                card.setStyle(hoverStyle);
                card.setTranslateY(-3);
            } else {
                card.setStyle(baseStyle);
            }
        });

        return card;
    }

    private HBox panelHeader(String icon, String title, String subtitle, String faintGradient, String titleColor) {
        Label ic = new Label(icon);
        ic.setAlignment(Pos.CENTER);
        ic.setPrefSize(42, 42);
        ic.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-background-color: rgba(255, 255, 255, 0.78);" +
                "-fx-text-fill: " + titleColor + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        Label t = new Label(title);
        t.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + titleColor + ";");

        Label s = new Label(subtitle);
        s.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox header = new HBox(14, ic, new VBox(2, t, s));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 22, 16, 22));
        header.setStyle(
                "-fx-background-color: " + faintGradient + ";" +
                "-fx-background-radius: 18 18 0 0;" +
                "-fx-border-color: transparent transparent " + LIGHT_GOLD + " transparent;" +
                "-fx-border-width: 0 0 1.4 0;"
        );
        return header;
    }

    private HBox activityRow(ActivityEntry entry) {
        String badgeBg;
        String badgeText;
        String rowBg;
        String rowBorder;

        if ("CUSTOMER ORDER".equals(entry.type)) {
            badgeBg = "#dbeafe";
            badgeText = "#1d4ed8";
            rowBg = "#e8f2fe";
            rowBorder = "#b8d4f8";
        } else if ("PRODUCT ADDED".equals(entry.type)) {
            badgeBg = "#fef3c7";
            badgeText = "#92570a";
            rowBg = "#fbf3df";
            rowBorder = "#ebd39b";
        } else {
            badgeBg = "#d1fae5";
            badgeText = "#047857";
            rowBg = "#e3f7ec";
            rowBorder = "#a9e5c6";
        }

        Label time = new Label(entry.timestamp);
        time.setMinWidth(95);
        time.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        Label badge = new Label(entry.type);
        badge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + badgeBg + ";" +
                "-fx-text-fill: " + badgeText + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 11;" +
                "-fx-background-radius: 20;"
        );

        Label detail = new Label(entry.detail);
        detail.setWrapText(true);
        detail.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        HBox.setHgrow(detail, Priority.ALWAYS);

        HBox row = new HBox(12, time, badge, detail);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 16, 12, 16));

        String base = "-fx-background-color: " + rowBg + "; -fx-background-radius: 13; -fx-border-color: " + rowBorder + "; -fx-border-width: 1.3; -fx-border-radius: 13; -fx-cursor: hand;";
        String hoverChampagne = "-fx-background-color: #f7efe0; -fx-background-radius: 13; -fx-border-color: " + LIGHT_GOLD + "; -fx-border-width: 1.6; -fx-border-radius: 13; -fx-cursor: hand;";
        row.setStyle(base);
        row.setOnMouseEntered(e -> row.setStyle(hoverChampagne));
        row.setOnMouseExited(e -> row.setStyle(base));
        return row;
    }

    private HBox orderRow(String id, String summary, String amount, String timestamp, int index) {
        String[][] themes = {
                {"#e6f2fe", "#a6ccf8", "#1a569c", "#d4e8fd"},
                {"#e2f7ec", "#8edfb8", "#0e6e48", "#ccf0dd"},
                {"#fbf2dc", "#ebd091", "#8c570b", "#f6e5bc"},
                {"#efe8fe", "#c9b3f8", "#5f289e", "#e3d4fc"}
        };
        String[] theme = themes[index % themes.length];

        Label idLbl = new Label(id);
        idLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-weight: bold; -fx-font-size: 14.5px; -fx-text-fill: " + theme[2] + ";");

        Label sumLbl = new Label(summary);
        sumLbl.setWrapText(true);
        sumLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        VBox left = new VBox(3, idLbl, sumLbl);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label timeLbl = new Label(timestamp);
        timeLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        Label amtLbl = new Label(amount);
        amtLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 15px;" +
                "-fx-text-fill: " + theme[2] + ";" +
                "-fx-background-color: " + theme[3] + ";" +
                "-fx-padding: 6 14;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 10;"
        );

        HBox row = new HBox(14, left, timeLbl, amtLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(13, 16, 13, 16));

        String base = "-fx-background-color: " + theme[0] + "; -fx-background-radius: 14; -fx-border-color: " + theme[1] + "; -fx-border-width: 1.4; -fx-border-radius: 14; -fx-cursor: hand;";
        String hoverChampagne = "-fx-background-color: #f7efe0; -fx-background-radius: 14; -fx-border-color: " + LIGHT_GOLD + "; -fx-border-width: 1.8; -fx-border-radius: 14; -fx-cursor: hand;";
        row.setStyle(base);
        row.setOnMouseEntered(e -> row.setStyle(hoverChampagne));
        row.setOnMouseExited(e -> row.setStyle(base));
        return row;
    }

    private VBox emptyStateBox(String icon, String title, String subtitle, String bg, String border, String titleColor) {
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size: 30px;");
        Label t = new Label(title);
        t.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + titleColor + ";");
        Label s = new Label(subtitle);
        s.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        VBox box = new VBox(6, ic, t, s);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(32, 20, 32, 20));
        box.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + border + ";" +
                "-fx-border-style: dashed;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        return box;
    }

    private String panelCardStyle(String bg, String borderColor, double borderWidth) {
        return "-fx-background-color: " + bg + ";" +
               "-fx-background-radius: 20;" +
               "-fx-border-color: " + borderColor + ";" +
               "-fx-border-width: " + borderWidth + ";" +
               "-fx-border-radius: 20;";
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(17, 61, 45, 0.10));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.28));
        return shadow;
    }

    private DropShadow hoverGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(214, 188, 133, 0.45));
        return shadow;
    }

    public static void main(String[] args) {
        launch(args);
    }

    private record ActivityEntry(String type, String detail, String timestamp) { }
    private record LiveOrder(String id, String summary, double amount, String timestamp) { }
}