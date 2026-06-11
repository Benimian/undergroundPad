package com.esitec.undergroundpad.util;

import com.esitec.undergroundpad.dao.DatabaseManager;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.*;

/**
 * Barre de statut en bas de fenêtre.
 * Affiche : connexion DB, heure, version, mode.
 */
public class StatusBar {

    private static final String VERSION = "v1.0.0";
    private Label timeLabel;
    private Label dbLabel;
    private Circle dbDot;
    private Label syncLabel;
    private ScheduledExecutorService scheduler;

    public HBox build() {
        HBox bar = new HBox(20);
        bar.setPadding(new Insets(5, 16, 5, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(
            "-fx-background-color: #080C16;" +
            "-fx-border-color: #1E293B transparent transparent transparent;" +
            "-fx-border-width: 1px 0 0 0;"
        );
        bar.setPrefHeight(28);

        // ── DB Status
        HBox dbStatus = new HBox(6);
        dbStatus.setAlignment(Pos.CENTER_LEFT);
        dbDot = new Circle(4);
        updateDbStatus();
        dbLabel = new Label();
        dbLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
        updateDbLabel();
        dbStatus.getChildren().addAll(dbDot, dbLabel);

        // Séparateur
        Label sep1 = sep();

        // ── Sync status
        syncLabel = new Label("● Synchronisé");
        syncLabel.setStyle("-fx-text-fill: #10B981; -fx-font-size: 10px;");

        Label sep2 = sep();

        // ── Version
        Label versionLabel = new Label("undergroundPad " + VERSION);
        versionLabel.setStyle(
            "-fx-text-fill: #475569; -fx-font-size: 10px;");

        Label sep3 = sep();

        // ── ESITEC badge
        Label esitecLabel = new Label("ESITEC © 2026");
        esitecLabel.setStyle("-fx-text-fill: #334155; -fx-font-size: 10px;");

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ── Heure temps réel
        timeLabel = new Label();
        timeLabel.setStyle(
            "-fx-text-fill: #475569; -fx-font-size: 10px; -fx-font-weight: bold;");
        updateTime();

        // ── Mode DB
        Label modeLabel = new Label(
            DatabaseManager.getInstance().isMySQL()
                ? "🟢 MySQL" : "🟡 SQLite (hors-ligne)");
        modeLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 10px;");

        bar.getChildren().addAll(
            dbStatus, sep1, syncLabel, sep2,
            versionLabel, sep3, esitecLabel,
            spacer, modeLabel, sep(), timeLabel
        );

        // ── Timer pour heure + refresh DB
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "StatusBarTimer");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(() ->
            Platform.runLater(this::updateTime), 0, 1, TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(() ->
            Platform.runLater(() -> {
                updateDbStatus();
                updateDbLabel();
                modeLabel.setText(
                    DatabaseManager.getInstance().isMySQL()
                        ? "🟢 MySQL" : "🟡 SQLite (hors-ligne)");
            }), 0, 30, TimeUnit.SECONDS);

        return bar;
    }

    private void updateTime() {
        if (timeLabel != null) {
            timeLabel.setText(
                LocalTime.now().format(
                    DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
    }

    private void updateDbStatus() {
        if (dbDot == null) return;
        boolean connected = isDatabaseConnected();
        dbDot.setFill(connected
            ? Color.web("#10B981") : Color.web("#EF4444"));

        // Pulse si connecté
        if (connected) {
            ScaleTransition pulse = new ScaleTransition(
                Duration.millis(1000), dbDot);
            pulse.setFromX(0.8); pulse.setToX(1.2);
            pulse.setFromY(0.8); pulse.setToY(1.2);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(2);
            pulse.play();
        }
    }

    private void updateDbLabel() {
        if (dbLabel == null) return;
        boolean connected = isDatabaseConnected();
        dbLabel.setText(connected ? "DB connectée" : "DB déconnectée");
        dbLabel.setStyle(
            "-fx-text-fill: " + (connected ? "#10B981" : "#EF4444") +
            "; -fx-font-size: 10px;");
    }

    private boolean isDatabaseConnected() {
        try {
            return DatabaseManager.getInstance().getConnection() != null
                && !DatabaseManager.getInstance().getConnection().isClosed();
        } catch (Exception e) { return false; }
    }

    private Label sep() {
        Label s = new Label("│");
        s.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 10px;");
        return s;
    }

    public void stop() {
        if (scheduler != null) scheduler.shutdownNow();
    }
}
