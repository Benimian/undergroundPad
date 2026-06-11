package com.esitec.undergroundpad.service;

import com.esitec.undergroundpad.dao.DatabaseManager;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import java.sql.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service de notifications en temps réel.
 * Poll la DB toutes les 30 secondes via un thread background.
 * Utilise Platform.runLater pour mettre à jour l'UI thread-safe.
 */
public class NotificationService {

    private static NotificationService instance;
    private ScheduledExecutorService scheduler;
    private final IntegerProperty badgeCount = new SimpleIntegerProperty(0);
    private int lastSeanceId = 0;
    private int userId;
    private String userRole;

    private NotificationService() {}

    public static NotificationService getInstance() {
        if (instance == null) instance = new NotificationService();
        return instance;
    }

    public IntegerProperty badgeCountProperty() { return badgeCount; }
    public int getBadgeCount() { return badgeCount.get(); }

    /**
     * Démarre le polling toutes les 30 secondes
     */
    public void start(int userId, String role) {
        this.userId   = userId;
        this.userRole = role;
        stop(); // stop tout ancien scheduler

        // Initialiser lastSeanceId
        lastSeanceId = getMaxSeanceId();

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "NotificationThread");
            t.setDaemon(true); // thread daemon = s'arrête avec l'app
            return t;
        });

        scheduler.scheduleAtFixedRate(this::checkNotifications,
            30, 30, TimeUnit.SECONDS);

        System.out.println("🔔 NotificationService démarré pour userId=" +
            userId + " role=" + role);
    }

    /**
     * Arrête le polling
     */
    public void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        Platform.runLater(() -> badgeCount.set(0));
    }

    /**
     * Vérification des nouvelles séances (pour RESPONSABLE)
     * ou nouveaux comptes (pour CHEF)
     */
    private void checkNotifications() {
        try {
            int count = 0;
            if ("RESPONSABLE".equals(userRole)) {
                count = countNouvellesSeances();
            } else if ("CHEF".equals(userRole)) {
                count = countComptesEnAttente();
            }
            final int finalCount = count;
            Platform.runLater(() -> badgeCount.set(finalCount));
        } catch (Exception e) {
            System.err.println("❌ Erreur notification: " + e.getMessage());
        }
    }

    private int countNouvellesSeances() {
        String sql = """
            SELECT COUNT(*) FROM seances s
            JOIN cours c ON s.cours_id = c.id
            JOIN classes cl ON c.classe_id = cl.id
            WHERE cl.responsable_id = ?
            AND s.statut = 'EN_ATTENTE'
            AND s.id > ?
        """;
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, lastSeanceId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                if (count > 0) lastSeanceId = getMaxSeanceId();
                return count;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int countComptesEnAttente() {
        String sql = "SELECT COUNT(*) FROM utilisateurs WHERE valide = 0";
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private int getMaxSeanceId() {
        String sql = "SELECT COALESCE(MAX(id), 0) FROM seances";
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public void resetBadge() {
        Platform.runLater(() -> badgeCount.set(0));
        lastSeanceId = getMaxSeanceId();
    }
}
