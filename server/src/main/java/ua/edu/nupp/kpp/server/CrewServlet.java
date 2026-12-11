package ua.edu.nupp.kpp.server;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class CrewServlet extends JsonServlet {
    private final CrewService service = new CrewService();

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
                    Crew c = read(req);
                    service.add(c);
                    return c;
                }
                case "update": {
                    Crew c = read(req);
                    c.setId(longParam(req, "id"));
                    service.update(c);
                    return service.getById(c.getId());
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

    private Crew read(HttpServletRequest req) {
        Crew c = new Crew();
        c.setName(text(req, "name"));
        c.setSpecialization(text(req, "specialization"));
        return c;
    }
}
