package com.example.View.Farmer;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.awt.Desktop;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public class MilkProductGuide {

    private static final String GREEN = "#114e3e";
    private static final String BG = "#f4f8f5";
    private static final String DARK = "#24312a";

    private static final Preferences PREFS =
            Preferences.userNodeForPackage(MilkProductGuide.class);
    private static final String PREF_PREFIX = "yt_link_";

    private final Map<String, String> videoLinks = new LinkedHashMap<>();
    private GridPane videoGrid;
    private Label statusLabel;

    public MilkProductGuide() {
        seedLinks();
        loadSavedLinksFromPrefs();
    }

    public ScrollPane getContent() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(25));
        page.setStyle("-fx-background-color: " + BG + ";");

        Label title = new Label("Milk Product Videos");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        title.setTextFill(Color.web(GREEN));

        Label subtitle = new Label("Select any product to watch its YouTube tutorial video.");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#68776e"));

        statusLabel = new Label("");
        statusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        VBox headerText = new VBox(5, title, subtitle, statusLabel);

        Button resetBtn = new Button("Reset Defaults");
        resetBtn.setPrefHeight(38);
        resetBtn.setStyle(
                "-fx-background-color: #eef5f0;" +
                "-fx-text-fill: " + DARK + ";" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 14;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;");
        resetBtn.setOnAction(e -> {
            for (String key : videoLinks.keySet()) {
                PREFS.remove(prefKey(key));
            }
            videoLinks.clear();
            seedLinks();
            renderGrid();
            statusLabel.setText("Default YouTube links restored.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(15, headerText, spacer, resetBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        // 2-column YouTube video cards grid
        videoGrid = new GridPane();
        videoGrid.setHgap(18);
        videoGrid.setVgap(18);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);

        videoGrid.getColumnConstraints().addAll(c1, c2);

        renderGrid();

        page.getChildren().addAll(header, videoGrid);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: " + BG + "; -fx-background-color: " + BG + ";");
        return scrollPane;
    }

    private void renderGrid() {
        videoGrid.getChildren().clear();
        int i = 0;
        for (Map.Entry<String, String> entry : videoLinks.entrySet()) {
            String itemName = entry.getKey();
            String url = entry.getValue();

            VBox card = createVideoCard(itemName, url);
            videoGrid.add(card, i % 2, i / 2);
            GridPane.setHgrow(card, Priority.ALWAYS);
            i++;
        }
    }

    private VBox createVideoCard(String itemName, String url) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #e1eae4;" +
                "-fx-border-radius: 14;");

        Label nameLbl = new Label("▶  " + itemName);
        nameLbl.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        nameLbl.setTextFill(Color.web(DARK));

        TextField urlField = new TextField(url);
        urlField.setPromptText("Paste YouTube video link...");
        urlField.setPrefHeight(36);

        Button watchBtn = new Button("▶ Watch on YouTube");
        watchBtn.setPrefHeight(38);
        watchBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(watchBtn, Priority.ALWAYS);
        watchBtn.setStyle(
                "-fx-background-color: #c62828;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;");
        watchBtn.setOnAction(e -> openUrl(urlField.getText()));

        Button saveBtn = new Button("Save Link");
        saveBtn.setPrefHeight(38);
        saveBtn.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 16;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;");
        saveBtn.setOnAction(e -> {
            String updated = urlField.getText() == null ? "" : urlField.getText().trim();
            if (isValidYouTubeUrl(updated)) {
                videoLinks.put(itemName, updated);
                PREFS.put(prefKey(itemName), updated);
                statusLabel.setText("Saved link for " + itemName + ".");
            } else {
                statusLabel.setText("Enter a valid YouTube URL (youtube.com or youtu.be).");
            }
        });

        HBox buttons = new HBox(10, watchBtn, saveBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(nameLbl, urlField, buttons);
        return card;
    }

    private void loadSavedLinksFromPrefs() {
        for (String key : videoLinks.keySet()) {
            String saved = PREFS.get(prefKey(key), "");
            if (saved != null && !saved.isBlank() && isValidYouTubeUrl(saved)) {
                videoLinks.put(key, saved);
            }
        }
    }

    private String prefKey(String itemName) {
        return PREF_PREFIX + itemName.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    }

    private void openUrl(String url) {
        String trimmed = url == null ? "" : url.trim();
        if (!isValidYouTubeUrl(trimmed)) {
            statusLabel.setText("Enter a valid YouTube URL first.");
            return;
        }
        statusLabel.setText("Opening YouTube in browser...");
        Thread t = new Thread(() -> {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(URI.create(trimmed));
                }
            } catch (Exception ex) {
                Platform.runLater(() -> statusLabel.setText("Could not open browser: " + ex.getMessage()));
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private boolean isValidYouTubeUrl(String url) {
        if (url == null) return false;
        String u = url.trim();
        return u.startsWith("https://www.youtube.com/")
                || u.startsWith("https://youtube.com/")
                || u.startsWith("https://m.youtube.com/")
                || u.startsWith("https://youtu.be/");
    }

    private void seedLinks() {
        videoLinks.put("Paneer", "https://www.youtube.com/results?search_query=fresh+paneer+making+process+dairy");
        videoLinks.put("Desi Ghee", "https://www.youtube.com/results?search_query=desi+ghee+making+from+malai");
        videoLinks.put("Curd (Dahi)", "https://www.youtube.com/results?search_query=thick+curd+dahi+making+method");
        videoLinks.put("Butter & Buttermilk", "https://www.youtube.com/results?search_query=homemade+butter+and+buttermilk+recipe");
        videoLinks.put("Cheese", "https://www.youtube.com/results?search_query=homemade+cheese+making+guide");
        videoLinks.put("Shrikhand / Lassi", "https://www.youtube.com/results?search_query=shrikhand+and+lassi+recipe");
    }
}