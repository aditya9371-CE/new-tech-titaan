package com.example.View.Admin;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

public class Admin extends Application {

    private final BorderPane root = new BorderPane();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    // Luxury Organic Golden-Sage + Light Gold Design System
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String SIDEBAR_TOP = "#113d2d";
    private static final String SIDEBAR_BOT = "#19523c";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String CHAMPAGNE_TEXT = "#f9eccd";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String FOREST_DARK = "#103828";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#4e665a";

    private Button selectedButton;

    private VBox productsCard;
    private VBox customersCard;
    private VBox ordersCard;
    private VBox revenueCard;
    private VBox summarySection;

    private Label totalProductsValue;
    private Label totalCustomersValue;
    private Label totalOrdersValue;
    private Label totalRevenueValue;
    private Label syncStatusLabel;
    private VBox activityBox;

    @Override
    public void start(Stage stage) {
        root.setLeft(createSidebar(stage));
        root.setCenter(createDashboard());
        root.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        Scene scene = new Scene(root, 1280, 800);

        stage.setTitle("My Dairy Farm — Admin Dashboard");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private VBox createSidebar(Stage stage) {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(24, 16, 20, 16));
        sidebar.setPrefWidth(265);
        sidebar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + SIDEBAR_TOP + ", " + SIDEBAR_BOT + ");" +
                "-fx-border-color: transparent " + LIGHT_GOLD + " transparent transparent;" +
                "-fx-border-width: 0 1.8 0 0;" +
                "-fx-font-family: " + FONT_FAMILY + ";"
        );

