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

import java.util.ArrayList;
import java.util.List;

public class ManageCustomers {

    // Luxury Organic Theme + Poppins Font + Light Gold Borders
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String CARD_BG = "#fcfdfb";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String GOLD_ACCENT = "#d8b874";
    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";

    // Strictly 2 alternating horizontal stripe colors for rows
    private static final String STRIPE_EVEN = "#e3f5ec";
    private static final String STRIPE_ODD = "#fdf4de";
    private static final String STRIPE_SELECTED = "#d4ece0";

    private final ObservableList<Customer> customerList =
            FXCollections.observableArrayList();

    private final FirestoreProductService firestoreService =
            new FirestoreProductService();

    private TableView<Customer> table;
    private TextField searchField;
    private Label totalCustomers;
    private Label statusLabel;

    public VBox getContent() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. COLORFUL HEADER BOX WITH REFRESH BUTTON =====
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  ADMIN DIRECTORY");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fff8e6;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 13;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-radius: 20;"
        );

        Label heading = new Label("Manage Customers");
        heading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 32px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label subtitle = new Label("View and manage registered customers synced with Firestore.");
        subtitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        statusLabel = new Label("●  Syncing customers from Firestore...");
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
        applyStyledButton(
                refreshButton,
                "linear-gradient(to right, #fff5d6, #f5e0a8)", GREEN_DARK,
                "linear-gradient(to right, #f9eccd, #e7c986)", "#0b2b1e",
                "linear-gradient(to right, #e5c47d, #d4b062)", GREEN_DARK,
                GOLD_ACCENT
        );
        refreshButton.setOnAction(e -> fetchCustomersFromFirestore());

        HBox headerBox = new HBox(18, titleBox, headerSpacer, refreshButton);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(24, 30, 24, 30));
        headerBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #c4e6d5, #e3f3ea, #f5e6c4);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;"
        );
        headerBox.setEffect(softGoldShadow());

        // ===== 2. COLORFUL SEARCH + TOTAL CUSTOMERS TOOLBAR =====
        searchField = new TextField();
        searchField.setPromptText("Search by name, email, phone or UID...");
        searchField.setPrefHeight(44);
        searchField.setPrefWidth(360);
        searchField.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fffdf8;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 6 14;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;"
        );

        Button searchButton = new Button("🔍   Search");
        applyStyledButton(
                searchButton,
                "linear-gradient(to right, #146c4d, #1f966b)", "#ffffff",
                "linear-gradient(to right, #10583f, #187a57)", "#fff9eb",
                "linear-gradient(to right, #0c4430, #125e42)", "#ffffff",
                GOLD_LIGHT
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalCustomers = new Label();
        totalCustomers.setPadding(new Insets(11, 20, 11, 20));
        totalCustomers.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;" +
                "-fx-background-color: linear-gradient(to right, #103828, #1e664b);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;"
        );
        totalCustomers.setEffect(softShadow());
        updateCount();

        HBox searchBox = new HBox(12, searchField, searchButton, spacer, totalCustomers);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        // ===== 3. TABLE WITH 2-COLOR HORIZONTAL STRIPES =====
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No registered customers found in Firestore."));
        table.setFixedCellSize(48);
        table.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;" +
                "-fx-table-cell-border-color: transparent;"
        );

        TableColumn<Customer, Integer> idColumn = new TableColumn<>("Customer ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setMaxWidth(125);

        TableColumn<Customer, String> nameColumn = new TableColumn<>("Customer Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Customer, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Customer, String> phoneColumn = new TableColumn<>("Mobile Number");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Customer, String> addressColumn = new TableColumn<>("Address");
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

        styleStripedColumn(idColumn, GREEN_DARK, true, Pos.CENTER);
        styleStripedColumn(nameColumn, GREEN_DARK, true, Pos.CENTER);
        styleStripedColumn(emailColumn, GREEN_MID, true, Pos.CENTER);
        styleStripedColumn(phoneColumn, GREEN_DARK, true, Pos.CENTER);
        styleStripedColumn(addressColumn, GREEN_MID, true, Pos.CENTER);

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                emailColumn,
                phoneColumn,
                addressColumn
        );

        table.setItems(customerList);

        VBox tableCard = new VBox(12, table);
        tableCard.setPadding(new Insets(16));
        tableCard.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;"
        );
        tableCard.setEffect(softGoldShadow());
        VBox.setVgrow(table, Priority.ALWAYS);

        searchButton.setOnAction(e -> searchCustomers(searchField.getText()));
        searchField.setOnAction(e -> searchCustomers(searchField.getText()));
        searchField.textProperty().addListener((obs, oldVal, newVal) -> searchCustomers(newVal));

        // ===== 4. COLORFUL VIEW DETAILS & DELETE CUSTOMER BUTTONS =====
        Button viewButton = new Button("👁   View Details");
        Button deleteButton = new Button("🗑   Delete Customer");

        applyStyledButton(
                viewButton,
                "linear-gradient(to right, #197a57, #279c71)", "#ffffff",
                "linear-gradient(to right, #103828, #197a57)", "#fff9eb",
                "linear-gradient(to right, #0b2b1e, #12543b)", "#ffffff",
                GOLD_ACCENT
        );

        applyStyledButton(
                deleteButton,
                "linear-gradient(to right, #fde4e2, #f8c6c2)", "#9e241b",
                "linear-gradient(to right, #f9c8c4, #f3aba5)", "#7a160f",
                "linear-gradient(to right, #c0392b, #96281b)", "#ffffff",
                GOLD_LIGHT
        );

        viewButton.setOnAction(e -> {
            Customer selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a customer.");
                return;
            }
            showCustomerDetails(selected);
        });

        deleteButton.setOnAction(e -> {
            Customer selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a customer to delete.");
                return;
            }

            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Delete Customer");
            confirmation.setHeaderText("Delete " + selected.getName() + "?");
            confirmation.setContentText("This will delete the user document from Firestore.");

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    deleteCustomerAsync(selected, deleteButton);
                }
            });
        });

        HBox actionButtons = new HBox(14, viewButton, deleteButton);
        actionButtons.setAlignment(Pos.CENTER_LEFT);
        actionButtons.setPadding(new Insets(14, 20, 14, 20));
        actionButtons.setStyle(
                "-fx-background-color: linear-gradient(to right, #fffdf8, #f2f9f5, #fdf5e4);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        actionButtons.setEffect(softShadow());

        page.getChildren().addAll(
                headerBox,
                searchBox,
                tableCard,
                actionButtons
        );

        VBox.setVgrow(tableCard, Priority.ALWAYS);

        fetchCustomersFromFirestore();
        return page;
    }

    private <T> void styleStripedColumn(TableColumn<Customer, T> col, String textColor, boolean bold, Pos alignment) {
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
                String bg = selected
                        ? STRIPE_SELECTED
                        : (rowIndex % 2 == 0 ? STRIPE_EVEN : STRIPE_ODD);

                setText(String.valueOf(item));
                setAlignment(alignment);
                setStyle(
                        "-fx-font-family: " + FONT_FAMILY + ";" +
                        "-fx-font-size: 13.5px;" +
                        (bold ? "-fx-font-weight: bold;" : "") +
                        "-fx-text-fill: " + textColor + ";" +
                        "-fx-background-color: " + bg + ";" +
                        "-fx-border-color: transparent transparent #e6dcc3 transparent;" +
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

    private void applyStyledButton(Button btn,
                                   String baseBg, String baseText,
                                   String hoverBg, String hoverText,
                                   String pressBg, String pressText,
                                   String borderColor) {
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + baseText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + GREEN_DARK + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String pressStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + pressBg + ";" +
                "-fx-text-fill: " + pressText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 20;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setEffect(softShadow());
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(hoverStyle);
                btn.setTranslateY(-1.5);
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            btn.setTranslateY(0);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        btn.setOnMousePressed(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(pressStyle);
                btn.setScaleX(0.97);
                btn.setScaleY(0.97);
            }
        });
        btn.setOnMouseReleased(e -> {
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
            if (!btn.isDisabled() && btn.isHover()) {
                btn.setStyle(hoverStyle);
                btn.setTranslateY(-1.5);
            } else {
                btn.setStyle(baseStyle);
                btn.setTranslateY(0);
            }
        });
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(16, 56, 40, 0.08));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.25));
        return shadow;
    }

    private void updateCount() {
        if (totalCustomers != null) {
            totalCustomers.setText("Total Customers: " + customerList.size());
        }
    }

    private void fetchCustomersFromFirestore() {
        if (statusLabel != null) {
            statusLabel.setText("●  Syncing customers from Firestore users...");
        }

        Task<List<Customer>> task = new Task<>() {
            @Override
            protected List<Customer> call() {
                JSONArray docs = firestoreService.fetchUsers();
                List<Customer> loaded = new ArrayList<>();
                if (docs == null) {
                    return loaded;
                }

                int seq = 1;
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject fields = doc.optJSONObject("fields");
                    if (fields == null) continue;

                    String role = FirestoreProductService.getStr(fields, "role").trim().toLowerCase();
                    if (!role.isEmpty() && !"customer".equals(role)) {
                        continue;
                    }

                    String docId = FirestoreProductService.extractDocId(
                            doc.optString("name", ""),
                            ""
                    );
                    String uid = FirestoreProductService.getStr(fields, "uid");
                    if (uid.isBlank()) uid = docId;

                    String name = FirestoreProductService.getStr(fields, "name");
                    String email = FirestoreProductService.getStr(fields, "email");
                    String phone = FirestoreProductService.getStr(fields, "phone");
                    String address = FirestoreProductService.getStr(fields, "address");
                    boolean active = FirestoreProductService.getBool(fields, "active", true);

                    if (name.isBlank()) {
                        name = email.contains("@") ? email.substring(0, email.indexOf('@')) : uid;
                    }
                    if (phone.isBlank()) phone = "-";
                    if (address.isBlank()) address = "-";

                    loaded.add(new Customer(
                            seq++,
                            uid,
                            docId,
                            name,
                            email,
                            phone,
                            address,
                            role.isEmpty() ? "customer" : role,
                            active
                    ));
                }
                return loaded;
            }
        };

        task.setOnSucceeded(ev -> {
            List<Customer> remote = task.getValue();
            customerList.clear();
            if (remote != null && !remote.isEmpty()) {
                customerList.setAll(remote);
                statusLabel.setText("●  Synced " + remote.size() + " customers from Firestore.");
            } else {
                statusLabel.setText("●  No customer documents found in Firestore users.");
            }
            updateCount();
            searchCustomers(searchField != null ? searchField.getText() : "");
        });

        task.setOnFailed(ev -> {
            customerList.clear();
            updateCount();
            table.setItems(customerList);
            statusLabel.setText("●  Failed to sync customers from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void deleteCustomerAsync(Customer selected, Button deleteButton) {
        if (selected.getDocId() == null || selected.getDocId().isBlank()) {
            showAlert("Missing Firestore document ID; cannot delete.");
            return;
        }

        deleteButton.setDisable(true);
        if (statusLabel != null) {
            statusLabel.setText("●  Deleting " + selected.getName() + " from Firestore...");
        }

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return firestoreService.deleteDocument("users", selected.getDocId());
            }
        };

        task.setOnSucceeded(ev -> {
            deleteButton.setDisable(false);
            if (Boolean.TRUE.equals(task.getValue())) {
                customerList.remove(selected);
                updateCount();
                searchCustomers(searchField != null ? searchField.getText() : "");
                table.refresh();
                statusLabel.setText("●  Deleted \"" + selected.getName() + "\" from Firestore.");
            } else {
                statusLabel.setText("●  Delete failed in Firestore (check rules or auth token).");
                showAlert("Could not delete customer from Firestore.");
            }
        });

        task.setOnFailed(ev -> {
            deleteButton.setDisable(false);
            statusLabel.setText("●  Error deleting customer from Firestore.");
            showAlert("Error deleting customer from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void searchCustomers(String keyword) {
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        if (search.isEmpty()) {
            table.setItems(customerList);
            table.refresh();
            return;
        }

        ObservableList<Customer> filtered = FXCollections.observableArrayList();
        for (Customer customer : customerList) {
            if (customer.getName().toLowerCase().contains(search)
                    || customer.getEmail().toLowerCase().contains(search)
                    || customer.getPhone().toLowerCase().contains(search)
                    || customer.getUid().toLowerCase().contains(search)
                    || customer.getAddress().toLowerCase().contains(search)) {
                filtered.add(customer);
            }
        }
        table.setItems(filtered);
        table.refresh();
    }

    private void showCustomerDetails(Customer customer) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Customer Details");
        alert.setHeaderText(customer.getName());
        alert.setContentText(
                "Customer ID: " + customer.getId() +
                "\nUID: " + customer.getUid() +
                "\nName: " + customer.getName() +
                "\nEmail: " + customer.getEmail() +
                "\nPhone: " + customer.getPhone() +
                "\nAddress: " + customer.getAddress() +
                "\nRole: " + customer.getRole() +
                "\nActive: " + customer.isActive()
        );
        alert.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Customer Management");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Customer {
        private final int id;
        private final String uid;
        private final String docId;
        private final String name;
        private final String email;
        private final String phone;
        private final String address;
        private final String role;
        private final boolean active;

        public Customer(
                int id,
                String uid,
                String docId,
                String name,
                String email,
                String phone,
                String address,
                String role,
                boolean active
        ) {
            this.id = id;
            this.uid = uid;
            this.docId = docId;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.role = role;
            this.active = active;
        }

        public int getId() { return id; }
        public String getUid() { return uid; }
        public String getDocId() { return docId; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
        public String getRole() { return role; }
        public boolean isActive() { return active; }
    }
}