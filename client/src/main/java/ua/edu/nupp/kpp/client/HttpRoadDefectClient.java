package ua.edu.nupp.kpp.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Єдина точка зв'язку JavaFX із сервером: формує URL, кодує параметри,
 * надсилає GET/POST і перетворює JSON у клієнтські моделі.
 * Тут немає ні JDBC, ні SQL.
 */
public class HttpRoadDefectClient {
    private static final String BASE = "http://localhost:8080/road-defects-server";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    // ---------- Локації ----------

    public List<Location> getLocations() {
        return Arrays.asList(read(get("/locations"), Location[].class));
    }

    public void addLocation(Location l) {
        post("/locations", locationParams("add", l));
    }

    public void updateLocation(Location l) {
        Map<String, String> p = locationParams("update", l);
        p.put("id", String.valueOf(l.getId()));
        post("/locations", p);
    }

    public void deleteLocation(long id) {
        post("/locations", idParams("delete", id));
    }

    // ---------- Дефекти ----------

    public List<Defect> getDefects() {
        return Arrays.asList(read(get("/defects"), Defect[].class));
    }

    public void addDefect(Defect d) {
        post("/defects", defectParams("add", d));
    }

    public void updateDefect(Defect d) {
        Map<String, String> p = defectParams("update", d);
        p.put("id", String.valueOf(d.getId()));
        post("/defects", p);
    }

    public void deleteDefect(long id) {
        post("/defects", idParams("delete", id));
    }

    /** Клієнт лише передає бажаний стан; допустимість переходу перевіряє сервер. */
    public void changeDefectState(long id, DefectState state) {
        Map<String, String> p = idParams("transition", id);
        p.put("state", state.name());
        post("/defects", p);
    }

    // ---------- Наряди на роботи ----------

    public List<WorkOrder> getWorkOrders() {
        return Arrays.asList(read(get("/workorders"), WorkOrder[].class));
    }

    public void addWorkOrder(WorkOrder w) {
        post("/workorders", workOrderParams("add", w));
    }

    public void updateWorkOrder(WorkOrder w) {
        Map<String, String> p = workOrderParams("update", w);
        p.put("id", String.valueOf(w.getId()));
        post("/workorders", p);
    }

    public void deleteWorkOrder(long id) {
        post("/workorders", idParams("delete", id));
    }

    // ---------- Бригади ----------

    public List<Crew> getCrews() {
        return Arrays.asList(read(get("/crews"), Crew[].class));
    }

    public void addCrew(Crew c) {
        post("/crews", crewParams("add", c));
    }

    public void updateCrew(Crew c) {
        Map<String, String> p = crewParams("update", c);
        p.put("id", String.valueOf(c.getId()));
        post("/crews", p);
    }

    public void deleteCrew(long id) {
        post("/crews", idParams("delete", id));
    }

    // ---------- Формування параметрів ----------

    private Map<String, String> idParams(String action, long id) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("id", String.valueOf(id));
        return p;
    }

    private Map<String, String> locationParams(String action, Location l) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("code", nullToEmpty(l.getCode()));
        p.put("street", nullToEmpty(l.getStreet()));
        p.put("district", nullToEmpty(l.getDistrict()));
        return p;
    }

    private Map<String, String> crewParams(String action, Crew c) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("name", nullToEmpty(c.getName()));
        p.put("specialization", nullToEmpty(c.getSpecialization()));
        return p;
    }

    private Map<String, String> defectParams(String action, Defect d) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("locationId", String.valueOf(d.getLocationId()));
        p.put("defectType", nullToEmpty(d.getDefectType()));
        p.put("trafficPerDay", String.valueOf(d.getTrafficPerDay()));
        p.put("capacityPerDay", String.valueOf(d.getCapacityPerDay()));
        p.put("severityScore", String.valueOf(d.getSeverityScore()));
        p.put("accidentScore", String.valueOf(d.getAccidentScore()));
        return p;
    }

    private Map<String, String> workOrderParams(String action, WorkOrder w) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("action", action);
        p.put("defectId", String.valueOf(w.getDefectId()));
        p.put("crewId", String.valueOf(w.getCrewId()));
        p.put("description", nullToEmpty(w.getDescription()));
        p.put("plannedDate", nullToEmpty(w.getPlannedDate()));
        return p;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    // ---------- HTTP ----------

    private String get(String path) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        return send(request);
    }

    private String post(String path, Map<String, String> params) {
        String body = params.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        return send(request);
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = http.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 400) {
                throw new IllegalStateException(
                        errorMessage(response.body(), response.statusCode()));
            }
            return response.body();
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не вдалося звернутися до сервера: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Запит було перервано", e);
        }
    }

    /** Дістає текст із JSON {"error": "..."}; якщо його немає — повертає код HTTP. */
    private String errorMessage(String body, int status) {
        try {
            JsonNode node = mapper.readTree(body);
            if (node != null && node.hasNonNull("error")) {
                return node.get("error").asText();
            }
        } catch (IOException ignored) {
            // тіло відповіді не є JSON — повідомляємо лише код
        }
        return "Помилка сервера, HTTP " + status;
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (IOException e) {
            throw new IllegalStateException("Некоректна JSON-відповідь сервера", e);
        }
    }
}
