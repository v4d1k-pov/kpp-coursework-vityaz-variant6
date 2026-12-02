package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DefectDAO {

    private static final String COLUMNS =
            "id,location_id,defect_type,traffic_per_day,capacity_per_day,"
                    + "severity_score,accident_score,state,f1,priority_index";

    public void add(Defect d) throws SQLException {
        String sql = "INSERT INTO defect(location_id,defect_type,traffic_per_day,"
                + "capacity_per_day,severity_score,accident_score,state,f1,priority_index) "
                + "VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(p, d);
            p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setId(keys.getLong(1));
                }
            }
        }
    }

    public List<Defect> getAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM defect ORDER BY id";
        List<Defect> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Defect getById(long id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM defect WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Defect d) throws SQLException {
        String sql = "UPDATE defect SET location_id=?,defect_type=?,traffic_per_day=?,"
                + "capacity_per_day=?,severity_score=?,accident_score=?,state=?,f1=?,"
                + "priority_index=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            bind(p, d);
            p.setLong(10, d.getId());
            p.executeUpdate();
        }
    }

    /** Лише записує новий стан; допустимість переходу перевіряє Service. */
    public void updateState(long id, DefectState state) throws SQLException {
        String sql = "UPDATE defect SET state=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, state.name());
            p.setLong(2, id);
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM defect WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private void bind(PreparedStatement p, Defect d) throws SQLException {
        p.setLong(1, d.getLocationId());
        p.setString(2, d.getDefectType());
        p.setDouble(3, d.getTrafficPerDay());
        p.setDouble(4, d.getCapacityPerDay());
        p.setDouble(5, d.getSeverityScore());
        p.setDouble(6, d.getAccidentScore());
        p.setString(7, d.getState().name());
        p.setDouble(8, d.getF1());
        p.setDouble(9, d.getPriorityIndex());
    }

    private Defect map(ResultSet rs) throws SQLException {
        return new Defect(
                rs.getLong("id"),
                rs.getLong("location_id"),
                rs.getString("defect_type"),
                rs.getDouble("traffic_per_day"),
                rs.getDouble("capacity_per_day"),
                rs.getDouble("severity_score"),
                rs.getDouble("accident_score"),
                DefectState.valueOf(rs.getString("state")),
                rs.getDouble("f1"),
                rs.getDouble("priority_index"));
    }
}
