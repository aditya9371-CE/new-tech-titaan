package com.example.View.Customer;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MyCart {

    private static final BigDecimal TRANSPORT_RATE = new BigDecimal("0.20");

    // Cart session साठी one-time locked transport fee (quantity वाढवली तरी बदलणार नाही)
    private static BigDecimal lockedTransportFee = null;

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private VBox content;
    private VBox cartItemsBox;
    private Label farmerSubtotalLabel;
    private Label transportFeeLabel;
    private Label totalLabel;
    private Button checkoutButton;

    public MyCart() {
        createPage();
    }

    public Parent getContent() {
        return content;
    }

    private void createPage() {

        content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f4f7f5;");

        Label title = new Label("My Cart");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#114e3e"));

        Label subtitle = new Label("Review your selected dairy products (one-time transport fee per order).");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #777777;");

        cartItemsBox = new VBox(15);

        VBox summaryBox = new VBox(10);
        summaryBox.setPadding(new Insets(20));
        summaryBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        Label summaryTitle = new Label("Order Summary");
        summaryTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        farmerSubtotalLabel = new Label("Farmer Subtotal (100%): ₹0.00");
        farmerSubtotalLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #4f6358;");

        transportFeeLabel = new Label("Transport Fee (One-time 20%): ₹0.00");
        transportFeeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #4f6358;");

        totalLabel = new Label("Total: ₹0.00");
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        totalLabel.setTextFill(Color.web("#114e3e"));

        checkoutButton = new Button("Place Order");
        checkoutButton.setMaxWidth(Double.MAX_VALUE);
        checkoutButton.setStyle(
                "-fx-background-color: #37a987;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );
        checkoutButton.setOnAction(e -> placeOrder());

        summaryBox.getChildren().addAll(
                summaryTitle,
                farmerSubtotalLabel,
                transportFeeLabel,
                totalLabel,
                checkoutButton
        );

        content.getChildren().addAll(
                title,
                subtitle,
                cartItemsBox,
                summaryBox
        );

        refreshCart();
    }

    private void refreshCart() {

        cartItemsBox.getChildren().clear();

        if (BrowseProducts.cartItems.isEmpty()) {
            lockedTransportFee = null;

            Label empty = new Label("Your cart is empty!");
            empty.setFont(Font.font(18));
            empty.setTextFill(Color.GRAY);

            VBox emptyBox = new VBox(empty);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));

            cartItemsBox.getChildren().add(emptyBox);
        } else {
            for (BrowseProducts.CartItem item : BrowseProducts.cartItems) {
                cartItemsBox.getChildren().add(createCartItem(item));
            }
        }

        updateTotal();
    }

    private HBox createCartItem(BrowseProducts.CartItem item) {

        double unitFarmerPrice = round2(item.getPrice());
        double lineFarmerTotal = round2(unitFarmerPrice * Math.max(0, item.getQuantity()));

        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;"
        );

        VBox details = new VBox(7);
        Label name = new Label(item.getName());
        name.setFont(Font.font("Arial", FontWeight.BOLD, 17));

        Label price = new Label(
                "Price: ₹" + String.format("%.2f", unitFarmerPrice) + " / " + item.getPack()
        );
        price.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");
        details.getChildren().addAll(name, price);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button minus = new Button("-");
        Label quantity = new Label(String.valueOf(item.getQuantity()));
        Button plus = new Button("+");

        minus.setOnAction(e -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                BrowseProducts.syncCartItemToFirestoreAsync(item);
            } else {
                BrowseProducts.cartItems.remove(item);
                BrowseProducts.deleteCartItemFromFirestoreAsync(item);
            }
            refreshCart();
        });

        plus.setOnAction(e -> {
            item.setQuantity(item.getQuantity() + 1);
            BrowseProducts.syncCartItemToFirestoreAsync(item);
            refreshCart();
        });

        HBox quantityBox = new HBox(10, minus, quantity, plus);
        quantityBox.setAlignment(Pos.CENTER);

        Label itemTotal = new Label("₹" + String.format("%.2f", lineFarmerTotal));
        itemTotal.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        Button remove = new Button("Remove");
        remove.setStyle(
                "-fx-background-color: #ffe5e5;" +
                "-fx-text-fill: #cc3333;" +
                "-fx-background-radius: 6;"
        );

        remove.setOnAction(e -> {
            BrowseProducts.cartItems.remove(item);
            BrowseProducts.deleteCartItemFromFirestoreAsync(item);
            refreshCart();
        });

        card.getChildren().addAll(
                details,
                spacer,
                quantityBox,
                itemTotal,
                remove
        );

        return card;
    }

    private OrderTotals calculateOrderTotals(List<BrowseProducts.CartItem> items) {
        if (items == null || items.isEmpty()) {
            lockedTransportFee = null;
            return new OrderTotals(0.0, 0.0, 0.0);
        }

        BigDecimal farmerSubtotal = BigDecimal.ZERO;
        for (BrowseProducts.CartItem item : items) {
            BigDecimal line = BigDecimal.valueOf(Math.max(0.0, item.getPrice()))
                    .multiply(BigDecimal.valueOf(Math.max(0, item.getQuantity())));
            farmerSubtotal = farmerSubtotal.add(line);
        }

        BigDecimal farmerRounded = farmerSubtotal.setScale(2, RoundingMode.HALF_UP);

        // पहिल्यांदा cart मोजतानाच 20% fee lock करायचा; नंतर quantity वाढली तरी तोच राहील
        if (lockedTransportFee == null) {
            lockedTransportFee = farmerRounded.multiply(TRANSPORT_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal customerTotal = farmerRounded.add(lockedTransportFee)
                .setScale(2, RoundingMode.HALF_UP);

        return new OrderTotals(
                farmerRounded.doubleValue(),
                lockedTransportFee.doubleValue(),
                customerTotal.doubleValue()
        );
    }

    private void updateTotal() {
        OrderTotals totals = calculateOrderTotals(BrowseProducts.cartItems);

        farmerSubtotalLabel.setText("Farmer Subtotal (100%): ₹" + String.format("%.2f", totals.farmerAmount));
        transportFeeLabel.setText("Transport Fee (One-time 20%): ₹" + String.format("%.2f", totals.transportAmount));
        totalLabel.setText("Total: ₹" + String.format("%.2f", totals.totalAmount));
    }

    private void placeOrder() {

        if (BrowseProducts.cartItems.isEmpty()) {
            showAlert("Your cart is empty. Please add products first.");
            return;
        }

        List<BrowseProducts.CartItem> snapshot = new ArrayList<>(BrowseProducts.cartItems);
        StringBuilder orderDetails = new StringBuilder();
        JSONArray itemsArray = new JSONArray();

        for (BrowseProducts.CartItem item : snapshot) {
            double unitFarmerPrice = round2(item.getPrice());
            double lineFarmerTotal = round2(unitFarmerPrice * Math.max(0, item.getQuantity()));

            orderDetails.append(item.getName())
                    .append(" x ")
                    .append(item.getQuantity())
                    .append(", ");

            itemsArray.put(new JSONObject()
                    .put("mapValue", new JSONObject().put("fields", new JSONObject()
                            .put("name", new JSONObject().put("stringValue", item.getName()))
                            .put("pack", new JSONObject().put("stringValue", item.getPack()))
                            .put("farmerBasePrice", new JSONObject().put("doubleValue", unitFarmerPrice))
                            .put("price", new JSONObject().put("doubleValue", unitFarmerPrice))
                            .put("quantity", new JSONObject().put("integerValue", item.getQuantity()))
                            .put("farmerTotal", new JSONObject().put("doubleValue", lineFarmerTotal))
                            .put("total", new JSONObject().put("doubleValue", lineFarmerTotal)))));
        }

        OrderTotals totals = calculateOrderTotals(snapshot);
        final double finalFarmerAmount = totals.farmerAmount;
        final double finalTransportAmount = totals.transportAmount;
        final double finalTotal = totals.totalAmount;

        String summary = orderDetails.toString();
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        checkoutButton.setDisable(true);
        checkoutButton.setText("Placing Order...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                boolean orderOk = upsertDocument("orders", orderId, new JSONObject()
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("summary", new JSONObject().put("stringValue", summary))
                        .put("farmerAmount", new JSONObject().put("doubleValue", finalFarmerAmount))
                        .put("transportAmount", new JSONObject().put("doubleValue", finalTransportAmount))
                        .put("transportRate", new JSONObject().put("doubleValue", 0.20))
                        .put("transportFeeType", new JSONObject().put("stringValue", "ONE_TIME_PER_ORDER"))
                        .put("totalAmount", new JSONObject().put("doubleValue", finalTotal))
                        .put("orderStatus", new JSONObject().put("stringValue", "PENDING_PAYMENT"))
                        .put("paymentStatus", new JSONObject().put("stringValue", "Pending"))
                        .put("transportPayoutStatus", new JSONObject().put("stringValue", "PENDING"))
                        .put("items", new JSONObject().put("arrayValue", new JSONObject().put("values", itemsArray)))
                        .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString())));

                boolean paymentOk = upsertDocument("payments", paymentId, new JSONObject()
                        .put("paymentId", new JSONObject().put("stringValue", paymentId))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("farmerAmount", new JSONObject().put("doubleValue", finalFarmerAmount))
                        .put("transportAmount", new JSONObject().put("doubleValue", finalTransportAmount))
                        .put("amount", new JSONObject().put("doubleValue", finalTotal))
                        .put("status", new JSONObject().put("stringValue", "Pending"))
                        .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString())));

                String farmerNotifId = "NOTIF-FARMER-" + orderId;
                upsertDocument("notifications", farmerNotifId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "FARMER"))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("type", new JSONObject().put("stringValue", "NEW_ORDER_PENDING_PAYMENT"))
                        .put("message", new JSONObject().put("stringValue",
                                "New order " + orderId + " placed — Farmer share ₹" + String.format("%.2f", finalFarmerAmount) + "."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString())));

                String transportNotifId = "NOTIF-TRANSPORT-" + orderId;
                upsertDocument("notifications", transportNotifId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "TRANSPORT"))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("type", new JSONObject().put("stringValue", "TRANSPORT_FEE_QUEUED"))
                        .put("message", new JSONObject().put("stringValue",
                                "Order " + orderId + " one-time transport fee (20%): ₹" + String.format("%.2f", finalTransportAmount) + "."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString())));

                return orderOk && paymentOk;
            }
        };

        task.setOnSucceeded(ev -> {
            checkoutButton.setDisable(false);
            checkoutButton.setText("Place Order");

            MyOrders.addOrder(summary, finalTotal);
            Payments.addPayment(paymentId, orderId, finalTotal, "Pending");

            BrowseProducts.clearCartInFirestoreAsync(snapshot);
            BrowseProducts.cartItems.clear();
            lockedTransportFee = null;
            refreshCart();

            String syncNote = Boolean.TRUE.equals(task.getValue())
                    ? "Synced to Firestore (Order ID: " + orderId + ")."
                    : "Saved locally (check Firestore rules/network).";

            showAlert("Order placed successfully!\n" +
                    "Farmer Share (100%): ₹" + String.format("%.2f", finalFarmerAmount) + "\n" +
                    "Transport Fee (One-time 20%): ₹" + String.format("%.2f", finalTransportAmount) + "\n" +
                    "Total Amount: ₹" + String.format("%.2f", finalTotal) + "\n" + syncNote);
        });

        task.setOnFailed(ev -> {
            checkoutButton.setDisable(false);
            checkoutButton.setText("Place Order");

            MyOrders.addOrder(summary, finalTotal);
            Payments.addPayment(paymentId, orderId, finalTotal, "Pending");

            BrowseProducts.cartItems.clear();
            lockedTransportFee = null;
            refreshCart();

            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Firestore error";
            showAlert("Order placed locally, but Firestore sync failed:\n" + msg);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static double round2(double value) {
        return BigDecimal.valueOf(Math.max(0.0, value)).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private boolean upsertDocument(String collection, String docId, JSONObject fields) throws Exception {
        JSONObject body = new JSONObject().put("fields", fields);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/" + collection + "/" + docId + "?key=" + API_KEY))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            System.out.println("Firestore " + collection + " error: " + resp.statusCode() + " -> " + resp.body());
            return false;
        }
        return true;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Dairy Farm");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class OrderTotals {
        final double farmerAmount;
        final double transportAmount;
        final double totalAmount;

        OrderTotals(double farmerAmount, double transportAmount, double totalAmount) {
            this.farmerAmount = farmerAmount;
            this.transportAmount = transportAmount;
            this.totalAmount = totalAmount;
        }
    }
}