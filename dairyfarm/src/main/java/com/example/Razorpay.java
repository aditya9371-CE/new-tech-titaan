// package com.example;

// import java.awt.Desktop;
// import java.net.URI;
// import java.net.http.HttpClient;
// import java.net.http.HttpRequest;
// import java.net.http.HttpResponse;
// import java.nio.charset.StandardCharsets;
// import java.util.Base64;

// import org.json.JSONObject;

// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// import javafx.scene.Parent;
// import javafx.scene.control.Alert;
// import javafx.scene.control.Button;
// import javafx.scene.control.Label;
// import javafx.scene.control.TextField;
// import javafx.scene.layout.VBox;

// public class Razorpay {

//     private static final String DEFAULT_KEY_ID = "rzp_test_UEn0byK9Af6Fak";
//     private static final String DEFAULT_KEY_SECRET = "c16shkIM3u1tYN9tvNbAZYAE";

//     private static String resolveKeyId() {
//         String env = System.getenv("RAZORPAY_KEY_ID");
//         return (env == null || env.isBlank()) ? DEFAULT_KEY_ID : env.trim();
//     }

//     private static String resolveKeySecret() {
//         String env = System.getenv("RAZORPAY_KEY_SECRET");
//         return (env == null || env.isBlank()) ? DEFAULT_KEY_SECRET : env.trim();
//     }

//     public Parent getView() {

//         Label titleLabel = new Label("Razorpay Payment");
//         titleLabel.setStyle(
//                 "-fx-font-size: 28px;" +
//                 "-fx-font-weight: bold;"
//         );

//         Label amountLabel = new Label("Enter Amount");

//         TextField amountField = new TextField();
//         amountField.setPromptText("Enter amount");
//         amountField.setMaxWidth(320);
//         amountField.setStyle(
//                 "-fx-padding: 12px;" +
//                 "-fx-font-size: 15px;"
//         );

//         Button payButton = new Button("Pay Now");
//         payButton.setStyle(
//                 "-fx-background-color: #2563EB;" +
//                 "-fx-text-fill: white;" +
//                 "-fx-font-size: 16px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-padding: 12px 40px;" +
//                 "-fx-background-radius: 8px;"
//         );

//         payButton.setOnAction(event -> {
//             try {
//                 String amountText = amountField.getText();
//                 if (amountText == null || amountText.trim().isEmpty()) {
//                     showError("Please enter amount");
//                     return;
//                 }

//                 double amount = Double.parseDouble(amountText.trim());
//                 if (amount <= 0) {
//                     showError("Please enter valid amount");
//                     return;
//                 }

//                 startPaymentLink(amount, null, "AI Startup Builder Payment");
//             } catch (NumberFormatException e) {
//                 showError("Amount must be a number");
//             } catch (Exception e) {
//                 e.printStackTrace();
//                 showError(e.getMessage() != null ? e.getMessage() : "Unable to start payment");
//             }
//         });

//         VBox root = new VBox(
//                 20,
//                 titleLabel,
//                 amountLabel,
//                 amountField,
//                 payButton
//         );

//         root.setAlignment(Pos.CENTER);
//         root.setPadding(new Insets(40));
//         root.setStyle("-fx-background-color: #F5F7FB;");

//         return root;
//     }

//     public static String startPaymentLink(
//             double amount,
//             String orderId,
//             String description
//     ) throws Exception {
//         String shortUrl = createPaymentLink(amount, orderId, description);

//         if (Desktop.isDesktopSupported()) {
//             Desktop.getDesktop().browse(new URI(shortUrl));
//         }

//         return shortUrl;
//     }

//     public static String createPaymentLink(
//             double amount,
//             String orderId,
//             String description
//     ) throws Exception {

//         if (amount <= 0) {
//             throw new IllegalArgumentException("Amount must be greater than 0.");
//         }

//         long amountInPaise = Math.round(amount * 100);

