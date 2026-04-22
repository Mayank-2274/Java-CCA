package com.appointmentbooking.config;

public class FirebaseConfig {

    // ── YOUR PROJECT ────────────────────────────────────────────────────────
    public static final String DATABASE_URL   = "https://java-cca-default-rtdb.firebaseio.com";

    // ── DB NODES ────────────────────────────────────────────────────────────
    public static final String NODE_APPOINTMENTS = "/appointments";
    public static final String NODE_STAFF        = "/staff";
    public static final String NODE_ROLES        = "/roles";

    // ── ADMIN CREDENTIALS (change before production!) ───────────────────────
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";

    // ── OPTIONAL AUTH TOKEN (set if your DB rules require auth) ────────────
    // Leave blank for open dev rules. Prefer setting env var below.
    public static final String AUTH_TOKEN = "";
    public static final String AUTH_TOKEN_ENV_VAR = "APPOINTMENT_APP_FIREBASE_AUTH_TOKEN";

    // Firebase Authentication (Identity Toolkit) Web API key.
    // Prefer setting via env var for security.
    public static final String FIREBASE_WEB_API_KEY = "AIzaSyD0ON1WOe1LZbYRhBDcT5ClP1Gbar1Euys";
    public static final String FIREBASE_WEB_API_KEY_ENV_VAR = "APPOINTMENT_APP_FIREBASE_WEB_API_KEY";

    // ── URL BUILDERS ────────────────────────────────────────────────────────
    public static String listUrl(String node) {
        return base(node) + authSuffix("?");
    }

    public static String itemUrl(String node, String id) {
        return DATABASE_URL + node + "/" + id + ".json" + authSuffix("?");
    }

    public static String pathUrl(String path) {
        String normalized = path.startsWith("/") ? path : "/" + path;
        return DATABASE_URL + normalized + ".json" + authSuffix("?");
    }

    public static String firebaseAuthSignUpUrl() {
        return "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=" + effectiveWebApiKey();
    }

    public static String firebaseAuthSignInUrl() {
        return "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + effectiveWebApiKey();
    }

    private static String base(String node) {
        return DATABASE_URL + node + ".json";
    }

    private static String authSuffix(String prefix) {
        String token = effectiveAuthToken();
        return token.isEmpty() ? "" : prefix + "auth=" + token;
    }

    public static boolean hasAuthToken() {
        return !effectiveAuthToken().isEmpty();
    }

    public static boolean hasWebApiKey() {
        return !effectiveWebApiKey().isEmpty();
    }

    private static String effectiveAuthToken() {
        String fromEnv = System.getenv(AUTH_TOKEN_ENV_VAR);
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        return AUTH_TOKEN == null ? "" : AUTH_TOKEN.trim();
    }

    private static String effectiveWebApiKey() {
        String fromEnv = System.getenv(FIREBASE_WEB_API_KEY_ENV_VAR);
        if (fromEnv != null && !fromEnv.trim().isEmpty()) {
            return fromEnv.trim();
        }
        return FIREBASE_WEB_API_KEY == null ? "" : FIREBASE_WEB_API_KEY.trim();
    }
}