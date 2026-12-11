package ua.edu.nupp.kpp.server;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.logging.Logger;

public class DefectService {
    private static final Logger LOG =
            Logger.getLogger(DefectService.class.getName());

    private final DefectDAO dao = new DefectDAO();
    private final LocationDAO locationDAO = new LocationDAO();

    public List<Defect> getAll() throws SQLException {
        return dao.getAll();
    }

    public Defect getById(long id) throws SQLException {
        return dao.getById(id);
    }

    /**
     * Реєструє новий дефект. Початковий стан, F1 та інтегральний показник
     * визначає сервер, а не користувач.
     */
    public void add(Defect d) throws SQLException {
        validate(d);
        requireLocation(d.getLocationId());
        d.setState(DefectState.REPORTED);
        applyPriority(d);
        dao.add(d);
        LOG.info("Зареєстровано дефект");
    }

    /**
     * Редагує дані дефекту з перерахунком F1 та I. Поточний стан не змінюється:
     * для цього призначено окрему операцію changeState(...).
     */
    public void update(Defect d) throws SQLException {
        validate(d);
        requireLocation(d.getLocationId());
        Defect current = d.getId() == null ? null : dao.getById(d.getId());
        if (current == null) {
            throw new IllegalArgumentException("Дефект не знайдено");
        }
        d.setState(current.getState());
        applyPriority(d);
        dao.update(d);
        LOG.info("Оновлено дефект");
    }

    public void delete(long id) throws SQLException {
        try {
            dao.delete(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Неможливо видалити дефект: для нього існують наряди на роботи");
        }
        LOG.info("Видалено дефект");
    }

    public void changeState(long id, DefectState next) throws SQLException {
        Defect current = dao.getById(id);
        if (current == null) {
            throw new IllegalArgumentException("Дефект не знайдено");
        }
        if (!isAllowedTransition(current.getState(), next)) {
            LOG.warning("Недопустимий перехід стану: "
                    + current.getState() + " -> " + next);
            throw new IllegalArgumentException("Недопустимий перехід стану");
        }
        dao.updateState(id, next);
        LOG.info("Змінено стан дефекту: " + current.getState() + " -> " + next);
    }

    public static boolean isAllowedTransition(DefectState from, DefectState to) {
        return (from == DefectState.REPORTED
                && to == DefectState.VERIFIED)
                || (from == DefectState.VERIFIED
                && to == DefectState.REPAIR_PLANNED)
                || (from == DefectState.REPAIR_PLANNED
                && to == DefectState.FIXED);
    }

    public static void validate(Defect d) {
        if (d == null || d.getLocationId() <= 0 || blank(d.getDefectType())) {
            throw new IllegalArgumentException(
                    "Некоректні основні дані дефекту");
        }
        if (!(d.getTrafficPerDay() >= 0) || !(d.getCapacityPerDay() > 0)) {
            throw new IllegalArgumentException(
                    "Некоректні числові дані дефекту");
        }
        if (!inRange(d.getSeverityScore()) || !inRange(d.getAccidentScore())) {
            throw new IllegalArgumentException(
                    "F2 і F3 мають бути в діапазоні 0..100");
        }
    }

    private void applyPriority(Defect d) {
        double f1 = PriorityCalculator.factor1(
                d.getTrafficPerDay(), d.getCapacityPerDay());
        double index = PriorityCalculator.calculate(
                f1, d.getSeverityScore(), d.getAccidentScore());
        d.setF1(f1);
        d.setPriorityIndex(index);
    }

    private void requireLocation(long id) throws SQLException {
        if (locationDAO.getById(id) == null) {
            throw new IllegalArgumentException("Локацію не знайдено");
        }
    }

    private static boolean inRange(double value) {
        return value >= 0 && value <= 100;
    }

    private static boolean blank(String v) {
        return v == null || v.isBlank();
    }
}
