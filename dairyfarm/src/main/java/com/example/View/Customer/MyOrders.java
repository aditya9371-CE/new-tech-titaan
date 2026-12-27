package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class MyOrders {

    private VBox content;
    private VBox ordersContainer;
    private Label statusLabel;
    private Button refreshBtn;

    private static final FirestoreProductService FIRESTORE_SERVICE =
            new FirestoreProductService();

    private static final ObservableList<Order> orders =
            FXCollections.observableArrayList();

    private static final Map<String, String> PENDING_STATUS_UPDATES =
            new ConcurrentHashMap<>();

    private static final AtomicInteger orderCounter =
            new AtomicInteger(1001);

    private final AtomicBoolean isFetching = new AtomicBoolean(false);

    public MyOrders() {
        createPage();
    }

    public Parent getContent() {
        return content;
    }

    // ADD NEW ORDER FROM MY CART
    public static void addOrder(String products, double total) {
        String id = "ORD" + orderCounter.getAndIncrement();
        String initialStatus = PENDING_STATUS_UPDATES.getOrDefault(id, "Pending");

        Order order = new Order(
                id,
                products,
                LocalDate.now().toString(),
                total,
                initialStatus
        );

        Runnable insert = () -> {
            orders.removeIf(o -> id.equalsIgnoreCase(o.orderId));
            orders.add(0, order);
        };

        if (Platform.isFxApplicationThread()) {
            insert.run();
        } else {
            Platform.runLater(insert);
        }
    }

    // Called from Payments.java when payment is completed
    public static void updateOrderStatus(String orderId, String newStatus) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return;
        }
        PENDING_STATUS_UPDATES.put(orderId, newStatus);

        Runnable apply = () -> {
            for (Order order : orders) {
                if (orderId.equalsIgnoreCase(order.orderId)) {
                    order.status = newStatus;
                    break;
                }
            }
        };

        if (Platform.isFxApplicationThread()) {
            apply.run();
        } else {
            Platform.runLater(apply);
        }
    }

    private void applyPendingUpdates() {
        for (Order order : orders) {
            String pending = PENDING_STATUS_UPDATES.get(order.orderId);
            if (pending != null && !"Cancelled".equalsIgnoreCase(order.status)) {
                order.status = pending;
            }
        }
    }

    // CREATE PAGE
    private void createPage() {
        content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f4f7f5;");

        Label title = new Label("My Orders");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#114e3e"));
        title.setStyle("-fx-text-fill: #114e3e; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("View and manage your dairy product orders synced with Firestore.");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #66756d;");

        VBox titleBox = new VBox(4, title, subtitle);

        refreshBtn = new Button("↻ Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #cfe0d5;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> {
            FIRESTORE_SERVICE.invalidateCache("orders");
            fetchOrdersFromFirestore(true);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(12, titleBox, spacer, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Syncing orders...");
        statusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        ordersContainer = new VBox(15);

        ScrollPane scrollPane = new ScrollPane(ordersContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        content.getChildren().addAll(header, statusLabel, scrollPane);

        applyPendingUpdates();
        displayOrders();
        fetchOrdersFromFirestore(false);
    }

    private void fetchOrdersFromFirestore(boolean forceRefresh) {
        if (!isFetching.compareAndSet(false, true)) {
            return;
        }

        refreshBtn.setDisable(true);
        statusLabel.setText("Syncing orders from Firestore...");

        String sessionUid = AuthController.Session.getUid();
        List<Order> localSnapshot = new ArrayList<>(orders);

        Task<List<Order>> task = new Task<>() {
            @Override
            protected List<Order> call() {
                JSONArray docs = FIRESTORE_SERVICE.fetchOrders(forceRefresh);
                Map<String, Order> merged = new LinkedHashMap<>();

                if (docs != null) {
                    for (int i = 0; i < docs.length(); i++) {
                        JSONObject doc = docs.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject fields = doc.optJSONObject("fields");
                        if (fields == null) continue;

                        String customerUid = FirestoreProductService.getStr(fields, "customerUid");
                        if (sessionUid != null && !sessionUid.isBlank()
                                && !customerUid.isBlank()
                                && !sessionUid.equals(customerUid)) {
                            continue;
                        }

                        String docId = FirestoreProductService.extractDocId(
                                doc.optString("name", ""),
                                "ORD" + (1000 + i)
                        );
                        String orderId = FirestoreProductService.getStr(fields, "orderId");
                        if (orderId.isBlank()) orderId = docId;

                        String products = FirestoreProductService.getStr(fields, "summary");
                        if (products.isBlank()) {
                            products = FirestoreProductService.getStr(fields, "quantitySummary");
                        }
                        if (products.isBlank()) products = "Dairy Pack";

                        double total = FirestoreProductService.getNum(fields, "totalAmount");
                        if (total <= 0) total = FirestoreProductService.getNum(fields, "amount");

                        String status = FirestoreProductService.getStr(fields, "orderStatus");
                        if (status.isBlank()) status = FirestoreProductService.getStr(fields, "status");
                        if (status.isBlank()) status = "Pending";

                        String dateStr = parseDate(FirestoreProductService.getStr(fields, "createdAt")).toString();

                        String pendingOverride = PENDING_STATUS_UPDATES.get(orderId);
                        if (pendingOverride != null && !"Cancelled".equalsIgnoreCase(status)) {
                            status = pendingOverride;
                        }

                        merged.put(orderId, new Order(orderId, products, dateStr, total, status));
                        syncCounterWithId(orderId);
                    }
                }

                for (Order local : localSnapshot) {
                    merged.putIfAbsent(local.orderId, local);
                }

                return new ArrayList<>(merged.values());
            }
        };

        task.setOnSucceeded(ev -> {
            isFetching.set(false);
            refreshBtn.setDisable(false);

            List<Order> result = task.getValue();
            if (result != null && !result.isEmpty()) {
                orders.setAll(result);
                statusLabel.setText("Synced " + result.size() + " orders.");
            } else {
                statusLabel.setText("No orders found in Firestore yet.");
            }
            applyPendingUpdates();
            displayOrders();
        });

        task.setOnFailed(ev -> {
            isFetching.set(false);
            refreshBtn.setDisable(false);

            applyPendingUpdates();
            displayOrders();
            statusLabel.setText("Offline / fallback mode — showing local orders.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static void syncCounterWithId(String orderId) {
        if (orderId == null) return;
        String digits = orderId.replaceAll("\\D+", "");
        if (!digits.isEmpty()) {
            try {
                int parsed = Integer.parseInt(digits);
                orderCounter.accumulateAndGet(parsed + 1, Math::max);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static LocalDate parseDate(String iso) {
        if (iso == null || iso.isBlank()) return LocalDate.now();
        try {
            return Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (Exception ignored) {
            try {
                return OffsetDateTime.parse(iso).toLocalDate();
            } catch (Exception ignored2) {
                return LocalDate.now();
            }
        }
    }

    // DISPLAY ORDERS
    private void displayOrders() {
        ordersContainer.getChildren().clear();

        if (orders.isEmpty()) {
            VBox emptyBox = new VBox(10);
            emptyBox.setPadding(new Insets(35));
            emptyBox.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-background-radius: 12;"
            );

            Label empty = new Label("📦 No orders available yet.");
            empty.setFont(Font.font(18));
            empty.setTextFill(Color.GRAY);
            empty.setStyle("-fx-text-fill: #66756d; -fx-font-size: 18px;");

            emptyBox.getChildren().add(empty);
            ordersContainer.getChildren().add(emptyBox);
            return;
        }

        for (Order order : orders) {
            ordersContainer.getChildren().add(createOrderCard(order));
        }
    }

    // ORDER CARD
    private VBox createOrderCard(Order order) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #dce8e0;" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 12;"
        );

        String displayId = (order.orderId == null || order.orderId.isBlank()) ? "N/A" : order.orderId;
        String displayDate = (order.date == null || order.date.isBlank()) ? LocalDate.now().toString() : order.date;
        String displayProducts = (order.products == null || order.products.isBlank()) ? "Dairy Pack" : order.products;
        String displayStatus = (order.status == null || order.status.isBlank()) ? "Pending" : order.status;

        Label orderId = new Label("Order ID: " + displayId);
        orderId.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        orderId.setStyle("-fx-text-fill: #114e3e; -fx-font-weight: bold; -fx-font-size: 17px;");

        Label date = new Label("Order Date: " + displayDate);
        date.setStyle("-fx-text-fill: #4f6358; -fx-font-size: 13.5px;");

        Label products = new Label("Products: " + displayProducts);
        products.setWrapText(true);
        products.setStyle("-fx-text-fill: #1f2d26; -fx-font-size: 14px;");

        Label amount = new Label("Total Amount: ₹" + String.format("%.2f", order.total));
        amount.setStyle("-fx-text-fill: #114e3e; -fx-font-weight: bold; -fx-font-size: 16px;");

        Label status = new Label("Status: " + displayStatus);
        if ("Cancelled".equalsIgnoreCase(displayStatus)) {
            status.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else if ("Confirmed".equalsIgnoreCase(displayStatus)
                || "CONFIRMED".equalsIgnoreCase(displayStatus)
                || "Paid".equalsIgnoreCase(displayStatus)) {
            status.setStyle("-fx-text-fill: #219653; -fx-font-weight: bold; -fx-font-size: 14px;");
        } else {
            status.setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold; -fx-font-size: 14px;");
        }

        Button cancelButton = new Button("Cancel Order");
        cancelButton.setStyle(
                "-fx-background-color: #ffe5e5;" +
                "-fx-text-fill: #c0392b;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 9 15;" +
                "-fx-cursor: hand;"
        );

        cancelButton.setDisable(!"Pending".equalsIgnoreCase(displayStatus));

        cancelButton.setOnAction(e -> {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Cancel Order");
            confirmation.setHeaderText("Cancel this order?");
            confirmation.setContentText("Are you sure you want to cancel " + displayId + "?");

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    String previousStatus = order.status;
                    order.status = "Cancelled";
                    PENDING_STATUS_UPDATES.put(order.orderId, "Cancelled");
                    Payments.updatePaymentStatus(order.orderId, "Cancelled");
                    cancelButton.setDisable(true);
                    displayOrders();

                    Task<Boolean> cancelTask = new Task<>() {
                        @Override
                        protected Boolean call() {
                            return FIRESTORE_SERVICE.updateOrderStatus(order.orderId, "Cancelled");
                        }
                    };
                    cancelTask.setOnSucceeded(ev -> {
                        if (Boolean.TRUE.equals(cancelTask.getValue())) {
                            statusLabel.setText("Cancelled " + order.orderId + " in Firestore.");
                        } else {
                            order.status = previousStatus;
                            PENDING_STATUS_UPDATES.put(order.orderId, previousStatus);
                            Payments.updatePaymentStatus(order.orderId, previousStatus);
                            displayOrders();
                            statusLabel.setText("Could not cancel " + order.orderId + " in Firestore; reverted.");
                        }
                    });
                    cancelTask.setOnFailed(ev -> {
                        order.status = previousStatus;
                        PENDING_STATUS_UPDATES.put(order.orderId, previousStatus);
                        Payments.updatePaymentStatus(order.orderId, previousStatus);
                        displayOrders();
                        statusLabel.setText("Failed to cancel " + order.orderId + "; reverted.");
                    });
                    Thread worker = new Thread(cancelTask);
                    worker.setDaemon(true);
                    worker.start();
                }
            });
        });

        card.getChildren().addAll(orderId, date, products, amount, status, cancelButton);
        return card;
    }

    // ORDER MODEL
    private static class Order {
        String orderId;
        String products;
        String date;
        double total;
        String status;

        Order(String orderId, String products, String date, double total, String status) {
            this.orderId = orderId;
            this.products = products;
            this.date = date;
            this.total = total;
            this.status = status;
        }
    }
}