//         JSONObject requestBody = new JSONObject();
//         requestBody.put("amount", amountInPaise);
//         requestBody.put("currency", "INR");
//         requestBody.put(
//                 "description",
//                 (description == null || description.isBlank())
//                         ? (orderId == null || orderId.isBlank()
//                                 ? "AI Startup Builder Payment"
//                                 : "My Dairy Farm - Order " + orderId)
//                         : description
//         );

//         if (orderId != null && !orderId.isBlank() && !"N/A".equalsIgnoreCase(orderId)) {
//             requestBody.put("reference_id", orderId);
//         }

//         String credentials = resolveKeyId() + ":" + resolveKeySecret();
//         String encodedCredentials = Base64.getEncoder()
//                 .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

//         HttpRequest request = HttpRequest.newBuilder()
//                 .uri(URI.create("https://api.razorpay.com/v1/payment_links"))
//                 .header("Authorization", "Basic " + encodedCredentials)
//                 .header("Content-Type", "application/json")
//                 .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
//                 .build();

//         HttpClient client = HttpClient.newHttpClient();
//         HttpResponse<String> response =
//                 client.send(request, HttpResponse.BodyHandlers.ofString());

//         System.out.println("Razorpay Response : " + response.body());

//         if (response.statusCode() < 200 || response.statusCode() >= 300) {
//             throw new RuntimeException("Razorpay Error : " + response.body());
//         }

//         JSONObject responseJson = new JSONObject(response.body());
//         return responseJson.getString("short_url");
//     }

//     private static void showError(String message) {
//         Alert alert = new Alert(Alert.AlertType.ERROR);
//         alert.setTitle("Payment Error");
//         alert.setHeaderText(null);
//         alert.setContentText(message);
//         alert.showAndWait();
//     }
// }

package com.example;

import com.example.Controller.AuthController;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.json.JSONObject;

import java.awt.Desktop;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

public class Razorpay {

    private static final String DEFAULT_KEY_ID = "rzp_test_UEn0byK9Af6Fak";
    private static final String DEFAULT_KEY_SECRET = "c16shkIM3u1tYN9tvNbAZYAE";
    private static final String PAYMENT_LINKS_URL = "https://api.razorpay.com/v1/payment_links";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public record PaymentLinkResult(String id, String shortUrl, String status) {}

    private static String resolveKeyId() {
        String env = System.getenv("RAZORPAY_KEY_ID");
        return (env == null || env.isBlank()) ? DEFAULT_KEY_ID : env.trim();
    }

    private static String resolveKeySecret() {
        String env = System.getenv("RAZORPAY_KEY_SECRET");
        return (env == null || env.isBlank()) ? DEFAULT_KEY_SECRET : env.trim();
    }

    public Parent getView() {

        Label titleLabel = new Label("Razorpay Payment");
        titleLabel.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;"
        );

        Label amountLabel = new Label("Enter Amount (₹)");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");
        amountField.setMaxWidth(320);
        amountField.setStyle(
                "-fx-padding: 12px;" +
                "-fx-font-size: 15px;"
        );

