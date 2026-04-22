package com.appointmentbooking.service;

import com.appointmentbooking.config.FirebaseConfig;
import com.appointmentbooking.model.Appointment;
import com.appointmentbooking.model.Staff;
import org.json.JSONObject;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Communicates with Firebase Realtime DB via the REST API.
 * All methods are blocking – call them from a SwingWorker thread.
 */
public class FirebaseService {

    private static final FirebaseService INSTANCE = new FirebaseService();
    public  static FirebaseService getInstance() { return INSTANCE; }
    private FirebaseService() {}

    // ══════════════════════════════════════════════════════════════════
    // HTTP helpers
    // ══════════════════════════════════════════════════════════════════

    private String http(String method, String url, String body) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(12_000);
        conn.setReadTimeout(12_000);

        if (body != null) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }

        int code = conn.getResponseCode();
        if (code >= 400) {
            String errorBody = readStream(conn.getErrorStream());
            if (code == HttpURLConnection.HTTP_UNAUTHORIZED) {
                String hint = "Firebase rejected the request (401). " +
                    "Set env var " + FirebaseConfig.AUTH_TOKEN_ENV_VAR +
                    " or populate FirebaseConfig.AUTH_TOKEN.";
                throw new IOException("HTTP 401 on " + method + " " + url + " | " + hint +
                    (errorBody.isEmpty() ? "" : " | Response: " + errorBody));
            }
            throw new IOException("HTTP " + code + " on " + method + " " + url +
                (errorBody.isEmpty() ? "" : " | Response: " + errorBody));
        }
        try (InputStream is = conn.getInputStream()) {
            return readStream(is);
        }
    }

    private String readStream(InputStream is) throws IOException {
        if (is == null) {
            return "";
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    private String GET(String url)                    throws IOException { return http("GET",    url, null); }
    private String POST(String url, String json)      throws IOException { return http("POST",   url, json); }
    private String PUT(String url, String json)       throws IOException { return http("PUT",    url, json); }
    private String PATCH(String url, String json)     throws IOException { return http("PATCH",  url, json); }
    private void   DELETE(String url)                 throws IOException { http("DELETE", url, null); }

    // ══════════════════════════════════════════════════════════════════
    // APPOINTMENT CRUD
    // ══════════════════════════════════════════════════════════════════

    /** Saves a new appointment and returns the Firebase-generated ID. */
    public String saveAppointment(Appointment a) throws IOException {
        String resp = POST(FirebaseConfig.listUrl(FirebaseConfig.NODE_APPOINTMENTS),
                           toJson(a).toString());
        return new JSONObject(resp).getString("name");
    }

    public void updateAppointment(Appointment a) throws IOException {
        PUT(FirebaseConfig.itemUrl(FirebaseConfig.NODE_APPOINTMENTS, a.getId()),
            toJson(a).toString());
    }

    public void updateStatus(String apptId, String status) throws IOException {
        PATCH(FirebaseConfig.itemUrl(FirebaseConfig.NODE_APPOINTMENTS, apptId),
              new JSONObject().put("status", status).toString());
    }

    public void deleteAppointment(String apptId) throws IOException {
        DELETE(FirebaseConfig.itemUrl(FirebaseConfig.NODE_APPOINTMENTS, apptId));
    }

    public List<Appointment> getAllAppointments() throws IOException {
        String raw = GET(FirebaseConfig.listUrl(FirebaseConfig.NODE_APPOINTMENTS));
        List<Appointment> list = new ArrayList<>();
        if (raw == null || raw.equals("null")) return list;
        JSONObject root = new JSONObject(raw);
        for (String key : root.keySet()) {
            list.add(fromJsonAppt(key, root.getJSONObject(key)));
        }
        list.sort(Comparator.comparing(Appointment::getDate)
                            .thenComparing(Appointment::getTimeSlot));
        return list;
    }

    public List<Appointment> getUpcomingAppointments() throws IOException {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : getAllAppointments()) {
            if ("UPCOMING".equals(a.getStatus()) && a.getDate().compareTo(today) >= 0)
                result.add(a);
        }
        return result;
    }

    public List<Appointment> getTodaysAppointments() throws IOException {
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : getAllAppointments()) {
            if (a.getDate().equals(today)) result.add(a);
        }
        return result;
    }

    // ══════════════════════════════════════════════════════════════════
    // STAFF CRUD
    // ══════════════════════════════════════════════════════════════════

    public String saveStaff(Staff s) throws IOException {
        String resp = POST(FirebaseConfig.listUrl(FirebaseConfig.NODE_STAFF),
                           staffToJson(s).toString());
        return new JSONObject(resp).getString("name");
    }

    /**
     * Creates the Firebase Auth account first, then stores the staff profile in DB.
     * Firebase Auth uses email+password, while DB keeps username for staff login input.
     */
    public String saveStaffWithAuth(Staff s, String plainPassword) throws IOException {
        if (s.getEmail() == null || s.getEmail().trim().isEmpty()) {
            throw new IOException("Email is required for Firebase Auth staff accounts.");
        }
        createStaffAuthAccount(s.getEmail().trim(), plainPassword);
        s.setPasswordHash("");
        return saveStaff(s);
    }

    public void updateStaff(Staff s) throws IOException {
        PUT(FirebaseConfig.itemUrl(FirebaseConfig.NODE_STAFF, s.getId()),
            staffToJson(s).toString());
    }

    public void deleteStaff(String staffId) throws IOException {
        DELETE(FirebaseConfig.itemUrl(FirebaseConfig.NODE_STAFF, staffId));
    }

    public List<Staff> getAllStaff() throws IOException {
        String raw = GET(FirebaseConfig.listUrl(FirebaseConfig.NODE_STAFF));
        List<Staff> list = new ArrayList<>();
        if (raw == null || raw.equals("null")) return list;
        JSONObject root = new JSONObject(raw);
        for (String key : root.keySet()) {
            list.add(fromJsonStaff(key, root.getJSONObject(key)));
        }
        list.sort(Comparator.comparing(Staff::getName));
        return list;
    }

    public Staff getStaffById(String staffId) throws IOException {
        if (staffId == null || staffId.trim().isEmpty()) {
            return null;
        }
        String raw = GET(FirebaseConfig.itemUrl(FirebaseConfig.NODE_STAFF, staffId));
        if (raw == null || raw.equals("null")) {
            return null;
        }
        return fromJsonStaff(staffId, new JSONObject(raw));
    }

    public Staff findStaffByUsername(String username) throws IOException {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        String lookup = username.trim();
        return getAllStaff().stream()
            .filter(s -> s.getUsername() != null && s.getUsername().equalsIgnoreCase(lookup))
            .findFirst()
            .orElse(null);
    }

    /**
     * Authenticates staff using Firebase Auth email/password after resolving username.
     * Returns the matching active staff record if authentication succeeds.
     */
    public Staff authenticateStaff(String username, String password) throws IOException {
        ensureFirebaseAuthConfigured();

        Staff staff = findStaffByUsername(username);
        if (staff == null || !staff.isActive()) {
            return null;
        }
        if (staff.getEmail() == null || staff.getEmail().trim().isEmpty()) {
            throw new IOException("Staff account is missing email in Firebase DB.");
        }

        boolean ok = signInWithEmailPassword(staff.getEmail().trim(), password);
        return ok ? staff : null;
    }

    /**
     * Returns staff who are both marked available on (date, slot) AND not
     * already booked for that slot.
     */
    public List<Staff> getAvailableStaff(String date, String slot) throws IOException {
        List<Staff> all   = getAllStaff();
        List<Appointment> booked = getAllAppointments();

        Set<String> bookedStaffIds = new HashSet<>();
        for (Appointment a : booked) {
            if (a.getDate().equals(date) && a.getTimeSlot().equals(slot)
                    && !"CANCELLED".equals(a.getStatus())) {
                bookedStaffIds.add(a.getStaffId());
            }
        }

        List<Staff> available = new ArrayList<>();
        for (Staff s : all) {
            if (s.isActive()
                    && s.isAvailableAt(date, slot)
                    && !bookedStaffIds.contains(s.getId())) {
                available.add(s);
            }
        }
        return available;
    }

    /** Overwrites the availability for one specific date. */
    public void saveAvailability(String staffId, String date, Set<String> slots) throws IOException {
        JSONObject slotMap = new JSONObject();
        for (String s : slots) slotMap.put(s, true);

        String datePath = FirebaseConfig.NODE_STAFF + "/" + staffId + "/availability/" + date;
        PUT(FirebaseConfig.pathUrl(datePath), slotMap.toString());
    }

    // ══════════════════════════════════════════════════════════════════
    // ROLES
    // ══════════════════════════════════════════════════════════════════

    public List<String> getRoles() throws IOException {
        String raw = GET(FirebaseConfig.listUrl(FirebaseConfig.NODE_ROLES));
        List<String> roles = new ArrayList<>();
        if (raw == null || raw.equals("null")) {
            roles.addAll(Arrays.asList("Consultant", "Senior Consultant", "Manager", "Analyst", "Partner"));
            return roles;
        }
        JSONObject root = new JSONObject(raw);
        for (String key : root.keySet()) roles.add(root.getString(key));
        Collections.sort(roles);
        return roles;
    }

    public void saveRole(String role) throws IOException {
        POST(FirebaseConfig.listUrl(FirebaseConfig.NODE_ROLES),
             "\"" + role + "\"");
    }

    // ══════════════════════════════════════════════════════════════════
    // JSON serialisation helpers
    // ══════════════════════════════════════════════════════════════════

    private JSONObject toJson(Appointment a) {
        return new JSONObject()
            .put("clientName",  a.getClientName())
            .put("clientPhone", a.getClientPhone())
            .put("clientEmail", a.getClientEmail())
            .put("serviceType", a.getServiceType())
            .put("department",  a.getDepartment())
            .put("reason",      a.getReason())
            .put("staffId",     a.getStaffId())
            .put("staffName",   a.getStaffName())
            .put("date",        a.getDate())
            .put("timeSlot",    a.getTimeSlot())
            .put("status",      a.getStatus())
            .put("createdAt",   a.getCreatedAt())
            .put("notes",       a.getNotes() != null ? a.getNotes() : "");
    }

    private Appointment fromJsonAppt(String id, JSONObject o) {
        Appointment a = new Appointment();
        a.setId(id);
        a.setClientName (o.optString("clientName",  ""));
        a.setClientPhone(o.optString("clientPhone", ""));
        a.setClientEmail(o.optString("clientEmail", ""));
        a.setServiceType(o.optString("serviceType", ""));
        a.setDepartment (o.optString("department",  ""));
        a.setReason     (o.optString("reason",      ""));
        a.setStaffId    (o.optString("staffId",     ""));
        a.setStaffName  (o.optString("staffName",   ""));
        a.setDate       (o.optString("date",        ""));
        a.setTimeSlot   (o.optString("timeSlot",    ""));
        a.setStatus     (o.optString("status",      "UPCOMING"));
        a.setCreatedAt  (o.optLong  ("createdAt",    0L));
        a.setNotes      (o.optString("notes",       ""));
        return a;
    }

    private JSONObject staffToJson(Staff s) {
        JSONObject avail = new JSONObject();
        if (s.getAvailability() != null) {
            s.getAvailability().forEach((date, slots) -> {
                JSONObject slotMap = new JSONObject();
                slots.forEach(slot -> slotMap.put(slot, true));
                avail.put(date, slotMap);
            });
        }
        return new JSONObject()
            .put("name",         s.getName())
            .put("role",         s.getRole())
            .put("email",        s.getEmail())
            .put("phone",        s.getPhone())
            .put("username",     s.getUsername() != null ? s.getUsername() : "")
            .put("passwordHash", s.getPasswordHash() != null ? s.getPasswordHash() : "")
            .put("active",       s.isActive())
            .put("availability", avail);
    }

    private Staff fromJsonStaff(String id, JSONObject o) {
        Staff s = new Staff();
        s.setId    (id);
        s.setName  (o.optString ("name",   ""));
        s.setRole  (o.optString ("role",   ""));
        s.setEmail (o.optString ("email",  ""));
        s.setPhone (o.optString ("phone",  ""));
        s.setUsername(o.optString("username", ""));
        s.setPasswordHash(o.optString("passwordHash", ""));
        s.setActive(o.optBoolean("active", true));

        Map<String, Set<String>> avail = new HashMap<>();
        if (o.has("availability")) {
            JSONObject availObj = o.getJSONObject("availability");
            for (String date : availObj.keySet()) {
                Set<String> slots = new LinkedHashSet<>();
                JSONObject slotMap = availObj.getJSONObject(date);
                for (String slot : slotMap.keySet()) {
                    if (slotMap.optBoolean(slot, false)) slots.add(slot);
                }
                avail.put(date, slots);
            }
        }
        s.setAvailability(avail);
        return s;
    }

    private void ensureFirebaseAuthConfigured() throws IOException {
        if (!FirebaseConfig.hasWebApiKey()) {
            throw new IOException(
                "Firebase Auth API key is missing. Set env var " +
                FirebaseConfig.FIREBASE_WEB_API_KEY_ENV_VAR +
                " or FirebaseConfig.FIREBASE_WEB_API_KEY.");
        }
    }

    private void createStaffAuthAccount(String email, String password) throws IOException {
        ensureFirebaseAuthConfigured();

        JSONObject payload = new JSONObject()
            .put("email", email)
            .put("password", password)
            .put("returnSecureToken", true);

        try {
            POST(FirebaseConfig.firebaseAuthSignUpUrl(), payload.toString());
        } catch (IOException ex) {
            String msg = ex.getMessage() == null ? "" : ex.getMessage();
            if (msg.contains("EMAIL_EXISTS")) {
                throw new IOException("Firebase Auth user already exists for this email.");
            }
            throw new IOException("Failed to create Firebase Auth user: " + simplifyAuthError(ex));
        }
    }

    private boolean signInWithEmailPassword(String email, String password) throws IOException {
        JSONObject payload = new JSONObject()
            .put("email", email)
            .put("password", password)
            .put("returnSecureToken", true);

        try {
            POST(FirebaseConfig.firebaseAuthSignInUrl(), payload.toString());
            return true;
        } catch (IOException ex) {
            String msg = ex.getMessage() == null ? "" : ex.getMessage();
            if (msg.contains("INVALID_LOGIN_CREDENTIALS")
                || msg.contains("EMAIL_NOT_FOUND")
                || msg.contains("INVALID_PASSWORD")
                || msg.contains("USER_DISABLED")) {
                return false;
            }
            throw new IOException("Failed to authenticate with Firebase Auth: " + simplifyAuthError(ex));
        }
    }

    private String simplifyAuthError(IOException ex) {
        String msg = ex.getMessage();
        if (msg == null || msg.isEmpty()) {
            return "Unknown Firebase Auth error.";
        }
        if (msg.contains("Response:")) {
            return msg.substring(msg.indexOf("Response:") + "Response:".length()).trim();
        }
        return msg;
    }
}