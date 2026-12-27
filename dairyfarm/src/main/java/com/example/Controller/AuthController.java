 

package com.example.Controller;

import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AuthController {

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";

    private static final String SIGN_UP_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + API_KEY;
    private static final String SIGN_IN_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + API_KEY;
    private static final String RESET_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=" + API_KEY;
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public record AuthResult(boolean ok, String message) {}

    public static final class Session {
        private static String uid = "";
        private static String email = "";
        private static String name = "";
        private static String role = "";
        private static String idToken = "";

        private Session() {}

        public static void set(String u, String e, String n, String r, String token) {
            uid = u != null ? u : "";
            email = e != null ? e : "";
            name = n != null ? n : "";
            role = r != null ? r : "";
            idToken = token != null ? token : "";
        }

        public static String getUid() {
            return uid;
        }

        public static String getEmail() {
            return email;
        }

        public static String getName() {
            return name;
        }

        public static String getRole() {
            return role;
        }

        public static String getIdToken() {
            return idToken;
        }

        public static void clear() {
            uid = "";
            email = "";
            name = "";
            role = "";
            idToken = "";
        }
    }

    public boolean signUp(String email, String password) {
        JSONObject payload = new JSONObject()
                .put("email", email)
                .put("password", password)
                .put("returnSecureToken", true);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SIGN_UP_URL))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response =
                    HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("SignUp Status: " + response.statusCode());
            if (response.statusCode() == 200) {
                JSONObject body = new JSONObject(response.body());
                Session.set(
                        body.optString("localId", ""),
                        body.optString("email", email),
                        "",
                        "",
                        body.optString("idToken", "")
                );
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean signIn(String email, String password) {
        AuthResult res = signInInternal(email, password);
        return res.ok();
    }

    public AuthResult loginWithRoleCheck(String email, String password, String expectedRole) {
        AuthResult auth = signInInternal(email, password);
        if (!auth.ok()) {
            return auth;
        }

        String uid = Session.getUid();
        String token = Session.getIdToken();
        if (uid == null || uid.isBlank()) {
            return new AuthResult(false, "Could not resolve user UID.");
        }

        try {
            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(FIRESTORE_BASE + "/users/" + uid + "?key=" + API_KEY))
                    .timeout(Duration.ofSeconds(20))
                    .GET();
            if (token != null && !token.isBlank()) {
                reqBuilder.header("Authorization", "Bearer " + token);
            }

            HttpResponse<String> resp =
                    HTTP_CLIENT.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() != 200) {
                return new AuthResult(false, "User profile not found in Firestore (HTTP " + resp.statusCode() + ").");
            }

            JSONObject doc = new JSONObject(resp.body());
            JSONObject fields = doc.optJSONObject("fields");
            String role = extractFieldString(fields, "role");
            String name = extractFieldString(fields, "name");
            if (name.isBlank()) {
                name = extractFieldString(fields, "fullName");
            }

            if (!roleMatches(role, expectedRole)) {
                Session.clear();
                return new AuthResult(
                        false,
                        "Access denied: account role '" + (role.isBlank() ? "none" : role)
                                + "' is not authorized for " + expectedRole + "."
                );
            }

            Session.set(uid, Session.getEmail(), name, role, token);
            return new AuthResult(true, "Login successful.");
        } catch (Exception e) {
            Session.clear();
            return new AuthResult(false, "Role verification failed: " + e.getMessage());
        }
    }

    public AuthResult sendPasswordReset(String email) {
        JSONObject payload = new JSONObject()
                .put("requestType", "PASSWORD_RESET")
                .put("email", email);
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(RESET_URL))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response =
                    HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return new AuthResult(true, "Password reset email sent to " + email + ".");
            }
            JSONObject err = safeJson(response.body());
            String msg = err.optJSONObject("error") != null
                    ? err.optJSONObject("error").optString("message", "Reset failed.")
                    : "Reset failed.";
            return new AuthResult(false, msg);
        } catch (Exception e) {
            return new AuthResult(false, "Reset error: " + e.getMessage());
        }
    }

    private AuthResult signInInternal(String email, String password) {
        JSONObject payload = new JSONObject()
                .put("email", email)
                .put("password", password)
                .put("returnSecureToken", true);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SIGN_IN_URL))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                    .build();

            HttpResponse<String> response =
                    HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JSONObject body = new JSONObject(response.body());
                Session.set(
                        body.optString("localId", ""),
                        body.optString("email", email),
                        body.optString("displayName", ""),
                        "",
                        body.optString("idToken", "")
                );
                return new AuthResult(true, "Signed in.");
            }

            JSONObject err = safeJson(response.body());
            String msg = err.optJSONObject("error") != null
                    ? err.optJSONObject("error").optString("message", "Invalid credentials.")
                    : "Invalid credentials.";
            return new AuthResult(false, msg);
        } catch (Exception e) {
            return new AuthResult(false, "Authentication failed: " + e.getMessage());
        }
    }

    private static boolean roleMatches(String actualRole, String expectedRole) {
        if (actualRole == null || expectedRole == null) return false;
        String a = actualRole.trim().toLowerCase().replace(" ", "_");
        String e = expectedRole.trim().toLowerCase().replace(" ", "_");
        if (a.equals(e)) return true;
        if ("transport".equals(e) && ("transport_manager".equals(a) || "transport".equals(a))) {
            return true;
        }
        return false;
    }

    private static String extractFieldString(JSONObject fields, String key) {
        if (fields == null) return "";
        JSONObject obj = fields.optJSONObject(key);
        if (obj == null) return "";
        return obj.optString("stringValue", "");
    }

    private static JSONObject safeJson(String body) {
        try {
            return new JSONObject(body);
        } catch (Exception ignored) {
            return new JSONObject();
        }
    }
}