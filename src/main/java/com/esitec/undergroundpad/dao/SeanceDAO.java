package com.esitec.undergroundpad.dao;

import com.esitec.undergroundpad.model.Seance;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SeanceDAO {

    private Connection conn;

    public SeanceDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private Seance map(ResultSet rs) throws SQLException {
        Seance s = new Seance();
        s.setId(rs.getInt("id"));
        s.setCoursId(rs.getInt("cours_id"));
        s.setDateSeance(rs.getDate("date_seance").toLocalDate());
        s.setHeureDebut(rs.getTime("heure_debut").toLocalTime());
        s.setDuree(rs.getInt("duree"));
        s.setContenu(rs.getString("contenu"));
        s.setObservations(rs.getString("observations"));
        s.setStatut(Seance.Statut.valueOf(rs.getString("statut")));
        s.setCommentaireRejet(rs.getString("commentaire_rejet"));
        try { s.setMatiereNom(rs.getString("matiere")); } catch (SQLException ignored) {}
        try { s.setClasseNom(rs.getString("nom_classe")); } catch (SQLException ignored) {}
        return s;
    }

    public boolean ajouter(Seance s) {
        String sql = "INSERT INTO seances (cours_id, date_seance, heure_debut, duree, contenu, observations) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getCoursId());
            ps.setDate(2, Date.valueOf(s.getDateSeance()));
            ps.setTime(3, Time.valueOf(s.getHeureDebut()));
            ps.setInt(4, s.getDuree());
            ps.setString(5, s.getContenu());
            ps.setString(6, s.getObservations());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean modifier(Seance s) {
        String sql = "UPDATE seances SET date_seance=?, heure_debut=?, duree=?, contenu=?, observations=? WHERE id=? AND statut='EN_ATTENTE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(s.getDateSeance()));
            ps.setTime(2, Time.valueOf(s.getHeureDebut()));
            ps.setInt(3, s.getDuree());
            ps.setString(4, s.getContenu());
            ps.setString(5, s.getObservations());
            ps.setInt(6, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean valider(int id) {
        String sql = "UPDATE seances SET statut='VALIDEE' WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean rejeter(int id, String commentaire) {
        String sql = "UPDATE seances SET statut='REJETEE', commentaire_rejet=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, commentaire);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Seance> findByEnseignant(int enseignantId) {
        List<Seance> list = new ArrayList<>();
        String sql = """
            SELECT s.*, c.matiere, cl.nom as nom_classe
            FROM seances s
            JOIN cours c ON s.cours_id = c.id
            JOIN classes cl ON c.classe_id = cl.id
            WHERE c.enseignant_id = ?
            ORDER BY s.date_seance DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Seance> findByClasse(int classeId) {
        List<Seance> list = new ArrayList<>();
        String sql = """
            SELECT s.*, c.matiere, cl.nom as nom_classe
            FROM seances s
            JOIN cours c ON s.cours_id = c.id
            JOIN classes cl ON c.classe_id = cl.id
            WHERE c.classe_id = ?
            ORDER BY s.date_seance DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countByStatut(String statut) {
        String sql = "SELECT COUNT(*) FROM seances WHERE statut = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM seances";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