        Button payButton = new Button("Pay Now");
        payButton.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px 40px;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;"
        );

        payButton.setOnAction(event -> {
            String amountText = amountField.getText();
            if (amountText == null || amountText.trim().isEmpty()) {
                showError("Please enter amount");
                return;
            }

            final double amount;
            try {
                amount = Double.parseDouble(amountText.trim());
            } catch (NumberFormatException e) {
                showError("Amount must be a number");
                return;
            }

            if (amount <= 0) {
                showError("Please enter valid amount");
                return;
            }

            payButton.setDisable(true);
            payButton.setText("Creating Link...");

            Task<PaymentLinkResult> task = new Task<>() {
                @Override
                protected PaymentLinkResult call() throws Exception {
                    PaymentLinkResult result = createPaymentLinkDetails(amount, null, "My Dairy Farm Payment");
                    openInBrowser(result.shortUrl());
                    return result;
                }
            };

            task.setOnSucceeded(ev -> {
                payButton.setDisable(false);
                payButton.setText("Pay Now");
                PaymentLinkResult res = task.getValue();
                if (res != null) {
                    showInfo(
                            "Payment Link Ready",
                            "Link ID: " + res.id() + "\nURL: " + res.shortUrl()
                    );
                }
            });

            task.setOnFailed(ev -> {
                payButton.setDisable(false);
                payButton.setText("Pay Now");
                Throwable ex = task.getException();
                showError(ex != null && ex.getMessage() != null
                        ? ex.getMessage()
                        : "Unable to start payment");
            });

            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });

        VBox root = new VBox(
                20,
                titleLabel,
                amountLabel,
                amountField,
                payButton
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #F5F7FB;");

        return root;
    }

    public static String startPaymentLink(
            double amount,
            String orderId,
            String description
    ) throws Exception {
        PaymentLinkResult result = createPaymentLinkDetails(amount, orderId, description);
        openInBrowser(result.shortUrl());
        return result.shortUrl();
    }

    public static String createPaymentLink(
            double amount,
            String orderId,
            String description
    ) throws Exception {
        return createPaymentLinkDetails(amount, orderId, description).shortUrl();
    }

    public static PaymentLinkResult createPaymentLinkDetails(
            double amount,
            String orderId,
            String description
    ) throws Exception {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }

        long amountInPaise = Math.round(amount * 100);

        String finalDescription = (description == null || description.isBlank())
                ? (orderId == null || orderId.isBlank()
                        ? "My Dairy Farm Payment"
                        : "My Dairy Farm - Order " + orderId)
                : description.trim();

        JSONObject requestBody = new JSONObject();
        requestBody.put("amount", amountInPaise);
        requestBody.put("currency", "INR");
        requestBody.put("description", finalDescription);
        requestBody.put("accept_partial", false);
        requestBody.put("reminder_enable", true);

        if (orderId != null && !orderId.isBlank() && !"N/A".equalsIgnoreCase(orderId)) {
            requestBody.put("reference_id", orderId.trim());
        }

        JSONObject notes = new JSONObject();
        if (orderId != null && !orderId.isBlank()) {
            notes.put("order_id", orderId.trim());
        }
        String uid = AuthController.Session.getUid();
        if (uid != null && !uid.isBlank()) {
            notes.put("customer_uid", uid.trim());
        }
        if (!notes.isEmpty()) {
            requestBody.put("notes", notes);
        }

        String sessionName = AuthController.Session.getName();
        String sessionEmail = AuthController.Session.getEmail();
        JSONObject customer = new JSONObject();
        if (sessionName != null && !sessionName.isBlank()) {
            customer.put("name", sessionName.trim());
        }
        if (sessionEmail != null && sessionEmail.contains("@")) {
            customer.put("email", sessionEmail.trim());
        }
        if (!customer.isEmpty()) {
            requestBody.put("customer", customer);
        }

        String credentials = resolveKeyId() + ":" + resolveKeySecret();
        String encodedCredentials = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(PAYMENT_LINKS_URL))
                .timeout(Duration.ofSeconds(25))
                .header("Authorization", "Basic " + encodedCredentials)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response =
                HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Razorpay Response : " + response.body());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Razorpay Error (" + response.statusCode() + "): " + response.body());
        }

        JSONObject responseJson = new JSONObject(response.body());
        String shortUrl = responseJson.optString("short_url", "");
        if (shortUrl.isBlank()) {
            throw new RuntimeException("Razorpay did not return short_url: " + response.body());
        }

        String id = responseJson.optString("id", "plink_" + System.currentTimeMillis());
        String status = responseJson.optString("status", "created");
        return new PaymentLinkResult(id, shortUrl, status);
    }

    private static void openInBrowser(String url) {
        try {
            if (url != null && !url.isBlank() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            System.out.println("Could not auto-open browser for URL: " + url + " (" + e.getMessage() + ")");
        }
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payment Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}