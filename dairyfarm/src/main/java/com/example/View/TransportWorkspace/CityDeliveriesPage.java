// package com.example.View.TransportWorkspace;

// import javafx.geometry.Insets;
// import javafx.geometry.Pos;
// import javafx.scene.control.Button;
// import javafx.scene.control.ComboBox;
// import javafx.scene.control.Label;
// import javafx.scene.control.ScrollPane;
// import javafx.scene.control.TextField;
// import javafx.scene.layout.HBox;
// import javafx.scene.layout.Pane;
// import javafx.scene.layout.Priority;
// import javafx.scene.layout.Region;
// import javafx.scene.layout.StackPane;
// import javafx.scene.layout.VBox;
// import javafx.scene.paint.Color;
// import javafx.scene.shape.Circle;
// import javafx.scene.shape.Line;
// import javafx.scene.text.Text;

// public class CityDeliveriesPage {

//     public ScrollPane getContent() {
       
//         Label title = new Label("City Distribution & Deliveries");
//         title.setStyle(
//                 "-fx-font-size: 26px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-text-fill: #114e3e;");

//         Label subTitle = new Label("Manage sequenced subscription and product deliveries grouped by city area.");
//         subTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #5f7067;");

//         VBox titleBox = new VBox(4, title, subTitle);

        
//         TextField searchField = new TextField();
//         searchField.setPromptText("Search customer, order ID or area...");
//         searchField.setPrefWidth(280);
//         searchField.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: #cbd8cf;" +
//                 "-fx-border-radius: 8px;" +
//                 "-fx-background-radius: 8px;" +
//                 "-fx-padding: 8 12 8 12;" +
//                 "-fx-font-size: 13px;");

//         ComboBox<String> areaBox = new ComboBox<>();
//         areaBox.getItems().addAll("All Areas", "Kothrud", "Baner", "Wakad");
//         areaBox.setValue("All Areas");
//         areaBox.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: #cbd8cf;" +
//                 "-fx-border-radius: 8px;" +
//                 "-fx-background-radius: 8px;");

//         ComboBox<String> typeBox = new ComboBox<>();
//         typeBox.getItems().addAll("All Types", "Subscription", "Product Order");
//         typeBox.setValue("All Types");
//         typeBox.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: #cbd8cf;" +
//                 "-fx-border-radius: 8px;" +
//                 "-fx-background-radius: 8px;");

//         Region spacer = new Region();
//         HBox.setHgrow(spacer, Priority.ALWAYS);

//         Button planRouteBtn = new Button("+ Plan Route");
//         planRouteBtn.setPadding(new Insets(9, 16, 9, 16));
//         planRouteBtn.setStyle(
//                 "-fx-background-color: #114e3e;" +
//                 "-fx-text-fill: white;" +
//                 "-fx-font-size: 13px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-background-radius: 8px;" +
//                 "-fx-cursor: hand;");

//         HBox filterBar = new HBox(12, searchField, areaBox, typeBox, spacer, planRouteBtn);
//         filterBar.setAlignment(Pos.CENTER_LEFT);
//         filterBar.setPadding(new Insets(14));
//         filterBar.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: #DDEFE2;" +
//                 "-fx-border-width: 1.5px;" +
//                 "-fx-border-radius: 12px;" +
//                 "-fx-background-radius: 12px;");

        
//         VBox areasColumn = new VBox(
//                 16,
//                 createAreaCard("Kothrud Zone", "2 stops sequenced",
//                         createStopRow("#1", "Priya Sharma", "Product Order", "ORD-1001 • 2 items (Milk, Paneer)",
//                                 "Sector 21, Green Park Society • 10:00 AM • Scooter #3", "Pending", null, null),
//                         createStopRow("#2", "Rohit Mehta", "Subscription", "ORD-1002 • Cow Milk (2 L)",
//                                 "Sector 18, Ideal Colony • 07:30 AM • Van #1", "Out for Delivery", null, null)),
//                 createAreaCard("Baner Zone", "1 stop sequenced",
//                         createStopRow("#1", "Neha Verma", "Product Order", "ORD-1003 • Milk, Curd, Ghee",
//                                 "Tower B, Baner High St • 01:00 PM • Reefer Van #2", "Dispatched", null, null)),
//                 createAreaCard("Wakad Zone", "2 stops sequenced",
//                         createStopRow("#1", "Amit Gupta", "Subscription", "ORD-1004 • Buffalo Milk (1.5 L)",
//                                 "Meadow Heights, A-303 • 07:00 AM • Van #1", "Delivered",
//                                 "POD: Doorstep photo ref #POD-992", null),
//                         createStopRow("#2", "Sneha Iyer", "Product Order", "ORD-1005 • Paneer, Ghee",
//                                 "Bungalow 7, Lake View • 04:00 PM • Reefer Van #2", "Failed",
//                                 null, "Failure Reason: Customer unreachable - gate locked")));
//         HBox.setHgrow(areasColumn, Priority.ALWAYS);

        
//         VBox routeCard = createRouteCard();

