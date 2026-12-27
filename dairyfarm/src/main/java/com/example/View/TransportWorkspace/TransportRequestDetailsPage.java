package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.json.JSONArray;
import org.json.JSONObject;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class TransportRequestDetailsPage {

    private static final String LIGHT_GREEN = "#37a987";
    private static final String DEFAULT_START_LOCATION = "Kothrud, Pune, Maharashtra";

    private final String orderId;
    private final Runnable onBackToDashboard;
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TextField startLocationField;
    private TextField destinationField;
    private Label orderIdLabel;
    private Label customerLabel;
    private Label addressLabel;
    private Label phoneLabel;
    private Label quantityLabel;
    private Label amountLabel;
    private Label statusBadge;
    private Button finishedBtn;

    private String loadedPaymentId = "";
    private double loadedTransportAmount = 0.0;

    public TransportRequestDetailsPage(String orderId, Runnable onBackToDashboard) {
        this.orderId = orderId;
        this.onBackToDashboard = onBackToDashboard;
    }

    public ScrollPane getContent() {
        Button backBtn = new Button("←");
        backBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;");
        backBtn.setOnAction(e -> {
            if (onBackToDashboard != null) onBackToDashboard.run();
        });

        Label headerTitle = new Label("Delivery Progress");
        headerTitle.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;");

        statusBadge = new Label("IN PROGRESS");
        statusBadge.setStyle(
                "-fx-background-color: rgba(255,255,255,0.18);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10;" +
                "-fx-background-radius: 999px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topHeader = new HBox(12, backBtn, headerTitle, spacer, statusBadge);
        topHeader.setAlignment(Pos.CENTER_LEFT);
        topHeader.setPadding(new Insets(16, 22, 16, 22));
        topHeader.setStyle("-fx-background-color: " + LIGHT_GREEN + ";");

        Label dirHeading = new Label("Get Directions");
        dirHeading.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #263238;");

        Label startLbl = new Label("Start Location");
        startLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #78909c;");
        startLocationField = new TextField(DEFAULT_START_LOCATION);
        startLocationField.setStyle(inputStyle());

        Label destLbl = new Label("Destination Location");
        destLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #78909c;");
        destinationField = new TextField();
        destinationField.setPromptText("Enter destination address");
        destinationField.setStyle(inputStyle());

        Button directionsBtn = new Button("◈  Get Directions");
        directionsBtn.setMaxWidth(Double.MAX_VALUE);
        directionsBtn.setPrefHeight(42);
        directionsBtn.setStyle(
                "-fx-background-color: " + LIGHT_GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        directionsBtn.setOnAction(e -> openGoogleMapsDirections());

        VBox directionsCard = new VBox(8, dirHeading, startLbl, startLocationField, destLbl, destinationField, directionsBtn);
        directionsCard.setPadding(new Insets(18));
        directionsCard.setStyle(cardStyle());

        Label orderHeading = new Label("Order Details");
        orderHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #263238;");

        orderIdLabel = new Label("Order ID: " + (orderId == null || orderId.isBlank() ? "—" : orderId));
        orderIdLabel.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #37474f;");

        customerLabel = new Label("Customer: Loading...");
        customerLabel.setStyle(detailStyle());

        addressLabel = new Label("Delivery Address: Loading...");
        addressLabel.setStyle(detailStyle());

        phoneLabel = new Label("Phone: —");
        phoneLabel.setStyle(detailStyle());

        quantityLabel = new Label("Quantity: 0");
        quantityLabel.setStyle(detailStyle());

        amountLabel = new Label("₹0.0");
        amountLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1b2622;");

        finishedBtn = new Button("Finished");
        finishedBtn.setMaxWidth(Double.MAX_VALUE);
        finishedBtn.setPrefHeight(44);
        finishedBtn.setStyle(
                "-fx-background-color: " + LIGHT_GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        finishedBtn.setOnAction(e -> markDeliveryFinished());

        VBox orderCard = new VBox(
                10,
                orderHeading,
                orderIdLabel,
                customerLabel,
                addressLabel,
                phoneLabel,
                quantityLabel,
                amountLabel,
                finishedBtn
        );
        orderCard.setPadding(new Insets(20));
        orderCard.setStyle(cardStyle());

        VBox body = new VBox(16, directionsCard, orderCard);
        body.setPadding(new Insets(20));
        body.setMaxWidth(760);

        VBox centerWrapper = new VBox(body);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        centerWrapper.setStyle("-fx-background-color: #f4f7f5;");

        VBox rootPage = new VBox(topHeader, centerWrapper);
        rootPage.setStyle("-fx-background-color: #f4f7f5;");

        ScrollPane scrollPane = new ScrollPane(rootPage);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f4f7f5; -fx-background-color: #f4f7f5;");

        loadOrderDetails();
        return scrollPane;
    }

    private void loadOrderDetails() {
        if (orderId == null || orderId.isBlank()) {
            orderIdLabel.setText("Order ID: —");
            customerLabel.setText("Customer: Select a request from Dashboard");
            addressLabel.setText("Delivery Address: —");
            statusBadge.setText("IDLE");
            finishedBtn.setDisable(true);
            return;
        }

        Task<JSONObject> task = new Task<>() {
            @Override
            protected JSONObject call() {
                return firestoreService.getDocument("orders", orderId);
            }
        };

        task.setOnSucceeded(ev -> {
            JSONObject doc = task.getValue();
            if (doc == null || !doc.has("fields")) {
                statusBadge.setText("NOT FOUND");
                return;
            }

            JSONObject f = doc.getJSONObject("fields");
            String ordId = firstNonBlank(FirestoreProductService.getStr(f, "orderId"), orderId);
            String customer = firstNonBlank(FirestoreProductService.getStr(f, "customerName"), "Customer");
            String address = firstNonBlank(
                    FirestoreProductService.getStr(f, "address"),
                    FirestoreProductService.getStr(f, "deliveryAddress"),
                    "Pune"
            );
            String startAddr = firstNonBlank(
                    FirestoreProductService.getStr(f, "pickupAddress"),
                    FirestoreProductService.getStr(f, "sourceAddress"),
                    DEFAULT_START_LOCATION
            );
            String phone = firstNonBlank(
                    FirestoreProductService.getStr(f, "phone"),
                    FirestoreProductService.getStr(f, "customerPhone"),
                    "—"
            );
            String orderStatus = firstNonBlank(FirestoreProductService.getStr(f, "orderStatus"), "CONFIRMED");
            double totalAmt = FirestoreProductService.getNum(f, "totalAmount");
            loadedTransportAmount = FirestoreProductService.getNum(f, "transportAmount");
            loadedPaymentId = FirestoreProductService.getStr(f, "paymentId");

            int totalQty = extractTotalQuantity(f.optJSONObject("items"));

            orderIdLabel.setText("Order ID: " + ordId);
            customerLabel.setText("Customer: " + customer);
            addressLabel.setText("Delivery Address: " + address);
            phoneLabel.setText("Phone: " + phone);
            quantityLabel.setText("Quantity: " + (totalQty > 0 ? totalQty : 1));
            amountLabel.setText("₹" + String.format("%.1f", totalAmt));
            statusBadge.setText(orderStatus);

            if (startLocationField.getText().isBlank()) {
                startLocationField.setText(startAddr);
            }
            if (destinationField.getText().isBlank()) {
                destinationField.setText(address);
            }

            if ("DELIVERED".equalsIgnoreCase(orderStatus)) {
                finishedBtn.setDisable(true);
                finishedBtn.setText("Delivered");
            }
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private int extractTotalQuantity(JSONObject itemsField) {
        if (itemsField == null) return 0;
        JSONObject arrObj = itemsField.optJSONObject("arrayValue");
        if (arrObj == null) return 0;
        JSONArray values = arrObj.optJSONArray("values");
        if (values == null) return 0;

        int sum = 0;
        for (int i = 0; i < values.length(); i++) {
            JSONObject mapVal = values.optJSONObject(i);
            JSONObject fields = mapVal != null && mapVal.optJSONObject("mapValue") != null
                    ? mapVal.optJSONObject("mapValue").optJSONObject("fields")
                    : null;
            if (fields == null) continue;
            JSONObject qtyObj = fields.optJSONObject("quantity");
            if (qtyObj != null) {
                sum += (int) qtyObj.optLong("integerValue", 1L);
            }
        }
        return sum;
    }

    private void openGoogleMapsDirections() {
        String origin = startLocationField.getText() == null ? DEFAULT_START_LOCATION : startLocationField.getText().trim();
        String destination = destinationField.getText() == null ? "" : destinationField.getText().trim();

        if (destination.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Destination location टाका.").showAndWait();
            return;
        }

        try {
            String url = "https://www.google.com/maps/dir/?api=1"
                    + "&origin=" + URLEncoder.encode(origin, StandardCharsets.UTF_8)
                    + "&destination=" + URLEncoder.encode(destination, StandardCharsets.UTF_8)
                    + "&travelmode=driving";
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Maps उघडता आले नाही: " + ex.getMessage()).showAndWait();
        }
    }

    private void markDeliveryFinished() {
        if (orderId == null || orderId.isBlank()) return;
        finishedBtn.setDisable(true);
        finishedBtn.setText("Updating...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                String now = Instant.now().toString();
                String uid = AuthController.Session.getUid();

                boolean orderOk = firestoreService.patchDocument("orders", orderId, new JSONObject()
                        .put("orderStatus", FirestoreProductService.strVal("DELIVERED"))
                        .put("deliveredAt", FirestoreProductService.strVal(now))
                        .put("updatedAt", FirestoreProductService.strVal(now)));

                String reqId = "TR-REQ-" + orderId;
                JSONObject trFields = new JSONObject()
                        .put("status", FirestoreProductService.strVal("DELIVERED"))
                        .put("deliveredAt", FirestoreProductService.strVal(now))
                        .put("updatedAt", FirestoreProductService.strVal(now));
                if (uid != null && !uid.isBlank()) {
                    trFields.put("deliveredByUid", FirestoreProductService.strVal(uid));
                }
                boolean trOk = firestoreService.patchDocument("transport_requests", reqId, trFields);

                if (loadedPaymentId != null && !loadedPaymentId.isBlank()) {
                    String trnId = "TRN-" + loadedPaymentId;
                    firestoreService.patchDocument("transport_earnings", trnId, new JSONObject()
                            .put("status", FirestoreProductService.strVal("Completed"))
                            .put("completedAt", FirestoreProductService.strVal(now)));
                }

                firestoreService.createNotification(
                        "NOTIF-DELIVERED-" + orderId,
                        "CUSTOMER",
                        orderId,
                        loadedPaymentId,
                        "ORDER_DELIVERED",
                        "Order " + orderId + " delivered successfully.",
                        loadedTransportAmount
                );

                return orderOk || trOk;
            }
        };

        task.setOnSucceeded(ev -> {
            if (!Boolean.TRUE.equals(task.getValue())) {
                finishedBtn.setDisable(false);
                finishedBtn.setText("Finished");
                new Alert(Alert.AlertType.ERROR, "Firestore मध्ये status अपडेट होऊ शकला नाही.").showAndWait();
                return;
            }

            new Alert(Alert.AlertType.INFORMATION, "Order " + orderId + " Delivered म्हणून नोंदवला गेला!").showAndWait();
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        task.setOnFailed(ev -> {
            finishedBtn.setDisable(false);
            finishedBtn.setText("Finished");
            new Alert(Alert.AlertType.ERROR, "Delivery update करताना एरर आला.").showAndWait();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static String inputStyle() {
        return "-fx-background-color: #f9fbfa;" +
                "-fx-border-color: #cfd8dc;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10 12;" +
                "-fx-font-size: 13px;";
    }

    private static String cardStyle() {
        return "-fx-background-color: white;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-color: #e2ece6;" +
                "-fx-border-radius: 12px;";
    }

    private static String detailStyle() {
        return "-fx-font-size: 13.5px; -fx-text-fill: #455a64;";
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return "";
    }
}