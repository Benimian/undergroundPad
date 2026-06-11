package com.esitec.undergroundpad.dao;

import com.esitec.undergroundpad.model.Classe;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasseDAO {

    private Connection conn;

    public ClasseDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private Classe map(ResultSet rs) throws SQLException {
        return new Classe(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getInt("filiere_id"),
            rs.getInt("responsable_id")
        );
    }

    public boolean ajouter(Classe c) {
        String sql = "INSERT INTO classes (nom, filiere_id, responsable_id) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setInt(2, c.getFiliereId());
            ps.setInt(3, c.getResponsableId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Classe> findAll() {
        List<Classe> list = new ArrayList<>();
        String sql = "SELECT * FROM classes";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Classe findByResponsable(int responsableId) {
        String sql = "SELECT * FROM classes WHERE responsable_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, responsableId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM classes";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
