package com.example.View.Farmer;

import com.example.Controller.AuthController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MyOrder {

    // Kept original page background + Luxury Organic Light Gold & Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String BG = "#F3F8F5";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String GREEN = "#087F55";
    private static final String TEXT = "#163327";
    private static final String TEXT_MUTED = "#4e665a";

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private static final ObservableList<Order> orders =
            FXCollections.observableArrayList();

    private static final Map<String, String> PENDING_STATUS_UPDATES =
            new ConcurrentHashMap<>();

    public static void updateOrderStatus(String orderId, String newStatus) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) return;
        PENDING_STATUS_UPDATES.put(orderId, newStatus);
        for (Order order : orders) {
            if (orderId.equalsIgnoreCase(order.id)) {
                order.status = mapOrderStatus(newStatus);
                if ("Confirmed".equalsIgnoreCase(newStatus) || "Paid".equalsIgnoreCase(newStatus)) {
                    order.payment = "Paid";
                }
                break;
            }
        }
    }

    private VBox orderList;
    private VBox notificationBanner;
    private Label syncStatusLabel;
    private TextField searchField;
    private ComboBox<String> statusFilter;

    private Label totalValue;
    private Label newValue;
    private Label processingValue;
    private Label readyValue;
    private Label deliveredValue;

    public ScrollPane getContent() {

        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: " + BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        VBox main = new VBox(22);
        main.setPadding(new Insets(28, 32, 34, 32));
        main.setFillWidth(true);
        main.setStyle("-fx-background-color: transparent; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. PREMIUM COLORFUL HEADER BOX =====
        Label icon = new Label("🛒");
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(60, 60);
        icon.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-background-color: linear-gradient(to bottom right, #fff8e6, #f5e3b8);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );

        Label eyebrow = new Label("✦  MY DAIRY FARM  •  ORDER MANAGEMENT");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f6e4bc;" +
                "-fx-text-fill: #7d5514;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("My Orders");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label subtitle = new Label("Live customer orders, payment confirmations, and deliveries from Firestore.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        syncStatusLabel = new Label("●  Loading orders from Firestore...");
        syncStatusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #145038;");

        VBox titleBox = new VBox(5, eyebrow, title, subtitle, syncStatusLabel);

        Button refreshBtn = new Button("↻   Refresh");
        applyInteractiveButton(
                refreshBtn,
                "linear-gradient(to right, #0e5939, #198759)", "#ffffff",
                "linear-gradient(to right, #14734b, #21a66f)", "#fdf4dc",
                "linear-gradient(to right, #0a422a, #126643)", LIGHT_GOLD
        );
        refreshBtn.setOnAction(e -> syncFromFirestore());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(18, icon, titleBox, headerSpacer, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(24, 28, 24, 28));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #c3e6d4, #dcf0e5, #f4e6c6);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 20;"
        );
        header.setEffect(softGoldShadow());

        // ===== 2. COLORFUL NOTIFICATION BANNER =====
        notificationBanner = new VBox(10);
        notificationBanner.setPadding(new Insets(18, 22, 18, 22));
        notificationBanner.setStyle(
                "-fx-background-color: linear-gradient(to right, #e2f6ec, #f2fbf6, #fdf5e2);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 18;"
        );
        notificationBanner.setEffect(softShadow());

        Label notifTitle = new Label("🔔  Order Notifications");
        notifTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");
        notificationBanner.getChildren().add(notifTitle);

        // ===== 3. COLORFUL SUMMARY CARDS =====
        totalValue = new Label("0");
        newValue = new Label("0");
        processingValue = new Label("0");
        readyValue = new Label("0");
        deliveredValue = new Label("0");

        HBox summary = new HBox(16,
                summaryCard("📦", "TOTAL ORDERS", totalValue,
                        "linear-gradient(to bottom right, #ffffff, #e3f5ec)", "#0b6e47", "#cef0df"),
                summaryCard("⏳", "NEW / PENDING", newValue,
                        "linear-gradient(to bottom right, #ffffff, #fff3d6)", "#b86b08", "#fce5b3"),
                summaryCard("⚙", "PROCESSING", processingValue,
                        "linear-gradient(to bottom right, #ffffff, #e6f1ff)", "#175ba3", "#cfe4fd"),
                summaryCard("🎁", "READY", readyValue,
                        "linear-gradient(to bottom right, #ffffff, #f2e8ff)", "#652ca3", "#e2d1fc"),
                summaryCard("✓", "DELIVERED", deliveredValue,
                        "linear-gradient(to bottom right, #ffffff, #def7eb)", "#0a7549", "#c2f0da")
        );

        // ===== 4. SEARCH AND FILTER =====
        searchField = new TextField();
        searchField.setPromptText("🔍  Search Order ID, Customer Name, or Product...");
        searchField.setPrefHeight(46);
        searchField.setStyle(inputStyle());

        statusFilter = new ComboBox<>(
                FXCollections.observableArrayList(
                        "All Orders", "New", "Processing",
                        "Ready", "Delivered", "Cancelled"
                )
        );
        statusFilter.setValue("All Orders");
        statusFilter.setPrefHeight(46);
        statusFilter.setPrefWidth(200);
        statusFilter.setStyle(inputStyle());

        Button resetButton = new Button("↺  Reset");
        resetButton.setPrefHeight(46);
        applyInteractiveButton(
                resetButton,
                "linear-gradient(to right, #f7e1b0, #edd08c)", "#5e3804",
                "linear-gradient(to right, #f2d38f, #e5be67)", "#3b2202",
                "linear-gradient(to right, #e5be67, #d6ab4d)", LIGHT_GOLD
        );
        resetButton.setOnAction(e -> {
            searchField.clear();
            statusFilter.setValue("All Orders");
        });

        HBox searchRow = new HBox(12, searchField, statusFilter, resetButton);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshOrders());
        statusFilter.valueProperty().addListener((obs, oldValue, newValue) -> refreshOrders());

        // ===== 5. CUSTOMER ORDERS PANEL =====
        Label listTitle = new Label("Customer Orders");
        listTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label listSubtitle = new Label("Review each Firestore order and update its status using the interactive action buttons.");
        listSubtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        VBox listHeading = new VBox(4, listTitle, listSubtitle);

        orderList = new VBox(18);

        VBox listPanel = new VBox(20, listHeading, goldDivider(), searchRow, orderList);
        listPanel.setPadding(new Insets(26, 28, 28, 28));
        listPanel.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ffffff, #f5fbf8, #fbf6ea);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        listPanel.setEffect(softGoldShadow());

        main.getChildren().addAll(header, notificationBanner, summary, listPanel);
        page.setCenter(main);

        refreshOrders();
        syncFromFirestore();

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(
                "-fx-background: " + BG + ";" +
                "-fx-background-color: " + BG + ";" +
                "-fx-border-color: transparent;"
        );

        return scrollPane;
    }

    private void syncFromFirestore() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing orders & notifications from Firestore...");
        }

        Task<SyncPayload> task = new Task<>() {
            @Override
            protected SyncPayload call() throws Exception {
                List<Order> remoteOrders = fetchOrders();
                List<NotificationItem> notifications = fetchNotifications();
                return new SyncPayload(remoteOrders, notifications);
            }
        };

        task.setOnSucceeded(e -> {
            SyncPayload payload = task.getValue();
            if (payload != null) {
                orders.setAll(payload.orders);
                applyPendingStatusUpdates();
                renderNotifications(payload.notifications);
                if (syncStatusLabel != null) {
                    syncStatusLabel.setText("●  Live Firestore: " + orders.size()
                            + " orders & " + payload.notifications.size() + " notifications.");
                }
            }
            refreshOrders();
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Sync error";
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Firestore sync failed: " + msg);
            }
            refreshOrders();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void applyPendingStatusUpdates() {
        for (Map.Entry<String, String> entry : PENDING_STATUS_UPDATES.entrySet()) {
            String orderId = entry.getKey();
            String mapped = mapOrderStatus(entry.getValue());
            for (Order order : orders) {
                if (orderId.equalsIgnoreCase(order.id)) {
                    order.status = mapped;
                    if ("Processing".equals(mapped) || "Paid".equalsIgnoreCase(entry.getValue())) {
                        order.payment = "Paid";
                    }
                }
            }
        }
    }

    private void renderNotifications(List<NotificationItem> notifications) {
        if (notificationBanner == null) return;
        notificationBanner.getChildren().clear();

        Label notifTitle = new Label("🔔  Farmer Notifications (" + notifications.size() + ")");
        notifTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");
        notificationBanner.getChildren().add(notifTitle);

        if (notifications.isEmpty()) {
            Label empty = new Label("No notifications in Firestore yet.");
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13.5px; -fx-font-weight: bold;");
            notificationBanner.getChildren().add(empty);
            return;
        }

        for (int i = 0; i < Math.min(notifications.size(), 6); i++) {
            NotificationItem item = notifications.get(i);
            boolean confirmed = "ORDER_CONFIRMED".equals(item.type);
            String prefix = confirmed ? "✅  " : "🛒  ";
            Label row = new Label(prefix + item.message);
            row.setWrapText(true);
            row.setMaxWidth(Double.MAX_VALUE);
            row.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-background-color: " + (confirmed ? "#ebfaf2" : "#fff8e8") + ";" +
                    "-fx-padding: 10 14;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + (confirmed ? "#a5e0c2" : "#f0d394") + ";" +
                    "-fx-border-radius: 10;" +
                    "-fx-text-fill: " + TEXT + ";" +
                    "-fx-font-size: 13.5px;" +
                    "-fx-font-weight: bold;"
            );
            notificationBanner.getChildren().add(row);
        }
    }

    private List<Order> fetchOrders() throws Exception {
        List<Order> result = new ArrayList<>();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/orders?pageSize=200&key=" + API_KEY))
                .GET();
        attachAuthHeader(builder);

        HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + resp.statusCode());
        }

        JSONObject root = new JSONObject(resp.body());
        JSONArray docs = root.optJSONArray("documents");
        if (docs == null) return result;

        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.optJSONObject(i);
            if (doc == null) continue;
            JSONObject f = doc.optJSONObject("fields");
            if (f == null) continue;

            String docName = doc.optString("name", "");
            String fallbackId = docName.contains("/")
                    ? docName.substring(docName.lastIndexOf('/') + 1)
                    : "ORD-" + i;

            String id = str(f, "orderId", fallbackId);
            String customer = str(f, "customerName", "Customer");
            double amount = num(f, "totalAmount");
            String payment = str(f, "paymentStatus", "Pending");
            String rawStatus = str(f, "orderStatus", "New");
            String status = mapOrderStatus(rawStatus);
            String address = str(f, "address", "Address not provided");
            String createdAt = formatDate(str(f, "createdAt", ""));

            ParsedItems parsed = parseItemsArray(f, str(f, "summary", ""), str(f, "quantitySummary", ""));

            result.add(new Order(
                    id,
                    customer,
                    parsed.products,
                    parsed.quantity,
                    amount,
                    payment,
                    status,
                    address,
                    createdAt
            ));
        }
        return result;
    }

    private ParsedItems parseItemsArray(JSONObject fields, String fallbackSummary, String fallbackQty) {
        JSONObject itemsField = fields.optJSONObject("items");
        JSONObject arrayValue = itemsField == null ? null : itemsField.optJSONObject("arrayValue");
        JSONArray values = arrayValue == null ? null : arrayValue.optJSONArray("values");

        if (values == null || values.isEmpty()) {
            String prod = fallbackSummary.isBlank() ? "—" : fallbackSummary.replaceAll(",\\s*$", "");
            String qty = fallbackQty.isBlank() ? "—" : fallbackQty;
            return new ParsedItems(prod, qty);
        }

        List<String> names = new ArrayList<>();
        List<String> qtys = new ArrayList<>();

        for (int i = 0; i < values.length(); i++) {
            JSONObject entry = values.optJSONObject(i);
            JSONObject mapVal = entry == null ? null : entry.optJSONObject("mapValue");
            JSONObject itemFields = mapVal == null ? null : mapVal.optJSONObject("fields");
            if (itemFields == null) continue;

            String name = str(itemFields, "name", "Item");
            long qty = (long) num(itemFields, "quantity");
            String pack = str(itemFields, "pack", "");

            names.add(name);
            qtys.add(qty + (pack.isBlank() ? "" : " (" + pack + ")"));
        }

        String prodText = names.isEmpty() ? fallbackSummary : String.join(", ", names);
        String qtyText = qtys.isEmpty() ? fallbackQty : String.join(" + ", qtys);
        return new ParsedItems(prodText, qtyText);
    }

    private List<NotificationItem> fetchNotifications() throws Exception {
        List<NotificationItem> result = new ArrayList<>();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/notifications?pageSize=200&key=" + API_KEY))
                .GET();
        attachAuthHeader(builder);

        HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            return result;
        }

        JSONObject root = new JSONObject(resp.body());
        JSONArray docs = root.optJSONArray("documents");
        if (docs == null) return result;

        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.optJSONObject(i);
            if (doc == null) continue;
            JSONObject f = doc.optJSONObject("fields");
            if (f == null) continue;

            String role = str(f, "targetRole", "FARMER");
            if (!"FARMER".equalsIgnoreCase(role)) continue;

            String type = str(f, "type", "ORDER");
            String msg = str(f, "message", "Order update");
            result.add(new NotificationItem(type, msg));
        }
        return result;
    }

    private void updateOrderStatusInFirestore(String orderId, String newStatus) {
        Thread t = new Thread(() -> {
            try {
                JSONObject fields = new JSONObject()
                        .put("orderStatus", new JSONObject().put("stringValue", newStatus.toUpperCase()))
                        .put("updatedAt", new JSONObject().put("stringValue", Instant.now().toString()));

                String uid = AuthController.Session.getUid();
                String email = AuthController.Session.getEmail();
                if (uid != null && !uid.isBlank()) {
                    fields.put("updatedByUid", new JSONObject().put("stringValue", uid));
                }
                if (email != null && !email.isBlank()) {
                    fields.put("updatedByEmail", new JSONObject().put("stringValue", email));
                }

                JSONObject body = new JSONObject().put("fields", fields);
                String encodedId = URLEncoder.encode(orderId, StandardCharsets.UTF_8);

                HttpRequest.Builder builder = HttpRequest.newBuilder()
                        .uri(URI.create(FIRESTORE_BASE + "/orders/" + encodedId + "?key=" + API_KEY))
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));
                attachAuthHeader(builder);

                HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    PENDING_STATUS_UPDATES.remove(orderId);
                }
            } catch (Exception ignored) {
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private static void attachAuthHeader(HttpRequest.Builder builder) {
        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }
    }

    private static String mapOrderStatus(String raw) {
        if (raw == null) return "New";
        return switch (raw.trim().toUpperCase()) {
            case "PENDING_PAYMENT", "NEW", "PENDING" -> "New";
            case "CONFIRMED", "PROCESSING", "PAID" -> "Processing";
            case "READY" -> "Ready";
            case "DELIVERED" -> "Delivered";
            case "CANCELLED", "REJECTED" -> "Cancelled";
            default -> raw;
        };
    }

    private static String formatDate(String iso) {
        if (iso == null || iso.isBlank()) {
            return LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        }
        try {
            Instant instant = Instant.parse(iso);
            return instant.atZone(ZoneId.systemDefault())
                    .toLocalDate()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        } catch (Exception ignored) {
            try {
                Instant instant = OffsetDateTime.parse(iso).toInstant();
                return instant.atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
            } catch (Exception ignored2) {
                return iso;
            }
        }
    }

    private static String str(JSONObject f, String key, String def) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return def;
        String val = o.optString("stringValue", "");
        return val.isBlank() ? def : val;
    }

    private static double num(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return 0.0;
        if (o.has("doubleValue")) return o.optDouble("doubleValue", 0.0);
        if (o.has("integerValue")) return o.optLong("integerValue", 0L);
        return 0.0;
    }

    // ===== PREMIUM COLORFUL SUMMARY CARDS (NORMAL LIGHT GOLD BORDER) =====
    private VBox summaryCard(String icon, String heading, Label value,
                             String cardGradient, String accentColor, String iconBg) {
        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(38, 38);
        iconLbl.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 11;"
        );

        Label title = new Label(heading);
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox top = new HBox(10, iconLbl, title);
        top.setAlignment(Pos.CENTER_LEFT);

        value.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        VBox card = new VBox(10, top, value);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setMinWidth(135);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(112);

        String base =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 18;" +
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

        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // REFRESH ORDERS AND COUNTS
    private void refreshOrders() {
        orderList.getChildren().clear();

        totalValue.setText(String.valueOf(orders.size()));
        newValue.setText(String.valueOf(count("New")));
        processingValue.setText(String.valueOf(count("Processing")));
        readyValue.setText(String.valueOf(count("Ready")));
        deliveredValue.setText(String.valueOf(count("Delivered")));

        String query = searchField.getText() == null
                ? "" : searchField.getText().trim().toLowerCase();

        String selectedStatus = statusFilter.getValue();
        int shown = 0;

        for (Order order : orders) {
            boolean matchesSearch =
                    order.id.toLowerCase().contains(query)
                    || order.customer.toLowerCase().contains(query)
                    || order.products.toLowerCase().contains(query);

            boolean matchesStatus =
                    selectedStatus == null
                    || selectedStatus.equals("All Orders")
                    || order.status.equals(selectedStatus);

            if (matchesSearch && matchesStatus) {
                orderList.getChildren().add(createOrderCard(order));
                shown++;
            }
        }

        if (shown == 0) {
            Label empty = new Label("No Firestore orders found yet.");
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
            empty.setPadding(new Insets(25));
            orderList.getChildren().add(empty);
        }
    }

    private long count(String status) {
        return orders.stream().filter(order -> order.status.equals(status)).count();
    }

    // ===== STATUS-COLORED PREMIUM ORDER CARD =====
    private VBox createOrderCard(Order order) {
        String cardBg;
        String leftAccent;
        switch (order.status) {
            case "New" -> {
                cardBg = "linear-gradient(to bottom right, #fffaf0, #fff3d6)";
                leftAccent = "#d98218";
            }
            case "Processing" -> {
                cardBg = "linear-gradient(to bottom right, #f5f9ff, #e6f1ff)";
                leftAccent = "#1b64b0";
            }
            case "Ready" -> {
                cardBg = "linear-gradient(to bottom right, #faf6ff, #efe5ff)";
                leftAccent = "#6d2eb0";
            }
            case "Delivered" -> {
                cardBg = "linear-gradient(to bottom right, #f3fcf7, #e2f7ec)";
                leftAccent = "#0c7a4c";
            }
            case "Cancelled" -> {
                cardBg = "linear-gradient(to bottom right, #fff6f6, #fde8e8)";
                leftAccent = "#c22b23";
            }
            default -> {
                cardBg = "#ffffff";
                leftAccent = GREEN;
            }
        }

        Label orderId = new Label("ORDER ID  #" + order.id);
        orderId.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17.5px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label date = new Label("📅  Order Date: " + order.date);
        date.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        Label status = badge(order.status);
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        HBox top = new HBox(12, orderId, topSpacer, status);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox customerBox = new VBox(6, smallHeading("CUSTOMER"), largeText(order.customer));
        Label productsLbl = largeText(order.products);
        productsLbl.setWrapText(true);
        VBox productBox = new VBox(6, smallHeading("PRODUCTS"), productsLbl);
        VBox qtyBox = new VBox(6, smallHeading("QUANTITY"), largeText(order.quantity));

        Label amount = new Label("₹ " + String.format("%.2f", order.amount));
        amount.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + leftAccent + ";");
        VBox amountBox = new VBox(6, smallHeading("TOTAL AMOUNT"), amount);
        VBox paymentBox = new VBox(6, smallHeading("PAYMENT"), badge(order.payment));

        GridPane information = new GridPane();
        information.setHgap(24);
        information.setVgap(14);

        information.add(customerBox, 0, 0);
        information.add(productBox, 1, 0);
        information.add(qtyBox, 2, 0);
        information.add(amountBox, 3, 0);
        information.add(paymentBox, 4, 0);

        information.getColumnConstraints().addAll(
                growColumn(), growColumn(), growColumn(), growColumn(), growColumn()
        );

        // ===== INTERACTIVE ACTION BUTTONS WITH TAP EFFECTS =====
        Button viewDetails = new Button("👁  View Order Details");
        Button accept = new Button("✓  Accept Order");
        Button reject = new Button("✕  Reject Order");
        Button ready = new Button("📦  Mark Ready");
        Button delivered = new Button("✓  Mark Delivered");

        applyInteractiveButton(
                viewDetails,
                "linear-gradient(to right, #e3f0ff, #cde3fc)", "#10457d",
                "linear-gradient(to right, #cde3fc, #b0d2fa)", "#092e57",
                "linear-gradient(to right, #1b64b0, #134a85)", LIGHT_GOLD
        );
        applyInteractiveButton(
                accept,
                "linear-gradient(to right, #0e6b44, #179460)", "#ffffff",
                "linear-gradient(to right, #138555, #1eb376)", "#fdf4dc",
                "linear-gradient(to right, #094a2f, #0f6b45)", LIGHT_GOLD
        );
        applyInteractiveButton(
                reject,
                "linear-gradient(to right, #fde4e2, #fac9c5)", "#a61f17",
                "linear-gradient(to right, #fac9c5, #f5a6a0)", "#7a120c",
                "linear-gradient(to right, #c22b23, #961b14)", LIGHT_GOLD
        );
        applyInteractiveButton(
                ready,
                "linear-gradient(to right, #692ea8, #8c47d6)", "#ffffff",
                "linear-gradient(to right, #7d3cc4, #a05ee6)", "#fdf4dc",
                "linear-gradient(to right, #4f1e82, #692ea8)", LIGHT_GOLD
        );
        applyInteractiveButton(
                delivered,
                "linear-gradient(to right, #c47d12, #e09a2b)", "#ffffff",
                "linear-gradient(to right, #d98e1a, #f0ad3e)", "#ffffff",
                "linear-gradient(to right, #965d08, #b8730d)", LIGHT_GOLD
        );

        viewDetails.setOnAction(e -> showDetails(order));

        accept.setDisable(!order.status.equals("New"));
        reject.setDisable(order.status.equals("Delivered") || order.status.equals("Cancelled"));
        ready.setDisable(!order.status.equals("Processing"));
        delivered.setDisable(!order.status.equals("Ready"));

        accept.setOnAction(e -> {
            order.status = "Processing";
            PENDING_STATUS_UPDATES.put(order.id, "Processing");
            updateOrderStatusInFirestore(order.id, "Processing");
            refreshOrders();
        });

        reject.setOnAction(e -> rejectOrder(order));

        ready.setOnAction(e -> {
            order.status = "Ready";
            PENDING_STATUS_UPDATES.put(order.id, "Ready");
            updateOrderStatusInFirestore(order.id, "Ready");
            refreshOrders();
        });

        delivered.setOnAction(e -> {
            order.status = "Delivered";
            PENDING_STATUS_UPDATES.put(order.id, "Delivered");
            updateOrderStatusInFirestore(order.id, "Delivered");
            refreshOrders();
        });

        HBox actions = new HBox(12, viewDetails, accept, reject, ready, delivered);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(6, 0, 0, 0));

        VBox card = new VBox(15, top, date, goldDivider(), information, actions);
        card.setPadding(new Insets(22, 26, 22, 26));
        card.setMaxWidth(Double.MAX_VALUE);

        String baseCard =
                "-fx-background-color: " + cardBg + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;";
        String hoverCard =
                "-fx-background-color: " + cardBg + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 18;";

        card.setStyle(baseCard);
        card.setEffect(softShadow());
        card.setOnMouseEntered(e -> {
            card.setStyle(hoverCard);
            card.setEffect(hoverGoldShadow());
        });
        card.setOnMouseExited(e -> {
            card.setStyle(baseCard);
            card.setEffect(softShadow());
        });

        return card;
    }

    // ===== INTERACTIVE BUTTON WITH HOVER + TAP/PRESS EFFECT =====
    private void applyInteractiveButton(Button btn,
                                        String baseBg, String baseText,
                                        String hoverBg, String hoverText,
                                        String pressBg, String borderColor) {
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + baseText + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 16;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 16;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.7;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";

        String pressStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + pressBg + ";" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 16;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: #fff3d6;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";

        btn.setStyle(baseStyle);

        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(hoverStyle);
                btn.setTranslateY(-2);
                btn.setEffect(hoverGoldShadow());
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            btn.setTranslateY(0);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
            btn.setEffect(null);
        });
        btn.setOnMousePressed(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(pressStyle);
                btn.setTranslateY(1);
                btn.setScaleX(0.96);
                btn.setScaleY(0.96);
            }
        });
        btn.setOnMouseReleased(e -> {
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
            if (!btn.isDisabled() && btn.isHover()) {
                btn.setStyle(hoverStyle);
                btn.setTranslateY(-2);
            } else {
                btn.setStyle(baseStyle);
                btn.setTranslateY(0);
            }
        });
    }

    private void showDetails(Order order) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Customer Order Details");
        dialog.setHeaderText("Order #" + order.id);

        VBox content = new VBox(13,
                detailLine("Customer Name", order.customer),
                detailLine("Order ID", order.id),
                detailLine("Order Date", order.date),
                detailLine("Products", order.products),
                detailLine("Quantity", order.quantity),
                detailLine("Total Amount", "₹ " + String.format("%.2f", order.amount)),
                detailLine("Payment Status", order.payment),
                detailLine("Order Status", order.status),
                detailLine("Delivery Address", order.address)
        );

        content.setPadding(new Insets(16));
        content.setPrefWidth(430);
        content.setStyle("-fx-font-family: " + FONT_FAMILY + ";");

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private VBox detailLine(String title, String value) {
        Label heading = smallHeading(title);
        Label content = largeText(value);
        content.setWrapText(true);
        return new VBox(4, heading, content);
    }

    private void rejectOrder(Order order) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Reject Order");
        confirm.setHeaderText("Reject order #" + order.id);
        confirm.setContentText("Are you sure you want to reject this customer order?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            order.status = "Cancelled";
            PENDING_STATUS_UPDATES.put(order.id, "Cancelled");
            updateOrderStatusInFirestore(order.id, "Cancelled");
            refreshOrders();
        }
    }

    private Label smallHeading(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
        return label;
    }

    private Label largeText(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        return label;
    }

    private Label badge(String text) {
        String bg;
        String fg;

        switch (text) {
            case "New", "Pending" -> { bg = "#d98218"; fg = "#ffffff"; }
            case "Processing" -> { bg = "#1b64b0"; fg = "#ffffff"; }
            case "Ready" -> { bg = "#6d2eb0"; fg = "#ffffff"; }
            case "Delivered", "Paid", "Confirmed" -> { bg = "#0c7a4c"; fg = "#ffffff"; }
            case "Cancelled" -> { bg = "#c22b23"; fg = "#ffffff"; }
            default -> { bg = "#5a6e63"; fg = "#ffffff"; }
        }

        Label label = new Label(text);
        label.setPadding(new Insets(6, 14, 6, 14));
        label.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 20;"
        );
        return label;
    }

    private ColumnConstraints growColumn() {
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(20);
        column.setHgrow(Priority.ALWAYS);
        return column;
    }

    private String inputStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: #fffdf9;" +
               "-fx-border-color: " + LIGHT_GOLD + ";" +
               "-fx-border-width: 1.4;" +
               "-fx-border-radius: 11;" +
               "-fx-background-radius: 11;" +
               "-fx-padding: 4 12;" +
               "-fx-font-size: 14px;";
    }

    private Region goldDivider() {
        Region div = new Region();
        div.setPrefHeight(1.3);
        div.setStyle("-fx-background-color: linear-gradient(to right, rgba(227,203,152,0.9), rgba(227,203,152,0.22));");
        return div;
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(16, 56, 40, 0.11));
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

    private record ParsedItems(String products, String quantity) { }
    private record SyncPayload(List<Order> orders, List<NotificationItem> notifications) { }
    private record NotificationItem(String type, String message) { }

    private static class Order {
        String id;
        String customer;
        String products;
        String quantity;
        double amount;
        String payment;
        String status;
        String address;
        String date;

        Order(String id, String customer, String products,
              String quantity, double amount, String payment,
              String status, String address, String date) {
            this.id = id;
            this.customer = customer;
            this.products = products;
            this.quantity = quantity;
            this.amount = amount;
            this.payment = payment;
            this.status = status;
            this.address = address;
            this.date = date;
        }
    }
}