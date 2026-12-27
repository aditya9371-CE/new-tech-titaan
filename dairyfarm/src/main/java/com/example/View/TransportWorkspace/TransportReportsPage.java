package com.example.View.TransportWorkspace;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class TransportReportsPage {

    private VBox tabContainer;
    private Button selectedTab;

    public ScrollPane getContent() {
        
        Label title = new Label("Transport Planning & Reports");
        title.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #114e3e;");

        Label subTitle = new Label("Plan routes, check vehicle utilization, and review estimated vs. actual expenses.");
        subTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #5f7067;");

        VBox titleBox = new VBox(4, title, subTitle);

        Region headSpacer = new Region();
        HBox.setHgrow(headSpacer, Priority.ALWAYS);

        Button exportBtn = new Button("Export Date-wise Report");
        exportBtn.setPadding(new Insets(9, 16, 9, 16));
        exportBtn.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        exportBtn.setOnAction(e -> System.out.println("Export report clicked (UI only)"));

        HBox headerRow = new HBox(12, titleBox, headSpacer, exportBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        
        HBox kpiRow = new HBox(
                16,
                createKpiCard("Total Distance", "185 km", "#e3edeb"),
                createKpiCard("Milk Transported", "670 L", "#ebf9f5"),
                createKpiCard("Completed Trips", "12", "#daf3ec"),
                createKpiCard("Actual Expenses", "₹3,420", "#e3edeb"));

        // Tab buttons
        Button routeTab = createTabButton("Route Planning");
        Button vehiclesTab = createTabButton("Vehicles");
        Button expensesTab = createTabButton("Transport Expenses");

        HBox tabBar = new HBox(10, routeTab, vehiclesTab, expensesTab);
        tabBar.setPadding(new Insets(8));
        tabBar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        tabContainer = new VBox();

        routeTab.setOnAction(e -> {
            selectTab(routeTab);
            tabContainer.getChildren().setAll(createRoutePlanningTab());
        });

        vehiclesTab.setOnAction(e -> {
            selectTab(vehiclesTab);
            tabContainer.getChildren().setAll(createVehiclesTab());
        });

        expensesTab.setOnAction(e -> {
            selectTab(expensesTab);
            tabContainer.getChildren().setAll(createExpensesTab());
        });

        // Route Planning 
        selectTab(routeTab);
        tabContainer.getChildren().add(createRoutePlanningTab());

        VBox content = new VBox(20, headerRow, kpiRow, tabBar, tabContainer);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f8faf6;");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");
        return scrollPane;
    }

    //  Route Planning
    private HBox createRoutePlanningTab() {
        Text routeTitle = new Text("Today's Planned Route");
        routeTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #064E3B;");

        VBox timelineCard = new VBox(
                10,
                routeTitle,
                routeStep("06:00 AM", "Start — Rampur Village (Collect 200 L)"),
                routeStep("07:15 AM", "Bhavani Collection Point (Collect 150 L)"),
                routeStep("08:05 AM", "City Collection Center (Weigh & Unload)"),
                routeStep("09:30 AM", "Kothrud & Baner City Deliveries (18 orders)"),
                routeStep("12:30 PM", "Return to Depot"));
        timelineCard.setPadding(new Insets(20));
        timelineCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        HBox.setHgrow(timelineCard, Priority.ALWAYS);

        Text summaryTitle = new Text("Trip Summary");
        summaryTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #064E3B;");

        Label note = new Label("Live GPS tracking is not integrated in v2.0. Times are updated manually.");
        note.setWrapText(true);
        note.setStyle(
                "-fx-background-color: #fff8e1;" +
                "-fx-border-color: #f4c542;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10;" +
                "-fx-font-size: 11.5px;" +
                "-fx-text-fill: #7a5900;");

        VBox summaryCard = new VBox(
                12,
                summaryTitle,
                summaryItem("Estimated Fuel Cost", "₹3,200"),
                summaryItem("Actual Cost (So Far)", "₹3,420"),
                summaryItem("Delayed Stops", "1 Stop (Wakad)"),
                note);
        summaryCard.setPadding(new Insets(20));
        summaryCard.setPrefWidth(320);
        summaryCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        return new HBox(18, timelineCard, summaryCard);
    }

    private HBox routeStep(String time, String detail) {
        Label timeLbl = new Label(time);
        timeLbl.setPrefWidth(82);
        timeLbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        Label detailLbl = new Label(detail);
        detailLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #334139;");

        HBox row = new HBox(10, timeLbl, detailLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");
        return row;
    }

    private VBox summaryItem(String label, String value) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

        Label val = new Label(value);
        val.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        VBox box = new VBox(2, lbl, val);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");
        return box;
    }

    //  Vehicles 
    private VBox createVehiclesTab() {
        Text title = new Text("Available Transport Resources");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #064E3B;");

        VBox card = new VBox(
                10,
                title,
                vehicleRow("MH-12-AB-1234", "Can Carrier (400 L)", "Bhavani → Kheda", 0.75, "On Trip"),
                vehicleRow("MH-12-CD-5678", "Insulated Tank (600 L)", "Chandpur Loop", 0.84, "Available"),
                vehicleRow("Reefer Van #2", "Chilled Van (2-4°C)", "City Product Run", 0.91, "Scheduled"),
                vehicleRow("Van #1", "City Distribution", "Kothrud / Wakad", 0.58, "Available"));

        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return card;
    }

    private HBox vehicleRow(String name, String type, String route, double utilization, String status) {
        Label nameLbl = new Label(name);
        nameLbl.setPrefWidth(150);
        nameLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        Label typeLbl = new Label(type);
        typeLbl.setPrefWidth(175);
        typeLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #334139;");

        Label routeLbl = new Label(route);
        routeLbl.setPrefWidth(160);
        routeLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #5f7067;");

        ProgressBar bar = new ProgressBar(utilization);
        bar.setPrefWidth(150);
        bar.setStyle("-fx-accent: #114e3e;");

        Label pctLbl = new Label((int) (utilization * 100) + "%");
        pctLbl.setPrefWidth(45);
        pctLbl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1c2b24;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        String bg = status.equals("Available") ? "#dcfce7" : (status.equals("On Trip") ? "#e0e7ff" : "#e0f2fe");
        String fg = status.equals("Available") ? "#166534" : (status.equals("On Trip") ? "#3730a3" : "#075985");
        Label badge = new Label(status);
        badge.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999px;");

        HBox row = new HBox(12, nameLbl, typeLbl, routeLbl, bar, pctLbl, sp, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12));
        row.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        return row;
    }

    //  Expenses
    private VBox createExpensesTab() {
        Text title = new Text("Estimated vs. Actual Expenses (₹)");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #064E3B;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Day");

        NumberAxis yAxis = new NumberAxis(0, 1600, 400);
        yAxis.setLabel("Amount (₹)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setPrefHeight(330);

        XYChart.Series<String, Number> estimated = new XYChart.Series<>();
        estimated.setName("Estimated");
        estimated.getData().add(new XYChart.Data<>("Mon", 1100));
        estimated.getData().add(new XYChart.Data<>("Tue", 1200));
        estimated.getData().add(new XYChart.Data<>("Wed", 1150));
        estimated.getData().add(new XYChart.Data<>("Thu", 1300));
        estimated.getData().add(new XYChart.Data<>("Fri", 1230));

        XYChart.Series<String, Number> actual = new XYChart.Series<>();
        actual.setName("Actual");
        actual.getData().add(new XYChart.Data<>("Mon", 1050));
        actual.getData().add(new XYChart.Data<>("Tue", 1320));
        actual.getData().add(new XYChart.Data<>("Wed", 1120));
        actual.getData().add(new XYChart.Data<>("Thu", 1410));
        actual.getData().add(new XYChart.Data<>("Fri", 1290));

        chart.getData().addAll(estimated, actual);

        VBox card = new VBox(12, title, chart);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return card;
    }

    //Helpers
    private VBox createKpiCard(String label, String value, String bgColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle("-fx-font-size: 13px; -fx-fill: #3f5248;");

        Text tValue = new Text(value);
        tValue.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-fill: #114e3e;");

        VBox card = new VBox(5, tLabel, tValue);
        card.setPadding(new Insets(16));
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: #B7E4D2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private Button createTabButton(String text) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(8, 16, 8, 16));
        btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #3f5248;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        return btn;
    }

    private void selectTab(Button btn) {
        if (selectedTab != null) {
            selectedTab.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #3f5248;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-cursor: hand;");
        }
        selectedTab = btn;
        selectedTab.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
    }
}