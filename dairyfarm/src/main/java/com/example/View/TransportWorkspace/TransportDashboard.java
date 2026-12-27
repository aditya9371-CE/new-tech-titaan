package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.View.Farmer.AddProduct.Product;
import com.example.View.HomePage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TransportDashboard extends Application {

    private static final String NEW_REQUESTS_HEADER =
            "1. Today's New Requests (Product Cards — Confirm or Reject)";
    private static final String DEFAULT_START_LOCATION = "Kothrud, Pune, Maharashtra";
    private static final String CLOUDINARY_CLOUD_NAME = "bxg4iebl";

    private enum ActiveSection { NEW_REQUESTS, SCHEDULED_PICKUPS }

    private record RequestCardEntry(
            String orderId, String productName, String productImage, String customerName,
            String startAddress, String destinationAddress, String summary,
            double transportAmount, double totalAmount, String status, String dateText
    ) {}

    private record PickupEntry(String id, String title, String subtitle, String status, String dateText) {}
    private record TodaySnapshot(List<RequestCardEntry> todayRequests, List<PickupEntry> todayPickups) {}
    private record ItemMeta(String name, String image) {}

    private final BorderPane root = new BorderPane();
    private final Map<String, Button> navButtons = new HashMap<>();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private Stage primaryStage;
    private Scene dashboardScene;
    private Button selectedButton;

    private ActiveSection activeSection = ActiveSection.NEW_REQUESTS;
    private TodaySnapshot latestSnapshot = new TodaySnapshot(List.of(), List.of());
    private String lastSelectedOrderId = "";
    private Timeline autoPollTimeline;

    private VBox requestsBoxCard, pickupsBoxCard, panel1RequestsList, panel2PickupsList;
    private Label newRequestsCountLabel, scheduledPickupsCountLabel, syncStatusLabel;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        openDashboardAfterAuth();
    }

    public void openDashboardAfterAuth() {
        root.setLeft(createSideNav());
        root.setCenter(getDashboardPage());
        if (dashboardScene == null) dashboardScene = new Scene(root);
        if (primaryStage != null) {
            primaryStage.setTitle("My Dairy Farm — Transport Manager");
            primaryStage.setScene(dashboardScene);
            primaryStage.setMaximized(true);
            primaryStage.show();
        }
        startAutoPolling();
    }

    private void startAutoPolling() {
        if (autoPollTimeline != null) autoPollTimeline.stop();
        autoPollTimeline = new Timeline(new KeyFrame(Duration.seconds(15), e -> fetchTodayTransportMetrics()));
        autoPollTimeline.setCycleCount(Timeline.INDEFINITE);
        autoPollTimeline.play();
    }

    private void redirectToHome() {
        if (autoPollTimeline != null) autoPollTimeline.stop();
        try {
            new HomePage().start(primaryStage != null ? primaryStage : new Stage());
        } catch (Exception e) {
            if (primaryStage != null) primaryStage.close();
        }
    }

    private VBox createSideNav() {
        Text heading = new Text("Transport Manager");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-fill: white;");

        String name = AuthController.Session.getName();
        String email = AuthController.Session.getEmail();
        String badgeText = (name != null && !name.isBlank()) ? name
                : (email != null && !email.isBlank() ? email : "Authorized Operator");
        Label userBadge = new Label(badgeText);
        userBadge.setWrapText(true);
        userBadge.setStyle("-fx-text-fill: #cbe8dc; -fx-font-size: 12px;");

        Button dashboard = navButton("Dashboard");
        Button collections = navButton("Collections");
        Button pickups = navButton("Product Pickups");
        Button trips = navButton("Trips & Batches");
        Button deliveryProgress = navButton("Delivery Progress");
        Button reports = navButton("Reports");
        Button profile = navButton("Profile");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setPadding(new Insets(10, 14, 10, 14));
        logoutBtn.setStyle("-fx-background-color: rgba(255,255,255,0.12);-fx-text-fill: white;-fx-font-size: 14px;-fx-font-weight: bold;-fx-background-radius: 8px;-fx-cursor: hand;");
        logoutBtn.setOnAction(e -> {
            AuthController.Session.clear();
            redirectToHome();
        });

        VBox sideNav = new VBox(14, heading, userBadge, dashboard, collections, pickups, trips, deliveryProgress, reports, profile, spacer, logoutBtn);
        sideNav.setAlignment(Pos.TOP_LEFT);
        sideNav.setPadding(new Insets(24, 16, 24, 16));
        sideNav.setPrefWidth(235);
        sideNav.setStyle("-fx-background-color: #114e3e;");
        selectButton(dashboard);
        return sideNav;
    }

    private Button navButton(String pageName) {
        Button button = new Button(pageName);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
        button.setStyle("-fx-background-color: transparent;-fx-text-fill: white;-fx-font-size: 15px;-fx-background-radius: 8px;-fx-cursor: hand;");
        button.setOnAction(e -> navigateAndSelect(pageName));
        navButtons.put(pageName, button);
        return button;
    }

    private void navigateAndSelect(String pageName) {
        navigate(pageName);
        Button btn = navButtons.get(pageName);
        if (btn != null) selectButton(btn);
    }

    private void selectButton(Button button) {
        if (selectedButton != null) {
            selectedButton.setStyle("-fx-background-color: transparent;-fx-text-fill: white;-fx-font-size: 15px;-fx-background-radius: 8px;-fx-cursor: hand;");
        }
        selectedButton = button;
        selectedButton.setStyle("-fx-background-color: #37a987;-fx-text-fill: white;-fx-font-size: 15px;-fx-font-weight: bold;-fx-background-radius: 8px;-fx-cursor: hand;");
    }

    private void navigate(String pageName) {
        switch (pageName) {
            case "Dashboard" -> root.setCenter(getDashboardPage());
            case "Collections" -> root.setCenter(new CollectionDetailsPage().getContent());
            case "Product Pickups" -> root.setCenter(new ProductPickupsPage().getContent());
            case "Trips & Batches" -> root.setCenter(new TripsPage().getContent());
            case "Delivery Progress" -> openRequestDetailsPage(resolveOrderIdForDeliveryProgress());
            case "Reports" -> root.setCenter(new TransportReportsPage().getContent());
            case "Profile" -> root.setCenter(new TransportProfilePage().getContent());
            default -> root.setCenter(getDashboardPage());
        }
    }

    private String resolveOrderIdForDeliveryProgress() {
        if (lastSelectedOrderId != null && !lastSelectedOrderId.isBlank()) return lastSelectedOrderId;
        if (!latestSnapshot.todayRequests().isEmpty()) return latestSnapshot.todayRequests().get(0).orderId();
        return "";
    }

    private void openRequestDetailsPage(String orderId) {
        if (orderId != null && !orderId.isBlank()) lastSelectedOrderId = orderId;
        Button btn = navButtons.get("Delivery Progress");
        if (btn != null) selectButton(btn);
        TransportRequestDetailsPage detailsPage = new TransportRequestDetailsPage(
                lastSelectedOrderId,
                () -> {
                    firestoreService.invalidateCache("orders");
                    firestoreService.invalidateCache("transport_requests");
                    navigateAndSelect("Dashboard");
                }
        );
        root.setCenter(detailsPage.getContent());
    }

    private ScrollPane getDashboardPage() {
        String managerName = AuthController.Session.getName();
        Label heading = new Label((managerName != null && !managerName.isBlank())
                ? "Good Morning, " + managerName : "Good Morning, Transport Manager");
        heading.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        syncStatusLabel = new Label("Syncing today's requests & pickups from Firestore...");
        syncStatusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        Button btnSchedule = actionButton("+ Schedule Collection");
        btnSchedule.setOnAction(e -> openScheduleCollectionDialog());

        Button btnRefresh = new Button("↻ Refresh");
        btnRefresh.setPadding(new Insets(10, 16, 10, 16));
        btnRefresh.setStyle("-fx-background-color: white;-fx-text-fill: #114e3e;-fx-font-size: 13px;-fx-font-weight: bold;-fx-border-color: #B7E4D2;-fx-border-radius: 8px;-fx-background-radius: 8px;-fx-cursor: hand;");
        btnRefresh.setOnAction(e -> fetchTodayTransportMetrics());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topRow = new HBox(12, new VBox(4, heading, syncStatusLabel), spacer, btnSchedule, btnRefresh);
        topRow.setAlignment(Pos.CENTER_LEFT);

        newRequestsCountLabel = new Label("0");
        scheduledPickupsCountLabel = new Label("0");

        requestsBoxCard = createBigBox("New Requests", newRequestsCountLabel, "#ebf9f5");
        requestsBoxCard.setOnMouseClicked(e -> { activeSection = ActiveSection.NEW_REQUESTS; updateBoxSelectionStyles(); renderTodayLists(); });

        pickupsBoxCard = createBigBox("Scheduled Pickups", scheduledPickupsCountLabel, "#e3edeb");
        pickupsBoxCard.setOnMouseClicked(e -> { activeSection = ActiveSection.SCHEDULED_PICKUPS; updateBoxSelectionStyles(); renderTodayLists(); });

        HBox boxesRow = new HBox(20, requestsBoxCard, pickupsBoxCard);
        HBox.setHgrow(requestsBoxCard, Priority.ALWAYS);
        HBox.setHgrow(pickupsBoxCard, Priority.ALWAYS);

        panel1RequestsList = createDetailPanel(NEW_REQUESTS_HEADER);
        panel2PickupsList = createDetailPanel("2. Today's Scheduled Pickups (Firestore)");

        VBox content = new VBox(20, topRow, boxesRow, panel1RequestsList, panel2PickupsList);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f8faf6;");

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");

        updateBoxSelectionStyles();
        fetchTodayTransportMetrics();
        return scroll;
    }

    private VBox createBigBox(String titleText, Label countLabel, String bgHex) {
        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");
        countLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #064E3B;");
        Label hint = new Label("Click to view today's list");
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");
        VBox box = new VBox(10, title, countLabel, hint);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(24));
        box.setMinHeight(140);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setStyle("-fx-background-color: " + bgHex + ";-fx-background-radius: 12px;-fx-border-color: #B7E4D2;-fx-border-width: 1.5px;-fx-border-radius: 12px;-fx-cursor: hand;");
        return box;
    }

    private void updateBoxSelectionStyles() {
        String selected = "-fx-background-color: #daf3ec;-fx-background-radius: 12px;-fx-border-color: #114e3e;-fx-border-width: 2.5px;-fx-border-radius: 12px;-fx-cursor: hand;";
        String normal = "-fx-background-color: #f3f7f5;-fx-background-radius: 12px;-fx-border-color: #cde3da;-fx-border-width: 1.5px;-fx-border-radius: 12px;-fx-cursor: hand;";
        requestsBoxCard.setStyle(activeSection == ActiveSection.NEW_REQUESTS ? selected : normal);
        pickupsBoxCard.setStyle(activeSection == ActiveSection.SCHEDULED_PICKUPS ? selected : normal);
    }

    private VBox createDetailPanel(String headerText) {
        Label header = new Label(headerText);
        header.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #064E3B;");
        VBox box = new VBox(12, header);
        box.setPadding(new Insets(18));
        box.setMinHeight(140);
        box.setStyle("-fx-background-color: white;-fx-border-color: #DDEFE2;-fx-border-width: 1.5px;-fx-border-radius: 12px;-fx-background-radius: 12px;");
        return box;
    }

    private Button actionButton(String text) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(10, 18, 10, 18));
        btn.setStyle("-fx-background-color: #114e3e;-fx-text-fill: white;-fx-font-size: 13px;-fx-font-weight: bold;-fx-background-radius: 8px;-fx-cursor: hand;");
        return btn;
    }

    private void openScheduleCollectionDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Schedule Milk Collection");
        dialog.setHeaderText("Store new pickup dynamically into Firestore (pickups)");
        ButtonType saveBtnType = new ButtonType("Save to Firestore", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        TextField farmerField = new TextField();
        farmerField.setPromptText("Farmer / Village Name");
        TextField slotField = new TextField("Morning");
        TextField litresField = new TextField();
        litresField.setPromptText("Litres (e.g. 120)");
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Scheduled", "In Transit", "Collected");
        statusBox.setValue("Scheduled");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Farmer Name:"), 0, 0); grid.add(farmerField, 1, 0);
        grid.add(new Label("Route Slot:"), 0, 1); grid.add(slotField, 1, 1);
        grid.add(new Label("Litres:"), 0, 2); grid.add(litresField, 1, 2);
        grid.add(new Label("Status:"), 0, 3); grid.add(statusBox, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(res -> {
            if (res != saveBtnType) return;
            String farmer = farmerField.getText().trim();
            String slot = slotField.getText().trim();
            String litresRaw = litresField.getText().trim();
            if (farmer.isEmpty() || litresRaw.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter farmer name and litres.").showAndWait();
                return;
            }
            double litres;
            try { litres = Double.parseDouble(litresRaw); } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.WARNING, "Please enter a valid numeric litres value.").showAndWait();
                return;
            }
            syncStatusLabel.setText("Saving pickup to Firestore...");
            Task<Boolean> pushTask = new Task<>() {
                @Override protected Boolean call() {
                    return firestoreService.upsertPickup("PKP-" + System.currentTimeMillis(), farmer, slot, litres, statusBox.getValue(), AuthController.Session.getUid());
                }
            };
            pushTask.setOnSucceeded(ev -> { if (Boolean.TRUE.equals(pushTask.getValue())) fetchTodayTransportMetrics(); });
            Thread t = new Thread(pushTask); t.setDaemon(true); t.start();
        });
    }

    private void fetchTodayTransportMetrics() {
        if (syncStatusLabel != null) syncStatusLabel.setText("Syncing today's orders & pickups from Firestore...");
        Task<TodaySnapshot> task = new Task<>() {
            @Override protected TodaySnapshot call() {
                LocalDate today = LocalDate.now(ZoneId.systemDefault());
                String currentUid = AuthController.Session.getUid();
                JSONArray orders = firestoreService.fetchAllOrders(true);
                JSONArray transportRequests = firestoreService.fetchTransportRequests();
                JSONArray pickups = firestoreService.fetchPickups();
                Map<String, String> imgLookup = buildProductImageLookup();

                Map<String, JSONObject> orderFieldsById = new HashMap<>();
                if (orders != null) {
                    for (int i = 0; i < orders.length(); i++) {
                        JSONObject doc = orders.optJSONObject(i);
                        JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                        if (f == null) continue;
                        String oid = firstNonBlank(FirestoreProductService.getStr(f, "orderId"), FirestoreProductService.extractDocId(doc.optString("name", ""), "ORD-" + i));
                        orderFieldsById.put(oid, f);
                    }
                }

                List<RequestCardEntry> todayRequests = new ArrayList<>();
                Set<String> seenOrderIds = new HashSet<>();
                Set<String> closedOrderIds = new HashSet<>();

                if (transportRequests != null) {
                    for (int i = 0; i < transportRequests.length(); i++) {
                        JSONObject doc = transportRequests.optJSONObject(i);
                        JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                        if (f == null) continue;
                        String orderId = firstNonBlank(FirestoreProductService.getStr(f, "orderId"), FirestoreProductService.extractDocId(doc.optString("name", ""), "TR-" + i));
                        String status = firstNonBlank(FirestoreProductService.getStr(f, "status"), "NEW");
                        String upper = status.toUpperCase();
                        if ("DELIVERED".equals(upper) || "CANCELLED".equals(upper) || "ACCEPTED".equals(upper) || "ESCALATED".equals(upper)) {
                            closedOrderIds.add(orderId);
                            continue;
                        }
                        if (currentUid != null && !currentUid.isBlank() && csvContains(FirestoreProductService.getStr(f, "rejectedByCsv"), currentUid)) continue;
                        String dateRaw = firstNonBlank(FirestoreProductService.getStr(f, "paidAt"), FirestoreProductService.getStr(f, "date"), FirestoreProductService.getStr(f, "createdAt"), FirestoreProductService.getStr(f, "updatedAt"));
                        if (!isSameDayAsToday(dateRaw, today) || !seenOrderIds.add(orderId)) continue;

                        JSONObject ord = orderFieldsById.get(orderId);
                        ItemMeta meta = extractFirstItemMeta(ord, imgLookup);
                        todayRequests.add(new RequestCardEntry(
                                orderId, meta.name(), meta.image(),
                                ord != null ? firstNonBlank(FirestoreProductService.getStr(ord, "customerName"), "Customer") : "Customer",
                                resolveStartAddress(f, ord), resolveDestinationAddress(f, ord),
                                ord != null ? firstNonBlank(FirestoreProductService.getStr(ord, "summary"), meta.name()) : meta.name(),
                                FirestoreProductService.getNum(f, "transportAmount"),
                                ord != null ? FirestoreProductService.getNum(ord, "totalAmount") : 0.0,
                                status, today.toString()
                        ));
                    }
                }

                if (orders != null) {
                    for (Map.Entry<String, JSONObject> e : orderFieldsById.entrySet()) {
                        String orderId = e.getKey();
                        JSONObject f = e.getValue();
                        if (closedOrderIds.contains(orderId) || !seenOrderIds.add(orderId)) continue;
                        String dateRaw = firstNonBlank(FirestoreProductService.getStr(f, "confirmedAt"), FirestoreProductService.getStr(f, "createdAt"), FirestoreProductService.getStr(f, "orderDate"), FirestoreProductService.getStr(f, "updatedAt"));
                        if (!isSameDayAsToday(dateRaw, today)) continue;
                        String lo = firstNonBlank(FirestoreProductService.getStr(f, "orderStatus"), FirestoreProductService.getStr(f, "status")).toLowerCase();
                        String lp = FirestoreProductService.getStr(f, "paymentStatus").toLowerCase();
                        if (lo.contains("deliver") || lo.contains("cancel") || lo.contains("complet") || lo.contains("assign") || lo.contains("schedule")) continue;
                        if (!("paid".equals(lp) || lo.contains("confirm") || lo.contains("paid") || lo.contains("reassign"))) continue;
                        ItemMeta meta = extractFirstItemMeta(f, imgLookup);
                        todayRequests.add(new RequestCardEntry(
                                orderId, meta.name(), meta.image(),
                                firstNonBlank(FirestoreProductService.getStr(f, "customerName"), "Customer"),
                                resolveStartAddress(null, f), resolveDestinationAddress(null, f),
                                firstNonBlank(FirestoreProductService.getStr(f, "summary"), meta.name()),
                                FirestoreProductService.getNum(f, "transportAmount"), FirestoreProductService.getNum(f, "totalAmount"),
                                "PAID • NEW REQUEST", today.toString()
                        ));
                    }
                }

                List<PickupEntry> todayPickups = new ArrayList<>();
                if (pickups != null) {
                    for (int i = 0; i < pickups.length(); i++) {
                        JSONObject doc = pickups.optJSONObject(i);
                        JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                        if (f == null) continue;
                        String dateRaw = firstNonBlank(FirestoreProductService.getStr(f, "scheduledDate"), FirestoreProductService.getStr(f, "date"), FirestoreProductService.getStr(f, "createdAt"), FirestoreProductService.getStr(f, "updatedAt"));
                        if (!isSameDayAsToday(dateRaw, today)) continue;
                        String id = firstNonBlank(FirestoreProductService.getStr(f, "pickupId"), FirestoreProductService.extractDocId(doc.optString("name", ""), "PKP-" + i));
                        String farmer = firstNonBlank(FirestoreProductService.getStr(f, "farmerName"), "Farmer / Village");
                        String slot = firstNonBlank(FirestoreProductService.getStr(f, "routeSlot"), "Morning");
                        todayPickups.add(new PickupEntry(id, farmer + " (" + slot + ")", String.format("%.0f L", FirestoreProductService.getNum(f, "litres")), firstNonBlank(FirestoreProductService.getStr(f, "status"), "Scheduled"), today.toString()));
                    }
                }
                return new TodaySnapshot(todayRequests, todayPickups);
            }
        };

        task.setOnSucceeded(ev -> {
            TodaySnapshot snap = task.getValue();
            if (snap == null) return;
            latestSnapshot = snap;
            newRequestsCountLabel.setText(String.valueOf(snap.todayRequests().size()));
            scheduledPickupsCountLabel.setText(String.valueOf(snap.todayPickups().size()));
            renderTodayLists();
            syncStatusLabel.setText("Synced today's Firestore data (auto-refresh 15s).");
        });
        Thread worker = new Thread(task); worker.setDaemon(true); worker.start();
    }

    private Map<String, String> buildProductImageLookup() {
        Map<String, String> map = new HashMap<>();
        try {
            for (Product p : firestoreService.fetchAllProducts()) {
                if (p.getName() != null && p.getImagePath() != null && !p.getImagePath().isBlank()) {
                    map.put(p.getName().trim().toLowerCase(), p.getImagePath().trim());
                }
            }
        } catch (Exception ignored) {}
        return map;
    }

    private String resolveStartAddress(JSONObject tr, JSONObject ord) {
        return firstNonBlank(FirestoreProductService.getStr(tr, "pickupAddress"), FirestoreProductService.getStr(tr, "startAddress"), FirestoreProductService.getStr(tr, "hubAddress"), FirestoreProductService.getStr(ord, "pickupAddress"), FirestoreProductService.getStr(ord, "sourceAddress"), FirestoreProductService.getStr(ord, "farmerAddress"), DEFAULT_START_LOCATION);
    }

    private String resolveDestinationAddress(JSONObject tr, JSONObject ord) {
        return firstNonBlank(FirestoreProductService.getStr(ord, "address"), FirestoreProductService.getStr(ord, "deliveryAddress"), FirestoreProductService.getStr(ord, "shippingAddress"), FirestoreProductService.getStr(tr, "destinationAddress"), FirestoreProductService.getStr(tr, "address"), "Customer Address Not Set");
    }

    private ItemMeta extractFirstItemMeta(JSONObject ord, Map<String, String> lookup) {
        if (ord == null) return new ItemMeta("Dairy Product", "");
        JSONObject itemsField = ord.optJSONObject("items");
        JSONArray values = (itemsField != null && itemsField.optJSONObject("arrayValue") != null) ? itemsField.optJSONObject("arrayValue").optJSONArray("values") : null;
        String name = firstNonBlank(FirestoreProductService.getStr(ord, "summary"), "Dairy Product");
        String img = "";
        if (values != null && values.length() > 0) {
            JSONObject mapVal = values.optJSONObject(0);
            JSONObject f = (mapVal != null && mapVal.optJSONObject("mapValue") != null) ? mapVal.optJSONObject("mapValue").optJSONObject("fields") : null;
            if (f != null) {
                name = firstNonBlank(FirestoreProductService.getStr(f, "name"), name);
                img = firstNonBlank(FirestoreProductService.getStr(f, "imageUrl"), FirestoreProductService.getStr(f, "imagePath"), FirestoreProductService.getStr(f, "photoPublicId"));
            }
        }
        if (img.isBlank() && lookup != null) img = lookup.getOrDefault(name.trim().toLowerCase(), "");
        return new ItemMeta(name, img);
    }

    private void renderTodayLists() {
        renderRequestCardsPanel(panel1RequestsList, latestSnapshot.todayRequests(), activeSection == ActiveSection.NEW_REQUESTS);
        populatePickupsPanel(panel2PickupsList, latestSnapshot.todayPickups(), activeSection == ActiveSection.SCHEDULED_PICKUPS);
    }

    private void renderRequestCardsPanel(VBox panel, List<RequestCardEntry> items, boolean highlighted) {
        Label header = new Label(NEW_REQUESTS_HEADER + (highlighted ? "  •  Selected" : ""));
        header.setStyle("-fx-font-size: 17px;-fx-font-weight: bold;-fx-text-fill: " + (highlighted ? "#114e3e;" : "#4f6358;"));
        panel.getChildren().setAll(header);
        panel.setStyle("-fx-background-color: white;-fx-border-color: " + (highlighted ? "#114e3e;" : "#DDEFE2;") + "-fx-border-width: " + (highlighted ? "2px;" : "1.5px;") + "-fx-border-radius: 12px;-fx-background-radius: 12px;");
        if (items == null || items.isEmpty()) {
            Label empty = new Label("No new transport requests for today.");
            empty.setStyle("-fx-text-fill: #6b7c73; -fx-font-size: 13px;");
            panel.getChildren().add(empty);
            return;
        }
        for (RequestCardEntry entry : items) panel.getChildren().add(createProductRequestCard(entry));
    }

    private HBox createProductRequestCard(RequestCardEntry entry) {
        StackPane photoBox = createProductPhotoBox(entry.productName(), entry.productImage());
        Label title = new Label(entry.productName());
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");
        Label chip = new Label(entry.status());
        chip.setStyle("-fx-background-color: #e6f4ee;-fx-text-fill: #114e3e;-fx-font-size: 11px;-fx-font-weight: bold;-fx-padding: 4 10;-fx-background-radius: 999px;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox titleRow = new HBox(10, title, sp, chip); titleRow.setAlignment(Pos.CENTER_LEFT);

        Button confirmBtn = new Button("Confirm (Add to Scheduled Pickups)");
        confirmBtn.setStyle("-fx-background-color: #219653;-fx-text-fill: white;-fx-font-weight: bold;-fx-padding: 8 14;-fx-background-radius: 8px;-fx-cursor: hand;");
        confirmBtn.setOnAction(e -> { e.consume(); handleConfirmRequest(entry.orderId(), confirmBtn); });

        Button rejectBtn = new Button("Reject (Send to Next Manager)");
        rejectBtn.setStyle("-fx-background-color: #d64545;-fx-text-fill: white;-fx-font-weight: bold;-fx-padding: 8 14;-fx-background-radius: 8px;-fx-cursor: hand;");
        rejectBtn.setOnAction(e -> { e.consume(); handleRejectRequest(entry.orderId(), rejectBtn); });

        Button detailsBtn = new Button("Details / Map");
        detailsBtn.setStyle("-fx-background-color: white;-fx-text-fill: #114e3e;-fx-font-weight: bold;-fx-border-color: #B7E4D2;-fx-border-radius: 8px;-fx-padding: 8 12;-fx-background-radius: 8px;-fx-cursor: hand;");
        detailsBtn.setOnAction(e -> { e.consume(); openRequestDetailsPage(entry.orderId()); });

        VBox col = new VBox(5,
                titleRow,
                new Label("Order ID: " + entry.orderId() + "  •  Customer: " + entry.customerName()),
                new Label("From (Start): " + entry.startAddress()),
                new Label("To (User Address): " + entry.destinationAddress()),
                new Label("Items: " + entry.summary()),
                new Label("Transport Fee (20%): ₹" + String.format("%.2f", entry.transportAmount()) + (entry.totalAmount() > 0 ? "  |  Total: ₹" + String.format("%.2f", entry.totalAmount()) : "")),
                new HBox(10, confirmBtn, rejectBtn, detailsBtn)
        );
        HBox.setHgrow(col, Priority.ALWAYS);

        HBox card = new HBox(16, photoBox, col);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: #f8faf6;-fx-border-color: #dce9e1;-fx-border-width: 1.2px;-fx-border-radius: 12px;-fx-background-radius: 12px;");
        return card;
    }

    private String resolveImageUrl(String ref) {
        if (ref == null || ref.isBlank()) return "";
        String t = ref.trim();
        if (t.startsWith("http://") || t.startsWith("https://") || t.startsWith("file:")) return t;
        File local = new File(t);
        if (local.exists() && local.isFile()) return local.toURI().toString();
        String id = t.replaceAll("^/+", "");
        if (!id.contains(".")) id += ".jpg";
        return "https://res.cloudinary.com/" + CLOUDINARY_CLOUD_NAME + "/image/upload/" + id;
    }

    private StackPane createProductPhotoBox(String name, String ref) {
        StackPane box = new StackPane();
        box.setPrefSize(108, 108);
        box.setStyle("-fx-background-color: #e6f2ec;-fx-background-radius: 10px;-fx-border-color: #c8dfd4;-fx-border-radius: 10px;");
        Label fallback = new Label(buildInitials(name));
        fallback.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");
        box.getChildren().add(fallback);
        String url = resolveImageUrl(ref);
        if (!url.isBlank()) {
            try {
                Image img = new Image(url, 104, 104, true, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(104); iv.setFitHeight(104); iv.setPreserveRatio(true);
                img.errorProperty().addListener((o, ov, err) -> { if (Boolean.TRUE.equals(err)) box.getChildren().setAll(fallback); });
                box.getChildren().setAll(iv);
            } catch (Exception ignored) {}
        }
        return box;
    }

    private void handleConfirmRequest(String orderId, Button btn) {
        btn.setDisable(true);
        Task<Boolean> task = new Task<>() { @Override protected Boolean call() { return firestoreService.confirmTransportRequestToPickup(orderId); } };
        task.setOnSucceeded(ev -> {
            if (Boolean.TRUE.equals(task.getValue())) { activeSection = ActiveSection.SCHEDULED_PICKUPS; updateBoxSelectionStyles(); fetchTodayTransportMetrics(); }
            else btn.setDisable(false);
        });
        Thread t = new Thread(task); t.setDaemon(true); t.start();
    }

    private void handleRejectRequest(String orderId, Button btn) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Transport Request");
        dialog.setHeaderText("Order " + orderId + " पुढच्या Transport Manager कडे पाठवायचे का?");
        dialog.setContentText("Reason (optional):");
        dialog.showAndWait().ifPresent(reason -> {
            btn.setDisable(true);
            Task<Boolean> task = new Task<>() { @Override protected Boolean call() { return firestoreService.rejectTransportRequestToNextManager(orderId, reason); } };
            task.setOnSucceeded(ev -> { if (Boolean.TRUE.equals(task.getValue())) fetchTodayTransportMetrics(); else btn.setDisable(false); });
            Thread t = new Thread(task); t.setDaemon(true); t.start();
        });
    }

    private void populatePickupsPanel(VBox panel, List<PickupEntry> items, boolean highlighted) {
        Label header = new Label("2. Today's Scheduled Pickups (Firestore)" + (highlighted ? "  •  Selected" : ""));
        header.setStyle("-fx-font-size: 17px;-fx-font-weight: bold;-fx-text-fill: " + (highlighted ? "#114e3e;" : "#4f6358;"));
        panel.getChildren().setAll(header);
        panel.setStyle("-fx-background-color: white;-fx-border-color: " + (highlighted ? "#114e3e;" : "#DDEFE2;") + "-fx-border-width: " + (highlighted ? "2px;" : "1.5px;") + "-fx-border-radius: 12px;-fx-background-radius: 12px;");
        if (items == null || items.isEmpty()) {
            Label empty = new Label("No scheduled pickups for today in Firestore.");
            empty.setStyle("-fx-text-fill: #6b7c73; -fx-font-size: 13px;");
            panel.getChildren().add(empty);
            return;
        }
        for (PickupEntry entry : items) {
            VBox info = new VBox(2, new Label(entry.title()), new Label(entry.subtitle() + "  |  " + entry.dateText()));
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
            Label badge = new Label(entry.status());
            badge.setStyle("-fx-background-color: #e6f4ee;-fx-text-fill: #114e3e;-fx-font-size: 11px;-fx-font-weight: bold;-fx-padding: 4 10;-fx-background-radius: 999px;");
            HBox row = new HBox(10, info, sp, badge);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(10, 12, 10, 12));
            row.setStyle("-fx-background-color: #f8faf6;-fx-border-color: #e5ece4;-fx-border-radius: 10px;-fx-background-radius: 10px;");
            panel.getChildren().add(row);
        }
    }

    private String buildInitials(String name) {
        if (name == null || name.isBlank()) return "DP";
        String[] parts = name.trim().split("\\s+");
        return parts.length == 1 ? parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase()
                : (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private boolean csvContains(String csv, String target) {
        if (csv == null || csv.isBlank() || target == null || target.isBlank()) return false;
        for (String p : csv.split(",")) if (p.trim().equalsIgnoreCase(target.trim())) return true;
        return false;
    }

    private boolean isSameDayAsToday(String rawDate, LocalDate today) {
        if (rawDate == null || rawDate.isBlank()) return false;
        String t = rawDate.trim();
        try { return OffsetDateTime.parse(t).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate().equals(today); } catch (Exception ignored) {}
        if (t.length() >= 10) { try { return LocalDate.parse(t.substring(0, 10)).equals(today); } catch (Exception ignored) {} }
        return false;
    }

    private String firstNonBlank(String... values) {
        for (String v : values) if (v != null && !v.isBlank()) return v.trim();
        return "";
    }
}