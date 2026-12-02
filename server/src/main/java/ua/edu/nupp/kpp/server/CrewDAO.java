package ua.edu.nupp.kpp.server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CrewDAO {

    public void add(Crew cr) throws SQLException {
        String sql = "INSERT INTO crew(name,specialization) VALUES(?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, cr.getName());
            p.setString(2, cr.getSpecialization());
            p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) {
                if (keys.next()) {
                    cr.setId(keys.getLong(1));
                }
            }
        }
    }

    public List<Crew> getAll() throws SQLException {
        String sql = "SELECT id,name,specialization FROM crew ORDER BY id";
        List<Crew> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Crew getById(long id) throws SQLException {
        String sql = "SELECT id,name,specialization FROM crew WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void update(Crew cr) throws SQLException {
        String sql = "UPDATE crew SET name=?,specialization=? WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, cr.getName());
            p.setString(2, cr.getSpecialization());
            p.setLong(3, cr.getId());
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        String sql = "DELETE FROM crew WHERE id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private Crew map(ResultSet rs) throws SQLException {
        return new Crew(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("specialization"));
    }
}
