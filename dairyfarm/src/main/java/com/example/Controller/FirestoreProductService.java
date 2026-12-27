package com.example.Controller;

import com.example.View.Farmer.AddProduct.Product;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FirestoreProductService {

    public static final String PROJECT_ID = "mydairyfarm-f9925";
    public static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";

    private static final String BASE_DOCUMENTS_URL =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final String PRODUCTS_COLLECTION_URL =
            BASE_DOCUMENTS_URL + "/products?key=" + API_KEY;

    private static final long CACHE_TTL_MS = 15_000L;

    private static final class CacheEntry {
        final JSONArray docs;
        final long fetchedAtMs;

        CacheEntry(JSONArray docs, long fetchedAtMs) {
            this.docs = docs;
            this.fetchedAtMs = fetchedAtMs;
        }

        boolean isFresh() {
            return (System.currentTimeMillis() - fetchedAtMs) <= CACHE_TTL_MS;
        }
    }

    private static final Map<String, CacheEntry> COLLECTION_CACHE = new ConcurrentHashMap<>();

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public void invalidateCache(String collection) {
        if (collection == null || collection.isBlank()) {
            COLLECTION_CACHE.clear();
            return;
        }
        String prefix = collection.trim() + ":";
        COLLECTION_CACHE.keySet().removeIf(k -> k.equals(collection.trim()) || k.startsWith(prefix));
    }

    // ==================== PRODUCTS ====================

    public boolean addProduct(Product product) {
        try {
            JSONObject fields = productFields(product, "");
            JSONObject body = new JSONObject().put("fields", fields);

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(PRODUCTS_COLLECTION_URL))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()));

            applyAuthHeader(reqBuilder);

            HttpResponse<String> response =
                    httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            System.out.println("Firestore Add Status: " + response.statusCode());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.out.println("Firestore Add Body: " + response.body());
                return false;
            }
            invalidateCache("products");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean upsertProduct(String docId, Product product) {
        return upsertProductWithMedia(docId, product, "");
    }

    public boolean upsertProductWithMedia(String docId, Product product, String photoPublicId) {
        JSONObject fields = productFields(product, photoPublicId);
        fields.put("updatedAt", strVal(Instant.now().toString()));
        return patchDocument("products", docId, fields);
    }

    public List<Product> fetchAllProducts() {
        List<Product> list = new ArrayList<>();
        try {
            JSONArray docs = listDocuments("products");
            if (docs == null) {
                return list;
            }

            for (int i = 0; i < docs.length(); i++) {
                JSONObject doc = docs.optJSONObject(i);
                if (doc == null) continue;
                JSONObject fields = doc.optJSONObject("fields");
                if (fields == null) continue;

                String name = getStr(fields, "name");
                String category = getStr(fields, "category");
                double price = getNum(fields, "price");
                String priceUnit = getStr(fields, "priceUnit");
                double quantity = getNum(fields, "quantity");
                String quantityUnit = getStr(fields, "quantityUnit");
                String description = getStr(fields, "description");
                String imageUrl = getStr(fields, "imageUrl");
                String imagePath = !imageUrl.isBlank() ? imageUrl : getStr(fields, "imagePath");

                list.add(new Product(
                        name,
                        category,
                        price,
                        priceUnit.isEmpty() ? "Per Litre" : priceUnit,
                        quantity,
                        quantityUnit.isEmpty() ? "Litre" : quantityUnit,
                        description,
                        imagePath.isEmpty() ? null : imagePath
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private JSONObject productFields(Product product, String photoPublicId) {
        String img = product.getImagePath() == null ? "" : product.getImagePath();
        return new JSONObject()
                .put("name", strVal(product.getName()))
                .put("category", strVal(product.getCategory()))
                .put("price", doubleVal(product.getPrice()))
                .put("priceUnit", strVal(product.getPriceUnit()))
                .put("quantity", doubleVal(product.getQuantity()))
                .put("quantityUnit", strVal(product.getQuantityUnit()))
                .put("description", strVal(product.getDescription()))
                .put("imagePath", strVal(img))
                .put("imageUrl", strVal(img))
                .put("photoPublicId", strVal(photoPublicId == null ? "" : photoPublicId));
    }

    // ==================== CART ITEMS ====================

    public boolean upsertCartItem(
            String docId,
            String name,
            double price,
            String pack,
            int quantity
    ) {
        double total = price * quantity;
        JSONObject fields = new JSONObject()
                .put("name", strVal(name))
                .put("price", doubleVal(price))
                .put("pack", strVal(pack))
                .put("quantity", longVal(quantity))
                .put("total", doubleVal(total))
                .put("updatedAt", strVal(Instant.now().toString()));
        return patchDocument("cart_items", docId, fields);
    }

    public boolean deleteCartItem(String docId) {
        return deleteDocument("cart_items", docId);
    }

    public JSONArray fetchCartItems() {
        return listDocuments("cart_items");
    }

    // ==================== ORDERS ====================

    public boolean upsertOrder(
            String orderId,
            String customerName,
            String summary,
            String quantitySummary,
            String address,
            double totalAmount,
            String orderStatus,
            String paymentStatus,
            JSONArray itemsArray
    ) {
        JSONObject fields = new JSONObject()
                .put("orderId", strVal(orderId))
                .put("customerName", strVal(customerName == null || customerName.isBlank() ? "Customer" : customerName))
                .put("summary", strVal(summary))
                .put("quantitySummary", strVal(quantitySummary == null || quantitySummary.isBlank() ? "Cart Pack" : quantitySummary))
                .put("address", strVal(address == null || address.isBlank() ? "Pune, Maharashtra" : address))
                .put("totalAmount", doubleVal(totalAmount))
                .put("orderStatus", strVal(orderStatus))
                .put("paymentStatus", strVal(paymentStatus))
                .put("createdAt", strVal(Instant.now().toString()));

        String uid = AuthController.Session.getUid();
        if (uid != null && !uid.isBlank()) {
            fields.put("customerUid", strVal(uid));
        }

        if (itemsArray != null) {
            fields.put("items", new JSONObject()
                    .put("arrayValue", new JSONObject().put("values", itemsArray)));
        }

        return patchDocument("orders", orderId, fields);
    }

    public boolean updateOrderStatus(String orderId, String orderStatus) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return false;
        }
        JSONObject fields = new JSONObject()
                .put("orderStatus", strVal(orderStatus))
                .put("updatedAt", strVal(Instant.now().toString()));
        return patchDocument("orders", orderId, fields);
    }

    public boolean confirmOrderPayment(String orderId, String paidAtIso) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return false;
        }
        JSONObject fields = new JSONObject()
                .put("paymentStatus", strVal("Paid"))
                .put("orderStatus", strVal("CONFIRMED"))
                .put("confirmedAt", strVal(paidAtIso == null ? Instant.now().toString() : paidAtIso));
        return patchDocument("orders", orderId, fields);
    }

    public JSONArray fetchOrders() {
        return fetchOrders(false);
    }

    public JSONArray fetchOrders(boolean forceRefresh) {
        String role = AuthController.Session.getRole();
        String normRole = role == null ? "" : role.trim().toLowerCase().replace(" ", "_");
        boolean isStaffOrTransport = "transport".equals(normRole)
                || "transport_manager".equals(normRole)
                || "admin".equals(normRole)
                || "super_admin".equals(normRole);

        if (isStaffOrTransport) {
            return fetchAllOrders(forceRefresh);
        }

        String uid = AuthController.Session.getUid();
        if (uid != null && !uid.isBlank()) {
            JSONArray filtered = queryOrdersByCustomerUid(uid, forceRefresh);
            if (filtered != null) {
                return filtered;
            }
        }
        return listDocuments("orders", 100, forceRefresh);
    }

    public JSONArray fetchAllOrders(boolean forceRefresh) {
        return listDocuments("orders", 100, forceRefresh);
    }

    private JSONArray queryOrdersByCustomerUid(String customerUid, boolean forceRefresh) {
        String cacheKey = "orders:uid:" + customerUid;
        if (!forceRefresh) {
            CacheEntry cached = COLLECTION_CACHE.get(cacheKey);
            if (cached != null && cached.isFresh()) {
                return cached.docs;
            }
        }

        try {
            long start = System.currentTimeMillis();
            JSONObject structuredQuery = new JSONObject()
                    .put("from", new JSONArray().put(new JSONObject().put("collectionId", "orders")))
                    .put("where", new JSONObject().put("fieldFilter", new JSONObject()
                            .put("field", new JSONObject().put("fieldPath", "customerUid"))
                            .put("op", "EQUAL")
                            .put("value", strVal(customerUid))))
                    .put("limit", 100);

            JSONObject body = new JSONObject().put("structuredQuery", structuredQuery);
            String url = BASE_DOCUMENTS_URL + ":runQuery?key=" + API_KEY;

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()));

            applyAuthHeader(reqBuilder);

            HttpResponse<String> response =
                    httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            System.out.println("Firestore runQuery [orders] " + response.statusCode()
                    + " in " + (System.currentTimeMillis() - start) + "ms");

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return null;
            }

            JSONArray rows = new JSONArray(response.body());
            JSONArray docs = new JSONArray();
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.optJSONObject(i);
                if (row == null) continue;
                JSONObject doc = row.optJSONObject("document");
                if (doc != null) {
                    docs.put(doc);
                }
            }

            COLLECTION_CACHE.put(cacheKey, new CacheEntry(docs, System.currentTimeMillis()));
            return docs;
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== TRANSPORT (PICKUPS, TRIPS, REQUESTS & EARNINGS) ====================

    public boolean upsertPickup(
            String pickupId,
            String farmerName,
            String routeSlot,
            double litres,
            String status,
            String createdByUid
    ) {
        String id = (pickupId == null || pickupId.isBlank())
                ? "PKP-" + System.currentTimeMillis()
                : pickupId.trim();
        JSONObject fields = new JSONObject()
                .put("pickupId", strVal(id))
                .put("farmerName", strVal(farmerName == null ? "" : farmerName.trim()))
                .put("routeSlot", strVal(routeSlot == null || routeSlot.isBlank() ? "Morning" : routeSlot.trim()))
                .put("litres", doubleVal(litres))
                .put("status", strVal(status == null || status.isBlank() ? "Scheduled" : status.trim()))
                .put("date", strVal(LocalDate.now().toString()))
                .put("createdByUid", strVal(createdByUid == null ? "" : createdByUid))
                .put("updatedAt", strVal(Instant.now().toString()));
        return patchDocument("pickups", id, fields);
    }

    public boolean updatePickupStatus(String pickupId, String status) {
        if (pickupId == null || pickupId.isBlank()) return false;
        JSONObject fields = new JSONObject()
                .put("status", strVal(status))
                .put("updatedAt", strVal(Instant.now().toString()));
        return patchDocument("pickups", pickupId.trim(), fields);
    }

    public JSONArray fetchPickups() {
        return listDocuments("pickups", 100, true);
    }

    public boolean upsertTransportTrip(
            String tripId,
            String vehicleNo,
            String routeName,
            double volumeLitres,
            String status
    ) {
        String id = (tripId == null || tripId.isBlank())
                ? "TRP-" + System.currentTimeMillis()
                : tripId.trim();
        JSONObject fields = new JSONObject()
                .put("tripId", strVal(id))
                .put("vehicleNo", strVal(vehicleNo == null ? "" : vehicleNo.trim()))
                .put("routeName", strVal(routeName == null ? "" : routeName.trim()))
                .put("volumeLitres", doubleVal(volumeLitres))
                .put("status", strVal(status == null || status.isBlank() ? "Active" : status.trim()))
                .put("date", strVal(LocalDate.now().toString()))
                .put("updatedAt", strVal(Instant.now().toString()));
        return patchDocument("transport_trips", id, fields);
    }

    public JSONArray fetchTransportTrips() {
        return listDocuments("transport_trips");
    }

    public boolean upsertTransportRequest(
            String orderId,
            String paymentId,
            double transportAmount,
            String status,
            String paidAtIso
    ) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return false;
        }
        String reqId = "TR-REQ-" + orderId.trim();
        String paidAt = (paidAtIso == null || paidAtIso.isBlank()) ? Instant.now().toString() : paidAtIso;
        JSONObject fields = new JSONObject()
                .put("requestId", strVal(reqId))
                .put("orderId", strVal(orderId.trim()))
                .put("paymentId", strVal(paymentId == null ? "" : paymentId.trim()))
                .put("transportAmount", doubleVal(transportAmount))
                .put("transportFeeType", strVal("ONE_TIME_PER_ORDER"))
                .put("paymentStatus", strVal("Paid"))
                .put("status", strVal(status == null || status.isBlank() ? "NEW" : status.trim()))
                .put("date", strVal(LocalDate.now().toString()))
                .put("createdAt", strVal(paidAt))
                .put("paidAt", strVal(paidAt));
        return patchDocument("transport_requests", reqId, fields);
    }

    public JSONArray fetchTransportRequests() {
        return listDocuments("transport_requests", 100, true);
    }

    public JSONArray fetchTransportEarnings() {
        return listDocuments("transport_earnings", 100, true);
    }

    public boolean confirmTransportRequestToPickup(String orderId) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return false;
        }
        String cleanOrderId = orderId.trim();
        String now = Instant.now().toString();
        String uid = AuthController.Session.getUid();

        JSONObject orderDoc = getDocument("orders", cleanOrderId);
        JSONObject fields = orderDoc != null ? orderDoc.optJSONObject("fields") : null;

        String customer = fields != null ? getStr(fields, "customerName") : "Customer";
        String address = fields != null ? getStr(fields, "address") : "Pune, Maharashtra";
        String summary = fields != null ? getStr(fields, "summary") : "Dairy Order";
        double totalLitres = extractOrderLitresOrCount(fields);

        String pickupId = "PKP-ORD-" + cleanOrderId;
        JSONObject pickupFields = new JSONObject()
                .put("pickupId", strVal(pickupId))
                .put("orderId", strVal(cleanOrderId))
                .put("farmerName", strVal(customer.isBlank() ? cleanOrderId : customer + " (" + cleanOrderId + ")"))
                .put("routeSlot", strVal(address.isBlank() ? "Delivery Route" : address))
                .put("summary", strVal(summary))
                .put("litres", doubleVal(totalLitres > 0 ? totalLitres : 1.0))
                .put("status", strVal("Scheduled"))
                .put("source", strVal("TRANSPORT_REQUEST"))
                .put("date", strVal(LocalDate.now().toString()))
                .put("createdByUid", strVal(uid == null ? "" : uid))
                .put("createdAt", strVal(now))
                .put("updatedAt", strVal(now));

        boolean pickupOk = patchDocument("pickups", pickupId, pickupFields);

        String reqId = "TR-REQ-" + cleanOrderId;
        JSONObject trFields = new JSONObject()
                .put("status", strVal("ACCEPTED"))
                .put("assignedToUid", strVal(uid == null ? "" : uid))
                .put("pickupId", strVal(pickupId))
                .put("acceptedAt", strVal(now))
                .put("updatedAt", strVal(now));
        boolean trOk = patchDocument("transport_requests", reqId, trFields);

        JSONObject orderPatch = new JSONObject()
                .put("orderStatus", strVal("SCHEDULED_PICKUP"))
                .put("pickupId", strVal(pickupId))
                .put("assignedTransportUid", strVal(uid == null ? "" : uid))
                .put("updatedAt", strVal(now));
        boolean orderOk = patchDocument("orders", cleanOrderId, orderPatch);

        createNotification(
                "NOTIF-PICKUP-CONFIRMED-" + cleanOrderId,
                "FARMER",
                cleanOrderId,
                "",
                "PICKUP_SCHEDULED",
                "Transport confirmed order " + cleanOrderId + " and added to Scheduled Pickups.",
                0.0
        );

        return pickupOk && (trOk || orderOk);
    }

    public boolean rejectTransportRequestToNextManager(String orderId, String reason) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return false;
        }
        String cleanOrderId = orderId.trim();
        String now = Instant.now().toString();
        String uid = AuthController.Session.getUid();
        String reqId = "TR-REQ-" + cleanOrderId;

        JSONObject existingDoc = getDocument("transport_requests", reqId);
        JSONObject existingFields = existingDoc != null ? existingDoc.optJSONObject("fields") : null;

        long prevCount = existingFields != null ? (long) getNum(existingFields, "rejectionCount") : 0L;
        String prevRejectedBy = existingFields != null ? getStr(existingFields, "rejectedByCsv") : "";

        String actor = (uid != null && !uid.isBlank()) ? uid.trim() : "unknown_manager";
        String updatedCsv = appendUniqueCsv(prevRejectedBy, actor);
        long nextCount = prevCount + 1;

        String nextStatus = nextCount >= 3 ? "ESCALATED" : "NEW";
        String routingState = nextCount >= 3 ? "ESCALATED_TO_ADMIN" : "PENDING_NEXT_MANAGER";

        JSONObject trFields = new JSONObject()
                .put("requestId", strVal(reqId))
                .put("orderId", strVal(cleanOrderId))
                .put("status", strVal(nextStatus))
                .put("routingState", strVal(routingState))
                .put("rejectionCount", longVal(nextCount))
                .put("lastRejectedByUid", strVal(actor))
                .put("rejectedByCsv", strVal(updatedCsv))
                .put("lastRejectReason", strVal(reason == null ? "" : reason.trim()))
                .put("rejectedAt", strVal(now))
                .put("updatedAt", strVal(now));

        boolean trOk = patchDocument("transport_requests", reqId, trFields);

        JSONObject orderFields = new JSONObject()
                .put("orderStatus", strVal("REASSIGN_PENDING"))
                .put("transportRejections", longVal(nextCount))
                .put("updatedAt", strVal(now));
        boolean orderOk = patchDocument("orders", cleanOrderId, orderFields);

        createNotification(
                "NOTIF-TR-REJECT-" + cleanOrderId + "-" + nextCount,
                "TRANSPORT",
                cleanOrderId,
                "",
                "TRANSPORT_REASSIGN",
                "Order " + cleanOrderId + " rejected by transport manager; routed to next manager.",
                0.0
        );

        return trOk || orderOk;
    }

    private double extractOrderLitresOrCount(JSONObject orderFields) {
        if (orderFields == null) return 0.0;
        JSONObject itemsField = orderFields.optJSONObject("items");
        JSONObject arrObj = itemsField != null ? itemsField.optJSONObject("arrayValue") : null;
        JSONArray values = arrObj != null ? arrObj.optJSONArray("values") : null;
        if (values == null) return 0.0;

        double total = 0.0;
        for (int i = 0; i < values.length(); i++) {
            JSONObject mapVal = values.optJSONObject(i);
            JSONObject itemFields = (mapVal != null && mapVal.optJSONObject("mapValue") != null)
                    ? mapVal.optJSONObject("mapValue").optJSONObject("fields")
                    : null;
            if (itemFields == null) continue;
            JSONObject qtyObj = itemFields.optJSONObject("quantity");
            double qty = qtyObj != null ? qtyObj.optLong("integerValue", 1L) : 1.0;
            total += qty;
        }
        return total;
    }

    private String appendUniqueCsv(String existingCsv, String value) {
        if (value == null || value.isBlank()) return existingCsv == null ? "" : existingCsv;
        List<String> parts = new ArrayList<>();
        if (existingCsv != null && !existingCsv.isBlank()) {
            for (String p : existingCsv.split(",")) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty() && !parts.contains(trimmed)) {
                    parts.add(trimmed);
                }
            }
        }
        if (!parts.contains(value.trim())) {
            parts.add(value.trim());
        }
        return String.join(",", parts);
    }

    // ==================== PAYMENTS ====================

    public boolean upsertPayment(
            String paymentId,
            String orderId,
            double amount,
            String status
    ) {
        JSONObject fields = new JSONObject()
                .put("paymentId", strVal(paymentId))
                .put("orderId", strVal(orderId))
                .put("amount", doubleVal(amount))
                .put("status", strVal(status))
                .put("date", strVal(LocalDate.now().toString()))
                .put("createdAt", strVal(Instant.now().toString()));
        return patchDocument("payments", paymentId, fields);
    }

    public boolean markPaymentPaid(String paymentId, String paidAtIso) {
        if (paymentId == null || paymentId.isBlank()) {
            return false;
        }
        JSONObject fields = new JSONObject()
                .put("status", strVal("Paid"))
                .put("paidAt", strVal(paidAtIso == null ? Instant.now().toString() : paidAtIso));
        return patchDocument("payments", paymentId, fields);
    }

    public JSONArray fetchPayments() {
        return listDocuments("payments");
    }

    // ==================== NOTIFICATIONS ====================

    public boolean createNotification(
            String notifId,
            String targetRole,
            String orderId,
            String paymentId,
            String type,
            String message,
            double amount
    ) {
        JSONObject fields = new JSONObject()
                .put("targetRole", strVal(targetRole))
                .put("orderId", strVal(orderId))
                .put("paymentId", strVal(paymentId == null ? "" : paymentId))
                .put("type", strVal(type))
                .put("message", strVal(message))
                .put("amount", doubleVal(amount))
                .put("read", boolVal(false))
                .put("createdAt", strVal(Instant.now().toString()));
        return patchDocument("notifications", notifId, fields);
    }

    public JSONArray fetchNotifications() {
        return listDocuments("notifications");
    }

    // ==================== EARNINGS ====================

    public boolean recordEarning(
            String earningId,
            String orderId,
            String paymentId,
            double amount,
            String status
    ) {
        JSONObject fields = new JSONObject()
                .put("earningId", strVal(earningId))
                .put("orderId", strVal(orderId))
                .put("paymentId", strVal(paymentId))
                .put("amount", doubleVal(amount))
                .put("status", strVal(status))
                .put("date", strVal(LocalDate.now().toString()))
                .put("createdAt", strVal(Instant.now().toString()));
        return patchDocument("earnings", earningId, fields);
    }

    public JSONArray fetchEarnings() {
        return listDocuments("earnings");
    }

    // ==================== USERS ====================

    public JSONArray fetchUsers() {
        return listDocuments("users");
    }

    // ==================== LOW-LEVEL REST HELPERS ====================

    public JSONObject getDocument(String collection, String docId) {
        return fetchDocument(collection, docId);
    }

    public JSONObject fetchDocument(String collection, String docId) {
        if (collection == null || collection.isBlank() || docId == null || docId.isBlank()) {
            return null;
        }
        try {
            String url = BASE_DOCUMENTS_URL + "/" + encodeSegment(collection.trim()) + "/"
                    + encodeSegment(docId.trim()) + "?key=" + API_KEY;

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .GET();

            applyAuthHeader(reqBuilder);

            HttpResponse<String> resp =
                    httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() == 200) {
                return new JSONObject(resp.body());
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public JSONArray listDocuments(String collection) {
        return listDocuments(collection, 100, false);
    }

    public JSONArray listDocuments(String collection, int pageSize, boolean forceRefresh) {
        String key = collection.trim();
        if (!forceRefresh) {
            CacheEntry cached = COLLECTION_CACHE.get(key);
            if (cached != null && cached.isFresh()) {
                return cached.docs;
            }
        }

        try {
            long start = System.currentTimeMillis();
            String url = BASE_DOCUMENTS_URL + "/" + encodeSegment(key)
                    + "?pageSize=" + Math.max(1, Math.min(pageSize, 200)) + "&key=" + API_KEY;

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .GET();

            applyAuthHeader(reqBuilder);

            HttpResponse<String> response =
                    httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            System.out.println("Firestore List [" + key + "] " + response.statusCode()
                    + " in " + (System.currentTimeMillis() - start) + "ms");

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.out.println("Firestore List [" + key + "] Status: " + response.statusCode());
                return null;
            }

            JSONObject root = new JSONObject(response.body());
            JSONArray docs = root.optJSONArray("documents");
            COLLECTION_CACHE.put(key, new CacheEntry(docs, System.currentTimeMillis()));
            return docs;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean patchDocument(String collection, String docId, JSONObject fields) {
        try {
            String url = BASE_DOCUMENTS_URL + "/" + encodeSegment(collection) + "/" + encodeSegment(docId)
                    + "?key=" + API_KEY;
            JSONObject body = new JSONObject().put("fields", fields);

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));

            applyAuthHeader(reqBuilder);

            HttpResponse<String> response =
                    httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                System.out.println("Firestore Patch [" + collection + "/" + docId + "] Status: "
                        + response.statusCode() + " -> " + response.body());
                return false;
            }
            invalidateCache(collection);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDocument(String collection, String docId) {
        try {
            String url = BASE_DOCUMENTS_URL + "/" + encodeSegment(collection) + "/" + encodeSegment(docId)
                    + "?key=" + API_KEY;

            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(12))
                    .DELETE();

            applyAuthHeader(reqBuilder);

            HttpResponse<String> response =
                    httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            boolean ok = response.statusCode() >= 200 && response.statusCode() < 300;
            if (ok) {
                invalidateCache(collection);
            }
            return ok;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void applyAuthHeader(HttpRequest.Builder reqBuilder) {
        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) {
            reqBuilder.header("Authorization", "Bearer " + token);
        }
    }

    private String encodeSegment(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8);
    }

    // ==================== FIELD VALUE HELPERS ====================

    public static JSONObject strVal(String v) {
        return new JSONObject().put("stringValue", v == null ? "" : v);
    }

    public static JSONObject doubleVal(double v) {
        return new JSONObject().put("doubleValue", v);
    }

    public static JSONObject numVal(double v) {
        return doubleVal(v);
    }

    public static JSONObject longVal(long v) {
        return new JSONObject().put("integerValue", v);
    }

    public static JSONObject boolVal(boolean v) {
        return new JSONObject().put("booleanValue", v);
    }

    public static String getStr(JSONObject fields, String key) {
        if (fields == null) return "";
        JSONObject obj = fields.optJSONObject(key);
        return obj == null ? "" : obj.optString("stringValue", "");
    }

    public static double getNum(JSONObject fields, String key) {
        if (fields == null) return 0.0;
        JSONObject obj = fields.optJSONObject(key);
        if (obj == null) return 0.0;
        if (obj.has("doubleValue")) return obj.optDouble("doubleValue", 0.0);
        if (obj.has("integerValue")) return obj.optLong("integerValue", 0L);
        return 0.0;
    }

    public static boolean getBool(JSONObject fields, String key, boolean fallback) {
        if (fields == null) return fallback;
        JSONObject obj = fields.optJSONObject(key);
        return obj == null ? fallback : obj.optBoolean("booleanValue", fallback);
    }

    public static String extractDocId(String resourceName, String fallback) {
        if (resourceName != null && resourceName.contains("/")) {
            return resourceName.substring(resourceName.lastIndexOf('/') + 1);
        }
        return fallback;
    }
}