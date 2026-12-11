package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class WorkOrderServlet extends JsonServlet {
    private final WorkOrderService service = new WorkOrderService();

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
                    WorkOrder w = read(req);
                    service.add(w);
                    return w;
                }
                case "update": {
                    WorkOrder w = read(req);
                    w.setId(longParam(req, "id"));
                    service.update(w);
                    return service.getById(w.getId());
                }
                case "delete": {
                    long id = longParam(req, "id");
                    service.delete(id);
                    return Map.of("deleted", id);
                }
                default:
                    throw unknownAction(action);
            }
        });
    }

    private WorkOrder read(HttpServletRequest req) {
        WorkOrder w = new WorkOrder();
        w.setDefectId(longParam(req, "defectId"));
        w.setCrewId(longParam(req, "crewId"));
        w.setDescription(text(req, "description"));
        String planned = text(req, "plannedDate");
        w.setPlannedDate(planned == null || planned.isEmpty() ? null : planned);
        return w;
    }
}
