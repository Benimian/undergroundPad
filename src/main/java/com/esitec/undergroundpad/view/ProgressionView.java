package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.model.Cours;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.sql.*;
import java.util.List;

public class ProgressionView {

    public VBox build() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        Text title = new Text("🎯  Progression par cours");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        Text subtitle = new Text(
            "Heures effectuées vs volume horaire total");
        subtitle.setFont(Font.font(13));
        subtitle.setFill(Color.web("#64748B"));

        VBox cardsBox = new VBox(16);

        List<Cours> cours = new CoursDAO().findAll();
        for (Cours c : cours) {
            double pct = getProgression(c.getId(), c.getVolumeHoraireTotal());
            cardsBox.getChildren().add(
                buildProgressCard(c, pct));
        }

        content.getChildren().addAll(title, subtitle, cardsBox);
        return content;
    }

    private double getProgression(int coursId, int volumeTotal) {
        if (volumeTotal <= 0) return 0;
        String sql = """
            SELECT COALESCE(SUM(duree), 0) as total_minutes
            FROM seances
            WHERE cours_id = ? AND statut = 'VALIDEE'
        """;
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double heuresEffectuees = rs.getDouble("total_minutes") / 60.0;
                return Math.min(100, (heuresEffectuees / volumeTotal) * 100);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private VBox buildProgressCard(Cours cours, double pct) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px;" +
            "-fx-border-width: 1px;"
        );

        // Couleur selon progression
        String color = pct >= 80 ? "#10B981" : pct >= 50 ? "#F59E0B" : "#EF4444";
        String bgColor = pct >= 80
            ? "rgba(16,185,129,0.1)"
            : pct >= 50
            ? "rgba(245,158,11,0.1)"
            : "rgba(239,68,68,0.1)";
        String emoji = pct >= 80 ? "✅" : pct >= 50 ? "⚠️" : "🔴";

        // Header carte
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        // Badge statut
        Label statusBadge = new Label(emoji + "  " +
            (pct >= 80 ? "En bonne voie" : pct >= 50 ? "À surveiller" : "En retard"));
        statusBadge.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-radius: 20px; -fx-padding: 3px 12px;" +
            "-fx-font-size: 11px; -fx-font-weight: bold;"
        );

        VBox infoBox = new VBox(3);
        Label matiereLbl = new Label(cours.getMatiere());
        matiereLbl.setStyle(
            "-fx-text-fill: #E2E8F0; -fx-font-size: 15px; -fx-font-weight: bold;");
        Label classeLbl = new Label(
            (cours.getNomClasse() != null ? cours.getNomClasse() : "") +
            (cours.getNomEnseignant() != null
                ? "  •  " + cours.getNomEnseignant() : ""));
        classeLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        infoBox.getChildren().addAll(matiereLbl, classeLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Pourcentage animé
        Label pctLabel = new Label("0%");
        pctLabel.setStyle(
            "-fx-text-fill: " + color + ";" +
            "-fx-font-size: 22px; -fx-font-weight: bold;"
        );

        header.getChildren().addAll(infoBox, spacer, statusBadge, pctLabel);

        // Barre de progression
        StackPane barContainer = new StackPane();
        barContainer.setAlignment(Pos.CENTER_LEFT);

        Rectangle barBg = new Rectangle(0, 10);
        barBg.setFill(Color.web("#1E293B"));
        barBg.setArcWidth(10); barBg.setArcHeight(10);

        Rectangle barFill = new Rectangle(0, 10);
        barFill.setFill(Color.web(color));
        barFill.setArcWidth(10); barFill.setArcHeight(10);
        StackPane.setAlignment(barFill, Pos.CENTER_LEFT);

        barContainer.getChildren().addAll(barBg, barFill);
        barContainer.widthProperty().addListener((obs, o, width) -> {
            barBg.setWidth(width.doubleValue());
        });

        // Info heures
        double heuresEff = getHeuresEffectuees(cours.getId());
        HBox infoRow = new HBox(16);
        infoRow.setAlignment(Pos.CENTER_LEFT);

        Label heuresLbl = new Label(String.format(
            "%.1fh effectuées / %dh prévues",
            heuresEff, cours.getVolumeHoraireTotal()));
        heuresLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");

        long nbSeances = getNbSeancesValidees(cours.getId());
        Label seancesLbl = new Label(nbSeances + " séance(s) validée(s)");
        seancesLbl.setStyle(
            "-fx-background-color: rgba(59,130,246,0.1);" +
            "-fx-text-fill: #3B82F6; -fx-font-size: 11px;" +
            "-fx-background-radius: 20px; -fx-padding: 2px 8px;"
        );

        infoRow.getChildren().addAll(heuresLbl, seancesLbl);
        card.getChildren().addAll(header, barContainer, infoRow);

        // Animation barre au chargement
        barContainer.widthProperty().addListener((obs, o, w) -> {
            if (w.doubleValue() > 0) {
                barBg.setWidth(w.doubleValue());
                Timeline tl = new Timeline(
                    new KeyFrame(Duration.ZERO,
                        new KeyValue(barFill.widthProperty(), 0)),
                    new KeyFrame(Duration.millis(1200),
                        new KeyValue(barFill.widthProperty(),
                            w.doubleValue() * pct / 100,
                            Interpolator.EASE_OUT))
                );
                tl.play();

                // Animation compteur %
                Timeline counter = new Timeline();
                for (int i = 0; i <= 60; i++) {
                    final double val = pct * i / 60.0;
                    counter.getKeyFrames().add(new KeyFrame(
                        Duration.millis(1200.0 * i / 60),
                        e -> pctLabel.setText(
                            String.format("%.0f%%", val))
                    ));
                }
                counter.play();
            }
        });

        // Hover
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: " + color + "44;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;" +
            "-fx-effect: dropshadow(gaussian, " + color + "33, 15, 0, 0, 4);"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        ));

        return card;
    }

    private double getHeuresEffectuees(int coursId) {
        String sql = "SELECT COALESCE(SUM(duree),0)/60.0 FROM seances " +
                     "WHERE cours_id=? AND statut='VALIDEE'";
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private long getNbSeancesValidees(int coursId) {
        String sql = "SELECT COUNT(*) FROM seances " +
                     "WHERE cours_id=? AND statut='VALIDEE'";
        try (PreparedStatement ps =
                DatabaseManager.getInstance().getConnection()
                .prepareStatement(sql)) {
            ps.setInt(1, coursId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
