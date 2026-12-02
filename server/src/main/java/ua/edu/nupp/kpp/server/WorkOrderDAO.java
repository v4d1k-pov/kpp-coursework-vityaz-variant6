package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WorkOrderDAO {

    public void add(WorkOrder w) throws SQLException {
        String sql = "INSERT INTO work_order(defect_id,crew_id,description,planned_date) "
                + "VALUES(?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(p, w);
            p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) {
                if (keys.next()) {
                    w.setId(keys.getLong(1));
                }
            }
        }
    }

    public List<WorkOrder> getAll() throws SQLException {
        String sql = "SELECT id,defect_id,crew_id,description,planned_date "
                + "FROM work_order ORDER BY id";
        List<WorkOrder> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public WorkOrder getById(long id) throws SQLException {
        String sql = "SELECT id,defect_id,crew_id,description,planned_date "
                + "FROM work_order WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(WorkOrder w) throws SQLException {
        String sql = "UPDATE work_order SET defect_id=?,crew_id=?,description=?,"
                + "planned_date=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, w);
            p.setLong(5, w.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM work_order WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private void bind(PreparedStatement p, WorkOrder w) throws SQLException {
        p.setLong(1, w.getDefectId());
        p.setLong(2, w.getCrewId());
        p.setString(3, w.getDescription());
        p.setString(4, w.getPlannedDate());
    }

    private WorkOrder map(ResultSet rs) throws SQLException {
        return new WorkOrder(
                rs.getLong("id"),
                rs.getLong("defect_id"),
                rs.getLong("crew_id"),
                rs.getString("description"),
                rs.getString("planned_date"));
    }
}