//         HBox mainRow = new HBox(18, areasColumn, routeCard);
//         mainRow.setAlignment(Pos.TOP_LEFT);

       
//         Label roleNote = new Label(
//                 "SRS v2.0 Note: There is no separate Delivery Boy login. " +
//                 "Transport Managers coordinate dispatch, proof of delivery (POD), and failure reasons here.");
//         roleNote.setWrapText(true);
//         roleNote.setStyle(
//                 "-fx-background-color: #ebf9f5;" +
//                 "-fx-border-color: #B7E4D2;" +
//                 "-fx-border-radius: 8px;" +
//                 "-fx-background-radius: 8px;" +
//                 "-fx-padding: 10 14 10 14;" +
//                 "-fx-font-size: 12px;" +
//                 "-fx-text-fill: #114e3e;");

//         VBox content = new VBox(20, titleBox, filterBar, mainRow, roleNote);
//         content.setPadding(new Insets(28));
//         content.setStyle("-fx-background-color: #f8faf6;");

//         ScrollPane scrollPane = new ScrollPane(content);
//         scrollPane.setFitToWidth(true);
//         scrollPane.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");
//         return scrollPane;
//     }

//     private VBox createAreaCard(String areaName, String stopCount, HBox... rows) {
//         Label nameLbl = new Label(areaName);
//         nameLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: #114e3e; -fx-text-fill: #114e3e;");

//         Label countLbl = new Label(stopCount);
//         countLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

//         HBox header = new HBox(10, nameLbl, countLbl);
//         header.setAlignment(Pos.CENTER_LEFT);
//         header.setPadding(new Insets(0, 0, 6, 0));

//         VBox card = new VBox(10, header);
//         for (HBox r : rows) {
//             card.getChildren().add(r);
//         }

//         card.setPadding(new Insets(18));
//         card.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: #DDEFE2;" +
//                 "-fx-border-width: 1.5px;" +
//                 "-fx-border-radius: 12px;" +
//                 "-fx-background-radius: 12px;");
//         return card;
//     }

//     private HBox createStopRow(
//             String seq,
//             String customer,
//             String type,
//             String items,
//             String addressMeta,
//             String status,
//             String podText,
//             String failText) {

//         Label seqLbl = new Label(seq);
//         seqLbl.setMinSize(32, 32);
//         seqLbl.setMaxSize(32, 32);
//         seqLbl.setAlignment(Pos.CENTER);
//         seqLbl.setStyle(
//                 "-fx-background-color: #e3edeb;" +
//                 "-fx-text-fill: #114e3e;" +
//                 "-fx-font-size: 12px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-background-radius: 999px;");

//         Label nameLbl = new Label(customer);
//         nameLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1c2b24;");

//         Label typePill = new Label(type);
//         typePill.setStyle(
//                 "-fx-background-color: #f1f5f9;" +
//                 "-fx-text-fill: #334155;" +
//                 "-fx-font-size: 11px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-padding: 2 8 2 8;" +
//                 "-fx-background-radius: 999px;");

//         Label badge = makeStatusBadge(status);

//         HBox topLine = new HBox(8, nameLbl, typePill, badge);
//         topLine.setAlignment(Pos.CENTER_LEFT);

//         Label itemsLbl = new Label(items);
//         itemsLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #334139;");

//         Label addrLbl = new Label(addressMeta);
//         addrLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5f7067;");

//         VBox info = new VBox(3, topLine, itemsLbl, addrLbl);

//         if (podText != null) {
//             Label podLbl = new Label(podText);
//             podLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #166534;");
//             info.getChildren().add(podLbl);
//         }

//         if (failText != null) {
//             Label failLbl = new Label(failText);
//             failLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #991b1b;");
//             info.getChildren().add(failLbl);
//         }

//         Region sp = new Region();
//         HBox.setHgrow(sp, Priority.ALWAYS);

