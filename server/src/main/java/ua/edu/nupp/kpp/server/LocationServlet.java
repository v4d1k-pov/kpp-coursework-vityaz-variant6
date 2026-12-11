package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class LocationServlet extends JsonServlet {
    private final LocationService service = new LocationService();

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
                    Location l = read(req);
                    service.add(l);
                    return l;
                }
                case "update": {
                    Location l = read(req);
                    l.setId(longParam(req, "id"));
                    service.update(l);
                    return service.getById(l.getId());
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

    private Location read(HttpServletRequest req) {
        Location l = new Location();
        l.setCode(text(req, "code"));
        l.setStreet(text(req, "street"));
        l.setDistrict(text(req, "district"));
        return l;
    }
}
