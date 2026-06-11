package com.esitec.undergroundpad.dao;

import com.esitec.undergroundpad.model.AuditLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditDAO {

    private Connection conn;

    public AuditDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public void log(int userId, String userNom, String action, String details) {
        String sql = "INSERT INTO audit_logs (user_id, user_nom, action, details) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, userNom);
            ps.setString(3, action);
            ps.setString(4, details);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<AuditLog> findAll() {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                log.setUserId(rs.getInt("user_id"));
                log.setUserNom(rs.getString("user_nom"));
                log.setAction(rs.getString("action"));
                log.setDetails(rs.getString("details"));
                log.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                list.add(log);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<AuditLog> findByAction(String action) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs WHERE action = ? ORDER BY timestamp DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                AuditLog log = new AuditLog();
                log.setId(rs.getInt("id"));
                log.setUserId(rs.getInt("user_id"));
                log.setUserNom(rs.getString("user_nom"));
                log.setAction(rs.getString("action"));
                log.setDetails(rs.getString("details"));
                log.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                list.add(log);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countByAction(String action) {
        String sql = "SELECT COUNT(*) FROM audit_logs WHERE action = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