//         Button updateBtn = new Button("Update / POD");
//         updateBtn.setPadding(new Insets(7, 12, 7, 12));
//         updateBtn.setStyle(
//                 "-fx-background-color: #ebf9f5;" +
//                 "-fx-text-fill: #114e3e;" +
//                 "-fx-border-color: #B7E4D2;" +
//                 "-fx-border-radius: 8px;" +
//                 "-fx-background-radius: 8px;" +
//                 "-fx-font-size: 12px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-cursor: hand;");
//         updateBtn.setOnAction(e -> System.out.println("Update delivery clicked for " + customer));

//         HBox row = new HBox(12, seqLbl, info, sp, updateBtn);
//         row.setAlignment(Pos.CENTER_LEFT);
//         row.setPadding(new Insets(12));
//         row.setStyle(
//                 "-fx-background-color: #f8faf6;" +
//                 "-fx-border-color: #e5ece4;" +
//                 "-fx-border-radius: 10px;" +
//                 "-fx-background-radius: 10px;");
//         return row;
//     }

//     private VBox createRouteCard() {
//         Text title = new Text("Delivery Route (Today)");
//         title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: #064E3B;");

//         StackPane mapBox = new StackPane();
//         mapBox.setPrefSize(320, 290);
//         mapBox.setStyle(
//                 "-fx-background-color: #edf3eb;" +
//                 "-fx-border-color: #cbd8cf;" +
//                 "-fx-border-radius: 12px;" +
//                 "-fx-background-radius: 12px;");

//         Pane canvas = new Pane();
//         canvas.getChildren().addAll(
//                 dashedLine(55, 225, 115, 145),
//                 dashedLine(115, 145, 200, 105),
//                 dashedLine(200, 105, 260, 195),
//                 mapPin(55, 225, "City Hub", "#114e3e"),
//                 mapPin(115, 145, "Stop 1: Kothrud", "#37a987"),
//                 mapPin(200, 105, "Stop 2: Baner", "#37a987"),
//                 mapPin(260, 195, "Stop 3: Wakad", "#d97706"));

//         Label gpsOff = new Label("Static Route Plan • Live GPS Off");
//         gpsOff.setStyle(
//                 "-fx-background-color: #fff8e1;" +
//                 "-fx-border-color: #f4c542;" +
//                 "-fx-border-radius: 999px;" +
//                 "-fx-background-radius: 999px;" +
//                 "-fx-padding: 4 10 4 10;" +
//                 "-fx-font-size: 11px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-text-fill: #7a5900;");

//         mapBox.getChildren().addAll(canvas, gpsOff);
//         StackPane.setAlignment(gpsOff, Pos.TOP_LEFT);
//         StackPane.setMargin(gpsOff, new Insets(10));

//         Label legend = new Label("Green = Pickup / Stop  •  Amber = Final Area Drop");
//         legend.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5f7067;");

//         VBox card = new VBox(12, title, mapBox, legend);
//         card.setPadding(new Insets(18));
//         card.setPrefWidth(355);
//         card.setMinWidth(340);
//         card.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: #DDEFE2;" +
//                 "-fx-border-width: 1.5px;" +
//                 "-fx-border-radius: 12px;" +
//                 "-fx-background-radius: 12px;");
//         return card;
//     }

//     private Line dashedLine(double x1, double y1, double x2, double y2) {
//         Line line = new Line(x1, y1, x2, y2);
//         line.setStroke(Color.web("#114e3e"));
//         line.setStrokeWidth(2.5);
//         line.getStrokeDashArray().addAll(7.0, 5.0);
//         return line;
//     }

//     private VBox mapPin(double x, double y, String text, String colorHex) {
//         Label lbl = new Label(text);
//         lbl.setStyle(
//                 "-fx-background-color: white;" +
//                 "-fx-border-color: " + colorHex + ";" +
//                 "-fx-border-radius: 6px;" +
//                 "-fx-background-radius: 6px;" +
//                 "-fx-padding: 2 6 2 6;" +
//                 "-fx-font-size: 10px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-text-fill: #1c2b24;");

//         Circle dot = new Circle(7, Color.web(colorHex));
//         dot.setStroke(Color.WHITE);
//         dot.setStrokeWidth(2);

//         VBox pin = new VBox(3, lbl, dot);
//         pin.setAlignment(Pos.CENTER);
//         pin.setLayoutX(x - 36);
//         pin.setLayoutY(y - 28);
//         return pin;
//     }

//     private Label makeStatusBadge(String status) {
//         String bg = "#f1f5f9";
//         String fg = "#334155";

