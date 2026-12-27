package com.example.View.Farmer;

import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.util.UUID;

public class AddProduct {

    private static final String CLOUDINARY_FOLDER = "dairyfarm/products";

    // Matching Warm Golden-Sage Luxury Organic Palette + Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#445c50";
    private static final String FIELD_BORDER = "#c5d9cc";

    private final ImageUploadController imageUploader = new ImageUploadController();

    // Shared product list: MyProduct page can access this list.
    private static final ObservableList<Product> products = FXCollections.observableArrayList();

    public static ObservableList<Product> getProducts() {
        return products;
    }

    private TextField nameField;
    private TextField priceField;
    private TextField quantityField;
    private ComboBox<String> categoryBox;
    private ComboBox<String> priceUnitBox;
    private ComboBox<String> quantityUnitBox;
    private TextArea descriptionArea;
    private ImageView imagePreview;
    private Label imageStatus;
    private File selectedImage;
    private Button addButton;
    private Button cancelButton;

    private ScrollPane scrollPane;

    public ScrollPane getContent() {
        BorderPane page = new BorderPane();
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        VBox main = new VBox(24);
        main.setPadding(new Insets(28, 32, 36, 32));
        main.setMaxWidth(1250);
        main.setStyle("-fx-background-color: transparent; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. PREMIUM HERO HEADER BOX =====
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  PRODUCT CATALOG");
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

        Label title = new Label("Add New Product");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label subtitle = new Label("Add your fresh organic dairy products for customers to discover and order.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        VBox heading = new VBox(7, eyebrow, title, subtitle);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        VBox heroBadge = new VBox(4);
        heroBadge.setAlignment(Pos.CENTER);
        heroBadge.setPadding(new Insets(14, 22, 14, 22));
        heroBadge.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #fff8e6, #f5e3b8);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 16;"
        );

        Label badgeIcon = new Label("🥛");
        badgeIcon.setStyle("-fx-font-size: 24px;");

        Label badgeText = new Label("FRESH DAIRY");
        badgeText.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        heroBadge.getChildren().addAll(badgeIcon, badgeText);

        HBox heroHeader = new HBox(20, heading, headerSpacer, heroBadge);
        heroHeader.setAlignment(Pos.CENTER_LEFT);
        heroHeader.setPadding(new Insets(26, 32, 26, 32));
        heroHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #b6e0ca, #d3ece0, #f1dfb4);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        heroHeader.setEffect(softGoldShadow());

        // ===== 2. MAIN PREMIUM FORM CARD =====
        VBox formCard = new VBox(24);
        formCard.setPadding(new Insets(28, 32, 30, 32));
        formCard.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ffffff, #f0f9f4, #faf3e3);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        formCard.setEffect(softGoldShadow());

        // Form Card Top Header
        Label formTitle = new Label("Product Information");
        formTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label formSub = new Label("Fill in accurate pricing, stock, and product imagery.");
        formSub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        Region formHeaderSpacer = new Region();
        HBox.setHgrow(formHeaderSpacer, Priority.ALWAYS);

        Label requiredBadge = new Label("* REQUIRED FIELDS");
        requiredBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f6e0ae;" +
                "-fx-text-fill: #7a4c08;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 7 15;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        HBox formHeader = new HBox(14, new VBox(3, formTitle, formSub), formHeaderSpacer, requiredBadge);
        formHeader.setAlignment(Pos.CENTER_LEFT);

        // Top: form fields and image uploader
        HBox topSection = new HBox(28);
        topSection.setAlignment(Pos.TOP_LEFT);

        VBox leftForm = new VBox(18);
        HBox.setHgrow(leftForm, Priority.ALWAYS);

        nameField = new TextField();
        nameField.setPromptText("e.g. Fresh Cow Milk");
        styleInput(nameField);

        categoryBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Milk", "Paneer", "Ghee", "Curd",
                        "Butter", "Cheese", "Buttermilk", "Other"));
        categoryBox.setPromptText("Select product category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        styleInput(categoryBox);

        priceField = new TextField();
        priceField.setPromptText("e.g. 60");
        styleInput(priceField);

        priceUnitBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Per Litre", "Per Kg", "Per 500 g",
                        "Per 250 g", "Per Piece"));
        priceUnitBox.setValue("Per Litre");
        styleInput(priceUnitBox);

        HBox priceRow = new HBox(12, priceField, priceUnitBox);
        priceRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(priceField, Priority.ALWAYS);
        HBox.setHgrow(priceUnitBox, Priority.ALWAYS);

        quantityField = new TextField();
        quantityField.setPromptText("e.g. 50");
        styleInput(quantityField);

        quantityUnitBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Litre", "Kg", "Gram", "Pieces"));
        quantityUnitBox.setValue("Litre");
        styleInput(quantityUnitBox);

        HBox quantityRow = new HBox(12, quantityField, quantityUnitBox);
        quantityRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(quantityField, Priority.ALWAYS);
        HBox.setHgrow(quantityUnitBox, Priority.ALWAYS);

        leftForm.getChildren().addAll(
                field("Product Name *", nameField),
                field("Category *", categoryBox),
                field("Price (₹) *", priceRow),
                field("Available Quantity *", quantityRow));

        // Image upload card (Matching dashed Light Gold border)
        VBox uploadCard = new VBox(12);
        uploadCard.setAlignment(Pos.CENTER);
        uploadCard.setPadding(new Insets(22, 20, 22, 20));
        uploadCard.setMinWidth(250);
        uploadCard.setPrefWidth(310);
        uploadCard.setMinHeight(310);
        uploadCard.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #eaf7f0, #fdf6e6);" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-style: dashed;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 18;" +
                "-fx-background-radius: 18;");

        imagePreview = new ImageView();
        imagePreview.setFitWidth(175);
        imagePreview.setFitHeight(130);
        imagePreview.setPreserveRatio(true);

        Label uploadIcon = new Label("＋");
        uploadIcon.setAlignment(Pos.CENTER);
        uploadIcon.setPrefSize(54, 54);
        uploadIcon.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #0b5c3a;" +
                "-fx-background-color: #d3f2e3;" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 16;"
        );

        Label uploadTitle = new Label("Upload Product Image");
        uploadTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        imageStatus = new Label("PNG, JPG, JPEG or WEBP");
        imageStatus.setWrapText(true);
        imageStatus.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        Button uploadButton = new Button("📷  Choose Image");
        styleUploadButton(uploadButton);
        uploadButton.setOnAction(e -> chooseImage());

        uploadCard.getChildren().addAll(
                uploadIcon, imagePreview,
                uploadTitle, imageStatus, uploadButton);

        topSection.getChildren().addAll(leftForm, uploadCard);

        // Description
        descriptionArea = new TextArea();
        descriptionArea.setPromptText(
                "Enter product details, freshness, quality and storage information...");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-control-inner-background: #fffdf9;" +
                "-fx-background-color: #fffdf9;" +
                "-fx-border-color: " + FIELD_BORDER + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 6;" +
                "-fx-font-size: 14px;");

        VBox descriptionBox = field("Product Description *", descriptionArea);

        // Information note
        Label note = new Label("ⓘ   Please double-check the price and available stock quantity before adding to catalog.");
        note.setWrapText(true);
        note.setPadding(new Insets(14, 18, 14, 18));
        note.setMaxWidth(Double.MAX_VALUE);
        note.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #fdf3da, #f9e8c0);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 12;" +
                "-fx-text-fill: #7a4c08;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;");

        // Buttons
        cancelButton = new Button("↺   Cancel");
        addButton = new Button("＋   Add Product");

        styleCancelButton(cancelButton);
        styleAddButton(addButton);

        cancelButton.setOnAction(e -> clearForm());
        addButton.setOnAction(e -> addProduct());

        HBox buttons = new HBox(14, cancelButton, addButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        formCard.getChildren().addAll(
                formHeader, goldDivider(), topSection, descriptionBox, note, goldDivider(), buttons);

        main.getChildren().addAll(heroHeader, formCard);
        page.setCenter(main);

        scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;");

        return scrollPane;
    }

    private VBox field(String labelText, Node input) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        VBox box = new VBox(8, label, input);
        VBox.setVgrow(input, Priority.NEVER);
        return box;
    }

    private void styleInput(Control control) {
        control.setPrefHeight(45);
        control.setMaxWidth(Double.MAX_VALUE);
        control.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fffdf9;" +
                "-fx-border-color: " + FIELD_BORDER + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;" +
                "-fx-padding: 4 10;" +
                "-fx-font-size: 14px;");
    }

    private void styleAddButton(Button btn) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0e5939, #198759);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 26;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #14734b, #21a66f);" +
                "-fx-text-fill: #fdf4dc;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 26;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setEffect(softShadow());
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    private void styleCancelButton(Button btn) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f5d898, #ecc26c);" +
                "-fx-text-fill: #5c3705;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 22;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f0cc7c, #e5b352);" +
                "-fx-text-fill: #3d2302;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 22;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    private void styleUploadButton(Button btn) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #b8dcff, #94c8fc);" +
                "-fx-text-fill: #0d3e70;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 11;" +
                "-fx-padding: 11 20;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #9ecdfc, #7ab9fa);" +
                "-fx-text-fill: #082d54;" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 11;" +
                "-fx-padding: 11 20;" +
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
        shadow.setColor(Color.rgb(16, 56, 40, 0.13));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.30));
        return shadow;
    }

    private void chooseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Product Image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp"));

        Window window = scrollPane == null || scrollPane.getScene() == null
                ? null
                : scrollPane.getScene().getWindow();

        File file = chooser.showOpenDialog(window);

        if (file != null) {
            try {
                Image image = new Image(file.toURI().toString());

                if (image.isError()) {
                    showAlert(
                            Alert.AlertType.ERROR,
                            "Image Error",
                            "This image could not be opened.");
                    return;
                }

                selectedImage = file;
                imagePreview.setImage(image);
                imageStatus.setText(file.getName());
            } catch (Exception ex) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Image Error",
                        "Could not load the selected image.");
            }
        }
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        String category = categoryBox.getValue();
        String priceText = priceField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String priceUnit = priceUnitBox.getValue();
        String quantityUnit = quantityUnitBox.getValue();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty() || category == null ||
                priceText.isEmpty() || quantityText.isEmpty() ||
                description.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Information",
                    "Please fill in all required fields.");
            return;
        }

        double price;
        double quantity;

        try {
            price = Double.parseDouble(priceText);
            quantity = Double.parseDouble(quantityText);

            if (!Double.isFinite(price) || !Double.isFinite(quantity)
                    || price <= 0 || quantity <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Number",
                    "Price and quantity must be positive numbers.");
            return;
        }

        final File imageToUpload = selectedImage;
        setSubmitting(true);
        FirestoreProductService service = new FirestoreProductService();

        Task<Product> task = new Task<>() {
            @Override
            protected Product call() throws Exception {
                String imageUrl = "";
                String publicId = "";

                if (imageToUpload != null) {
                    ImageUploadController.UploadResult up =
                            imageUploader.uploadImage(imageToUpload, CLOUDINARY_FOLDER);
                    if (up == null || !up.ok()) {
                        throw new RuntimeException(
                                up != null && up.message() != null
                                        ? up.message()
                                        : "Cloudinary upload failed.");
                    }
                    imageUrl = up.secureUrl();
                    publicId = up.publicId();
                }

                Product product = new Product(
                        name,
                        category,
                        price,
                        priceUnit,
                        quantity,
                        quantityUnit,
                        description,
                        imageUrl.isBlank() ? null : imageUrl);

                String docId = "PROD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                boolean saved = service.upsertProductWithMedia(docId, product, publicId);
                if (!saved) {
                    throw new RuntimeException("Product Firestore मध्ये सेव्ह होऊ शकलं नाही. Console तपासून पाहा.");
                }
                return product;
            }
        };

        task.setOnSucceeded(ev -> {
            setSubmitting(false);
            Product savedProduct = task.getValue();
            products.add(savedProduct);
            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Product Added",
                    name + " Firestore मध्ये सेव्ह झालं!");
            clearForm();
        });

        task.setOnFailed(ev -> {
            setSubmitting(false);
            Throwable ex = task.getException();
            showAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    ex != null && ex.getMessage() != null
                            ? ex.getMessage()
                            : "Could not save product.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void setSubmitting(boolean submitting) {
        if (addButton != null) {
            addButton.setDisable(submitting);
            addButton.setText(submitting ? "Saving..." : "＋   Add Product");
        }
        if (cancelButton != null) {
            cancelButton.setDisable(submitting);
        }
    }

    private void clearForm() {
        nameField.clear();
        categoryBox.getSelectionModel().clearSelection();
        priceField.clear();
        quantityField.clear();
        descriptionArea.clear();

        priceUnitBox.setValue("Per Litre");
        quantityUnitBox.setValue("Litre");

        selectedImage = null;
        imagePreview.setImage(null);
        imageStatus.setText("PNG, JPG, JPEG or WEBP");
    }

    private void showAlert(
            Alert.AlertType type, String title, String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Product data model shared with MyProduct page.
    public static class Product {
        private final String name;
        private final String category;
        private final double price;
        private final String priceUnit;
        private final double quantity;
        private final String quantityUnit;
        private final String description;
        private final String imagePath;

        public Product(
                String name,
                String category,
                double price,
                String priceUnit,
                double quantity,
                String quantityUnit,
                String description,
                String imagePath) {

            this.name = name;
            this.category = category;
            this.price = price;
            this.priceUnit = priceUnit;
            this.quantity = quantity;
            this.quantityUnit = quantityUnit;
            this.description = description;
            this.imagePath = imagePath;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public double getPrice() {
            return price;
        }

        public String getPriceUnit() {
            return priceUnit;
        }

        public double getQuantity() {
            return quantity;
        }

        public String getQuantityUnit() {
            return quantityUnit;
        }

        public String getDescription() {
            return description;
        }

        public String getImagePath() {
            return imagePath;
        }
    }
}