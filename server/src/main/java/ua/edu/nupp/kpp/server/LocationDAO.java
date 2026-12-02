package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {

    public void add(Location l) throws SQLException {
        String sql = "INSERT INTO location(code,street,district) VALUES(?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, l.getCode());
            p.setString(2, l.getStreet());
            p.setString(3, l.getDistrict());
            p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) {
                if (keys.next()) {
                    l.setId(keys.getLong(1));
                }
            }
        }
    }

    public List<Location> getAll() throws SQLException {
        String sql = "SELECT id,code,street,district FROM location ORDER BY id";
        List<Location> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Location getById(long id) throws SQLException {
        String sql = "SELECT id,code,street,district FROM location WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Location l) throws SQLException {
        String sql = "UPDATE location SET code=?,street=?,district=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, l.getCode());
            p.setString(2, l.getStreet());
            p.setString(3, l.getDistrict());
            p.setLong(4, l.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM location WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private Location map(ResultSet rs) throws SQLException {
        return new Location(
                rs.getLong("id"),
                rs.getString("code"),
                rs.getString("street"),
                rs.getString("district"));
    }
}