//         if (status.equals("Pending")) {
//             bg = "#fef3c7";
//             fg = "#92400e";
//         } else if (status.equals("Dispatched")) {
//             bg = "#e0f2fe";
//             fg = "#075985";
//         } else if (status.equals("Out for Delivery")) {
//             bg = "#e0e7ff";
//             fg = "#3730a3";
//         } else if (status.equals("Delivered")) {
//             bg = "#dcfce7";
//             fg = "#166534";
//         } else if (status.equals("Failed")) {
//             bg = "#fee2e2";
//             fg = "#991b1b";
//         }

//         Label badge = new Label(status);
//         badge.setStyle(
//                 "-fx-background-color: " + bg + ";" +
//                 "-fx-text-fill: " + fg + ";" +
//                 "-fx-font-size: 11px;" +
//                 "-fx-font-weight: bold;" +
//                 "-fx-padding: 3 9 3 9;" +
//                 "-fx-background-radius: 999px;");
//         return badge;
//     }
// }

package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.util.*;

public class CityDeliveriesPage {

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final List<DeliveryStop> stops = new ArrayList<>();

    private TextField searchField;
    private ComboBox<String> areaBox;
    private ComboBox<String> typeBox;
    private Label syncStatusLabel;
    private VBox areasColumn;

    public ScrollPane getContent() {
        Label title = new Label("City Distribution & Deliveries");
        title.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #114e3e;");

        Label subTitle = new Label("Manage sequenced subscription and product deliveries grouped by city area.");
        subTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #5f7067;");

        syncStatusLabel = new Label("Syncing deliveries from Firestore...");
        syncStatusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        VBox titleBox = new VBox(4, title, subTitle, syncStatusLabel);

        searchField = new TextField();
        searchField.setPromptText("Search customer, order ID or area...");
        searchField.setPrefWidth(270);
        searchField.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 8 12 8 12;" +
                "-fx-font-size: 13px;");

        areaBox = new ComboBox<>();
        areaBox.getItems().addAll("All Areas", "Kothrud", "Baner", "Wakad");
        areaBox.setValue("All Areas");
        areaBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");

        typeBox = new ComboBox<>();
        typeBox.getItems().addAll("All Types", "Subscription", "Product Order");
        typeBox.setValue("All Types");
        typeBox.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;");

        searchField.textProperty().addListener((obs, o, n) -> renderZones());
        areaBox.valueProperty().addListener((obs, o, n) -> renderZones());
        typeBox.valueProperty().addListener((obs, o, n) -> renderZones());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.setPadding(new Insets(9, 14, 9, 14));
        refreshBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        refreshBtn.setOnAction(e -> fetchDeliveriesFromFirestore());

        Button planRouteBtn = new Button("+ Plan Route");
        planRouteBtn.setPadding(new Insets(9, 16, 9, 16));
        planRouteBtn.setStyle(
                "-fx-background-color: #114e3e;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;");
        planRouteBtn.setOnAction(e -> openPlanRouteDialog());

        HBox filterBar = new HBox(10, searchField, areaBox, typeBox, spacer, refreshBtn, planRouteBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(14));
        filterBar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        areasColumn = new VBox(16);
        HBox.setHgrow(areasColumn, Priority.ALWAYS);

        loadSampleStops();
        renderZones();

        VBox routeCard = createRouteCard();

        HBox mainRow = new HBox(18, areasColumn, routeCard);
        mainRow.setAlignment(Pos.TOP_LEFT);

        Label roleNote = new Label(
                "SRS v2.0 Note: There is no separate Delivery Boy login. " +
                "Transport Managers coordinate dispatch, proof of delivery (POD), and failure reasons here.");
        roleNote.setWrapText(true);
        roleNote.setStyle(
                "-fx-background-color: #ebf9f5;" +
                "-fx-border-color: #B7E4D2;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10 14 10 14;" +
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #114e3e;");

        VBox content = new VBox(20, titleBox, filterBar, mainRow, roleNote);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: #f8faf6;");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f8faf6; -fx-background-color: #f8faf6;");

        fetchDeliveriesFromFirestore();
        return scrollPane;
    }

