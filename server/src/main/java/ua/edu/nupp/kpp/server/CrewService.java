package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.logging.Logger;

public class CrewService {
    private static final Logger LOG =
            Logger.getLogger(CrewService.class.getName());

    private final CrewDAO dao = new CrewDAO();

    public List<Crew> getAll() throws SQLException {
        return dao.getAll();
    }

    public Crew getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Crew c) throws SQLException {
        validate(c);
        dao.add(c);
        LOG.info("Додано бригаду");
    }

    public void update(Crew c) throws SQLException {
        validate(c);
        if (c.getId() == null || dao.getById(c.getId()) == null) {
            throw new IllegalArgumentException("Бригаду не знайдено");
        }
        dao.update(c);
        LOG.info("Оновлено бригаду");
    }

    public void delete(long id) throws SQLException {
        try {
            dao.delete(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Неможливо видалити бригаду: для неї існують наряди на роботи");
        }
        LOG.info("Видалено бригаду");
    }

    public static void validate(Crew c) {
        if (c == null || blank(c.getName()) || blank(c.getSpecialization())) {
            throw new IllegalArgumentException(
                    "Назва і спеціалізація бригади є обов'язковими");
        }
    }

    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}
