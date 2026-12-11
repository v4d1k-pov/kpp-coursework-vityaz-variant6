package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class DefectServlet extends JsonServlet {
    private final DefectService service = new DefectService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        handle(req, resp, service::getAll);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        handle(req, resp, () -> {
            String action = actionOf(req);
            switch (action) {
                case "add": {
                    Defect d = read(req);
                    service.add(d);
                    return d;
                }
                case "update": {
                    Defect d = read(req);
                    d.setId(longParam(req, "id"));
                    service.update(d);
                    return service.getById(d.getId());
                }
                case "delete": {
                    long id = longParam(req, "id");
                    service.delete(id);
                    return Map.of("deleted", id);
                }
                case "transition": {
                    long id = longParam(req, "id");
                    DefectState next = stateParam(req, "state");
                    service.changeState(id, next);
                    return service.getById(id);
                }
                default:
                    throw unknownAction(action);
            }
        });
    }

    /** Лише технічне перетворення параметрів; F1, I і стан визначає Service. */
    private Defect read(HttpServletRequest req) {
        Defect d = new Defect();
        d.setLocationId(longParam(req, "locationId"));
        d.setDefectType(text(req, "defectType"));
        d.setTrafficPerDay(doubleParam(req, "trafficPerDay"));
        d.setCapacityPerDay(doubleParam(req, "capacityPerDay"));
        d.setSeverityScore(doubleParam(req, "severityScore"));
        d.setAccidentScore(doubleParam(req, "accidentScore"));
        return d;
    }
}