    private void loadSampleStops() {
        stops.clear();
        stops.add(new DeliveryStop(
                "ORD-1001", "Kothrud", "#1", "Priya Sharma", "Product Order",
                "ORD-1001 • 2 items (Milk, Paneer)",
                "Sector 21, Green Park Society • 10:00 AM • Scooter #3",
                "Pending", null, null
        ));
        stops.add(new DeliveryStop(
                "ORD-1002", "Kothrud", "#2", "Rohit Mehta", "Subscription",
                "ORD-1002 • Cow Milk (2 L)",
                "Sector 18, Ideal Colony • 07:30 AM • Van #1",
                "Out for Delivery", null, null
        ));
        stops.add(new DeliveryStop(
                "ORD-1003", "Baner", "#1", "Neha Verma", "Product Order",
                "ORD-1003 • Milk, Curd, Ghee",
                "Tower B, Baner High St • 01:00 PM • Reefer Van #2",
                "Dispatched", null, null
        ));
        stops.add(new DeliveryStop(
                "ORD-1004", "Wakad", "#1", "Amit Gupta", "Subscription",
                "ORD-1004 • Buffalo Milk (1.5 L)",
                "Meadow Heights, A-303 • 07:00 AM • Van #1",
                "Delivered", "POD: Doorstep photo ref #POD-992", null
        ));
        stops.add(new DeliveryStop(
                "ORD-1005", "Wakad", "#2", "Sneha Iyer", "Product Order",
                "ORD-1005 • Paneer, Ghee",
                "Bungalow 7, Lake View • 04:00 PM • Reefer Van #2",
                "Failed", null, "Failure Reason: Customer unreachable - gate locked"
        ));
    }

