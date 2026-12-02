package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class WorkOrderService {
    private static final Logger LOG =
            Logger.getLogger(WorkOrderService.class.getName());

    private final WorkOrderDAO dao = new WorkOrderDAO();
    private final DefectDAO defectDAO = new DefectDAO();
    private final CrewDAO crewDAO = new CrewDAO();

    public List<WorkOrder> getAll() throws SQLException {
        return dao.getAll();
    }

    public WorkOrder getById(long id) throws SQLException {
        return dao.getById(id);
    }

    public void add(WorkOrder w) throws SQLException {
        validate(w);
        requireDefect(w.getDefectId());
        requireCrew(w.getCrewId());
        dao.add(w);
        LOG.info("Створено наряд на роботи");
    }

    public void update(WorkOrder w) throws SQLException {
        validate(w);
        requireDefect(w.getDefectId());
        requireCrew(w.getCrewId());
        if (w.getId() == null || dao.getById(w.getId()) == null) {
            throw new IllegalArgumentException("Наряд на роботи не знайдено");
        }
        dao.update(w);
        LOG.info("Оновлено наряд на роботи");
    }

    public void delete(long id) throws SQLException {
        dao.delete(id);
        LOG.info("Видалено наряд на роботи");
    }

    public static void validate(WorkOrder w) {
        if (w == null || w.getDefectId() <= 0 || w.getCrewId() <= 0
                || w.getDescription() == null || w.getDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Некоректні дані наряду на роботи");
        }
    }

    private void requireDefect(long id) throws SQLException {
        if (defectDAO.getById(id) == null) {
            throw new IllegalArgumentException("Дефект не знайдено");
        }
    }

    private void requireCrew(long id) throws SQLException {
        if (crewDAO.getById(id) == null) {
            throw new IllegalArgumentException("Бригаду не знайдено");
        }
    }
}
