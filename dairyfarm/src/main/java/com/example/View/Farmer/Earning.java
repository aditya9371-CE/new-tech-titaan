package com.example.View.Farmer;

import com.example.Controller.AuthController;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Earning {

    // Kept original page background + Luxury Organic Light Gold & Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String BG = "#F3F7F1";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String GREEN = "#0d6e4c";
    private static final String MINT = "#E5F3E8";
    private static final String TEXT = "#1c3326";
    private static final String MUTED = "#55685d";

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private Label revenueValue;
    private Label expenseValue;
    private Label profitValue;
    private Label ordersValue;
    private Label profitChange;
    private Label syncStatusLabel;

    private LineChart<String, Number> revenueChart;
    private BarChart<String, Number> comparisonChart;
    private PieChart expenseChart;

    private ComboBox<String> periodBox;
    private VBox transactionList;

    private double remoteEarningsSum = 0.0;
    private int remoteEarningsCount = 0;
    private final List<EarningEntry> remoteEntries = new ArrayList<>();

    public Parent getContent() {

        BorderPane root = new BorderPane();
        root.setStyle(
                "-fx-background-color: " + BG + ";" +
                "-fx-font-family: " + FONT_FAMILY + ";"
        );

        VBox page = new VBox(22);
        page.setPadding(new Insets(26, 30, 34, 30));
        page.setMaxWidth(1320);
        page.setStyle("-fx-background-color: transparent; -fx-font-family: " + FONT_FAMILY + ";");

        // ================= 1. PREMIUM HEADER =================

        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(24, 28, 24, 28));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #104d37, #197a57, #279c71);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 20;"
        );
        header.setEffect(softGoldShadow());

        VBox heading = new VBox(7);

        Label eyebrow = new Label("✦  MY DAIRY FARM  •  FARMER PORTAL");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: rgba(246, 228, 188, 0.22);" +
                "-fx-text-fill: #f9eccd;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("Earnings & Finance");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 31px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label subtitle = new Label("Track your sales, customer payments, and dairy business performance.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #dff3e8;");
        subtitle.setWrapText(true);

        syncStatusLabel = new Label("●  Syncing earnings from Firestore...");
        syncStatusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #f9eccd;");

        heading.getChildren().addAll(eyebrow, title, subtitle, syncStatusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻  Sync Earnings");
        String refBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #fff8e6, #f4e2b6);" +
                "-fx-text-fill: " + FOREST_DARK + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 18;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String refHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f9eccd, #e7c986);" +
                "-fx-text-fill: #0b2b1e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 18;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        refreshBtn.setStyle(refBase);
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle(refHover));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle(refBase));
        refreshBtn.setOnAction(e -> syncEarningsFromFirestore());

        VBox dateBox = new VBox(4);
        dateBox.setAlignment(Pos.CENTER_RIGHT);
        dateBox.setPadding(new Insets(10, 16, 10, 16));
        dateBox.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.14);" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: rgba(249, 236, 205, 0.5);" +
                "-fx-border-radius: 14;"
        );

        Label dateCaption = new Label("TODAY");
        dateCaption.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #f9eccd;");

        Label today = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        today.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        dateBox.getChildren().addAll(dateCaption, today);
        header.getChildren().addAll(heading, headerSpacer, refreshBtn, dateBox);

        // ================= 2. FILTER BAR =================

        HBox filterBar = new HBox(14);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(16, 22, 16, 22));
        filterBar.setStyle(cardStyle("linear-gradient(to right, #ffffff, #f3faf6, #fbf5e6)"));
        filterBar.setEffect(softShadow());

        VBox filterText = new VBox(3);
        Label filterTitle = headingLabel("Financial Overview");
        Label filterSubtitle = mutedLabel("Includes live paid customer orders from Firestore.");
        filterSubtitle.setWrapText(true);
        filterText.getChildren().addAll(filterTitle, filterSubtitle);

        Region filterSpacer = new Region();
        HBox.setHgrow(filterSpacer, Priority.ALWAYS);

        periodBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Last 7 Days",
                        "Last 30 Days",
                        "Last 6 Months",
                        "This Year"
                )
        );
        periodBox.setValue("Last 6 Months");
        periodBox.setPrefWidth(185);
        styleControl(periodBox);

        filterBar.getChildren().addAll(filterText, filterSpacer, periodBox);

        // ================= 3. COLORFUL SUMMARY CARDS =================

        HBox cards = new HBox(18);

        revenueValue = new Label("₹2,48,500");
        expenseValue = new Label("₹1,12,000");
        profitValue = new Label("₹1,36,500");
        ordersValue = new Label("186");
        profitChange = new Label("+12.8%");

        cards.getChildren().addAll(
                summaryCard("TOTAL REVENUE", "₹", revenueValue, "Paid customer sales",
                        "linear-gradient(to bottom right, #e1f7ec, #c5ebd9)", "#0b6b45", "#ffffff"),
                summaryCard("TOTAL EXPENSES", "↘", expenseValue, "Production & operating costs",
                        "linear-gradient(to bottom right, #ffece5, #fbd3c4)", "#b84423", "#ffffff"),
                summaryCard("NET PROFIT", "↗", profitValue, "Revenue minus expenses",
                        "linear-gradient(to bottom right, #fff4d6, #f9e0a2)", "#9c6309", "#ffffff"),
                summaryCard("ORDERS SOLD", "▤", ordersValue, "Orders in selected period",
                        "linear-gradient(to bottom right, #e6f1ff, #c9e0fd)", "#18599e", "#ffffff")
        );

        // ================= 4. CHARTS =================

        CategoryAxis revenueXAxis = new CategoryAxis();
        revenueXAxis.setLabel("Month");
        NumberAxis revenueYAxis = new NumberAxis();
        revenueYAxis.setLabel("Amount (₹)");
        revenueYAxis.setForceZeroInRange(true);

        revenueChart = new LineChart<>(revenueXAxis, revenueYAxis);
        revenueChart.setTitle("Revenue vs Expenses");
        revenueChart.setAnimated(false);
        revenueChart.setCreateSymbols(true);
        revenueChart.setLegendVisible(true);
        revenueChart.setMinHeight(330);
        revenueChart.setPrefHeight(330);
        revenueChart.setStyle(chartStyle());

        VBox lineCard = new VBox(12);
        lineCard.setPadding(new Insets(22, 24, 22, 24));
        styleCard(lineCard, "linear-gradient(to bottom right, #ffffff, #f2fbf6)");
        lineCard.setEffect(softShadow());

        HBox lineHeading = new HBox(10);
        lineHeading.setAlignment(Pos.CENTER_LEFT);
        VBox lineTitleBox = new VBox(3, headingLabel("Revenue Analytics"), mutedLabel("Monthly sales and business costs"));
        Region lineSpacer = new Region();
        HBox.setHgrow(lineSpacer, Priority.ALWAYS);
        lineHeading.getChildren().addAll(lineTitleBox, lineSpacer, softBadge("FINANCIAL TREND", "#d5f2e3", "#0b6b45"));
        lineCard.getChildren().addAll(lineHeading, revenueChart);

        expenseChart = new PieChart();
        expenseChart.setTitle("Expense Breakdown");
        expenseChart.setLegendVisible(true);
        expenseChart.setLabelsVisible(true);
        expenseChart.setMinHeight(330);
        expenseChart.setPrefHeight(330);
        expenseChart.setStyle(chartStyle());

        VBox expenseCard = new VBox(12);
        expenseCard.setPadding(new Insets(22, 24, 22, 24));
        styleCard(expenseCard, "linear-gradient(to bottom right, #ffffff, #fdf7e8)");
        expenseCard.setEffect(softShadow());
        expenseCard.setPrefWidth(420);
        expenseCard.getChildren().addAll(
                headingLabel("Where Money Goes"),
                mutedLabel("Illustrative expense distribution."),
                expenseChart
        );

        HBox analyticsRow = new HBox(20);
        HBox.setHgrow(lineCard, Priority.ALWAYS);
        analyticsRow.getChildren().addAll(lineCard, expenseCard);

        // Compact, Sleek Monthly Profit Bar Chart (Not overly tall or chunky)
        CategoryAxis comparisonXAxis = new CategoryAxis();
        comparisonXAxis.setLabel("Period");
        NumberAxis comparisonYAxis = new NumberAxis();
        comparisonYAxis.setLabel("Profit (₹)");
        comparisonYAxis.setForceZeroInRange(true);

        comparisonChart = new BarChart<>(comparisonXAxis, comparisonYAxis);
        comparisonChart.setTitle("Monthly Profit Comparison");
        comparisonChart.setAnimated(false);
        comparisonChart.setLegendVisible(false);
        comparisonChart.setCategoryGap(38);
        comparisonChart.setBarGap(6);
        comparisonChart.setMinHeight(235);
        comparisonChart.setPrefHeight(245);
        comparisonChart.setMaxHeight(255);
        comparisonChart.setStyle(chartStyle());

        VBox barCard = new VBox(10);
        barCard.setPadding(new Insets(20, 24, 20, 24));
        styleCard(barCard, "linear-gradient(to bottom right, #ffffff, #f2f7fd)");
        barCard.setEffect(softShadow());

        HBox barTop = new HBox(12);
        barTop.setAlignment(Pos.CENTER_LEFT);
        VBox barTitleBox = new VBox(2,
                headingLabel("Monthly Profit"),
                mutedLabel("Compact profit view across the selected period.")
        );
        Region barSpacer = new Region();
        HBox.setHgrow(barSpacer, Priority.ALWAYS);
        Label growthChip = softBadge("GROWTH  " + profitChange.getText(), "#fae8be", "#8a560b");
        barTop.getChildren().addAll(barTitleBox, barSpacer, growthChip);
        barCard.getChildren().addAll(barTop, comparisonChart);

        // ================= 5. COLORFUL TRANSACTION STRIPS =================

        VBox transactionsCard = new VBox(14);
        transactionsCard.setPadding(new Insets(24, 26, 26, 26));
        styleCard(transactionsCard, "linear-gradient(to bottom right, #ffffff, #f7fbf8, #fbf6ea)");
        transactionsCard.setEffect(softGoldShadow());

        HBox transactionHeading = new HBox(12);
        transactionHeading.setAlignment(Pos.CENTER_LEFT);
        VBox transactionTitleBox = new VBox(3,
                headingLabel("Recent Transactions"),
                mutedLabel("Live customer payments + recorded dairy expenses")
        );
        Region transactionSpacer = new Region();
        HBox.setHgrow(transactionSpacer, Priority.ALWAYS);
        transactionHeading.getChildren().addAll(
                transactionTitleBox,
                transactionSpacer,
                softBadge("LIVE + RECENT", "#d5f2e3", "#0b6b45")
        );

        GridPane tableHeader = new GridPane();
        tableHeader.setHgap(12);
        tableHeader.setPadding(new Insets(12, 18, 12, 18));
        tableHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #103b2a, #19573f);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        ColumnConstraints tc1 = new ColumnConstraints(); tc1.setPercentWidth(38);
        ColumnConstraints tc2 = new ColumnConstraints(); tc2.setPercentWidth(22);
        ColumnConstraints tc3 = new ColumnConstraints(); tc3.setPercentWidth(20);
        ColumnConstraints tc4 = new ColumnConstraints(); tc4.setPercentWidth(20);
        tableHeader.getColumnConstraints().addAll(tc1, tc2, tc3, tc4);

        tableHeader.add(headerTableLabel("DESCRIPTION"), 0, 0);
        tableHeader.add(headerTableLabel("DATE"), 1, 0);
        tableHeader.add(headerTableLabel("STATUS"), 2, 0);
        tableHeader.add(headerTableLabel("AMOUNT"), 3, 0);

        transactionList = new VBox(10);
        renderTransactions();

        transactionsCard.getChildren().addAll(transactionHeading, tableHeader, transactionList);

        // ================= 6. INSIGHT & FOOTER =================

        HBox insight = new HBox(16);
        insight.setAlignment(Pos.CENTER_LEFT);
        insight.setPadding(new Insets(20, 24, 20, 24));
        insight.setStyle(
                "-fx-background-color: linear-gradient(to right, #f9e8be, #fff8e6);" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 16;" +
                "-fx-background-radius: 16;"
        );
        insight.setEffect(softShadow());

        Label insightIcon = new Label("✦");
        insightIcon.setAlignment(Pos.CENTER);
        insightIcon.setPrefSize(46, 46);
        insightIcon.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #8f5c0d;" +
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 13;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 13;"
        );

        Label insightTitle = new Label("Smart Business Insight");
        insightTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #6e4809;");

        Label insightBody = new Label("Every payment completed by a customer in Payments updates Firestore earnings and reflects here.");
        insightBody.setWrapText(true);
        insightBody.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #7a5414;");

        VBox insightText = new VBox(4, insightTitle, insightBody);
        insight.getChildren().addAll(insightIcon, insightText);

        Label footer = new Label("MY DAIRY FARM  •  Earnings Dashboard  ");
        footer.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");
        footer.setMaxWidth(Double.MAX_VALUE);
        footer.setAlignment(Pos.CENTER);

        page.getChildren().addAll(header, filterBar, cards, analyticsRow, barCard, transactionsCard, insight, footer);

        periodBox.setOnAction(e -> updateCharts());
        updateCharts();
        syncEarningsFromFirestore();

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle(
                "-fx-background: " + BG + ";" +
                "-fx-background-color: " + BG + ";" +
                "-fx-border-color: transparent;"
        );

        root.setCenter(scroll);
        return root;
    }

    private void syncEarningsFromFirestore() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing earnings from Firestore...");
        }

        Task<List<EarningEntry>> task = new Task<>() {
            @Override
            protected List<EarningEntry> call() throws Exception {
                HttpRequest.Builder builder = HttpRequest.newBuilder()
                        .uri(URI.create(FIRESTORE_BASE + "/earnings?pageSize=200&key=" + API_KEY))
                        .timeout(Duration.ofSeconds(20))
                        .GET();

                String token = AuthController.Session.getIdToken();
                if (token != null && !token.isBlank()) {
                    builder.header("Authorization", "Bearer " + token);
                }

                HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                    throw new RuntimeException("HTTP " + resp.statusCode());
                }

                JSONObject root = new JSONObject(resp.body());
                JSONArray docs = root.optJSONArray("documents");
                List<EarningEntry> list = new ArrayList<>();
                if (docs == null) return list;

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject f = doc.optJSONObject("fields");
                    if (f == null) continue;

                    String docName = doc.optString("name", "");
                    String docId = docName.contains("/")
                            ? docName.substring(docName.lastIndexOf('/') + 1)
                            : "ERN-" + (i + 1);

                    String orderId = str(f, "orderId", docId);
                    String status = str(f, "status", "Paid");
                    String date = str(f, "date", LocalDate.now().toString());
                    double amount = num(f, "amount");

                    list.add(new EarningEntry(
                            "Customer Order " + orderId,
                            "Paid via Customer Payments",
                            date,
                            status,
                            amount
                    ));
                }
                return list;
            }
        };

        task.setOnSucceeded(e -> {
            List<EarningEntry> loaded = task.getValue();
            remoteEntries.clear();
            remoteEarningsSum = 0.0;
            remoteEarningsCount = 0;

            if (loaded != null) {
                for (EarningEntry entry : loaded) {
                    if (!"Cancelled".equalsIgnoreCase(entry.status)) {
                        remoteEntries.add(entry);
                        remoteEarningsSum += entry.amount;
                        remoteEarningsCount++;
                    }
                }
            }

            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Synced " + remoteEarningsCount
                        + " paid orders (+₹" + formatMoney(remoteEarningsSum) + ")");
            }

            renderTransactions();
            updateCharts();
        });

        task.setOnFailed(e -> {
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Offline • Showing baseline figures.");
            }
            renderTransactions();
            updateCharts();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void renderTransactions() {
        if (transactionList == null) return;
        transactionList.getChildren().clear();

        int idx = 0;
        for (EarningEntry entry : remoteEntries) {
            transactionList.getChildren().add(transactionStrip(
                    entry.title,
                    entry.detail,
                    entry.date,
                    entry.status,
                    "+₹" + formatMoney(entry.amount),
                    true,
                    idx++
            ));
        }

        transactionList.getChildren().addAll(
                transactionStrip("Fresh Milk Sale", "Customer Order", "24 Oct 2026", "Received", "+₹2,400", true, idx++),
                transactionStrip("Paneer Production", "Manufacturing Cost", "23 Oct 2026", "Recorded", "-₹850", false, idx++),
                transactionStrip("Ghee Sale", "Customer Order", "22 Oct 2026", "Paid", "+₹3,600", true, idx++),
                transactionStrip("Packaging Supplies", "Operating Expense", "21 Oct 2026", "Recorded", "-₹620", false, idx++),
                transactionStrip("Curd Sale", "Customer Order", "20 Oct 2026", "Received", "+₹1,450", true, idx)
        );
    }

    private static String str(JSONObject f, String key, String def) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return def;
        String val = o.optString("stringValue", "");
        return val.isBlank() ? def : val;
    }

    private static double num(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return 0.0;
        if (o.has("doubleValue")) return o.optDouble("doubleValue", 0.0);
        if (o.has("integerValue")) return o.optLong("integerValue", 0L);
        return 0.0;
    }

    private String formatMoney(double val) {
        return (val == (long) val) ? String.format("%,d", (long) val) : String.format("%,.2f", val);
    }

    private VBox summaryCard(String heading, String symbol, Label value, String description,
                             String gradientBg, String accentColor, String iconBg) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setMinWidth(180);
        card.setPrefWidth(290);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        String base =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 18;" +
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

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(symbol);
        icon.setMinSize(42, 42);
        icon.setAlignment(Pos.CENTER);
        icon.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label category = new Label(heading);
        category.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        category.setWrapText(true);

        top.getChildren().addAll(icon, spacer, category);

        value.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        value.setWrapText(true);

        Label desc = new Label(description);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");

        card.getChildren().addAll(top, value, desc);
        return card;
    }

    private void updateCharts() {
        String selected = periodBox.getValue();

        String[] months;
        double[] revenue;
        double[] expenses;
        double[] orders;

        double baseRevenue;
        double baseExpense;
        int baseOrders;

        if ("Last 7 Days".equals(selected)) {
            months = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            revenue = new double[]{4200, 5100, 3900, 6400, 5800, 7200, 6100};
            expenses = new double[]{2100, 2700, 1800, 3100, 2600, 3300, 2900};
            orders = new double[]{12, 15, 10, 18, 16, 22, 19};
            baseRevenue = 38700; baseExpense = 18500; baseOrders = 112;
        } else if ("Last 30 Days".equals(selected)) {
            months = new String[]{"Week 1", "Week 2", "Week 3", "Week 4"};
            revenue = new double[]{28500, 32400, 29700, 36900};
            expenses = new double[]{13500, 14800, 13200, 15900};
            orders = new double[]{85, 92, 88, 104};
            baseRevenue = 127500; baseExpense = 57400; baseOrders = 369;
        } else if ("This Year".equals(selected)) {
            months = new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
            revenue = new double[]{32000, 35000, 38000, 36000, 41000, 43000, 45000, 47000, 44000, 49500, 52000, 56000};
            expenses = new double[]{15000, 16500, 17000, 16000, 18500, 19000, 20000, 21000, 19800, 22000, 23500, 25000};
            orders = new double[]{90, 95, 105, 98, 110, 118, 120, 126, 119, 135, 142, 150};
            baseRevenue = 513500; baseExpense = 233800; baseOrders = 1408;
        } else {
            months = new String[]{"May", "Jun", "Jul", "Aug", "Sep", "Oct"};
            revenue = new double[]{32000, 36500, 39000, 41500, 44000, 45500};
            expenses = new double[]{15000, 16500, 17000, 19000, 20500, 21000};
            orders = new double[]{95, 108, 116, 125, 137, 145};
            baseRevenue = 248500; baseExpense = 112000; baseOrders = 186;
        }

        double totalRev = baseRevenue + remoteEarningsSum;
        double totalProfit = totalRev - baseExpense;
        int totalOrders = baseOrders + remoteEarningsCount;

        revenueValue.setText("₹" + formatMoney(totalRev));
        expenseValue.setText("₹" + formatMoney(baseExpense));
        profitValue.setText("₹" + formatMoney(totalProfit));
        ordersValue.setText(String.format("%,d", totalOrders));
        profitChange.setText("+12.8%");

        revenueChart.getData().clear();
        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Revenue");
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Expenses");

        for (int i = 0; i < months.length; i++) {
            double monthRev = revenue[i] + (i == months.length - 1 ? remoteEarningsSum : 0);
            revenueSeries.getData().add(new XYChart.Data<>(months[i], monthRev));
            expenseSeries.getData().add(new XYChart.Data<>(months[i], expenses[i]));
        }
        revenueChart.getData().addAll(revenueSeries, expenseSeries);

        comparisonChart.getData().clear();
        XYChart.Series<String, Number> profitSeries = new XYChart.Series<>();
        profitSeries.setName("Net Profit");
        String[] barColors = {"#0e7a52", "#1b64b0", "#c47d12", "#6d2eb0", "#0d7d77", "#b84423"};

        for (int i = 0; i < months.length; i++) {
            double monthRev = revenue[i] + (i == months.length - 1 ? remoteEarningsSum : 0);
            XYChart.Data<String, Number> d = new XYChart.Data<>(months[i], monthRev - expenses[i]);
            profitSeries.getData().add(d);
        }
        comparisonChart.getData().add(profitSeries);

        // Apply premium colorful fills to bars after layout pass
        Platform.runLater(() -> {
            for (int i = 0; i < profitSeries.getData().size(); i++) {
                Node bar = profitSeries.getData().get(i).getNode();
                if (bar != null) {
                    String color = barColors[i % barColors.length];
                    bar.setStyle(
                            "-fx-bar-fill: " + color + ";" +
                            "-fx-background-radius: 8 8 0 0;"
                    );
                }
            }
            applyChartPalette();
        });

        PieChart.Data d1 = new PieChart.Data("Milk & Raw Materials", 40);
        PieChart.Data d2 = new PieChart.Data("Packaging", 18);
        PieChart.Data d3 = new PieChart.Data("Transport", 16);
        PieChart.Data d4 = new PieChart.Data("Labour", 14);
        PieChart.Data d5 = new PieChart.Data("Other", 12);

        expenseChart.setData(FXCollections.observableArrayList(d1, d2, d3, d4, d5));

        String[] pieColors = {"#0e7a52", "#d98218", "#1b64b0", "#6d2eb0", "#c24b3a"};
        Platform.runLater(() -> {
            for (int i = 0; i < expenseChart.getData().size(); i++) {
                Node slice = expenseChart.getData().get(i).getNode();
                if (slice != null) {
                    slice.setStyle("-fx-pie-color: " + pieColors[i % pieColors.length] + ";");
                }
            }
        });
    }

    private void applyChartPalette() {
        Node lineRev = revenueChart.lookup(".default-color0.chart-series-line");
        if (lineRev != null) {
            lineRev.setStyle("-fx-stroke: #0e7a52; -fx-stroke-width: 3px;");
        }
        Node lineExp = revenueChart.lookup(".default-color1.chart-series-line");
        if (lineExp != null) {
            lineExp.setStyle("-fx-stroke: #d98218; -fx-stroke-width: 3px;");
        }
    }

    // ===== COLORFUL HORIZONTAL TRANSACTION STRIPS =====
    private HBox transactionStrip(String name, String detail, String date, String status,
                                    String amount, boolean income, int index) {
        String[][] incomeThemes = {
                {"linear-gradient(to right, #e3f7ec, #f3fbf7)", "#0b6b45", "#c8f0da"},
                {"linear-gradient(to right, #e6f2ff, #f5f9ff)", "#175ba3", "#d0e6fd"},
                {"linear-gradient(to right, #e7faf8, #f4fcfb)", "#0c756e", "#ccf2ef"}
        };
        String[][] expenseThemes = {
                {"linear-gradient(to right, #fff1e8, #fff9f5)", "#b84423", "#fad6c5"},
                {"linear-gradient(to right, #fff5dc, #fffcf2)", "#9c6309", "#f8e2ae"}
        };

        String[] theme = income
                ? incomeThemes[index % incomeThemes.length]
                : expenseThemes[index % expenseThemes.length];

        GridPane row = new GridPane();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setHgap(12);
        HBox.setHgrow(row, Priority.ALWAYS);

        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(38);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(22);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setPercentWidth(20);
        ColumnConstraints c4 = new ColumnConstraints(); c4.setPercentWidth(20);
        row.getColumnConstraints().addAll(c1, c2, c3, c4);

        VBox description = new VBox(2);
        Label title = new Label(name);
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label sub = new Label(detail);
        sub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");
        description.getChildren().addAll(title, sub);

        Label dateLabel = new Label("📅 " + date);
        dateLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        boolean isPaid = "Paid".equalsIgnoreCase(status) || "Received".equalsIgnoreCase(status);
        Label statusLabel = new Label(isPaid ? "✓  " + status : "●  " + status);
        statusLabel.setPadding(new Insets(5, 12, 5, 12));
        statusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;" +
                "-fx-background-color: " + (income ? theme[1] : "#c24b3a") + ";" +
                "-fx-background-radius: 20;"
        );

        Label amountLabel = new Label(amount);
        amountLabel.setPadding(new Insets(5, 12, 5, 12));
        amountLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + theme[1] + ";" +
                "-fx-background-color: " + theme[2] + ";" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 10;"
        );

        row.add(description, 0, 0);
        row.add(dateLabel, 1, 0);
        row.add(statusLabel, 2, 0);
        row.add(amountLabel, 3, 0);

        HBox strip = new HBox(row);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setPadding(new Insets(13, 18, 13, 18));

        String base =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 14;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: linear-gradient(to right, #fdf4df, #fffaf0);" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.9;" +
                "-fx-border-radius: 14;" +
                "-fx-cursor: hand;";

        strip.setStyle(base);
        strip.setOnMouseEntered(e -> strip.setStyle(hover));
        strip.setOnMouseExited(e -> strip.setStyle(base));
        return strip;
    }

    private String cardStyle(String bg) {
        return "-fx-background-color: " + bg + ";" +
               "-fx-background-radius: 20;" +
               "-fx-border-color: " + LIGHT_GOLD + ";" +
               "-fx-border-width: 1.6;" +
               "-fx-border-radius: 20;";
    }

    private void styleCard(VBox card) {
        card.setStyle(cardStyle("#ffffff"));
    }

    private void styleCard(VBox card, String bg) {
        card.setStyle(cardStyle(bg));
    }

    private Label headingLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");
        return l;
    }

    private Label mutedLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");
        return l;
    }

    private Label headerTableLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #f9eccd; -fx-letter-spacing: 0.6px;");
        return l;
    }

    private Label softBadge(String text, String background, String foreground) {
        Label l = new Label(text);
        l.setPadding(new Insets(7, 13, 7, 13));
        l.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + foreground + ";" +
                "-fx-background-color: " + background + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );
        return l;
    }

    private void styleControl(Node node) {
        node.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fffdf9;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;" +
                "-fx-padding: 6 10;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;"
        );
    }

    private String chartStyle() {
        return "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: transparent; -fx-legend-visible: true; -fx-padding: 6;";
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(16, 56, 40, 0.10));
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

    private record EarningEntry(String title, String detail, String date, String status, double amount) { }
}