    private void fetchDeliveriesFromFirestore() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("Syncing deliveries from Firestore...");
        }

        Task<List<DeliveryStop>> task = new Task<>() {
            @Override
            protected List<DeliveryStop> call() {
                JSONArray orders = firestoreService.fetchOrders();
                List<DeliveryStop> loaded = new ArrayList<>();
                if (orders == null) return loaded;

                Map<String, Integer> zoneCounters = new HashMap<>();

                for (int i = 0; i < orders.length(); i++) {
                    JSONObject doc = orders.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject f = doc.optJSONObject("fields");
                    if (f == null) continue;

                    String docId = FirestoreProductService.extractDocId(
                            doc.optString("name", ""),
                            "ORD-" + (2000 + i)
                    );
                    String orderId = FirestoreProductService.getStr(f, "orderId");
                    if (orderId.isBlank()) orderId = docId;

                    String customer = FirestoreProductService.getStr(f, "customerName");
                    if (customer.isBlank()) customer = "Customer";

                    String address = FirestoreProductService.getStr(f, "address");
                    if (address.isBlank()) address = "City Area";

                    String zone = detectZone(address);
                    int seqNum = zoneCounters.getOrDefault(zone, 0) + 1;
                    zoneCounters.put(zone, seqNum);

                    String type = FirestoreProductService.getStr(f, "orderType");
                    if (type.isBlank()) type = "Product Order";

                    String status = FirestoreProductService.getStr(f, "orderStatus");
                    if (status.isBlank()) status = "Pending";

                    String podRef = FirestoreProductService.getStr(f, "podRef");
                    String podText = podRef.isBlank() ? null : "POD: " + podRef;

                    String failReason = FirestoreProductService.getStr(f, "failureReason");
                    String failText = failReason.isBlank() ? null : "Failure Reason: " + failReason;

                    double amount = FirestoreProductService.getNum(f, "totalAmount");
                    String items = orderId + " • ₹" + String.format("%.0f", amount);

                    loaded.add(new DeliveryStop(
                            docId,
                            zone,
                            "#" + seqNum,
                            customer,
                            type,
                            items,
                            address,
                            status,
                            podText,
                            failText
                    ));
                }
                return loaded;
            }
        };

        task.setOnSucceeded(ev -> {
            List<DeliveryStop> remote = task.getValue();
            if (remote != null && !remote.isEmpty()) {
                stops.clear();
                stops.addAll(remote);
                syncStatusLabel.setText("Synced " + remote.size() + " deliveries from Firestore.");
            } else {
                loadSampleStops();
                syncStatusLabel.setText("No Firestore orders found — showing sample zones.");
            }
            renderZones();
        });

        task.setOnFailed(ev -> {
            loadSampleStops();
            syncStatusLabel.setText("Offline / fallback mode — showing local deliveries.");
            renderZones();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private String detectZone(String address) {
        String lower = address.toLowerCase();
        if (lower.contains("kothrud")) return "Kothrud";
        if (lower.contains("baner")) return "Baner";
        if (lower.contains("wakad")) return "Wakad";
        return "Kothrud";
    }

    private void renderZones() {
        if (areasColumn == null) return;
        areasColumn.getChildren().clear();

        String query = (searchField != null && searchField.getText() != null)
                ? searchField.getText().trim().toLowerCase()
                : "";
        String areaFilter = areaBox != null ? areaBox.getValue() : "All Areas";
        String typeFilter = typeBox != null ? typeBox.getValue() : "All Types";

        Map<String, List<DeliveryStop>> grouped = new LinkedHashMap<>();
        grouped.put("Kothrud", new ArrayList<>());
        grouped.put("Baner", new ArrayList<>());
        grouped.put("Wakad", new ArrayList<>());

        for (DeliveryStop s : stops) {
            boolean matchesQuery = query.isEmpty()
                    || s.customer.toLowerCase().contains(query)
                    || s.docId.toLowerCase().contains(query)
                    || s.items.toLowerCase().contains(query)
                    || s.addressMeta.toLowerCase().contains(query)
                    || s.zone.toLowerCase().contains(query);

            boolean matchesArea = areaFilter == null || "All Areas".equals(areaFilter)
                    || s.zone.equalsIgnoreCase(areaFilter);

            boolean matchesType = typeFilter == null || "All Types".equals(typeFilter)
                    || s.type.equalsIgnoreCase(typeFilter);

            if (matchesQuery && matchesArea && matchesType) {
                grouped.computeIfAbsent(s.zone, k -> new ArrayList<>()).add(s);
            }
        }

        for (Map.Entry<String, List<DeliveryStop>> entry : grouped.entrySet()) {
            List<DeliveryStop> zoneStops = entry.getValue();
            if (zoneStops.isEmpty() && areaFilter != null && !"All Areas".equals(areaFilter)
                    && !entry.getKey().equalsIgnoreCase(areaFilter)) {
                continue;
            }
            List<HBox> rows = new ArrayList<>();
            for (DeliveryStop stop : zoneStops) {
                rows.add(createStopRow(stop));
            }
            areasColumn.getChildren().add(createAreaCard(
                    entry.getKey() + " Zone",
                    zoneStops.size() + " stops sequenced",
                    rows
            ));
        }
    }

    private void openUpdateDialog(DeliveryStop stop) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Delivery / POD");
        dialog.setHeaderText(stop.docId + " • " + stop.customer);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("Pending", "Dispatched", "Out for Delivery", "Delivered", "Failed");
        statusCombo.setValue(stop.status);

        TextField podField = new TextField(stop.podText != null ? stop.podText.replace("POD: ", "") : "");
        podField.setPromptText("e.g. Doorstep photo ref #POD-102");

        TextField failField = new TextField(
                stop.failText != null ? stop.failText.replace("Failure Reason: ", "") : ""
        );
        failField.setPromptText("Required if Failed");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(16));
        form.addRow(0, new Label("Status:"), statusCombo);
        form.addRow(1, new Label("POD Ref:"), podField);
        form.addRow(2, new Label("Failure Reason:"), failField);

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != saveBtn) return;

        String newStatus = statusCombo.getValue();
        String podRef = podField.getText().trim();
        String failReason = failField.getText().trim();

        stop.status = newStatus;
        stop.podText = podRef.isBlank() ? null : "POD: " + podRef;
        stop.failText = "Failed".equalsIgnoreCase(newStatus) && !failReason.isBlank()
                ? "Failure Reason: " + failReason
                : null;

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("orderStatus", FirestoreProductService.strVal(newStatus))
                        .put("podRef", FirestoreProductService.strVal(podRef))
                        .put("failureReason", FirestoreProductService.strVal(stop.failText != null ? failReason : ""))
                        .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                String uid = AuthController.Session.getUid();
                if (uid != null && !uid.isBlank()) {
                    fields.put("updatedByUid", FirestoreProductService.strVal(uid));
                }
                return firestoreService.patchDocument("orders", stop.docId, fields);
            }
        };

        task.setOnSucceeded(ev -> {
            renderZones();
            syncStatusLabel.setText(Boolean.TRUE.equals(task.getValue())
                    ? "Updated " + stop.docId + " in Firestore."
                    : "Updated " + stop.docId + " locally.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void openPlanRouteDialog() {
        Dialog<DeliveryStop> dialog = new Dialog<>();
        dialog.setTitle("Plan Delivery Stop");
        dialog.setHeaderText("Add a sequenced stop to a city zone");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        TextField orderField = new TextField("ORD-" + (1100 + stops.size() + 1));
        ComboBox<String> zoneBox = new ComboBox<>();
        zoneBox.getItems().addAll("Kothrud", "Baner", "Wakad");
        zoneBox.setValue("Kothrud");

        TextField customerField = new TextField("Customer Name");
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Subscription", "Product Order");
        typeCombo.setValue("Product Order");

        TextField addrField = new TextField("Sector 10, Kothrud • 09:00 AM • Van #1");
        TextField itemsField = new TextField("Cow Milk (2 L)");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(16));
        form.addRow(0, new Label("Order ID:"), orderField);
        form.addRow(1, new Label("Zone:"), zoneBox);
        form.addRow(2, new Label("Customer:"), customerField);
        form.addRow(3, new Label("Type:"), typeCombo);
        form.addRow(4, new Label("Address / Slot:"), addrField);
        form.addRow(5, new Label("Items:"), itemsField);

        dialog.getDialogPane().setContent(form);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) return null;
            String zone = zoneBox.getValue();
            int seq = (int) stops.stream().filter(s -> s.zone.equals(zone)).count() + 1;
            return new DeliveryStop(
                    orderField.getText().trim(),
                    zone,
                    "#" + seq,
                    customerField.getText().trim(),
                    typeCombo.getValue(),
                    orderField.getText().trim() + " • " + itemsField.getText().trim(),
                    addrField.getText().trim(),
                    "Pending",
                    null,
                    null
            );
        });

        dialog.showAndWait().ifPresent(newStop -> {
            if (newStop.docId.isBlank() || newStop.customer.isBlank()) return;
            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    JSONObject fields = new JSONObject()
                            .put("orderId", FirestoreProductService.strVal(newStop.docId))
                            .put("customerName", FirestoreProductService.strVal(newStop.customer))
                            .put("orderType", FirestoreProductService.strVal(newStop.type))
                            .put("address", FirestoreProductService.strVal(newStop.addressMeta))
                            .put("orderStatus", FirestoreProductService.strVal(newStop.status))
                            .put("createdAt", FirestoreProductService.strVal(Instant.now().toString()));
                    return firestoreService.patchDocument("orders", newStop.docId, fields);
                }
            };
            task.setOnSucceeded(ev -> {
                stops.add(newStop);
                renderZones();
                syncStatusLabel.setText(Boolean.TRUE.equals(task.getValue())
                        ? "Planned stop " + newStop.docId + " in Firestore."
                        : "Planned stop locally.");
            });
            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });
    }

    private VBox createAreaCard(String areaName, String stopCount, List<HBox> rows) {
        Label nameLbl = new Label(areaName);
        nameLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #114e3e;");

        Label countLbl = new Label(stopCount);
        countLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #5f7067;");

        HBox header = new HBox(10, nameLbl, countLbl);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 6, 0));

        VBox card = new VBox(10, header);
        for (HBox r : rows) {
            card.getChildren().add(r);
        }

        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return card;
    }

    private HBox createStopRow(DeliveryStop stop) {
        Label seqLbl = new Label(stop.seq);
        seqLbl.setMinSize(32, 32);
        seqLbl.setMaxSize(32, 32);
        seqLbl.setAlignment(Pos.CENTER);
        seqLbl.setStyle(
                "-fx-background-color: #e3edeb;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 999px;");

        Label nameLbl = new Label(stop.customer);
        nameLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1c2b24;");

        Label typePill = new Label(stop.type);
        typePill.setStyle(
                "-fx-background-color: #f1f5f9;" +
                "-fx-text-fill: #334155;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 2 8 2 8;" +
                "-fx-background-radius: 999px;");

        Label badge = makeStatusBadge(stop.status);

        HBox topLine = new HBox(8, nameLbl, typePill, badge);
        topLine.setAlignment(Pos.CENTER_LEFT);

        Label itemsLbl = new Label(stop.items);
        itemsLbl.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #334139;");

        Label addrLbl = new Label(stop.addressMeta);
        addrLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5f7067;");

        VBox info = new VBox(3, topLine, itemsLbl, addrLbl);

        if (stop.podText != null) {
            Label podLbl = new Label(stop.podText);
            podLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #166534;");
            info.getChildren().add(podLbl);
        }

        if (stop.failText != null) {
            Label failLbl = new Label(stop.failText);
            failLbl.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #991b1b;");
            info.getChildren().add(failLbl);
        }

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button updateBtn = new Button("Update / POD");
        updateBtn.setPadding(new Insets(7, 12, 7, 12));
        updateBtn.setStyle(
                "-fx-background-color: #ebf9f5;" +
                "-fx-text-fill: #114e3e;" +
                "-fx-border-color: #B7E4D2;" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;");
        updateBtn.setOnAction(e -> openUpdateDialog(stop));

        HBox row = new HBox(12, seqLbl, info, sp, updateBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12));
        row.setStyle(
                "-fx-background-color: #f8faf6;" +
                "-fx-border-color: #e5ece4;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        return row;
    }

    private VBox createRouteCard() {
        Text title = new Text("Delivery Route (Today)");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: #064E3B;");

        StackPane mapBox = new StackPane();
        mapBox.setPrefSize(320, 290);
        mapBox.setStyle(
                "-fx-background-color: #edf3eb;" +
                "-fx-border-color: #cbd8cf;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        Pane canvas = new Pane();
        canvas.getChildren().addAll(
                dashedLine(55, 225, 115, 145),
                dashedLine(115, 145, 200, 105),
                dashedLine(200, 105, 260, 195),
                mapPin(55, 225, "City Hub", "#114e3e"),
                mapPin(115, 145, "Stop 1: Kothrud", "#37a987"),
                mapPin(200, 105, "Stop 2: Baner", "#37a987"),
                mapPin(260, 195, "Stop 3: Wakad", "#d97706"));

        Label gpsOff = new Label("Static Route Plan • Live GPS Off");
        gpsOff.setStyle(
                "-fx-background-color: #fff8e1;" +
                "-fx-border-color: #f4c542;" +
                "-fx-border-radius: 999px;" +
                "-fx-background-radius: 999px;" +
                "-fx-padding: 4 10 4 10;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #7a5900;");

        mapBox.getChildren().addAll(canvas, gpsOff);
        StackPane.setAlignment(gpsOff, Pos.TOP_LEFT);
        StackPane.setMargin(gpsOff, new Insets(10));

        Label legend = new Label("Green = Pickup / Stop  •  Amber = Final Area Drop");
        legend.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #5f7067;");

        VBox card = new VBox(12, title, mapBox, legend);
        card.setPadding(new Insets(18));
        card.setPrefWidth(355);
        card.setMinWidth(340);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DDEFE2;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return card;
    }

    private Line dashedLine(double x1, double y1, double x2, double y2) {
        Line line = new Line(x1, y1, x2, y2);
        line.setStroke(Color.web("#114e3e"));
        line.setStrokeWidth(2.5);
        line.getStrokeDashArray().addAll(7.0, 5.0);
        return line;
    }

    private VBox mapPin(double x, double y, String text, String colorHex) {
        Label lbl = new Label(text);
        lbl.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + colorHex + ";" +
                "-fx-border-radius: 6px;" +
                "-fx-background-radius: 6px;" +
                "-fx-padding: 2 6 2 6;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1c2b24;");

        Circle dot = new Circle(7, Color.web(colorHex));
        dot.setStroke(Color.WHITE);
        dot.setStrokeWidth(2);

        VBox pin = new VBox(3, lbl, dot);
        pin.setAlignment(Pos.CENTER);
        pin.setLayoutX(x - 36);
        pin.setLayoutY(y - 28);
        return pin;
    }

    private Label makeStatusBadge(String status) {
        String bg = "#f1f5f9";
        String fg = "#334155";

        if ("Pending".equals(status)) {
            bg = "#fef3c7";
            fg = "#92400e";
        } else if ("Dispatched".equals(status)) {
            bg = "#e0f2fe";
            fg = "#075985";
        } else if ("Out for Delivery".equals(status)) {
            bg = "#e0e7ff";
            fg = "#3730a3";
        } else if ("Delivered".equals(status)) {
            bg = "#dcfce7";
            fg = "#166534";
        } else if ("Failed".equals(status)) {
            bg = "#fee2e2";
            fg = "#991b1b";
        }

        Label badge = new Label(status);
        badge.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 9 3 9;" +
                "-fx-background-radius: 999px;");
        return badge;
    }

    private static class DeliveryStop {
        final String docId;
        final String zone;
        final String seq;
        final String customer;
        final String type;
        final String items;
        final String addressMeta;
        String status;
        String podText;
        String failText;

        DeliveryStop(
                String docId, String zone, String seq, String customer,
                String type, String items, String addressMeta,
                String status, String podText, String failText
        ) {
            this.docId = docId;
            this.zone = zone;
            this.seq = seq;
            this.customer = customer;
            this.type = type;
            this.items = items;
            this.addressMeta = addressMeta;
            this.status = status;
            this.podText = podText;
            this.failText = failText;
        }
    }
}