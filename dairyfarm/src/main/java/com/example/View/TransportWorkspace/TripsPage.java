package com.example.View.TransportWorkspace;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class TripsPage {

    public ScrollPane getContent() {
       
        Label title = new Label("Milk Transport & Batch Management");
        title.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #114e3e;");

        Label subTitle = new Label("Track trips, preserve source-batch links, and log destination quantities.");
        subTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #5f7067;");

        VBox titleBox = new VBox(4, title, subTitle);

        // Search & filter bar 
        TextField searchField = new TextField();
        searchField.setPromptText("Search trip ID, batch ID or vehicle...");
        searchField.setPrefWidth(290);
        searchField.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 8 12 8 12;" +
                "-fx-font-size: 13px;");

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("All Status", "In Transit", "Received (Variance)", "Completed");
        statusBox.setValue("All Status");
        statusBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newTripBtn = new Button("+ Create Trip");
        newTripBtn.setPadding(new Insets(9, 16, 9, 16));
        newTripBtn.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");

        HBox filterBar = new HBox(12, searchField, statusBox, spacer, newTripBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(14));
        filterBar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        // Trip 1
        VBox trip1 = createTripCard(
                "TRIP-108",
                "CB-108-A",
                "Chandpur → Rampur → City Collection Center",
                "MH-12-CD-5678 (Insulated Tank 600L)",
                "06:30 AM",
                "08:05 AM",
                "Received (Variance)",
                new String[][] {
                    {"MB-401", "Laxman Yadav • Buffalo", "Req: 300 L  |  Col: 298.0 L  |  Pass (Fat 6.5%)"},
                    {"MB-402", "Anita Sharma • Cow", "Req: 180 L  |  Col: 180.0 L  |  Pass (Fat 4.2%)"}
                },
                "478.0 L",
                "478.0 L",
                "476.5 L",
                "-1.5 L",
                "Audit Note: 1.5 L transfer foam loss logged at hub weighbridge (original quantities preserved).",
                "Est: ₹850  |  Actual: ₹910",
                false);

        
        VBox trip2 = createTripCard(
                "TRIP-109",
                "CB-109-M",
                "Bhavani → Kheda → City Hub (Kothrud)",
                "MH-12-AB-1234 (Can Carrier 400L)",
                "08:40 AM",
                "Pending",
                "In Transit",
                new String[][] {
                    {"MB-403", "Sita Devi • Buffalo", "Req: 150 L  |  Col: 150.0 L  |  Check at Hub"}
                },
                "150.0 L",
                "150.0 L",
                "Pending",
                "—",
                null,
                "Est: ₹620  |  Actual: Not logged",
                true);

        VBox content = new VBox(20, titleBox, filterBar, trip1, trip2);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f8faf6;");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");
        return scrollPane;
    }

    private VBox createTripCard(
            String tripId,
            String combinedBatch,
            String route,
            String vehicle,
            String departed,
            String arrived,
            String status,
            String[][] sourceBatches,
            String collectedQty,
            String dispatchedQty,
            String receivedQty,
            String discrepancy,
            String auditNote,
            String expenseText,
            boolean showRecordBtn) {

       
        Label idLbl = new Label(tripId);
        idLbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        Label batchPill = new Label("Combined Batch: " + combinedBatch);
        batchPill.setStyle(
                "-fx-background-color: #e3edeb;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999px;");

        Label statusBadge = makeStatusBadge(status);

        Region headSpacer = new Region();
        HBox.setHgrow(headSpacer, Priority.ALWAYS);

        Label timeLbl = new Label("Departed: " + departed + "  |  Arrived: " + arrived);
        timeLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

        HBox headerRow = new HBox(10, idLbl, batchPill, statusBadge, headSpacer, timeLbl);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label routeLbl = new Label(route + "  •  " + vehicle);
        routeLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #3f5248;");

        
        Text lineageTitle = new Text("Source-Batch Lineage (Preserved when Combined)");
        lineageTitle.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-fill: #064E3B;");

        VBox sourceList = new VBox(8);
        for (String[] b : sourceBatches) {
            sourceList.getChildren().add(createSourceBatchRow(b[0], b[1], b[2]));
        }
        HBox.setHgrow(sourceList, Priority.ALWAYS);

        Label arrow = new Label("→");
        arrow.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #37a987;");

        VBox tankBox = new VBox(
                4,
                new Label("Bulk Load: " + combinedBatch),
                new Label("Total: " + collectedQty),
                new Label(sourceBatches.length + " source IDs linked"));
        tankBox.setAlignment(Pos.CENTER);
        tankBox.setPadding(new Insets(14));
        tankBox.setPrefWidth(200);
        tankBox.setStyle(
                "-fx-background-color: #daf3ec;" +
                "-fx-border-color: #37a987;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-style: dashed;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");

        HBox lineageRow = new HBox(14, sourceList, arrow, tankBox);
        lineageRow.setAlignment(Pos.CENTER_LEFT);

        
        boolean hasVariance = !discrepancy.equals("—") && !discrepancy.equals("0.0 L");
        HBox qtyRow = new HBox(
                12,
                qtyBox("Collected Total", collectedQty, "#f8faf6", "#114e3e"),
                qtyBox("Dispatched", dispatchedQty, "#f8faf6", "#114e3e"),
                qtyBox("Hub Received", receivedQty, "#f8faf6", "#114e3e"),
                qtyBox("Discrepancy", discrepancy, hasVariance ? "#fef3c7" : "#f8faf6", hasVariance ? "#92400e" : "#114e3e"));

        VBox card = new VBox(14, headerRow, routeLbl, lineageTitle, lineageRow, qtyRow);

       
        if (auditNote != null) {
            Label noteLbl = new Label(auditNote);
            noteLbl.setWrapText(true);
            noteLbl.setMaxWidth(Double.MAX_VALUE);
            noteLbl.setStyle(
                    "-fx-background-color: #fff8e1;" +
                    "-fx-border-color: #f4c542;" +
                    "-fx-border-radius: 8px;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-padding: 10 12 10 12;" +
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #7a5900;");
            card.getChildren().add(noteLbl);
        }

        // Record Receipt
        Label expLbl = new Label("Trip Expenses — " + expenseText);
        expLbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #334139;");

        Region footSpacer = new Region();
        HBox.setHgrow(footSpacer, Priority.ALWAYS);

        HBox footer = new HBox(10, expLbl, footSpacer);
        footer.setAlignment(Pos.CENTER_LEFT);

        if (showRecordBtn) {
            Button recordBtn = new Button("Record Hub Receipt");
            recordBtn.setPadding(new Insets(7, 14, 7, 14));
            recordBtn.setStyle(
                    "-fx-background-color: #114e3e;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8px;" +
                    "-fx-cursor: hand;");
            recordBtn.setOnAction(e -> System.out.println("Record receipt clicked for " + tripId));
            footer.getChildren().add(recordBtn);
        }

        card.getChildren().add(footer);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return card;
    }

    private HBox createSourceBatchRow(String batchId, String farmerMilk, String details) {
        Label idLbl = new Label(batchId);
        idLbl.setPrefWidth(72);
        idLbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        Label farmerLbl = new Label(farmerMilk);
        farmerLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #1c2b24;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label detailLbl = new Label(details);
        detailLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #4a5d53;");

        HBox row = new HBox(10, idLbl, farmerLbl, sp, detailLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(9, 12, 9, 12));
        row.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");
        return row;
    }

    private VBox qtyBox(String label, String value, String bgColor, String valueColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle("-fx-font-size: 11.5px; -fx-fill: #5f7067;");

        Text tValue = new Text(value);
        tValue.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: " + valueColor + ";");

        VBox box = new VBox(4, tLabel, tValue);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Label makeStatusBadge(String status) {
        String bg = "#f1f5f9";
        String fg = "#334155";

        if (status.equals("In Transit")) {
            bg = "#e0f2fe";
            fg = "#075985";
        } else if (status.equals("Received (Variance)")) {
            bg = "#fef3c7";
            fg = "#92400e";
        } else if (status.equals("Completed")) {
            bg = "#dcfce7";
            fg = "#166534";
        }

        Label badge = new Label(status);
        badge.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-background-radius: 999px;");
        return badge;
    }
}