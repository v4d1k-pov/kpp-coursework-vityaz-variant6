package ua.edu.nupp.kpp.server;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Спільна основа для Servlet: JSON-відповідь, технічне читання параметрів
 * та єдина обробка помилок (400 — помилка даних, 500 — помилка сервера).
 * Предметні правила тут не перевіряються — це робота Service.
 */
public abstract class JsonServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(JsonServlet.class.getName());

    protected final ObjectMapper mapper = new ObjectMapper();

    /** Дія, що повертає об'єкт для серіалізації у JSON. */
    @FunctionalInterface
    protected interface Action {
        Object run() throws Exception;
    }

    protected void handle(HttpServletRequest req, HttpServletResponse resp,
                          Action action) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            writeJson(resp, 200, action.run());
        } catch (IllegalArgumentException e) {
            LOG.warning("Некоректний запит: " + e.getMessage());
            writeError(resp, 400, e.getMessage());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Помилка сервера", e);
            writeError(resp, 500, "Внутрішня помилка сервера");
        }
    }

    protected void writeJson(HttpServletResponse resp, int status, Object data)
            throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        mapper.writeValue(resp.getWriter(), data);
    }

    protected void writeError(HttpServletResponse resp, int status, String message)
            throws IOException {
        writeJson(resp, status, Map.of("error", message == null ? "Помилка" : message));
    }

    protected static String actionOf(HttpServletRequest req) {
        String action = req.getParameter("action");
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Не вказано дію (action)");
        }
        return action.trim();
    }

    protected static String text(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? null : value.trim();
    }

    protected static long longParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Параметр «" + name + "» є обов'язковим");
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Параметр «" + name + "» має бути цілим числом");
        }
    }

    protected static double doubleParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Параметр «" + name + "» є обов'язковим");
        }
        try {
            double number = Double.parseDouble(value.trim().replace(',', '.'));
            if (!Double.isFinite(number)) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Параметр «" + name + "» має бути числом");
        }
    }

    protected static DefectState stateParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Параметр «" + name + "» є обов'язковим");
        }
        try {
            return DefectState.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Невідомий стан дефекту: " + value);
        }
    }

    protected static IllegalArgumentException unknownAction(String action) {
        return new IllegalArgumentException("Невідома дія: " + action);
    }
}
