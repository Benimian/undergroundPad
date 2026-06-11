package com.esitec.undergroundpad.service;

import com.esitec.undergroundpad.dao.UtilisateurDAO;
import com.esitec.undergroundpad.service.RestApiService;
import com.esitec.undergroundpad.model.Utilisateur;

public class AuthService {

    private static AuthService instance;
    private static Utilisateur utilisateurConnecte;
    private UtilisateurDAO utilisateurDAO;

    private AuthService() {
        utilisateurDAO = new UtilisateurDAO();
    }

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public Utilisateur connecter(String email, String motDePasse) {
        boolean ok = utilisateurDAO.authentifier(email, motDePasse);
        if (!ok) return null;
        Utilisateur u = utilisateurDAO.findByEmail(email);
        if (u != null && u.isValide()) {
            utilisateurConnecte = u;
            // Log audit connexion
            AuditService.getInstance().log(u,
                AuditService.CONNEXION,
                "Connexion réussie — rôle " + u.getRole().name());
            // Démarrer l'API REST en arrière-plan
            new Thread(RestApiService::start).start();
            return u;
        }
        return null;
    }

    public Utilisateur connecterAvecGoogle(String googleId, String email,
            String nom, String prenom, String photoUrl) {
        Utilisateur u = utilisateurDAO.findByGoogleId(googleId);
        if (u == null) u = utilisateurDAO.findByEmail(email);
        if (u != null && u.isValide()) {
            utilisateurConnecte = u;
            AuditService.getInstance().log(u,
                AuditService.CONNEXION,
                "Connexion Google — " + email);
            return u;
        }
        return null;
    }

    public void deconnecter() {
        if (utilisateurConnecte != null) {
            AuditService.getInstance().log(utilisateurConnecte,
                AuditService.DECONNEXION,
                "Déconnexion — " + utilisateurConnecte.getEmail());
        }
        utilisateurConnecte = null;
    }

    public static Utilisateur getUtilisateurConnecte() { return utilisateurConnecte; }
    public static void setUtilisateurConnecte(Utilisateur u) { utilisateurConnecte = u; }
}
