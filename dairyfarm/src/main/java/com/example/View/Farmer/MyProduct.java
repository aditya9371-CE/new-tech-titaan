package com.example.View.Farmer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class MyProduct {

    // Warm Golden-Sage Luxury Organic Palette + Stylish Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#445c50";
    private static final String CLOUDINARY_FOLDER = "dairyfarm/products";

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private final FirestoreProductService productService = new FirestoreProductService();
    private final ImageUploadController imageUploader = new ImageUploadController();

    private GridPane grid;
    private VBox orderedProductsBox;
    private Label totalValueLabel;
    private Label stockValueLabel;
    private Label lowStockValueLabel;
    private Label statusLabel;
    private Button refreshButton;

    private final List<ProductItem> items = new ArrayList<>();
    private final List<CustomerOrderProduct> orderedProducts = new ArrayList<>();
    private boolean listenerAttached = false;

    public ScrollPane getContent() {

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. RICH GOLDEN-SAGE HERO HEADER =====
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  INVENTORY CATALOG");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f6e4bc;" +
                "-fx-text-fill: #7d5514;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("My Products");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label subtitle = new Label("Manage your fresh dairy products, prices, stock, and live customer orders.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        statusLabel = new Label("●  Loading farmer products...");
        statusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #145038;");

        VBox heading = new VBox(6, eyebrow, title, subtitle, statusLabel);

        refreshButton = new Button("↻  Refresh");
        styleRefreshButton(refreshButton);
        refreshButton.setOnAction(e -> syncProducts(true));

        Button addButton = new Button("＋  Add Product");
        styleAddButton(addButton);
        addButton.setOnAction(e -> addNewProduct());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(14, heading, spacer, refreshButton, addButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(26, 32, 26, 32));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #b6e0ca, #d3ece0, #f1dfb4);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        header.setEffect(softGoldShadow());

        // ===== 2. COLORFUL SUMMARY CARDS =====
        VBox totalCard = summaryCard(
                "📦", "Total Products", "00", "Listed dairy products",
                "linear-gradient(to bottom right, #b3e8ce, #8fdcb7)",
                "#dff7eb", "#0b4f31"
        );
        totalValueLabel = (Label) totalCard.getUserData();

        VBox stockCard = summaryCard(
                "🥛", "Available Stock", "0", "Total units across catalog",
                "linear-gradient(to bottom right, #f7dca0, #efc874)",
                "#fdf1d2", "#7a4906"
        );
        stockValueLabel = (Label) stockCard.getUserData();

        VBox lowStockCard = summaryCard(
                "⚠", "Low Stock", "00", "Items needing restock",
                "linear-gradient(to bottom right, #fbc8c4, #f7aba4)",
                "#ffe6e4", "#99241c"
        );
        lowStockValueLabel = (Label) lowStockCard.getUserData();

        HBox summary = new HBox(20, totalCard, stockCard, lowStockCard);
        summary.setAlignment(Pos.CENTER_LEFT);

        // ===== 3. PRODUCT GRID =====
        grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(22);

        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(33.33); c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(33.33); c2.setHgrow(Priority.ALWAYS);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setPercentWidth(33.34); c3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2, c3);

        // ===== 4. COLORFUL CUSTOMER ORDERED & PAID PRODUCTS SECTION =====
        VBox orderedSection = new VBox(14);
        orderedSection.setPadding(new Insets(26, 28, 26, 28));
        orderedSection.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #d6e9fb, #e7f2fd, #f3e8d2);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 22;"
        );
        orderedSection.setEffect(softGoldShadow());

        Label orderedTitle = new Label("🛒  Customer Ordered & Paid Products (Firestore)");
        orderedTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label orderedSub = new Label("Products placed by customers from Cart & Payments.");
        orderedSub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        orderedProductsBox = new VBox(12);
        orderedSection.getChildren().addAll(orderedTitle, orderedSub, goldDivider(), orderedProductsBox);

        attachSharedListListener();
        mergeLocalProducts();
        renderGrid();
        renderOrderedProducts();
        syncProducts(false);

        page.getChildren().addAll(header, summary, grid, orderedSection);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;");

        return scrollPane;
    }

    private void attachSharedListListener() {
        if (listenerAttached) return;
        listenerAttached = true;
        AddProduct.getProducts().addListener((ListChangeListener<AddProduct.Product>) change ->
                Platform.runLater(() -> {
                    mergeLocalProducts();
                    renderGrid();
                }));
    }

    private void mergeLocalProducts() {
        Map<String, ProductItem> byKey = new LinkedHashMap<>();
        for (ProductItem existing : items) {
            byKey.put(keyFor(existing.name, existing.priceText), existing);
        }
        for (AddProduct.Product p : AddProduct.getProducts()) {
            ProductItem mapped = fromAddProduct(p);
            byKey.put(keyFor(mapped.name, mapped.priceText), mapped);
        }
        items.clear();
        items.addAll(byKey.values());
    }

    private void syncProducts(boolean manualRefresh) {
        if (refreshButton != null) {
            refreshButton.setDisable(true);
            refreshButton.setText("Loading...");
        }
        if (statusLabel != null) {
            statusLabel.setText("●  Fetching products & customer orders from Firestore...");
        }

        Task<SyncResult> task = new Task<>() {
            @Override
            protected SyncResult call() throws Exception {
                List<AddProduct.Product> remoteProducts = productService.fetchAllProducts();
                List<CustomerOrderProduct> remoteOrders = fetchOrderedProductsFromFirestore();
                return new SyncResult(remoteProducts, remoteOrders);
            }
        };

        task.setOnSucceeded(e -> {
            if (refreshButton != null) {
                refreshButton.setDisable(false);
                refreshButton.setText("↻  Refresh");
            }

            SyncResult res = task.getValue();
            Map<String, ProductItem> merged = new LinkedHashMap<>();

            if (res != null && res.products != null) {
                for (AddProduct.Product p : res.products) {
                    ProductItem item = fromAddProduct(p);
                    merged.put(keyFor(item.name, item.priceText), item);
                }
            }
            for (AddProduct.Product p : AddProduct.getProducts()) {
                ProductItem item = fromAddProduct(p);
                merged.put(keyFor(item.name, item.priceText), item);
            }

            items.clear();
            items.addAll(merged.values());

            orderedProducts.clear();
            if (res != null && res.orders != null) {
                orderedProducts.addAll(res.orders);
            }

            if (statusLabel != null) {
                statusLabel.setText("●  Synced " + items.size() + " products & "
                        + orderedProducts.size() + " ordered records.");
            }

            renderGrid();
            renderOrderedProducts();
        });

        task.setOnFailed(e -> {
            if (refreshButton != null) {
                refreshButton.setDisable(false);
                refreshButton.setText("↻  Refresh");
            }
            mergeLocalProducts();
            if (statusLabel != null) {
                statusLabel.setText("●  Firestore unreachable — showing local added products.");
            }
            renderGrid();
            renderOrderedProducts();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private List<CustomerOrderProduct> fetchOrderedProductsFromFirestore() throws Exception {
        List<CustomerOrderProduct> list = new ArrayList<>();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/orders?key=" + API_KEY))
                .GET();
        addAuthHeader(builder);

        HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) return list;

        JSONObject root = new JSONObject(resp.body());
        JSONArray docs = root.optJSONArray("documents");
        if (docs == null) return list;

        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.optJSONObject(i);
            if (doc == null) continue;
            JSONObject f = doc.optJSONObject("fields");
            if (f == null) continue;

            String orderId = str(f, "orderId", "ORD");
            String summary = str(f, "summary", "Dairy Items");
            String paymentStatus = str(f, "paymentStatus", "Pending");
            double amount = num(f, "totalAmount");

            list.add(new CustomerOrderProduct(orderId, summary, amount, paymentStatus));
        }
        return list;
    }

    private void renderOrderedProducts() {
        if (orderedProductsBox == null) return;
        orderedProductsBox.getChildren().clear();

        if (orderedProducts.isEmpty()) {
            Label empty = new Label("No customer orders synced yet.");
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px; -fx-font-weight: bold;");
            orderedProductsBox.getChildren().add(empty);
            return;
        }

        String[][] themes = {
                {"#e2f7ec", "#0b5435", "#c8f0db"},
                {"#e4f1fe", "#104782", "#cce4fc"},
                {"#fbf1d6", "#7a4a07", "#f5e1b0"},
                {"#efe6fe", "#4c1e7d", "#dfd0fc"}
        };

        for (int i = 0; i < orderedProducts.size(); i++) {
            CustomerOrderProduct cop = orderedProducts.get(i);
            String[] theme = themes[i % themes.length];

            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(14, 18, 14, 18));
            String base =
                    "-fx-background-color: " + theme[0] + ";" +
                    "-fx-background-radius: 14;" +
                    "-fx-border-color: " + LIGHT_GOLD + ";" +
                    "-fx-border-width: 1.4;" +
                    "-fx-border-radius: 14;";
            String hover =
                    "-fx-background-color: #f7ecd5;" +
                    "-fx-background-radius: 14;" +
                    "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                    "-fx-border-width: 1.8;" +
                    "-fx-border-radius: 14;";
            row.setStyle(base);
            row.setOnMouseEntered(e -> row.setStyle(hover));
            row.setOnMouseExited(e -> row.setStyle(base));

            Label ord = new Label("#" + cop.orderId);
            ord.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + theme[1] + ";");

            Label summary = new Label(cop.summary);
            summary.setWrapText(true);
            summary.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
            HBox.setHgrow(summary, Priority.ALWAYS);

            Label amt = new Label("₹" + formatNumber(cop.amount));
            amt.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-font-size: 15px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + theme[1] + ";" +
                    "-fx-background-color: " + theme[2] + ";" +
                    "-fx-padding: 5 12;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + LIGHT_GOLD + ";" +
                    "-fx-border-radius: 10;"
            );

            boolean paid = "Paid".equalsIgnoreCase(cop.paymentStatus);
            Label badge = new Label(cop.paymentStatus);
            badge.setPadding(new Insets(6, 12, 6, 12));
            badge.setStyle(paid
                    ? "-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-color: #b7ebd0; -fx-text-fill: #085738; -fx-background-radius: 14;"
                    : "-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-color: #f9df9f; -fx-text-fill: #7a4b06; -fx-background-radius: 14;");

            row.getChildren().addAll(ord, summary, amt, badge);
            orderedProductsBox.getChildren().add(row);
        }
    }

    private void saveProductToFirestoreAsync(
            ProductItem item,
            double price,
            String priceUnit,
            double qty,
            String qtyUnit,
            String imageUrl,
            String publicId
    ) {
        Thread t = new Thread(() -> {
            try {
                String docId = "PROD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                JSONObject fields = new JSONObject()
                        .put("name", new JSONObject().put("stringValue", item.name))
                        .put("category", new JSONObject().put("stringValue", "Dairy"))
                        .put("description", new JSONObject().put("stringValue", "Fresh farm product"))
                        .put("price", new JSONObject().put("doubleValue", price))
                        .put("priceUnit", new JSONObject().put("stringValue", priceUnit))
                        .put("quantity", new JSONObject().put("doubleValue", qty))
                        .put("quantityUnit", new JSONObject().put("stringValue", qtyUnit))
                        .put("imageUrl", new JSONObject().put("stringValue", imageUrl == null ? "" : imageUrl))
                        .put("imagePath", new JSONObject().put("stringValue", imageUrl == null ? "" : imageUrl))
                        .put("photoPublicId", new JSONObject().put("stringValue", publicId == null ? "" : publicId))
                        .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString()));

                JSONObject body = new JSONObject().put("fields", fields);
                HttpRequest.Builder builder = HttpRequest.newBuilder()
                        .uri(URI.create(FIRESTORE_BASE + "/products/" + docId + "?key=" + API_KEY))
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));
                addAuthHeader(builder);

                HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300 && imageUrl != null && !imageUrl.isBlank()) {
                    Platform.runLater(() -> {
                        item.imageSource = imageUrl;
                        renderGrid();
                    });
                } else if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                    System.out.println("Firestore Product Error: " + resp.body());
                }
            } catch (Exception ex) {
                System.out.println("Firestore Product Sync Error: " + ex.getMessage());
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void addAuthHeader(HttpRequest.Builder builder) {
        String idToken = AuthController.Session.getIdToken();
        if (idToken != null && !idToken.isBlank()) {
            builder.header("Authorization", "Bearer " + idToken);
        }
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

    private ProductItem fromAddProduct(AddProduct.Product p) {
        String priceUnit = (p.getPriceUnit() == null || p.getPriceUnit().isBlank()) ? "Unit" : p.getPriceUnit();
        String qtyUnit = (p.getQuantityUnit() == null || p.getQuantityUnit().isBlank()) ? "" : p.getQuantityUnit();
        String priceText = "₹" + formatNumber(p.getPrice()) + " / " + priceUnit;
        return new ProductItem(p.getName(), priceText, p.getQuantity(), qtyUnit, p.getImagePath());
    }

    private String keyFor(String name, String priceText) {
        return (name == null ? "" : name.trim().toLowerCase()) + "|" +
               (priceText == null ? "" : priceText.trim().toLowerCase());
    }

    private String formatNumber(double value) {
        return (value == (long) value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private void renderGrid() {
        if (grid == null) return;
        grid.getChildren().clear();

        if (items.isEmpty()) {
            Label empty = new Label("No products added yet. Click '＋ Add Product' to add one.");
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
            grid.add(empty, 0, 0);
            updateSummaryCards();
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            ProductItem item = items.get(i);
            VBox card = createProductCard(item, i);
            grid.add(card, i % 3, i / 3);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }
        updateSummaryCards();
    }

    private void updateSummaryCards() {
        int total = items.size();
        double totalStock = 0;
        int lowStock = 0;

        for (ProductItem item : items) {
            totalStock += item.stockQty;
            if (item.stockQty <= 15) lowStock++;
        }

        if (totalValueLabel != null) totalValueLabel.setText(String.format("%02d", total));
        if (stockValueLabel != null) stockValueLabel.setText(formatNumber(totalStock));
        if (lowStockValueLabel != null) lowStockValueLabel.setText(String.format("%02d", lowStock));
    }

    private VBox summaryCard(String icon, String heading, String value, String description,
                             String cardGradient, String iconBg, String accentColor) {
        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(46, 46);
        iconLbl.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 14;"
        );

        Label name = new Label(heading);
        name.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        HBox top = new HBox(12, iconLbl, name);
        top.setAlignment(Pos.CENTER_LEFT);

        Label number = new Label(value);
        number.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label info = new Label(description);
        info.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: rgba(255, 255, 255, 0.65);" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: rgba(227, 203, 152, 0.55);" +
                "-fx-border-radius: 12;"
        );

        VBox card = new VBox(10, top, number, info);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setUserData(number);
        HBox.setHgrow(card, Priority.ALWAYS);

        String base =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 20;" +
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
        return card;
    }

    private VBox createProductCard(ProductItem item, int index) {
        String[][] cardThemes = {
                {"linear-gradient(to bottom right, #e2f6ec, #d0eedf)", "#c2e9d6", "#0b5435"},
                {"linear-gradient(to bottom right, #fbf1d8, #f5e3ba)", "#f2dba6", "#7a4a07"},
                {"linear-gradient(to bottom right, #e1f0fe, #cde4fc)", "#bddbfa", "#104782"},
                {"linear-gradient(to bottom right, #ede4fe, #dfd0fc)", "#d2befa", "#4c1e7d"}
        };
        String[] theme = cardThemes[index % cardThemes.length];

        VBox card = new VBox(0);
        card.setMaxWidth(Double.MAX_VALUE);
        String base =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 20;";
        String hover =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.3;" +
                "-fx-border-radius: 20;";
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

        StackPane imageArea = new StackPane();
        imageArea.setPrefHeight(175);
        imageArea.setMinHeight(135);
        imageArea.setStyle(
                "-fx-background-color: " + theme[1] + ";" +
                "-fx-background-radius: 18 18 0 0;" +
                "-fx-border-color: transparent transparent " + LIGHT_GOLD + " transparent;" +
                "-fx-border-width: 0 0 1.4 0;"
        );
        loadCardImage(imageArea, item, theme[2]);

        VBox details = new VBox(10);
        details.setPadding(new Insets(18, 20, 20, 20));

        Label productName = new Label(item.name);
        productName.setWrapText(true);
        productName.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label productPrice = new Label(item.priceText);
        productPrice.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + theme[2] + ";");

        String stockText = "Stock: " + formatNumber(item.stockQty)
                + (item.stockUnit.isBlank() ? "" : " " + item.stockUnit);
        Label stockLabel = new Label(stockText);
        stockLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + (item.stockQty <= 15 ? "#99241c" : TEXT_MUTED) + ";" +
                "-fx-background-color: rgba(255, 255, 255, 0.72);" +
                "-fx-padding: 4 10;" +
                "-fx-background-radius: 10;"
        );

        Button edit = new Button("✎  Edit");
        edit.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(edit, Priority.ALWAYS);
        String editBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #b6e8ce, #94dbb7);" +
                "-fx-text-fill: #0b4f31;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;";
        String editHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #9adfb9, #77cf9f);" +
                "-fx-text-fill: #073822;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;";
        edit.setStyle(editBase);
        edit.setOnMouseEntered(e -> edit.setStyle(editHover));
        edit.setOnMouseExited(e -> edit.setStyle(editBase));
        edit.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(item.name);
            dialog.setTitle("Edit Product");
            dialog.setHeaderText("Edit Product Details");
            dialog.setContentText("Product name:");
            dialog.showAndWait().ifPresent(updatedName -> {
                if (!updatedName.trim().isEmpty()) {
                    item.name = updatedName.trim();
                    renderGrid();
                }
            });
        });

        Button delete = new Button("🗑  Delete");
        delete.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(delete, Priority.ALWAYS);
        String delBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #fbd1ce, #f7b5b0);" +
                "-fx-text-fill: #99241c;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;";
        String delHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f7b5b0, #f0958e);" +
                "-fx-text-fill: #70140e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;";
        delete.setStyle(delBase);
        delete.setOnMouseEntered(e -> delete.setStyle(delHover));
        delete.setOnMouseExited(e -> delete.setStyle(delBase));
        delete.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + item.name + "?");
            alert.setHeaderText("Delete Product");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                items.remove(item);
                renderGrid();
            }
        });

        HBox buttons = new HBox(10, edit, delete);
        buttons.setAlignment(Pos.CENTER);

        details.getChildren().addAll(productName, productPrice, stockLabel, buttons);
        card.getChildren().addAll(imageArea, details);
        return card;
    }

    private void loadCardImage(StackPane imageArea, ProductItem item, String accentColor) {
        try {
            String src = item.imageSource;
            if (src == null || src.isBlank()) {
                showPlaceholder(imageArea, item.name, accentColor);
                return;
            }
            Image image;
            if (src.startsWith("file:") || src.startsWith("http://") || src.startsWith("https://")) {
                image = new Image(src, 320, 175, false, true, true);
            } else {
                File f = new File(src);
                if (!f.exists()) {
                    showPlaceholder(imageArea, item.name, accentColor);
                    return;
                }
                image = new Image(f.toURI().toString(), 320, 175, false, true, true);
            }
            if (!image.isError()) {
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(320);
                imageView.setFitHeight(175);
                imageView.setPreserveRatio(false);
                imageView.setSmooth(true);
                imageArea.getChildren().add(imageView);
            } else {
                showPlaceholder(imageArea, item.name, accentColor);
            }
        } catch (Exception ex) {
            showPlaceholder(imageArea, item.name, accentColor);
        }
    }

    private void showPlaceholder(StackPane area, String name, String accentColor) {
        Label placeholder = new Label("🥛\n" + name);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + "; -fx-text-alignment: center;");
        area.getChildren().add(placeholder);
    }

    private void addNewProduct() {
        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Add Product");
        nameDialog.setHeaderText("New Dairy Product");
        nameDialog.setContentText("Product name:");
        Optional<String> name = nameDialog.showAndWait();
        if (name.isEmpty() || name.get().trim().isEmpty()) return;

        TextInputDialog priceDialog = new TextInputDialog();
        priceDialog.setTitle("Product Price");
        priceDialog.setHeaderText("Enter product price");
        priceDialog.setContentText("Price (e.g. 80):");
        Optional<String> price = priceDialog.showAndWait();
        if (price.isEmpty() || price.get().trim().isEmpty()) return;

        TextInputDialog stockDialog = new TextInputDialog();
        stockDialog.setTitle("Product Stock");
        stockDialog.setHeaderText("Enter available stock");
        stockDialog.setContentText("Stock (e.g. 20):");
        Optional<String> stock = stockDialog.showAndWait();
        if (stock.isEmpty() || stock.get().trim().isEmpty()) return;

        double numericPrice = 0;
        try {
            numericPrice = Double.parseDouble(price.get().trim().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException ignored) { }

        double qty = 0;
        try {
            qty = Double.parseDouble(stock.get().trim().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException ignored) { }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Product Photo (Optional)");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        Stage stage = (grid != null && grid.getScene() != null) ? (Stage) grid.getScene().getWindow() : null;
        File chosenPhoto = chooser.showOpenDialog(stage);

        String pName = name.get().trim();
        String priceText = "₹" + formatNumber(numericPrice) + " / Unit";
        String initialImage = chosenPhoto != null ? chosenPhoto.toURI().toString() : null;

        ProductItem newItem = new ProductItem(pName, priceText, qty, "Units", initialImage);
        items.add(newItem);
        renderGrid();

        final double finalPrice = numericPrice;
        final double finalQty = qty;

        if (chosenPhoto != null) {
            if (statusLabel != null) {
                statusLabel.setText("●  Uploading product photo to Cloudinary...");
            }
            Task<ImageUploadController.UploadResult> uploadTask = new Task<>() {
                @Override
                protected ImageUploadController.UploadResult call() {
                    return imageUploader.uploadImage(chosenPhoto, CLOUDINARY_FOLDER);
                }
            };
            uploadTask.setOnSucceeded(ev -> {
                ImageUploadController.UploadResult res = uploadTask.getValue();
                if (res != null && res.ok()) {
                    newItem.imageSource = res.secureUrl();
                    renderGrid();
                    if (statusLabel != null) {
                        statusLabel.setText("●  Photo uploaded to Cloudinary; saving product...");
                    }
                    saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", res.secureUrl(), res.publicId());
                } else {
                    String errMsg = (res != null && res.message() != null) ? res.message() : "Cloudinary upload failed.";
                    if (statusLabel != null) {
                        statusLabel.setText("●  " + errMsg);
                    }
                    saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", "", "");
                }
            });
            uploadTask.setOnFailed(ev -> {
                if (statusLabel != null) {
                    statusLabel.setText("●  Cloudinary upload error; saving product locally/Firestore.");
                }
                saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", "", "");
            });
            Thread worker = new Thread(uploadTask);
            worker.setDaemon(true);
            worker.start();
        } else {
            saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", "", "");
        }
    }

    private void styleAddButton(Button btn) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0f6342, #1c9665);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 24;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #147a52, #23b078);" +
                "-fx-text-fill: #fff8e6;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 24;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setEffect(softShadow());
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    private void styleRefreshButton(Button btn) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #dccafd, #c7aef9);" +
                "-fx-text-fill: #441a70;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 20;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #ccb3fa, #b694f6);" +
                "-fx-text-fill: #2f0f52;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 20;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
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
        shadow.setColor(Color.rgb(17, 61, 45, 0.14));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.30));
        return shadow;
    }

    private DropShadow hoverGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(214, 188, 133, 0.48));
        return shadow;
    }

    private record SyncResult(List<AddProduct.Product> products, List<CustomerOrderProduct> orders) { }
    private record CustomerOrderProduct(String orderId, String summary, double amount, String paymentStatus) { }

    private static class ProductItem {
        String name;
        String priceText;
        double stockQty;
        String stockUnit;
        String imageSource;

        ProductItem(String name, String priceText, double stockQty, String stockUnit, String imageSource) {
            this.name = name;
            this.priceText = priceText;
            this.stockQty = stockQty;
            this.stockUnit = stockUnit == null ? "" : stockUnit;
            this.imageSource = imageSource;
        }
    }
}