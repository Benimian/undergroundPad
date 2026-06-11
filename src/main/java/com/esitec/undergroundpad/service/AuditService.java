package com.esitec.undergroundpad.service;

import com.esitec.undergroundpad.dao.AuditDAO;
import com.esitec.undergroundpad.model.Utilisateur;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service d'audit — enregistre chaque action dans audit_logs.
 * Les insertions sont asynchrones pour ne pas bloquer l'UI.
 */
public class AuditService {

    private static AuditService instance;
    private AuditDAO dao;
    private ExecutorService executor;

    // Types d'actions
    public static final String CONNEXION         = "CONNEXION";
    public static final String DECONNEXION       = "DECONNEXION";
    public static final String AJOUT_SEANCE      = "AJOUT_SEANCE";
    public static final String MODIF_SEANCE      = "MODIF_SEANCE";
    public static final String VALIDATION        = "VALIDATION";
    public static final String REJET             = "REJET";
    public static final String VALIDATION_COMPTE = "VALIDATION_COMPTE";
    public static final String SUPPRESSION       = "SUPPRESSION";
    public static final String ASSIGNATION_COURS = "ASSIGNATION_COURS";
    public static final String GENERATION_PDF    = "GENERATION_PDF";
    public static final String AJOUT_CLASSE      = "AJOUT_CLASSE";

    private AuditService() {
        dao = new AuditDAO();
        executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "AuditThread");
            t.setDaemon(true);
            return t;
        });
    }

    public static AuditService getInstance() {
        if (instance == null) instance = new AuditService();
        return instance;
    }

    /**
     * Enregistre une action de manière asynchrone
     */
    public void log(Utilisateur user, String action, String details) {
        if (user == null) return;
        executor.submit(() ->
            dao.log(user.getId(), user.getNomComplet(), action, details));
    }

    public void log(int userId, String userNom, String action, String details) {
        executor.submit(() -> dao.log(userId, userNom, action, details));
    }

    public void shutdown() {
        executor.shutdown();
    }
}
