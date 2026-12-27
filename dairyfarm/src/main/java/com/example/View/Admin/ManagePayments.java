package com.example.View.Admin;

import com.example.Controller.FirestoreProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ManagePayments {

    // Clean Light Theme with Forest Green & Soft Light Gold + Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "#f7faf8";
    private static final String CARD_BG = "#fcfdfb";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String GOLD_ACCENT = "#d8b874";
    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";

    private static final String[][] ROW_PALETTES = {
            {"#e4f5ec", "#0f5c3e", "#cbead9"},
            {"#fff5dc", "#8a5a08", "#f7e2ad"},
            {"#e5f0fa", "#1b558a", "#cde2f5"},
            {"#f2e9fb", "#5d2e8c", "#dfd0f2"},
            {"#e6f6f4", "#0e665f", "#c9eae6"}
    };

    private final ObservableList<Order> orderList = FXCollections.observableArrayList();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TableView<Order> table;
    private TextField searchField;
    private Label totalOrders;
    private Label statusLabel;

    public VBox getContent() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. COLORFUL HEADER BOX WITH DISTINCT REFRESH BUTTON =====
        Label eyebrow = new Label("MY DAIRY FARM  •  ADMIN ORDERS");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fff9eb;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-radius: 20;"
        );

        Label heading = new Label("Manage Orders");
        heading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 31px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label subtitle = new Label("View customer orders and sync status updates with Firestore.");
        subtitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        statusLabel = new Label("●  Syncing orders from Firestore...");
        statusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        VBox titleBox = new VBox(5, eyebrow, heading, subtitle, statusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refreshButton = new Button("↻   Refresh");
        applyActionButton(
                refreshButton,
                "linear-gradient(to right, #168065, #1f9e7e)", "#ffffff",
                "linear-gradient(to right, #10634e, #168065)", "#fff9eb",
                "#a9dfd0"
        );
        refreshButton.setOnAction(e -> fetchOrdersFromFirestore());

        HBox headerBox = new HBox(18, titleBox, headerSpacer, refreshButton);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(22, 28, 22, 28));
        headerBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #bfe8d3 0%, #d9f2e5 52%, #f6e4b8 100%);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        );
        headerBox.setEffect(softShadow());

        // ===== 2. SEARCH & COLORFUL TOTAL ORDERS TOOLBAR =====
        searchField = new TextField();
        searchField.setPromptText("Search order ID, customer name or status...");
        searchField.setPrefHeight(43);
        searchField.setPrefWidth(360);
        searchField.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;" +
                "-fx-padding: 6 14;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;"
        );

        Button searchButton = new Button("Search");
        applyActionButton(
                searchButton,
                GREEN_MID, "#ffffff",
                GREEN_DARK, "#fff9eb",
                GOLD_LIGHT
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalOrders = new Label("Total Orders: 0");
        totalOrders.setPadding(new Insets(10, 18, 10, 18));
        totalOrders.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-background-color: linear-gradient(to right, #c6eed9, #f7e3a8);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;"
        );
        totalOrders.setEffect(softShadow());
        updateOrderCount();

        HBox searchBox = new HBox(12, searchField, searchButton, spacer, totalOrders);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        // ===== 3. TABLE WITH MULTI-COLORED ROWS & CENTERED DATA =====
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No orders found in Firestore."));
        table.setFixedCellSize(48);
        table.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;" +
                "-fx-table-cell-border-color: transparent;"
        );

        TableColumn<Order, String> idColumn = new TableColumn<>("Order ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));

        TableColumn<Order, String> customerColumn = new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<Order, String> productColumn = new TableColumn<>("Products");
        productColumn.setCellValueFactory(new PropertyValueFactory<>("products"));

        TableColumn<Order, LocalDate> dateColumn = new TableColumn<>("Order Date");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));

        TableColumn<Order, Double> amountColumn = new TableColumn<>("Amount (₹)");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<Order, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        stylePaletteColumn(idColumn, true, true);
        stylePaletteColumn(customerColumn, false, false);
        stylePaletteColumn(productColumn, false, false);
        stylePaletteColumn(dateColumn, false, false);
        stylePaletteColumn(amountColumn, false, true);
        stylePaletteColumn(statusColumn, true, false);

        table.getColumns().addAll(
                idColumn,
                customerColumn,
                productColumn,
                dateColumn,
                amountColumn,
                statusColumn
        );
        table.setItems(orderList);

        VBox tableCard = new VBox(12, table);
        tableCard.setPadding(new Insets(14));
        tableCard.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 18;"
        );
        tableCard.setEffect(softShadow());
        VBox.setVgrow(table, Priority.ALWAYS);

        searchButton.setOnAction(e -> searchOrders(searchField.getText()));
        searchField.setOnAction(e -> searchOrders(searchField.getText()));
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchOrders(newVal));

        // ===== 4. ACTION BUTTONS BOX =====
        Button detailsButton = new Button("View Details");
        Button updateButton = new Button("Update Status");

        applyActionButton(
                detailsButton,
                GREEN_MID, "#ffffff",
                GREEN_DARK, "#fff9eb",
                GOLD_LIGHT
        );
        applyActionButton(
                updateButton,
                "#fff9eb", GREEN_DARK,
                "#f5e8c8", GREEN_DARK,
                GOLD_ACCENT
        );

        updateButton.setOnAction(e -> updateOrderStatus(updateButton));
        detailsButton.setOnAction(e -> showOrderDetails());

        HBox actions = new HBox(14, detailsButton, updateButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(14, 18, 14, 18));
        actions.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 16;"
        );
        actions.setEffect(softShadow());

        page.getChildren().addAll(
                headerBox,
                searchBox,
                tableCard,
                actions
        );
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        fetchOrdersFromFirestore();
        return page;
    }

    private <T> void stylePaletteColumn(TableColumn<Order, T> col, boolean accentText, boolean isAmount) {
        col.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                int rowIndex = getTableRow() != null ? getTableRow().getIndex() : getIndex();
                boolean selected = getTableRow() != null && getTableRow().isSelected();
                String[] palette = ROW_PALETTES[Math.max(0, rowIndex) % ROW_PALETTES.length];

                String text = isAmount && item instanceof Number n
                        ? "₹" + String.format("%,.2f", n.doubleValue())
                        : String.valueOf(item);

                setText(text);
                setAlignment(Pos.CENTER);

                String bg = selected ? palette[2] : palette[0];
                String fg = accentText ? palette[1] : GREEN_DARK;

                setStyle(
                        "-fx-font-family: " + FONT_FAMILY + ";" +
                        "-fx-font-size: 13.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + fg + ";" +
                        "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: transparent transparent #e8dec5 transparent;" +
                        "-fx-border-width: 0 0 1 0;" +
                        "-fx-padding: 8 12;"
                );
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (!isEmpty() && getItem() != null) {
                    updateItem(getItem(), false);
                }
            }
        });
    }

    private void applyActionButton(Button btn,
                                   String baseBg, String baseText,
                                   String hoverBg, String hoverText,
                                   String borderColor) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + baseText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 20;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + GREEN_DARK + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) btn.setStyle(hover);
        });
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(16, 56, 40, 0.06));
        return shadow;
    }

    private void fetchOrdersFromFirestore() {
        if (statusLabel != null) {
            statusLabel.setText("●  Syncing orders from Firestore...");
        }

        Task<List<Order>> task = new Task<>() {
            @Override
            protected List<Order> call() {
                JSONArray docs = firestoreService.fetchOrders();
                List<Order> loaded = new ArrayList<>();
                if (docs == null) return loaded;

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject fields = doc.optJSONObject("fields");
                    if (fields == null) continue;

                    String docId = FirestoreProductService.extractDocId(doc.optString("name", ""), "");
                    String orderId = FirestoreProductService.getStr(fields, "orderId");
                    if (orderId.isBlank()) orderId = docId;

                    String customerName = FirestoreProductService.getStr(fields, "customerName");
                    if (customerName.isBlank()) customerName = "-";

                    String products = FirestoreProductService.getStr(fields, "summary");
                    if (products.isBlank()) {
                        products = FirestoreProductService.getStr(fields, "quantitySummary");
                    }
                    if (products.isBlank()) products = "-";

                    double amount = FirestoreProductService.getNum(fields, "totalAmount");
                    if (amount <= 0) amount = FirestoreProductService.getNum(fields, "amount");

                    String status = FirestoreProductService.getStr(fields, "orderStatus");
                    if (status.isBlank()) status = FirestoreProductService.getStr(fields, "status");
                    if (status.isBlank()) status = "Pending";

                    String paymentStatus = FirestoreProductService.getStr(fields, "paymentStatus");
                    if (paymentStatus.isBlank()) paymentStatus = "-";

                    String address = FirestoreProductService.getStr(fields, "address");
                    String customerUid = FirestoreProductService.getStr(fields, "customerUid");

                    String createdAt = FirestoreProductService.getStr(fields, "createdAt");
                    LocalDate orderDate = parseDate(createdAt);

                    loaded.add(new Order(
                            docId,
                            orderId,
                            customerName,
                            products,
                            orderDate,
                            amount,
                            status,
                            paymentStatus,
                            address,
                            customerUid
                    ));
                }
                return loaded;
            }
        };

        task.setOnSucceeded(ev -> {
            List<Order> remote = task.getValue();
            orderList.clear();
            if (remote != null && !remote.isEmpty()) {
                orderList.setAll(remote);
                statusLabel.setText("●  Synced " + remote.size() + " orders from Firestore.");
            } else {
                statusLabel.setText("●  No orders found in Firestore.");
            }
            updateOrderCount();
            searchOrders(searchField != null ? searchField.getText() : "");
        });

        task.setOnFailed(ev -> {
            orderList.clear();
            updateOrderCount();
            table.setItems(orderList);
            statusLabel.setText("●  Failed to sync orders from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private LocalDate parseDate(String iso) {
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

    private void searchOrders(String keyword) {
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        if (search.isEmpty()) {
            table.setItems(orderList);
            table.refresh();
            return;
        }

        ObservableList<Order> filtered = FXCollections.observableArrayList();
        for (Order order : orderList) {
            if (order.getOrderId().toLowerCase().contains(search)
                    || order.getCustomerName().toLowerCase().contains(search)
                    || order.getProducts().toLowerCase().contains(search)
                    || order.getStatus().toLowerCase().contains(search)) {
                filtered.add(order);
            }
        }
        table.setItems(filtered);
        table.refresh();
    }

    private void updateOrderStatus(Button updateButton) {
        Order selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select an order first.");
            return;
        }

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(
                "Pending",
                "CONFIRMED",
                "Processing",
                "Delivered",
                "Cancelled"
        );
        statusBox.setValue(selected.getStatus());

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Update Order Status");
        dialog.setHeaderText("Update status for " + selected.getOrderId());

        ButtonType updateType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateType, ButtonType.CANCEL);

        VBox content = new VBox(12, new Label("Select Order Status:"), statusBox);
        content.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(button -> button == updateType ? statusBox.getValue() : null);

        dialog.showAndWait().ifPresent(status -> {
            if (status == null || status.isBlank()) return;

            String targetId = (selected.getDocId() != null && !selected.getDocId().isBlank())
                    ? selected.getDocId()
                    : selected.getOrderId();

            updateButton.setDisable(true);
            statusLabel.setText("●  Updating " + selected.getOrderId() + " in Firestore...");

            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    return firestoreService.updateOrderStatus(targetId, status);
                }
            };

            task.setOnSucceeded(ev -> {
                updateButton.setDisable(false);
                if (Boolean.TRUE.equals(task.getValue())) {
                    selected.setStatus(status);
                    table.refresh();
                    statusLabel.setText("●  Updated " + selected.getOrderId() + " -> " + status + " in Firestore.");
                    showAlert("Order status updated successfully.");
                } else {
                    statusLabel.setText("●  Firestore update failed (check permissions or auth token).");
                    showAlert("Could not update order status in Firestore.");
                }
            });

            task.setOnFailed(ev -> {
                updateButton.setDisable(false);
                statusLabel.setText("●  Error updating order status in Firestore.");
                showAlert("Error updating order status in Firestore.");
            });

            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });
    }

    private void showOrderDetails() {
        Order selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select an order first.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Details");
        alert.setHeaderText("Order " + selected.getOrderId());
        alert.setContentText(
                "Order ID: " + selected.getOrderId() +
                "\nCustomer: " + selected.getCustomerName() +
                "\nCustomer UID: " + (selected.getCustomerUid().isBlank() ? "-" : selected.getCustomerUid()) +
                "\nProducts: " + selected.getProducts() +
                "\nAddress: " + (selected.getAddress().isBlank() ? "-" : selected.getAddress()) +
                "\nOrder Date: " + selected.getOrderDate() +
                "\nAmount: ₹" + selected.getAmount() +
                "\nPayment Status: " + selected.getPaymentStatus() +
                "\nStatus: " + selected.getStatus()
        );
        alert.showAndWait();
    }

    private void updateOrderCount() {
        if (totalOrders != null) {
            totalOrders.setText("Total Orders: " + orderList.size());
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Management");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Order {
        private final String docId;
        private final String orderId;
        private final String customerName;
        private final String products;
        private final LocalDate orderDate;
        private final double amount;
        private String status;
        private final String paymentStatus;
        private final String address;
        private final String customerUid;

        public Order(
                String docId,
                String orderId,
                String customerName,
                String products,
                LocalDate orderDate,
                double amount,
                String status,
                String paymentStatus,
                String address,
                String customerUid
        ) {
            this.docId = docId;
            this.orderId = orderId;
            this.customerName = customerName;
            this.products = products;
            this.orderDate = orderDate;
            this.amount = amount;
            this.status = status;
            this.paymentStatus = paymentStatus;
            this.address = address;
            this.customerUid = customerUid;
        }

        public String getDocId() { return docId; }
        public String getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public String getProducts() { return products; }
        public LocalDate getOrderDate() { return orderDate; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getPaymentStatus() { return paymentStatus; }
        public String getAddress() { return address; }
        public String getCustomerUid() { return customerUid; }

        public void setStatus(String status) { this.status = status; }
    }
}