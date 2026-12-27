package com.example.View.Farmer;

import org.json.JSONArray;
import org.json.JSONObject;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Floating AI assistant. Place it on top of any layout inside a StackPane. */
public class ChatBot extends VBox {

    
private static final String LOGO_URL = "assete/image.png";

    private static final String GREEN = "#114e3e";
    private static final String GOLD = "#e3cb98";
    private static final String API_KEY = System.getenv("ANTHROPIC_API_KEY");
    private static final String MODEL = "claude-haiku-5-5";
    private static final Pattern OPEN_TAG = Pattern.compile("\\[\\[open:(.+?)]]");
    private static final String[] PAGES =
            {"Dashboard", "Milk Guide", "Milk Production", "My Product", "Add product", "My order", "Earning"};

    private final Consumer<String> openPage;
    private final Supplier<String> farmData;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(10)).build();
    private final List<JSONObject> history = new ArrayList<>();

    private final VBox messages = new VBox(10);
    private final ScrollPane scroll = new ScrollPane(messages);
    private final TextField input = new TextField();
    private final Button send = new Button("Send");
    private final VBox window;

    public ChatBot(Consumer<String> openPage, Supplier<String> farmData) {
        super(12);
        this.openPage = openPage;
        this.farmData = farmData;

        window = buildWindow();
        window.setVisible(false);
        window.setManaged(false);

        Button bubble = new Button("💬");
        bubble.setMinSize(62, 62);
        bubble.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-size: 25px;" +
                "-fx-background-radius: 31; -fx-border-radius: 31; -fx-border-color: " + GOLD + ";" +
                "-fx-border-width: 2; -fx-cursor: hand;");
        bubble.setTooltip(new Tooltip("Ask Dairy Assistant"));
        bubble.setOnAction(e -> toggle());
       applyLogo(bubble, 66);
          if (bubble.getGraphic() != null) {
          bubble.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
       }
        getChildren().addAll(window, bubble);
        setAlignment(Pos.BOTTOM_RIGHT);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // don't block the page behind
        setPickOnBounds(false);

        addMessage("Namaste! 🐄 I'm your dairy assistant. Ask me about your farm, milk products, or say \"open earnings\".", false);
    }

    /** Shows the image from LOGO_URL; the emoji stays if it can't be loaded. */
    private void applyLogo(Labeled target, double size) {
        if (LOGO_URL.isBlank()) return;
        try {
            javafx.scene.image.Image image = new javafx.scene.image.Image(LOGO_URL.trim());
            if (image.isError()) return;

            javafx.scene.image.ImageView view = new javafx.scene.image.ImageView(image);
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setSmooth(true);
            view.setClip(new javafx.scene.shape.Circle(size / 2, size / 2, size / 2));
            target.setGraphic(view);
            target.setText(target.getText().replace("💬", "").replace("🤖", "").trim());
        } catch (IllegalArgumentException ex) {
            System.out.println("Chatbot logo not loaded: " + ex.getMessage());
        }
    }

    private VBox buildWindow() {
        Label title = new Label("🤖  Dairy Assistant");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        applyLogo(title, 30);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Button close = new Button("✕");
        close.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand;");
        close.setOnAction(e -> toggle());
        HBox header = new HBox(title, gap, close);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 14, 12, 16));
        header.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 16 16 0 0;");

        messages.setPadding(new Insets(12));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #f4f8f5; -fx-background-color: #f4f8f5;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        messages.heightProperty().addListener((o, a, b) -> scroll.setVvalue(1));

        FlowPane chips = new FlowPane(6, 6);
        chips.setPadding(new Insets(8, 10, 0, 10));
        for (String q : new String[]{"Farm summary", "How to make paneer?", "Add product", "My orders"}) {
            Button chip = new Button(q);
            chip.setStyle("-fx-background-color: #eef5f0; -fx-background-radius: 14; -fx-border-color: " + GOLD +
                    "; -fx-border-radius: 14; -fx-font-size: 12px; -fx-cursor: hand;");
            chip.setOnAction(e -> ask(q));
            chips.getChildren().add(chip);
        }

        input.setPromptText("Type your question...");
        input.setPrefHeight(36);
        HBox.setHgrow(input, Priority.ALWAYS);
        input.setOnAction(e -> ask(input.getText()));
        send.setPrefHeight(36);
        send.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        send.setOnAction(e -> ask(input.getText()));
        HBox inputRow = new HBox(8, input, send);
        inputRow.setPadding(new Insets(10));

        VBox box = new VBox(header, scroll, chips, inputRow);
        box.setPrefSize(360, 500);
        box.setMaxSize(360, 500);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-radius: 16;" +
                "-fx-border-color: " + GOLD + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0, 0, 6);");
        box.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) toggle();
        });
        return box;
    }

    private void toggle() {
        boolean show = !window.isVisible();
        window.setVisible(show);
        window.setManaged(show);
        if (show) {
            ScaleTransition pop = new ScaleTransition(Duration.millis(160), window);
            pop.setFromX(0.85);
            pop.setFromY(0.85);
            pop.setToX(1);
            pop.setToY(1);
            pop.play();
            input.requestFocus();
        }
    }

    private Label addMessage(String text, boolean fromUser) {
        Label msg = new Label(text);
        msg.setWrapText(true);
        msg.setMaxWidth(265);
        msg.setMinHeight(Region.USE_PREF_SIZE);
        msg.setPadding(new Insets(9, 12, 9, 12));
        msg.setStyle("-fx-font-size: 13px; -fx-background-radius: 14;" + (fromUser
                ? "-fx-background-color: " + GREEN + "; -fx-text-fill: white;"
                : "-fx-background-color: white; -fx-text-fill: #24312a;"));
        HBox row = new HBox(msg);
        row.setAlignment(fromUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messages.getChildren().add(row);
        return msg;
    }

    private void ask(String raw) {
        String question = raw == null ? "" : raw.trim();
        if (question.isEmpty() || send.isDisabled()) return;

        input.clear();
        addMessage(question, true);
        Label reply = addMessage("Typing...", false);
        send.setDisable(true);

        Thread worker = new Thread(() -> {
            String answer;
            try {
                String data = farmData.get();
                answer = API_KEY == null || API_KEY.isBlank()
                        ? offlineAnswer(question, data)
                        : aiAnswer(question, data);
            } catch (Exception ex) {
                answer = "I couldn't get an answer (" + ex.getMessage() + "). Check your internet and API key, then try again.";
            }
            String result = answer;
            Platform.runLater(() -> {
                Matcher m = OPEN_TAG.matcher(result);
                String page = m.find() ? m.group(1).trim() : null;
                reply.setText(OPEN_TAG.matcher(result).replaceAll("").trim());
                if (page != null) openPage.accept(page);
                send.setDisable(false);
            });
        });
        worker.setDaemon(true);
        worker.start();
    }

    private String aiAnswer(String question, String data) throws Exception {
        JSONArray turns = new JSONArray();
        history.forEach(turns::put);
        JSONObject userTurn = turn("user", question);
        turns.put(userTurn);

        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("max_tokens", 1000);
        body.put("system",
                "You are the assistant inside the My Dairy Farm app, helping a farmer. "
                + "Answer briefly in plain text (no Markdown), in the user's language. "
                + "Farm data: " + data + ". Never invent farm figures. "
                + "If the user wants to go to a page, end with [[open:PAGE]], where PAGE is exactly one of: "
                + String.join(", ", PAGES) + ".");
        body.put("messages", turns);

        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.anthropic.com/v1/messages"))
                .timeout(java.time.Duration.ofSeconds(40))
                .header("content-type", "application/json")
                .header("x-api-key", API_KEY)
                .header("anthropic-version", "2023-06-01")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("server error " + response.statusCode());
        }

        StringBuilder text = new StringBuilder();
        JSONArray content = new JSONObject(response.body()).getJSONArray("content");
        for (int i = 0; i < content.length(); i++) {
            JSONObject block = content.getJSONObject(i);
            if ("text".equals(block.getString("type"))) text.append(block.getString("text"));
        }
        if (text.length() == 0) throw new IllegalStateException("empty reply");

        history.add(userTurn);
        history.add(turn("assistant", text.toString()));
        while (history.size() > 10) history.remove(0);
        return text.toString();
    }

    private static JSONObject turn(String role, String content) {
        return new JSONObject().put("role", role).put("content", content);
    }

    /** Simple keyword replies, used when no API key is set. */
    private String offlineAnswer(String question, String data) {
        String q = question.toLowerCase();
        if (q.contains("summary") || q.contains("stock")) return data;
        if (q.contains("add product")) return "Opening Add product. [[open:Add product]]";
        if (q.contains("order")) return "Opening your orders. [[open:My order]]";
        if (q.contains("earning")) return "Opening your earnings. [[open:Earning]]";
        if (q.contains("my product")) return "Opening your products. [[open:My Product]]";
        if (q.contains("production")) return "Opening Milk Production. [[open:Milk Production]]";
        if (q.contains("paneer") || q.contains("ghee") || q.contains("curd") || q.contains("cheese")) {
            return "Opening the Milk Guide, which has video links for this. [[open:Milk Guide]]";
        }
        if (q.contains("dashboard") || q.contains("home")) return "Going to the Dashboard. [[open:Dashboard]]";
        return "I'm in basic mode. Try \"farm summary\" or \"open earnings\". Set ANTHROPIC_API_KEY for full AI answers.";
    }
}