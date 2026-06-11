package com.esitec.undergroundpad.dao;

import com.esitec.undergroundpad.model.Cours;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAO {

    private Connection conn;

    public CoursDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private Cours map(ResultSet rs) throws SQLException {
        Cours c = new Cours();
        c.setId(rs.getInt("id"));
        c.setMatiere(rs.getString("matiere"));
        c.setEnseignantId(rs.getInt("enseignant_id"));
        c.setClasseId(rs.getInt("classe_id"));
        c.setVolumeHoraireTotal(rs.getInt("volume_horaire_total"));
        try { c.setNomEnseignant(rs.getString("nom_enseignant")); } catch (SQLException ignored) {}
        try { c.setNomClasse(rs.getString("nom_classe")); } catch (SQLException ignored) {}
        return c;
    }

    public boolean ajouter(Cours c) {
        String sql = "INSERT INTO cours (matiere, enseignant_id, classe_id, volume_horaire_total) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getMatiere());
            ps.setInt(2, c.getEnseignantId());
            ps.setInt(3, c.getClasseId());
            ps.setInt(4, c.getVolumeHoraireTotal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean supprimer(int id) {
        String sql = "DELETE FROM cours WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Cours> findByEnseignant(int enseignantId) {
        List<Cours> list = new ArrayList<>();
        String sql = """
            SELECT c.*, CONCAT(u.prenom,' ',u.nom) as nom_enseignant, cl.nom as nom_classe
            FROM cours c
            LEFT JOIN utilisateurs u ON c.enseignant_id = u.id
            LEFT JOIN classes cl ON c.classe_id = cl.id
            WHERE c.enseignant_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Cours> findByClasse(int classeId) {
        List<Cours> list = new ArrayList<>();
        String sql = """
            SELECT c.*, CONCAT(u.prenom,' ',u.nom) as nom_enseignant, cl.nom as nom_classe
            FROM cours c
            LEFT JOIN utilisateurs u ON c.enseignant_id = u.id
            LEFT JOIN classes cl ON c.classe_id = cl.id
            WHERE c.classe_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Cours> findAll() {
        List<Cours> list = new ArrayList<>();
        String sql = """
            SELECT c.*, CONCAT(u.prenom,' ',u.nom) as nom_enseignant, cl.nom as nom_classe
            FROM cours c
            LEFT JOIN utilisateurs u ON c.enseignant_id = u.id
            LEFT JOIN classes cl ON c.classe_id = cl.id
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM cours";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