        Label logoBadge = new Label("🐄");
        logoBadge.setAlignment(Pos.CENTER);
        logoBadge.setPrefSize(46, 46);
        logoBadge.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-background-color: rgba(227, 203, 152, 0.20);" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 13;" +
                "-fx-background-radius: 13;"
        );

        Label logo = new Label("MY DAIRY FARM");
        logo.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        String sessionEmail = AuthController.Session.getEmail();
        String adminSub = (sessionEmail != null && !sessionEmail.isBlank())
                ? "ADMIN • " + sessionEmail
                : "ADMIN PANEL";

        Label adminLabel = new Label(adminSub);
        adminLabel.setWrapText(true);
        adminLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + CHAMPAGNE_TEXT + ";");

        HBox logoBox = new HBox(12, logoBadge, new VBox(2, logo, adminLabel));
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(0, 0, 8, 2));

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: linear-gradient(to right, rgba(227,203,152,0.65), rgba(227,203,152,0.08));");

        Label menuHeading = new Label("ADMIN MENU");
        menuHeading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: rgba(249, 236, 205, 0.75); -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 8 0 2 10; -fx-letter-spacing: 1px;");

        Button dashboard = createNavButton("▦", "Dashboard");
        Button products = createNavButton("📦", "Manage Products");
        Button customers = createNavButton("👥", "Manage Customers");
        Button orders = createNavButton("🛒", "Manage Orders");
        Button payments = createNavButton("💳", "Manage Payments");
        Button reports = createNavButton("📊", "Reports");
        Button profile = createNavButton("👤", "Admin Profile");

        dashboard.setOnAction(e -> {
            setActive(dashboard);
            root.setCenter(createDashboard());
        });

        products.setOnAction(e -> {
            setActive(products);
            root.setCenter(new ManageProducts().getContent());
        });

        customers.setOnAction(e -> {
            setActive(customers);
            root.setCenter(new ManageCustomers().getContent());
        });

        orders.setOnAction(e -> {
            setActive(orders);
            root.setCenter(new ManageOrders().getContent());
        });

        payments.setOnAction(e -> {
            setActive(payments);
            root.setCenter(new ManagePayments().getContent());
        });

        reports.setOnAction(e -> {
            setActive(reports);
            root.setCenter(new Reports().getContent());
        });

        profile.setOnAction(e -> {
            setActive(profile);
            root.setCenter(new AdminProfile().getContent());
        });

        Button logout = createNavButton("⎋", "Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setMinHeight(46);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(10, 16, 10, 16));
        String logoutBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, rgba(185, 52, 42, 0.42), rgba(140, 34, 28, 0.48));" +
                "-fx-text-fill: #fff1ef;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String logoutHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #c0392b, #96281b);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String logoutPress =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #7b241c;" +
                "-fx-text-fill: #f9eccd;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";

        logout.setStyle(logoutBase);
        logout.setOnMouseEntered(e -> logout.setStyle(logoutHover));
        logout.setOnMouseExited(e -> logout.setStyle(logoutBase));
        logout.setOnMousePressed(e -> logout.setStyle(logoutPress));
        logout.setOnMouseReleased(e -> logout.setStyle(logout.isHover() ? logoutHover : logoutBase));

        logout.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Logout");
            alert.setHeaderText("Are you sure you want to logout?");
            alert.setContentText("Click OK to logout.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    AuthController.Session.clear();
                    stage.close();
                }
            });
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                logoBox,
                divider,
                menuHeading,
                dashboard,
                products,
                customers,
                orders,
                payments,
                reports,
                profile,
                spacer,
                logout
        );

        setActive(dashboard);
        return sidebar;
    }

    private String navIdleStyle() {
        return "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: transparent; -fx-text-fill: #e3f2ea; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-cursor: hand;";
    }

    private String navHoverStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: rgba(227, 203, 152, 0.14);" +
               "-fx-text-fill: " + CHAMPAGNE_TEXT + ";" +
               "-fx-font-size: 14.5px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 12;" +
               "-fx-border-color: rgba(227, 203, 152, 0.35);" +
               "-fx-border-radius: 12;" +
               "-fx-cursor: hand;";
    }

    private String navActiveStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: linear-gradient(to right, rgba(237, 216, 170, 0.28), rgba(227, 203, 152, 0.12));" +
               "-fx-text-fill: " + CHAMPAGNE_TEXT + ";" +
               "-fx-font-size: 14.5px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 12;" +
               "-fx-border-color: " + LIGHT_GOLD + ";" +
               "-fx-border-width: 1.4;" +
               "-fx-border-radius: 12;" +
               "-fx-cursor: hand;";
    }

    private Button createNavButton(String icon, String text) {
        Button button = new Button(icon + "    " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(45);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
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
        button.setOnMousePressed(e -> button.setStyle(navActiveStyle()));
        return button;
    }

    private void setActive(Button button) {
        if (selectedButton != null) {
            selectedButton.setStyle(navIdleStyle());
        }
        selectedButton = button;
        selectedButton.setStyle(navActiveStyle());
    }

    private ScrollPane createDashboard() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 32, 36, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // 1. Soft Colorful Golden-Sage Hero Header
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  ADMIN CONTROL CENTER");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fff6df;" +
                "-fx-text-fill: #7d5514;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label heading = new Label("Admin Dashboard");
        heading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        String adminName = AuthController.Session.getName();
        String welcomeText = (adminName != null && !adminName.isBlank())
                ? "Welcome back, " + adminName + "! Live Firestore overview."
                : "Welcome back, Admin! Live Firestore overview.";

        Label welcome = new Label(welcomeText);
        welcome.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        syncStatusLabel = new Label("●  Syncing metrics from Firestore...");
        syncStatusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #145038;");

        VBox titleBox = new VBox(5, eyebrow, heading, welcome, syncStatusLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻   Refresh");
        String refBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0e5939, #198759);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 24;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String refHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #14734b, #21a66f);" +
                "-fx-text-fill: #fdf4dc;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 24;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.9;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String refPress =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f5e2b5, #e6c680);" +
                "-fx-text-fill: " + FOREST_DARK + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 24;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        refreshBtn.setStyle(refBase);
        refreshBtn.setEffect(softShadow());
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle(refHover));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle(refBase));
        refreshBtn.setOnMousePressed(e -> refreshBtn.setStyle(refPress));
        refreshBtn.setOnMouseReleased(e -> refreshBtn.setStyle(refreshBtn.isHover() ? refHover : refBase));
        refreshBtn.setOnAction(e -> loadDashboardMetrics());

        HBox topHeader = new HBox(18, titleBox, spacer, refreshBtn);
        topHeader.setAlignment(Pos.CENTER_LEFT);
        topHeader.setPadding(new Insets(26, 32, 26, 32));
        topHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #c4e6d5, #e3f3ea, #f5e6c4);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        topHeader.setEffect(softGoldShadow());

        // 2. Vibrant Colorful KPI Summary Cards
        totalProductsValue = new Label("0");
        totalCustomersValue = new Label("0");
        totalOrdersValue = new Label("0");
        totalRevenueValue = new Label("₹0");

        productsCard = createCard("📦", "Total Products", totalProductsValue,
                "linear-gradient(to bottom right, #d2f3e3, #a9e5c9)", "#0b6b45", "#f2fcf7");
        customersCard = createCard("👥", "Total Customers", totalCustomersValue,
                "linear-gradient(to bottom right, #d8ecff, #b3d8fc)", "#15589c", "#f3f9ff");
        ordersCard = createCard("🛒", "Total Orders", totalOrdersValue,
                "linear-gradient(to bottom right, #ffefc2, #f8d688)", "#945a07", "#fffbf0");
        revenueCard = createCard("₹", "Total Revenue", totalRevenueValue,
                "linear-gradient(to bottom right, #eadcff, #d1b8fc)", "#5e2599", "#f8f4ff");

        HBox cards = new HBox(20, productsCard, customersCard, ordersCard, revenueCard);

        // 3. Soft Luxury Live Firestore Summary Panel (No dark header)
        summarySection = new VBox(0);
        summarySection.setStyle(panelStyle(false));
        summarySection.setEffect(softGoldShadow());

        Label sumIcon = new Label("✦");
        sumIcon.setAlignment(Pos.CENTER);
        sumIcon.setPrefSize(42, 42);
        sumIcon.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-color: #fff6df;" +
                "-fx-text-fill: #8f5d11;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        Label activityHeading = new Label("Live Firestore Summary");
        activityHeading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label activitySub = new Label("Real-time catalog, customer, order & payment counts");
        activitySub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox summaryHeader = new HBox(14, sumIcon, new VBox(2, activityHeading, activitySub));
        summaryHeader.setAlignment(Pos.CENTER_LEFT);
        summaryHeader.setPadding(new Insets(18, 24, 18, 24));
        summaryHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #d7ede2, #eef6f1, #f7ebd0);" +
                "-fx-background-radius: 20 20 0 0;" +
                "-fx-border-color: transparent transparent " + LIGHT_GOLD + " transparent;" +
                "-fx-border-width: 0 0 1.5 0;"
        );

        activityBox = new VBox(12);
        activityBox.setPadding(new Insets(22, 24, 24, 24));
        activityBox.getChildren().add(summaryStrip("⏳", "Loading latest records...", "linear-gradient(to right, #eef7f2, #fbf8ef)", "#0b6b45", false));

        summarySection.getChildren().addAll(summaryHeader, activityBox);

        page.getChildren().addAll(topHeader, cards, summarySection);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        loadDashboardMetrics();
        return scrollPane;
    }

    private String panelStyle(boolean activeData) {
        return activeData
                ? "-fx-background-color: linear-gradient(to bottom right, #fffdf7, #f4faf6, #fdf5e4);" +
                  "-fx-background-radius: 22;" +
                  "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                  "-fx-border-width: 2.2;" +
                  "-fx-border-radius: 22;"
                : "-fx-background-color: #fffdf8;" +
                  "-fx-background-radius: 22;" +
                  "-fx-border-color: " + LIGHT_GOLD + ";" +
                  "-fx-border-width: 1.6;" +
                  "-fx-border-radius: 22;";
    }

    private record DashboardMetrics(
            int productsCount,
            int customersCount,
            int ordersCount,
            double revenueSum,
            int paidPaymentsCount
    ) {}

    private void loadDashboardMetrics() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing metrics from Firestore...");
        }

        Task<DashboardMetrics> task = new Task<>() {
            @Override
            protected DashboardMetrics call() {
                JSONArray products = firestoreService.listDocuments("products");
                JSONArray users = firestoreService.fetchUsers();
                JSONArray orders = firestoreService.fetchOrders();
                JSONArray payments = firestoreService.fetchPayments();

                int prodCount = products != null ? products.length() : 0;

                int custCount = 0;
                if (users != null) {
                    for (int i = 0; i < users.length(); i++) {
                        JSONObject doc = users.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject f = doc.optJSONObject("fields");
                        String role = FirestoreProductService.getStr(f, "role").trim().toLowerCase();
                        if (role.isEmpty() || "customer".equals(role)) {
                            custCount++;
                        }
                    }
                }

                int ordCount = orders != null ? orders.length() : 0;

                double revenue = 0.0;
                int paidCount = 0;
                if (payments != null) {
                    for (int i = 0; i < payments.length(); i++) {
                        JSONObject doc = payments.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject f = doc.optJSONObject("fields");
                        if (f == null) continue;
                        String status = FirestoreProductService.getStr(f, "status");
                        if ("Paid".equalsIgnoreCase(status) || "Success".equalsIgnoreCase(status)) {
                            revenue += FirestoreProductService.getNum(f, "amount");
                            paidCount++;
                        }
                    }
                }

                if (revenue == 0.0 && orders != null) {
                    for (int i = 0; i < orders.length(); i++) {
                        JSONObject doc = orders.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject f = doc.optJSONObject("fields");
                        if (f == null) continue;
                        String payStatus = FirestoreProductService.getStr(f, "paymentStatus");
                        if ("Paid".equalsIgnoreCase(payStatus)) {
                            revenue += FirestoreProductService.getNum(f, "totalAmount");
                        }
                    }
                }

                return new DashboardMetrics(prodCount, custCount, ordCount, revenue, paidCount);
            }
        };

        task.setOnSucceeded(e -> {
            DashboardMetrics m = task.getValue();
            if (m == null) return;

            totalProductsValue.setText(String.format("%,d", m.productsCount()));
            totalCustomersValue.setText(String.format("%,d", m.customersCount()));
            totalOrdersValue.setText(String.format("%,d", m.ordersCount()));
            totalRevenueValue.setText("₹" + formatMoney(m.revenueSum()));

            applyCardDataEffect(productsCard, m.productsCount() > 0);
            applyCardDataEffect(customersCard, m.customersCount() > 0);
            applyCardDataEffect(ordersCard, m.ordersCount() > 0);
            applyCardDataEffect(revenueCard, m.revenueSum() > 0 || m.paidPaymentsCount() > 0);

            boolean hasAnyData = (m.productsCount() + m.customersCount() + m.ordersCount() + m.paidPaymentsCount()) > 0;
            if (summarySection != null) {
                summarySection.setStyle(panelStyle(hasAnyData));
                summarySection.setEffect(hasAnyData ? hoverGoldShadow() : softGoldShadow());
            }

            syncStatusLabel.setText("●  Live Firestore sync complete.");

            activityBox.getChildren().setAll(
                    summaryStrip("📦", "Products in catalog: " + m.productsCount(), "linear-gradient(to right, #d7f5e6, #effcf5)", "#0b6b45", m.productsCount() > 0),
                    summaryStrip("👥", "Registered customers: " + m.customersCount(), "linear-gradient(to right, #dceeff, #f2f8ff)", "#15589c", m.customersCount() > 0),
                    summaryStrip("🛒", "Total orders placed: " + m.ordersCount(), "linear-gradient(to right, #fff1c9, #fffaf0)", "#945a07", m.ordersCount() > 0),
                    summaryStrip("💳", "Paid transactions: " + m.paidPaymentsCount() + " (₹" + formatMoney(m.revenueSum()) + ")", "linear-gradient(to right, #fce6f1, #fff6fa)", "#9e2a63", m.paidPaymentsCount() > 0 || m.revenueSum() > 0)
            );
        });

        task.setOnFailed(e -> {
            syncStatusLabel.setText("●  Could not reach Firestore (showing 0).");
            activityBox.getChildren().setAll(
                    summaryStrip("⚠", "Firestore sync failed. Check network or API rules.", "linear-gradient(to right, #fde8e6, #fff7f6)", "#b82920", false)
            );
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void applyCardDataEffect(VBox card, boolean hasData) {
        if (card == null || card.getUserData() == null) return;
        String baseGradient = (String) card.getUserData();
        String borderColor = hasData ? LIGHT_GOLD_GLOW : LIGHT_GOLD;
        double borderWidth = hasData ? 2.2 : 1.5;

        card.setStyle(
                "-fx-background-color: " + baseGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: " + borderWidth + ";" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;"
        );
        card.setEffect(hasData ? hoverGoldShadow() : softShadow());
    }

    private HBox summaryStrip(String icon, String text, String bg, String accentColor, boolean highlight) {
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size: 16px;");

        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Label tag = new Label(highlight ? "ACTIVE" : "LIVE");
        tag.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: rgba(255,255,255,0.75);" +
                "-fx-padding: 3 10;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        HBox row = new HBox(12, ic, lbl, gap, tag);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 13;" +
                "-fx-border-color: " + (highlight ? LIGHT_GOLD_GLOW : LIGHT_GOLD) + ";" +
                "-fx-border-width: " + (highlight ? "1.8" : "1.2") + ";" +
                "-fx-border-radius: 13;"
        );
        return row;
    }

    private String formatMoney(double val) {
        return (val == (long) val) ? String.format("%,d", (long) val) : String.format("%,.2f", val);
    }

    private VBox createCard(String icon, String title, Label valueLabel,
                            String gradientBg, String accentColor, String iconBg) {
        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(44, 44);
        iconLbl.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 13;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 13;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox topRow = new HBox(12, iconLbl, titleLabel);
        topRow.setAlignment(Pos.CENTER_LEFT);

        valueLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        VBox card = new VBox(14, topRow, valueLabel);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setPrefWidth(250);
        card.setMinHeight(140);
        card.setUserData(gradientBg);

        String base =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";
        String tap =
                "-fx-background-color: linear-gradient(to bottom right, #f7efe0, #efe2c6);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #d6bc85;" +
                "-fx-border-width: 2.3;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";

        card.setStyle(base);
        card.setEffect(softShadow());
        card.setOnMouseEntered(e -> {
            card.setStyle(hover);
            card.setEffect(hoverGoldShadow());
            card.setTranslateY(-3);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(base);
            card.setEffect(softShadow());
            card.setTranslateY(0);
        });
        card.setOnMousePressed(e -> {
            card.setStyle(tap);
            card.setTranslateY(0);
        });
        card.setOnMouseReleased(e -> {
            if (card.isHover()) {
                card.setStyle(hover);
                card.setTranslateY(-3);
            } else {
                card.setStyle(base);
            }
        });

        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(16, 56, 40, 0.12));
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
}