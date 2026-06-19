package com.esitec.undergroundpad.dao;

import com.esitec.undergroundpad.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private Connection conn;

    public UtilisateurDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        Utilisateur u = switch (role) {
            case CHEF        -> new Chef();
            case ENSEIGNANT  -> new Enseignant();
            case RESPONSABLE -> new ResponsableClasse();
        };
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setGoogleId(rs.getString("google_id"));
        u.setPhotoUrl(rs.getString("photo_url"));
        try { u.setPhotoPath(rs.getString("photo_path")); }
        catch (SQLException ignored) {}
        u.setRole(role);
        u.setValide(rs.getInt("valide") == 1);
        return u;
    }

    public Utilisateur findByEmail(String email) {
        String sql = "SELECT * FROM utilisateurs WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUtilisateur(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public Utilisateur findByGoogleId(String googleId) {
        String sql = "SELECT * FROM utilisateurs WHERE google_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, googleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUtilisateur(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean inscrire(Utilisateur u, String motDePasse) {
        String sql = "INSERT INTO utilisateurs (nom, prenom, email, mot_de_passe, role, valide) VALUES (?,?,?,?,?,0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, motDePasse);
            ps.setString(5, u.getRole().name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean inscrireGoogle(String nom, String prenom, String email,
            String googleId, String photoUrl, Role role) {
        String sql = "INSERT INTO utilisateurs (nom, prenom, email, google_id, photo_url, role, valide) VALUES (?,?,?,?,?,?,0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom); ps.setString(2, prenom);
            ps.setString(3, email); ps.setString(4, googleId);
            ps.setString(5, photoUrl); ps.setString(6, role.name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updatePhotoPath(int userId, String photoPath) {
        String sql = "UPDATE utilisateurs SET photo_path = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, photoPath);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean validerCompte(int id) {
        String sql = "UPDATE utilisateurs SET valide = 1 WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean supprimerUtilisateur(int id) {
        try {
            // Désactiver d'abord les contraintes FK pour éviter l'erreur
            // Si l'user a des cours/seances liés, on désaffecte d'abord
            try (PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE cours SET enseignant_id = NULL WHERE enseignant_id = ?")) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE classes SET responsable_id = NULL WHERE responsable_id = ?")) {
                ps2.setInt(1, id);
                ps2.executeUpdate();
            }
            try (PreparedStatement ps3 = conn.prepareStatement(
                    "UPDATE filieres SET chef_id = NULL WHERE chef_id = ?")) {
                ps3.setInt(1, id);
                ps3.executeUpdate();
            }
            try (PreparedStatement ps4 = conn.prepareStatement(
                    "UPDATE audit_logs SET user_id = NULL WHERE user_id = ?")) {
                ps4.setInt(1, id);
                ps4.executeUpdate();
            }
            // Puis supprimer l'utilisateur
            try (PreparedStatement ps5 = conn.prepareStatement(
                    "DELETE FROM utilisateurs WHERE id = ?")) {
                ps5.setInt(1, id);
                return ps5.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression: " + e.getMessage());
            return false;
        }
    }

    public List<Utilisateur> findByRole(Role role) {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs WHERE role = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapUtilisateur(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Utilisateur> findNonValides() {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs WHERE valide = 0";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapUtilisateur(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean authentifier(String email, String motDePasse) {
        String sql = "SELECT * FROM utilisateurs WHERE email=? AND mot_de_passe=? AND valide=1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email); ps.setString(2, motDePasse);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int countByRole(Role role) {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE role = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.name());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
