package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Razorpay;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Payments {

    private static final BigDecimal TRANSPORT_RATE = new BigDecimal("0.20");

    private static final String GREEN = "#114e3e";
    private static final String LIGHT_GREEN = "#37a987";

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private static final ObservableList<Payment> payments =
            FXCollections.observableArrayList();

    private Label totalLabel;
    private Label statusLabel;
    private VBox paymentList;

    public VBox getContent() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #f5f8f6;");

        Label heading = new Label("Payment History");
        heading.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN + ";"
        );

        Label subtitle = new Label("View and pay your pending dairy orders (includes one-time 20% transport fee)");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #777;");

        statusLabel = new Label("Syncing payments...");
        statusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        VBox titleBox = new VBox(4, heading, subtitle, statusLabel);

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + GREEN + ";" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #cfe0d5;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> fetchPaymentsFromFirestore());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerRow = new HBox(12, titleBox, spacer, refreshBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        totalLabel = new Label();
        totalLabel.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN + ";"
        );

        paymentList = new VBox(12);
        refreshPaymentsUI();

        ScrollPane scrollPane = new ScrollPane(paymentList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        page.getChildren().addAll(
                headerRow,
                totalLabel,
                new Separator(),
                scrollPane
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        fetchPaymentsFromFirestore();
        return page;
    }

    private void refreshPaymentsUI() {
        if (paymentList == null) return;
        paymentList.getChildren().clear();

        if (payments.isEmpty()) {
            Label empty = new Label("No payment history available.");
            empty.setStyle("-fx-font-size: 15px; -fx-text-fill: #888;");
            paymentList.getChildren().add(empty);
        } else {
            for (Payment payment : payments) {
                paymentList.getChildren().add(createPaymentCard(payment));
            }
        }

        updateTotal();
    }

    private void updateTotal() {
        if (totalLabel == null) return;
        double total = payments.stream()
                .filter(p -> !p.status.equalsIgnoreCase("Cancelled"))
                .mapToDouble(p -> p.amount)
                .sum();

        double farmerTotal = payments.stream()
                .filter(p -> !p.status.equalsIgnoreCase("Cancelled"))
                .mapToDouble(p -> p.farmerAmount)
                .sum();

        double transportTotal = payments.stream()
                .filter(p -> !p.status.equalsIgnoreCase("Cancelled"))
                .mapToDouble(p -> p.transportAmount)
                .sum();

        totalLabel.setText(
                "Total Payments: ₹" + String.format("%.2f", total) +
                "  (Farmer: ₹" + String.format("%.2f", farmerTotal) +
                " • Transport 20%: ₹" + String.format("%.2f", transportTotal) + ")"
        );
    }

    private VBox createPaymentCard(Payment payment) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #e0e8e3;" +
                "-fx-border-radius: 12;"
        );

        Label amount = new Label("₹" + String.format("%.2f", payment.amount));
        amount.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN + ";"
        );

        Label splitInfo = new Label(
                "Farmer (100%): ₹" + String.format("%.2f", payment.farmerAmount) +
                "  |  Transport (20%): ₹" + String.format("%.2f", payment.transportAmount)
        );
        splitInfo.setStyle("-fx-text-fill: #3f5248; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        Label meta = new Label("Order: " + payment.orderId + "  |  Payment ID: " + payment.paymentId);
        meta.setStyle("-fx-text-fill: #555; -fx-font-size: 12px;");

        Label date = new Label("Payment Date: " + payment.date);
        date.setStyle("-fx-text-fill: #666;");

        Label status = new Label("Status: " + payment.status);
        status.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + getStatusColor(payment.status) + ";"
        );

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        topRow.getChildren().addAll(amount, gap, status);

        card.getChildren().addAll(topRow, splitInfo, meta, date);

        if ("Pending".equalsIgnoreCase(payment.status)) {
            Button payNowBtn = new Button("Pay Now");
            payNowBtn.setStyle(
                    "-fx-background-color: " + LIGHT_GREEN + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 9 18;" +
                    "-fx-background-radius: 8;" +
                    "-fx-cursor: hand;"
            );
            payNowBtn.setOnAction(e -> payPendingPayment(payment, payNowBtn));
            card.getChildren().add(payNowBtn);
        }

        return card;
    }

    private void payPendingPayment(Payment payment, Button payNowBtn) {
        payNowBtn.setDisable(true);
        payNowBtn.setText("Opening Razorpay...");
        if (statusLabel != null) {
            statusLabel.setText("Creating Razorpay payment link for " + payment.orderId + "...");
        }

        Task<String> linkTask = new Task<>() {
            @Override
            protected String call() throws Exception {
                return Razorpay.startPaymentLink(
                        payment.amount,
                        payment.orderId,
                        "My Dairy Farm - Order " + payment.orderId
                );
            }
        };

        linkTask.setOnSucceeded(ev -> {
            String shortUrl = linkTask.getValue();
            payNowBtn.setDisable(false);
            payNowBtn.setText("Confirm Payment");

            if (statusLabel != null) {
                statusLabel.setText("Razorpay link opened. Confirm after completing payment.");
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Complete Razorpay Payment");
            confirm.setHeaderText("Payment link opened in browser");
            confirm.setContentText(
                    "Link: " + shortUrl +
                    "\n\nBrowser मध्ये पेमेंट पूर्ण झाल्यावर OK दाबा."
            );

            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    finalizePaymentInFirestore(payment, payNowBtn);
                } else {
                    payNowBtn.setText("Pay Now");
                    if (statusLabel != null) {
                        statusLabel.setText("Payment pending confirmation.");
                    }
                }
            });
        });

        linkTask.setOnFailed(ev -> {
            payNowBtn.setDisable(false);
            payNowBtn.setText("Pay Now");
            Throwable ex = linkTask.getException();
            String msg = (ex != null && ex.getMessage() != null)
                    ? ex.getMessage()
                    : "Unable to open Razorpay";
            if (statusLabel != null) {
                statusLabel.setText("Razorpay failed: " + msg);
            }
            Alert err = new Alert(Alert.AlertType.ERROR, msg);
            err.setHeaderText("Razorpay Payment Error");
            err.showAndWait();
        });

        Thread worker = new Thread(linkTask);
        worker.setDaemon(true);
        worker.start();
    }

    private void finalizePaymentInFirestore(Payment payment, Button payNowBtn) {
        payNowBtn.setDisable(true);
        payNowBtn.setText("Processing...");
        if (statusLabel != null) {
            statusLabel.setText("Confirming payment for " + payment.orderId + "...");
        }

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                String paidAt = Instant.now().toString();
                String today = LocalDate.now().toString();

                boolean payOk = patchFields("payments", payment.paymentId, new JSONObject()
                        .put("status", new JSONObject().put("stringValue", "Paid"))
                        .put("farmerAmount", new JSONObject().put("doubleValue", payment.farmerAmount))
                        .put("transportAmount", new JSONObject().put("doubleValue", payment.transportAmount))
                        .put("paidAt", new JSONObject().put("stringValue", paidAt)));

                boolean orderOk = true;
                boolean hasOrderId = payment.orderId != null && !payment.orderId.isBlank() && !"N/A".equals(payment.orderId);
                if (hasOrderId) {
                    orderOk = patchFields("orders", payment.orderId, new JSONObject()
                            .put("paymentStatus", new JSONObject().put("stringValue", "Paid"))
                            .put("orderStatus", new JSONObject().put("stringValue", "CONFIRMED"))
                            .put("farmerAmount", new JSONObject().put("doubleValue", payment.farmerAmount))
                            .put("transportAmount", new JSONObject().put("doubleValue", payment.transportAmount))
                            .put("confirmedAt", new JSONObject().put("stringValue", paidAt)));
                }

                boolean trReqOk = true;
                if (hasOrderId) {
                    String trReqId = "TR-REQ-" + payment.orderId;
                    trReqOk = patchFields("transport_requests", trReqId, new JSONObject()
                            .put("requestId", new JSONObject().put("stringValue", trReqId))
                            .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                            .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                            .put("transportAmount", new JSONObject().put("doubleValue", payment.transportAmount))
                            .put("transportFeeType", new JSONObject().put("stringValue", "ONE_TIME_PER_ORDER"))
                            .put("paymentStatus", new JSONObject().put("stringValue", "Paid"))
                            .put("status", new JSONObject().put("stringValue", "NEW"))
                            .put("date", new JSONObject().put("stringValue", today))
                            .put("createdAt", new JSONObject().put("stringValue", paidAt))
                            .put("paidAt", new JSONObject().put("stringValue", paidAt)));
                }

                String farmerNotifId = "NOTIF-CONFIRMED-" + payment.paymentId;
                patchFields("notifications", farmerNotifId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "FARMER"))
                        .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                        .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                        .put("type", new JSONObject().put("stringValue", "ORDER_CONFIRMED"))
                        .put("amount", new JSONObject().put("doubleValue", payment.farmerAmount))
                        .put("message", new JSONObject().put("stringValue",
                                "Order Confirmed! Farmer share ₹" + String.format("%.2f", payment.farmerAmount)
                                        + " received for " + payment.orderId + "."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", paidAt)));

                String transportNotifId = "NOTIF-TRANSPORT-PAID-" + payment.paymentId;
                patchFields("notifications", transportNotifId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "TRANSPORT"))
                        .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                        .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                        .put("type", new JSONObject().put("stringValue", "TRANSPORT_FEE_READY"))
                        .put("amount", new JSONObject().put("doubleValue", payment.transportAmount))
                        .put("message", new JSONObject().put("stringValue",
                                "Transport fee (20%): ₹" + String.format("%.2f", payment.transportAmount)
                                        + " queued for " + payment.orderId + "."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", paidAt)));

                String earningId = "ERN-" + payment.paymentId;
                patchFields("earnings", earningId, new JSONObject()
                        .put("earningId", new JSONObject().put("stringValue", earningId))
                        .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                        .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                        .put("amount", new JSONObject().put("doubleValue", payment.farmerAmount))
                        .put("status", new JSONObject().put("stringValue", "Paid"))
                        .put("date", new JSONObject().put("stringValue", today))
                        .put("createdAt", new JSONObject().put("stringValue", paidAt)));

                String transportEarningId = "TRN-" + payment.paymentId;
                patchFields("transport_earnings", transportEarningId, new JSONObject()
                        .put("earningId", new JSONObject().put("stringValue", transportEarningId))
                        .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                        .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                        .put("amount", new JSONObject().put("doubleValue", payment.transportAmount))
                        .put("rate", new JSONObject().put("doubleValue", 0.20))
                        .put("status", new JSONObject().put("stringValue", "Pending Payout"))
                        .put("date", new JSONObject().put("stringValue", today))
                        .put("createdAt", new JSONObject().put("stringValue", paidAt)));

                return (payOk || orderOk) && trReqOk;
            }
        };

        task.setOnSucceeded(ev -> {
            payment.status = "Paid";
            MyOrders.updateOrderStatus(payment.orderId, "Confirmed");
            refreshPaymentsUI();

            if (statusLabel != null) {
                statusLabel.setText("Payment Paid • Transport request (+1) queued.");
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Payment Successful");
            alert.setHeaderText("Order Confirmed");
            alert.setContentText(
                    "Payment of ₹" + String.format("%.2f", payment.amount) + " completed.\n" +
                    "Farmer Share (100%): ₹" + String.format("%.2f", payment.farmerAmount) + "\n" +
                    "Transport Fee (20%): ₹" + String.format("%.2f", payment.transportAmount) + "\n" +
                    "Transport dispatch request (+1) sent."
            );
            alert.showAndWait();
        });

        task.setOnFailed(ev -> {
            payNowBtn.setDisable(false);
            payNowBtn.setText("Confirm Payment");
            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Firestore error";
            if (statusLabel != null) {
                statusLabel.setText("Payment sync failed: " + msg);
            }
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void fetchPaymentsFromFirestore() {
        if (statusLabel != null) {
            statusLabel.setText("Loading payments from Firestore...");
        }

        Task<List<Payment>> task = new Task<>() {
            @Override
            protected List<Payment> call() throws Exception {
                HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                        .uri(URI.create(FIRESTORE_BASE + "/payments?key=" + API_KEY))
                        .GET();

                String token = AuthController.Session.getIdToken();
                if (token != null && !token.isBlank()) {
                    reqBuilder.header("Authorization", "Bearer " + token);
                }

                HttpResponse<String> resp = HTTP_CLIENT.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
                List<Payment> list = new ArrayList<>();
                if (resp.statusCode() != 200) {
                    System.out.println("GET payments -> " + resp.statusCode() + " | " + resp.body());
                    return list;
                }

                JSONObject root = new JSONObject(resp.body());
                JSONArray docs = root.optJSONArray("documents");
                if (docs == null) return list;

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject f = doc.optJSONObject("fields");
                    if (f == null) continue;

                    String docName = doc.optString("name", "");
                    String fallbackId = docName.contains("/")
                            ? docName.substring(docName.lastIndexOf('/') + 1)
                            : "PAY-" + i;

                    String payId = str(f, "paymentId", fallbackId);
                    String ordId = str(f, "orderId", "N/A");
                    double amt = num(f, "amount");
                    String st = str(f, "status", "Pending");
                    String rawDate = str(f, "date", "");
                    LocalDate dt = parseDateOrToday(rawDate);

                    double farmerAmt = num(f, "farmerAmount");
                    double transportAmt = num(f, "transportAmount");
                    if (farmerAmt <= 0.0 && transportAmt <= 0.0 && amt > 0.0) {
                        double[] derived = deriveSplitFromCustomerTotal(amt);
                        farmerAmt = derived[0];
                        transportAmt = derived[1];
                    }

                    list.add(new Payment(payId, ordId, amt, farmerAmt, transportAmt, dt, st));
                }
                return list;
            }
        };

        task.setOnSucceeded(ev -> {
            List<Payment> remote = task.getValue();
            if (remote != null && !remote.isEmpty()) {
                payments.setAll(remote);
                if (statusLabel != null) {
                    statusLabel.setText("Synced " + remote.size() + " payments from Firestore.");
                }
            } else if (statusLabel != null) {
                statusLabel.setText("Showing local payments.");
            }
            refreshPaymentsUI();
        });

        task.setOnFailed(ev -> {
            if (statusLabel != null) {
                statusLabel.setText("Offline • Showing local payments.");
            }
            refreshPaymentsUI();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static double[] deriveSplitFromCustomerTotal(double customerTotal) {
        BigDecimal total = BigDecimal.valueOf(Math.max(0.0, customerTotal))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal divisor = BigDecimal.ONE.add(TRANSPORT_RATE);
        BigDecimal farmer = total.divide(divisor, 2, RoundingMode.HALF_UP);
        BigDecimal transport = total.subtract(farmer).setScale(2, RoundingMode.HALF_UP);
        return new double[]{farmer.doubleValue(), transport.doubleValue()};
    }

    private static LocalDate parseDateOrToday(String raw) {
        if (raw == null || raw.isBlank()) return LocalDate.now();
        try {
            return LocalDate.parse(raw.trim());
        } catch (Exception ignored) {
            return LocalDate.now();
        }
    }

    private static boolean patchFields(String collection, String docId, JSONObject fields) throws Exception {
        if (docId == null || docId.isBlank()) return false;
        JSONObject body = new JSONObject().put("fields", fields);
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/" + collection + "/" + docId + "?key=" + API_KEY))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));

        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) {
            reqBuilder.header("Authorization", "Bearer " + token);
        }

        HttpResponse<String> resp = HTTP_CLIENT.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("PATCH " + collection + "/" + docId + " -> " + resp.statusCode() + " | " + resp.body());
        return resp.statusCode() >= 200 && resp.statusCode() < 300;
    }

    private static String str(JSONObject f, String key, String def) {
        JSONObject o = f.optJSONObject(key);
        return o == null ? def : o.optString("stringValue", def);
    }

    private static double num(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return 0.0;
        if (o.has("doubleValue")) return o.optDouble("doubleValue", 0.0);
        if (o.has("integerValue")) return o.optLong("integerValue", 0L);
        return 0.0;
    }

    private String getStatusColor(String status) {
        if (status.equalsIgnoreCase("Paid")) {
            return "#219653";
        } else if (status.equalsIgnoreCase("Cancelled")) {
            return "#d64545";
        } else {
            return "#d99a20";
        }
    }

    public static void addPayment(double amount, String status) {
        String id = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        double[] derived = deriveSplitFromCustomerTotal(amount);
        payments.add(new Payment(id, "N/A", amount, derived[0], derived[1], LocalDate.now(), status));
    }

    public static void addPayment(String paymentId, String orderId, double amount, String status) {
        double[] derived = deriveSplitFromCustomerTotal(amount);
        payments.add(new Payment(paymentId, orderId, amount, derived[0], derived[1], LocalDate.now(), status));
    }

    public static void updatePaymentStatus(String orderId, String status) {
        for (int i = payments.size() - 1; i >= 0; i--) {
            Payment payment = payments.get(i);
            boolean matchesOrder = orderId != null && !orderId.isBlank() && orderId.equals(payment.orderId);
            if (matchesOrder || payment.status.equalsIgnoreCase("Pending")) {
                payment.status = status;
                if (matchesOrder) break;
            }
        }
    }

    private static class Payment {
        String paymentId;
        String orderId;
        double amount;
        double farmerAmount;
        double transportAmount;
        LocalDate date;
        String status;

        Payment(
                String paymentId,
                String orderId,
                double amount,
                double farmerAmount,
                double transportAmount,
                LocalDate date,
                String status
        ) {
            this.paymentId = paymentId;
            this.orderId = orderId;
            this.amount = amount;
            this.farmerAmount = farmerAmount;
            this.transportAmount = transportAmount;
            this.date = date;
            this.status = status;
        }
    }
}