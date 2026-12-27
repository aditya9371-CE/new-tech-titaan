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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class ManageProducts {

    // Luxury Organic Golden-Sage + Light Gold Design System
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#4e665a";

    private final ObservableList<Product> productList =
            FXCollections.observableArrayList();

    private final FirestoreProductService firestoreService =
            new FirestoreProductService();

    private TableView<Product> table;
    private TextField searchField;
    private Label totalLabel;
    private Label statusLabel;

    public VBox getContent() {

        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 32, 36, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. PROPER HEADER BOX WITH REFRESH BUTTON INSIDE =====
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  ADMIN CATALOG");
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

        Label heading = new Label("Manage Products");
        heading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label subtitle = new Label("Add, update, delete and manage dairy products synced with Firestore.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        statusLabel = new Label("●  Syncing products from Firestore...");
        statusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #145038;");

        VBox titleBox = new VBox(5, eyebrow, heading, subtitle, statusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refreshButton = new Button("↻   Refresh");
        applyInteractiveButton(
                refreshButton,
                "linear-gradient(to right, #fff8e6, #f5e3b8)", FOREST_DARK,
                "linear-gradient(to right, #f9eccd, #e7c986)", "#0b2b1e",
                "linear-gradient(to right, #e5c47d, #d6b060)", LIGHT_GOLD
        );
        refreshButton.setOnAction(e -> fetchProductsFromFirestore());

        HBox headerBox = new HBox(18, titleBox, headerSpacer, refreshButton);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(24, 30, 24, 30));
        headerBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #c4e6d5, #e3f3ea, #f5e6c4);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        headerBox.setEffect(softGoldShadow());

        // ===== 2. TOOLBAR (SEARCH + REFINED ADD PRODUCT BUTTON) =====
        searchField = new TextField();
        searchField.setPromptText("🔍  Search product or category...");
        searchField.setPrefHeight(45);
        searchField.setPrefWidth(320);
        searchField.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fffdf9;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 6 14;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;"
        );

        Button addButton = new Button("+   Add Product");
        applyInteractiveButton(
                addButton,
                "linear-gradient(to right, #198759, #27a872)", "#ffffff",
                "linear-gradient(to right, #21a16b, #31bf84)", "#fffdf7",
                "linear-gradient(to right, #126944, #1b8a5b)", LIGHT_GOLD_GLOW
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        totalLabel = new Label("Total Products: 0");
        totalLabel.setPadding(new Insets(10, 18, 10, 18));
        totalLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + FOREST_DARK + ";" +
                "-fx-background-color: linear-gradient(to right, #d7f5e6, #f7ebd0);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;"
        );

        HBox toolbar = new HBox(14, searchField, addButton, spacer, totalLabel);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        // ===== 3. COLORFUL ROWS TABLE PANEL =====
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No products found in Firestore."));
        table.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;"
        );

        String[][] rowThemes = {
                {"#e3f7ec", "#0b6b45", "#c8f0da"},
                {"#e6f1ff", "#15589c", "#cfe4fd"},
                {"#fff2d1", "#945a07", "#fae0a2"},
                {"#f3ebff", "#5e2599", "#e2d1fc"},
                {"#e7faf8", "#0c756e", "#ccf2ef"},
                {"#fcebf0", "#9e2a50", "#f7d2de"}
        };

        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
                    return;
                }
                String[] theme = rowThemes[getIndex() % rowThemes.length];
                String normalStyle =
                        "-fx-background-color: " + theme[0] + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + LIGHT_GOLD + " " + LIGHT_GOLD + " " + LIGHT_GOLD + " " + theme[1] + ";" +
                        "-fx-border-width: 1.3 1.3 1.3 4.5;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 6 10;" +
                        "-fx-margin: 4 0;" +
                        "-fx-cursor: hand;";
                String selectedStyle =
                        "-fx-background-color: linear-gradient(to right, #f9eccd, #fff7e3);" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #c99d4a;" +
                        "-fx-border-width: 2.0;" +
                        "-fx-border-radius: 12;" +
                        "-fx-padding: 6 10;" +
                        "-fx-cursor: hand;";
                setStyle(isSelected() ? selectedStyle : normalStyle);
                selectedProperty().addListener((obs, wasSel, nowSel) ->
                        setStyle(nowSel ? selectedStyle : normalStyle));
            }
        });

        TableColumn<Product, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Product, String> nameColumn = new TableColumn<>("Product Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Product, Double> priceColumn = new TableColumn<>("Price (₹)");
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<Product, Integer> quantityColumn = new TableColumn<>("Stock");
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        styleColumn(idColumn, "#0b6b45", true);
        styleColumn(nameColumn, TEXT_DARK, true);
        styleColumn(categoryColumn, "#15589c", true);
        styleColumn(priceColumn, "#945a07", true);
        styleColumn(quantityColumn, "#5e2599", true);

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                categoryColumn,
                priceColumn,
                quantityColumn
        );

        table.setItems(productList);

        VBox tableCard = new VBox(14, table);
        tableCard.setPadding(new Insets(18));
        tableCard.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #fffdf8, #f3faf6, #fbf5e6);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.7;" +
                "-fx-border-radius: 20;"
        );
        tableCard.setEffect(softGoldShadow());
        VBox.setVgrow(table, Priority.ALWAYS);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts(newVal));
        addButton.setOnAction(e -> showProductDialog(null, addButton));

        // ===== 4. PREMIUM EDIT & DELETE ACTION BOXES =====
        Button editButton = new Button("✎   Edit Selected");
        Button deleteButton = new Button("🗑   Delete Selected");

        applyInteractiveButton(
                editButton,
                "linear-gradient(to right, #d7f5e6, #b7ebd2)", FOREST_DARK,
                "linear-gradient(to right, #c2eed9, #9ce0c0)", "#0b2b1e",
                "linear-gradient(to right, #27a872, #198759)", "#ffffff"
        );

        applyInteractiveButton(
                deleteButton,
                "linear-gradient(to right, #fde4e2, #f9c8c4)", "#9e241b",
                "linear-gradient(to right, #f9c8c4, #f5aba5)", "#78150e",
                "linear-gradient(to right, #c0392b, #96281b)", "#ffffff"
        );

        editButton.setOnAction(e -> {
            Product selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a product to edit.");
                return;
            }
            showProductDialog(selected, editButton);
        });

        deleteButton.setOnAction(e -> {
            Product selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert("Please select a product to delete.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Product");
            confirm.setHeaderText("Delete " + selected.getName() + "?");
            confirm.setContentText("This will delete the product document from Firestore.");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    deleteProductAsync(selected, deleteButton);
                }
            });
        });

        HBox actionButtons = new HBox(16, editButton, deleteButton);
        actionButtons.setAlignment(Pos.CENTER_LEFT);
        actionButtons.setPadding(new Insets(14, 20, 14, 20));
        actionButtons.setStyle(
                "-fx-background-color: linear-gradient(to right, #fffdf8, #f4faf6, #fdf6e6);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        actionButtons.setEffect(softShadow());

        page.getChildren().addAll(
                headerBox,
                toolbar,
                tableCard,
                actionButtons
        );

        VBox.setVgrow(tableCard, Priority.ALWAYS);

        fetchProductsFromFirestore();
        return page;
    }

    private <T> void styleColumn(TableColumn<Product, T> col, String textColor, boolean bold) {
        col.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(String.valueOf(item));
                    setStyle(
                            "-fx-font-family: " + FONT_FAMILY + ";" +
                            "-fx-font-size: 13.5px;" +
                            (bold ? "-fx-font-weight: bold;" : "") +
                            "-fx-text-fill: " + textColor + ";" +
                            "-fx-background-color: transparent;" +
                            "-fx-padding: 8 12;"
                    );
                }
            }
        });
    }

    private void applyInteractiveButton(Button btn,
                                        String baseBg, String baseText,
                                        String hoverBg, String hoverText,
                                        String pressBg, String pressText) {
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + baseText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.9;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String pressStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + pressBg + ";" +
                "-fx-text-fill: " + pressText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setEffect(softShadow());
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
            btn.setEffect(softShadow());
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
                btn.setTranslateY(-2);
            } else {
                btn.setStyle(baseStyle);
                btn.setTranslateY(0);
            }
        });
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

    private void fetchProductsFromFirestore() {
        if (statusLabel != null) {
            statusLabel.setText("●  Syncing products from Firestore...");
        }

        Task<List<Product>> task = new Task<>() {
            @Override
            protected List<Product> call() {
                JSONArray docs = firestoreService.listDocuments("products");
                List<Product> loaded = new ArrayList<>();
                if (docs == null) return loaded;

                int seq = 1;
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject fields = doc.optJSONObject("fields");
                    if (fields == null) continue;

                    String docId = FirestoreProductService.extractDocId(
                            doc.optString("name", ""),
                            ""
                    );
                    String name = FirestoreProductService.getStr(fields, "name");
                    if (name.isBlank()) name = docId;

                    String category = FirestoreProductService.getStr(fields, "category");
                    if (category.isBlank()) category = "Dairy";

                    double price = FirestoreProductService.getNum(fields, "price");
                    int quantity = (int) Math.round(FirestoreProductService.getNum(fields, "quantity"));

                    String priceUnit = FirestoreProductService.getStr(fields, "priceUnit");
                    String quantityUnit = FirestoreProductService.getStr(fields, "quantityUnit");
                    String description = FirestoreProductService.getStr(fields, "description");
                    String imagePath = FirestoreProductService.getStr(fields, "imagePath");

                    loaded.add(new Product(
                            seq++,
                            docId,
                            name,
                            category,
                            price,
                            quantity,
                            priceUnit,
                            quantityUnit,
                            description,
                            imagePath
                    ));
                }
                return loaded;
            }
        };

        task.setOnSucceeded(ev -> {
            List<Product> remote = task.getValue();
            productList.clear();
            if (remote != null && !remote.isEmpty()) {
                productList.setAll(remote);
                statusLabel.setText("●  Synced " + remote.size() + " products from Firestore.");
            } else {
                statusLabel.setText("●  No product documents found in Firestore.");
            }
            updateTotalLabel();
            filterProducts(searchField != null ? searchField.getText() : "");
        });

        task.setOnFailed(ev -> {
            productList.clear();
            table.setItems(productList);
            updateTotalLabel();
            statusLabel.setText("●  Failed to sync products from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void deleteProductAsync(Product selected, Button deleteButton) {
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
                return firestoreService.deleteDocument("products", selected.getDocId());
            }
        };

        task.setOnSucceeded(ev -> {
            deleteButton.setDisable(false);
            if (Boolean.TRUE.equals(task.getValue())) {
                productList.remove(selected);
                updateTotalLabel();
                filterProducts(searchField != null ? searchField.getText() : "");
                table.refresh();
                statusLabel.setText("●  Deleted \"" + selected.getName() + "\" from Firestore.");
            } else {
                statusLabel.setText("●  Delete failed in Firestore (check permissions or auth token).");
                showAlert("Could not delete product from Firestore.");
            }
        });

        task.setOnFailed(ev -> {
            deleteButton.setDisable(false);
            statusLabel.setText("●  Error deleting product from Firestore.");
            showAlert("Error deleting product from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void showProductDialog(Product existing, Button triggerButton) {
        boolean isNew = existing == null;

        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Add Product" : "Edit Product");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Product name");

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll("Milk", "Dairy", "Other");
        categoryBox.setPromptText("Select category");

        TextField priceField = new TextField();
        priceField.setPromptText("Price");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Stock quantity");

        if (!isNew) {
            nameField.setText(existing.getName());
            categoryBox.setValue(existing.getCategory());
            priceField.setText(String.valueOf(existing.getPrice()));
            quantityField.setText(String.valueOf(existing.getQuantity()));
        }

        GridPane form = new GridPane();
        form.setVgap(12);
        form.setHgap(12);
        form.setPadding(new Insets(20));

        form.add(new Label("Product Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Category:"), 0, 1);
        form.add(categoryBox, 1, 1);
        form.add(new Label("Price:"), 0, 2);
        form.add(priceField, 1, 2);
        form.add(new Label("Stock Quantity:"), 0, 3);
        form.add(quantityField, 1, 3);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(button -> {
            if (button != saveButtonType) return null;
            try {
                String name = nameField.getText().trim();
                String category = categoryBox.getValue();
                double price = Double.parseDouble(priceField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());

                if (name.isEmpty() || category == null || price <= 0 || quantity < 0) {
                    showAlert("Enter valid product details. Price must be positive and stock cannot be negative.");
                    return null;
                }

                if (isNew) {
                    int newId = productList.stream().mapToInt(Product::getId).max().orElse(0) + 1;
                    String slug = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
                    String docId = (slug.isBlank() ? "prod" : slug) + "-" + UUID.randomUUID().toString().substring(0, 6);
                    return new Product(newId, docId, name, category, price, quantity, "Per Unit", "Unit", "", "");
                } else {
                    existing.setName(name);
                    existing.setCategory(category);
                    existing.setPrice(price);
                    existing.setQuantity(quantity);
                    return existing;
                }
            } catch (NumberFormatException ex) {
                showAlert("Please enter a valid price and stock quantity.");
                return null;
            }
        });

        dialog.showAndWait().ifPresent(savedProduct -> {
            triggerButton.setDisable(true);
            statusLabel.setText("●  Saving \"" + savedProduct.getName() + "\" to Firestore...");

            Task<Boolean> saveTask = new Task<>() {
                @Override
                protected Boolean call() {
                    JSONObject fields = new JSONObject()
                            .put("name", FirestoreProductService.strVal(savedProduct.getName()))
                            .put("category", FirestoreProductService.strVal(savedProduct.getCategory()))
                            .put("price", FirestoreProductService.doubleVal(savedProduct.getPrice()))
                            .put("priceUnit", FirestoreProductService.strVal(
                                    savedProduct.getPriceUnit().isBlank() ? "Per Unit" : savedProduct.getPriceUnit()))
                            .put("quantity", FirestoreProductService.doubleVal(savedProduct.getQuantity()))
                            .put("quantityUnit", FirestoreProductService.strVal(
                                    savedProduct.getQuantityUnit().isBlank() ? "Unit" : savedProduct.getQuantityUnit()))
                            .put("description", FirestoreProductService.strVal(savedProduct.getDescription()))
                            .put("imagePath", FirestoreProductService.strVal(savedProduct.getImagePath()))
                            .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                    return firestoreService.patchDocument("products", savedProduct.getDocId(), fields);
                }
            };

            saveTask.setOnSucceeded(ev -> {
                triggerButton.setDisable(false);
                if (Boolean.TRUE.equals(saveTask.getValue())) {
                    if (isNew) {
                        productList.add(savedProduct);
                    }
                    updateTotalLabel();
                    filterProducts(searchField != null ? searchField.getText() : "");
                    table.refresh();
                    statusLabel.setText("●  Saved \"" + savedProduct.getName() + "\" to Firestore.");
                } else {
                    statusLabel.setText("●  Firestore save failed (check permissions or auth token).");
                    showAlert("Could not save product to Firestore.");
                    fetchProductsFromFirestore();
                }
            });

            saveTask.setOnFailed(ev -> {
                triggerButton.setDisable(false);
                statusLabel.setText("●  Error saving product to Firestore.");
                showAlert("Error saving product to Firestore.");
                fetchProductsFromFirestore();
            });

            Thread worker = new Thread(saveTask);
            worker.setDaemon(true);
            worker.start();
        });
    }

    private void filterProducts(String keyword) {
        String search = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        if (search.isEmpty()) {
            table.setItems(productList);
            return;
        }
        ObservableList<Product> filtered = FXCollections.observableArrayList();
        for (Product product : productList) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(search)
                    || product.getCategory().toLowerCase(Locale.ROOT).contains(search)) {
                filtered.add(product);
            }
        }
        table.setItems(filtered);
    }

    private void updateTotalLabel() {
        if (totalLabel != null) {
            totalLabel.setText("Total Products: " + productList.size());
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Product Management");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class Product {
        private final int id;
        private final String docId;
        private String name;
        private String category;
        private double price;
        private int quantity;
        private final String priceUnit;
        private final String quantityUnit;
        private final String description;
        private final String imagePath;

        public Product(
                int id,
                String docId,
                String name,
                String category,
                double price,
                int quantity,
                String priceUnit,
                String quantityUnit,
                String description,
                String imagePath
        ) {
            this.id = id;
            this.docId = docId;
            this.name = name;
            this.category = category;
            this.price = price;
            this.quantity = quantity;
            this.priceUnit = priceUnit == null ? "" : priceUnit;
            this.quantityUnit = quantityUnit == null ? "" : quantityUnit;
            this.description = description == null ? "" : description;
            this.imagePath = imagePath == null ? "" : imagePath;
        }

        public int getId() { return id; }
        public String getDocId() { return docId; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public String getPriceUnit() { return priceUnit; }
        public String getQuantityUnit() { return quantityUnit; }
        public String getDescription() { return description; }
        public String getImagePath() { return imagePath; }

        public void setName(String name) { this.name = name; }
        public void setCategory(String category) { this.category = category; }
        public void setPrice(double price) { this.price = price; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
}