package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.logging.Logger;

public class LocationService {
    private static final Logger LOG =
            Logger.getLogger(LocationService.class.getName());

    private final LocationDAO dao = new LocationDAO();

    public List<Location> getAll() throws SQLException {
        return dao.getAll();
    }

    public Location getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(Location l) throws SQLException {
        validate(l);
        dao.add(l);
        LOG.info("Додано локацію");
    }

    public void update(Location l) throws SQLException {
        validate(l);
        if (l.getId() == null || dao.getById(l.getId()) == null) {
            throw new IllegalArgumentException("Локацію не знайдено");
        }
        dao.update(l);
        LOG.info("Оновлено локацію");
    }

    public void delete(long id) throws SQLException {
        try {
            dao.delete(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Неможливо видалити локацію: для неї існують дефекти");
        }
        LOG.info("Видалено локацію");
    }

    public static void validate(Location l) {
        if (l == null || blank(l.getCode()) || blank(l.getStreet())
                || blank(l.getDistrict())) {
            throw new IllegalArgumentException(
                    "Усі поля локації є обов'язковими");
        }
    }

    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}
