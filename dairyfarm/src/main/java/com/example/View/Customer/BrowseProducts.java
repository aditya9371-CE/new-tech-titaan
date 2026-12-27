package com.example.View.Customer;

import com.example.Controller.FirestoreProductService;
import com.example.View.Farmer.AddProduct;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class BrowseProducts {

    private static final FirestoreProductService SHARED_SERVICE = new FirestoreProductService();
    private static final BigDecimal TRANSPORT_RATE = new BigDecimal("0.20");

    private VBox content;
    private FlowPane productGrid;
    private TextField searchField;
    private Button refreshButton;
    private Label statusLabel;
    private Timeline autoRefreshTimeline;

    private final AtomicBoolean isFetching = new AtomicBoolean(false);

    public static ObservableList<CartItem> cartItems =
            FXCollections.observableArrayList();

    private final ObservableList<Product> products =
            FXCollections.observableArrayList();

    private final FirestoreProductService productService = SHARED_SERVICE;

    public BrowseProducts() {
        createPage();
        loadProductsFromFirestore(true, false);
        startAutoRefresh(25);
    }

    public Parent getContent() {
        return content;
    }

    private void startAutoRefresh(int seconds) {
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }
        autoRefreshTimeline = new Timeline(
                new KeyFrame(Duration.seconds(seconds), e -> loadProductsFromFirestore(true, false))
        );
        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();
    }

    private void loadProductsFromFirestore(boolean forceRefresh, boolean showBusyText) {
        if (!isFetching.compareAndSet(false, true)) {
            return;
        }

        if (refreshButton != null && showBusyText) {
            refreshButton.setDisable(true);
            refreshButton.setText("Loading...");
        }
        if (statusLabel != null && showBusyText) {
            statusLabel.setText("Syncing live products from Firestore...");
        }

        Task<List<AddProduct.Product>> task = new Task<>() {
            @Override
            protected List<AddProduct.Product> call() {
                if (forceRefresh) {
                    productService.invalidateCache("products");
                }
                return productService.fetchAllProducts();
            }
        };

        task.setOnSucceeded(ev -> {
            isFetching.set(false);
            if (refreshButton != null) {
                refreshButton.setDisable(false);
                refreshButton.setText("Refresh");
            }

            List<AddProduct.Product> remoteProducts = task.getValue();
            List<Product> mapped = new ArrayList<>();

            if (remoteProducts != null) {
                for (AddProduct.Product p : remoteProducts) {
                    String pack = formatPack(p.getPriceUnit(), p.getQuantity(), p.getQuantityUnit());
                    String emoji = emojiForCategory(p.getCategory());
                    String img = resolveDynamicImage(p.getCategory(), p.getName(), p.getImagePath());
                    mapped.add(new Product(
                            p.getName(),
                            p.getDescription(),
                            p.getPrice(),
                            pack,
                            emoji,
                            img
                    ));
                }
            }

            products.setAll(deduplicateProducts(mapped));

            if (statusLabel != null) {
                if (products.isEmpty()) {
                    statusLabel.setText("No live products in Firestore yet.");
                } else {
                    statusLabel.setText("Live Firestore catalog: " + products.size() + " products.");
                }
            }

            String keyword = searchField == null ? "" : searchField.getText();
            displayProducts(keyword);
        });

        task.setOnFailed(ev -> {
            isFetching.set(false);
            if (refreshButton != null) {
                refreshButton.setDisable(false);
                refreshButton.setText("Refresh");
            }
            if (statusLabel != null) {
                statusLabel.setText("Could not reach Firestore — showing last synced list.");
            }
            String keyword = searchField == null ? "" : searchField.getText();
            displayProducts(keyword);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private List<Product> deduplicateProducts(List<Product> raw) {
        Map<String, Product> unique = new LinkedHashMap<>();
        for (Product p : raw) {
            String key = (p.name == null ? "" : p.name.trim().toLowerCase());
            if (key.isEmpty()) continue;

            Product existing = unique.get(key);
            boolean currentHasImage = p.imagePath != null && !p.imagePath.isBlank();
            boolean existingHasImage = existing != null && existing.imagePath != null && !existing.imagePath.isBlank();

            if (existing == null || (!existingHasImage && currentHasImage)) {
                unique.put(key, p);
            }
        }
        return new ArrayList<>(unique.values());
    }

    private String resolveDynamicImage(String category, String name, String imagePath) {
        if (imagePath != null && !imagePath.isBlank()) {
            return imagePath.trim();
        }
        String hint = ((category == null ? "" : category) + " " + (name == null ? "" : name)).toLowerCase();
        String resourceCandidate = null;
        if (hint.contains("paneer")) resourceCandidate = "/assete/paneer.jpg";
        else if (hint.contains("milk")) resourceCandidate = "/assete/milk.jpg";
        else if (hint.contains("curd")) resourceCandidate = "/assete/curd.jpg";
        else if (hint.contains("ghee") || hint.contains("butter")) resourceCandidate = "/assete/ghee.jpg";

        if (resourceCandidate != null) {
            URL url = BrowseProducts.class.getResource(resourceCandidate);
            if (url != null) return url.toExternalForm();
        }
        return null;
    }

    private String formatPack(String priceUnit, double quantity, String quantityUnit) {
        if (priceUnit != null && !priceUnit.isBlank()) {
            return priceUnit;
        }
        String qtyStr = (quantity == (long) quantity)
                ? String.valueOf((long) quantity)
                : String.valueOf(quantity);
        return qtyStr + " " + (quantityUnit == null ? "" : quantityUnit).trim();
    }

    private String emojiForCategory(String category) {
        if (category == null) return "🥛";
        return switch (category.toLowerCase()) {
            case "milk", "buttermilk" -> "🥛";
            case "paneer", "cheese" -> "🧀";
            case "curd" -> "🥣";
            case "ghee", "butter" -> "🧈";
            default -> "🥛";
        };
    }

    private void createPage() {
        content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f4f7f5;");

        Label title = new Label("Browse Products");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#114e3e"));
        title.setStyle("-fx-text-fill: #114e3e; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("Choose fresh and pure dairy products.");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #66756d;");

        searchField = new TextField();
        searchField.setPromptText("Search products...");
        searchField.setMaxWidth(400);
        searchField.setPrefHeight(40);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        refreshButton = new Button("Refresh");
        refreshButton.setPrefHeight(40);
        refreshButton.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 18 0 18;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );
        refreshButton.setOnAction(e -> loadProductsFromFirestore(true, true));

        HBox searchRow = new HBox(12, searchField, refreshButton);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Loading...");
        statusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        productGrid = new FlowPane();
        productGrid.setHgap(20);
        productGrid.setVgap(20);
        productGrid.setPrefWrapLength(850);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> displayProducts(newValue)
        );

        content.getChildren().addAll(
                title,
                subtitle,
                searchRow,
                statusLabel,
                productGrid
        );

        displayProducts("");
    }

    private void displayProducts(String keyword) {
        String filter = keyword == null ? "" : keyword.toLowerCase();
        productGrid.getChildren().clear();

        for (Product product : products) {
            if (product.name.toLowerCase().contains(filter)
                    || product.description.toLowerCase().contains(filter)) {
                productGrid.getChildren().add(createProductCard(product));
            }
        }

        if (productGrid.getChildren().isEmpty()) {
            Label noProduct = new Label("No products found.");
            noProduct.setFont(Font.font(16));
            noProduct.setStyle("-fx-text-fill: #4f6358; -fx-font-size: 16px;");
            productGrid.getChildren().add(noProduct);
        }
    }

    private VBox createProductCard(Product product) {
        double cardWidth = 236;
        double mediaHeight = 132;

        VBox card = new VBox(0);
        card.setPrefWidth(cardWidth);
        card.setMinHeight(295);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #e5eee8;" +
                "-fx-border-radius: 12;"
        );

        StackPane mediaBox = new StackPane();
        mediaBox.setPrefSize(cardWidth, mediaHeight);
        mediaBox.setMinHeight(mediaHeight);
        mediaBox.setMaxHeight(mediaHeight);
        mediaBox.setAlignment(Pos.CENTER);
        mediaBox.setStyle("-fx-background-color: #eef5f0; -fx-background-radius: 12 12 0 0;");

        Rectangle mediaClip = new Rectangle(cardWidth, mediaHeight);
        mediaClip.setArcWidth(24);
        mediaClip.setArcHeight(24);
        mediaBox.setClip(mediaClip);

        Label emojiFallback = new Label(product.emoji);
        emojiFallback.setFont(Font.font(48));
        emojiFallback.setStyle("-fx-text-fill: #114e3e;");
        mediaBox.getChildren().add(emojiFallback);

        if (product.imagePath != null && !product.imagePath.isBlank()) {
            String normalizedPath = normalizeImageSource(product.imagePath);
            try {
                Image img = new Image(normalizedPath, true);
                ImageView view = new ImageView(img);
                view.setFitWidth(cardWidth);
                view.setFitHeight(mediaHeight);
                view.setPreserveRatio(false);
                view.setSmooth(true);
                view.setVisible(false);

                Runnable syncVisibility = () -> {
                    boolean valid = !img.isError() && img.getProgress() >= 1.0 && img.getWidth() > 0;
                    view.setVisible(valid);
                    emojiFallback.setVisible(!valid);
                };

                img.progressProperty().addListener((obs, o, n) -> syncVisibility.run());
                img.errorProperty().addListener((obs, o, err) -> {
                    if (Boolean.TRUE.equals(err)) {
                        view.setVisible(false);
                        emojiFallback.setVisible(true);
                    }
                });
                syncVisibility.run();

                mediaBox.getChildren().add(view);
            } catch (Exception ignored) {
                emojiFallback.setVisible(true);
            }
        }

        VBox body = new VBox(8);
        body.setPadding(new Insets(12, 16, 16, 16));

        Label name = new Label(product.name);
        name.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        name.setStyle("-fx-text-fill: #114e3e; -fx-font-weight: bold; -fx-font-size: 17px;");

        Label description = new Label(product.description);
        description.setWrapText(true);
        description.setStyle("-fx-text-fill: #66756d; -fx-font-size: 13px;");

        Label pack = new Label("Pack: " + product.pack);
        pack.setStyle("-fx-text-fill: #4f6358; -fx-font-size: 13px;");

        double customerPreviewPrice = withTransportMarkup(product.price);
        Label price = new Label("₹" + String.format("%.2f", customerPreviewPrice));
        price.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        price.setStyle("-fx-text-fill: #2d9374; -fx-font-weight: bold; -fx-font-size: 20px;");

        Label baseHint = new Label("Farmer ₹" + String.format("%.2f", product.price) + " + 20% transport");
        baseHint.setStyle("-fx-text-fill: #66756d; -fx-font-size: 11.5px;");

        Button addButton = new Button("Add to Cart");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setStyle(
                "-fx-background-color: #37a987;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        addButton.setOnAction(e -> {
            CartItem target = addToCart(product);
            syncCartItemToFirestoreAsync(target);
            if (statusLabel != null) {
                statusLabel.setText(product.name + " added to cart & syncing to Firestore.");
            }
        });

        body.getChildren().addAll(name, description, pack, price, baseHint, addButton);
        card.getChildren().addAll(mediaBox, body);
        return card;
    }

    private static double withTransportMarkup(double farmerBasePrice) {
        BigDecimal base = BigDecimal.valueOf(Math.max(0.0, farmerBasePrice))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = base.add(base.multiply(TRANSPORT_RATE))
                .setScale(2, RoundingMode.HALF_UP);
        return total.doubleValue();
    }

    private static String normalizeImageSource(String raw) {
        String s = raw.trim();
        if (s.startsWith("http://") || s.startsWith("https://") || s.startsWith("file:") || s.startsWith("jar:")) {
            return s;
        }
        File f = new File(s);
        if (f.exists()) {
            return f.toURI().toString();
        }
        return s;
    }

    private CartItem addToCart(Product product) {
        for (CartItem item : cartItems) {
            if (item.getName().equals(product.name)) {
                item.setQuantity(item.getQuantity() + 1);
                return item;
            }
        }

        CartItem newItem = new CartItem(
                product.name,
                product.price,
                product.pack,
                1
        );
        cartItems.add(newItem);
        return newItem;
    }

    public static String cartDocId(CartItem item) {
        String raw = (item.getName() + "_" + item.getPack())
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        return raw.isEmpty() ? "cart_item" : raw;
    }

    public static void syncCartItemToFirestoreAsync(CartItem item) {
        if (item == null) return;
        Thread t = new Thread(() -> {
            try {
                String docId = cartDocId(item);
                SHARED_SERVICE.upsertCartItem(
                        docId,
                        item.getName(),
                        item.getPrice(),
                        item.getPack(),
                        item.getQuantity()
                );
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    public static void deleteCartItemFromFirestoreAsync(CartItem item) {
        if (item == null) return;
        Thread t = new Thread(() -> {
            try {
                String docId = cartDocId(item);
                SHARED_SERVICE.deleteCartItem(docId);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    public static void clearCartInFirestoreAsync(List<CartItem> itemsToDelete) {
        if (itemsToDelete == null || itemsToDelete.isEmpty()) return;
        List<CartItem> snapshot = new ArrayList<>(itemsToDelete);
        for (CartItem item : snapshot) {
            deleteCartItemFromFirestoreAsync(item);
        }
    }

    private static class Product {
        String name;
        String description;
        double price;
        String pack;
        String emoji;
        String imagePath;

        Product(String name, String description, double price, String pack, String emoji, String imagePath) {
            this.name = name;
            this.description = description;
            this.price = price;
            this.pack = pack;
            this.emoji = emoji;
            this.imagePath = imagePath;
        }
    }

    public static class CartItem {
        private String name;
        private double price;
        private String pack;
        private int quantity;

        public CartItem(String name, double price, String pack, int quantity) {
            this.name = name;
            this.price = price;
            this.pack = pack;
            this.quantity = quantity;
        }

        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getPack() { return pack; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getTotal() { return price * quantity; }
    }
}