package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.util.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.util.List;
import java.util.function.Consumer;

/**
 * Page Statistiques restructurée — narration progressive des données.
 * Structure : Vue d'ensemble → Tendances → Comparatif → Détails
 */
public class StatistiquesView {

    private VBox root = new VBox(0);
    private String currentPeriod = "30j";
    private VBox sectionsContainer = new VBox(28);

    public VBox build() {
        root.setStyle("-fx-background-color: #0A0E1A;");
        root.setPrefWidth(Double.MAX_VALUE);

        // Skeleton initial
        sectionsContainer.setPadding(new Insets(32));
        sectionsContainer.getChildren().add(
            SkeletonLoader.createDashboardSkeleton());
        root.getChildren().add(sectionsContainer);

        loadAndRender();
        return root;
    }

    private void loadAndRender() {
        new Thread(() -> {
            try { Thread.sleep(500); } catch (Exception ignored) {}
            Platform.runLater(this::renderContent);
        }).start();
    }

    private void renderContent() {
        sectionsContainer.getChildren().clear();

        // ═══ EN-TÊTE avec contexte narratif ═══
        VBox headerSection = buildHeaderSection();

        // ═══ SECTION 1 : Vue d'ensemble (le "quoi") ═══
        VBox section1 = buildSection(
            "1", "📊", "Vue d'ensemble",
            "État global des séances pédagogiques sur la période sélectionnée",
            buildOverviewContent()
        );

        // ═══ SECTION 2 : Tendances (le "comment ça évolue") ═══
        VBox section2 = buildSection(
            "2", "📈", "Tendances et évolution",
            "Analyse temporelle de l'activité pédagogique",
            buildTrendsContent()
        );

        // ═══ SECTION 3 : Comparatif (le "qui fait quoi") ═══
        VBox section3 = buildSection(
            "3", "🕸️", "Analyse comparative",
            "Performance relative des enseignants sur 5 critères clés",
            buildComparativeContent()
        );

        // ═══ SECTION 4 : Insights (le "donc quoi en conclure") ═══
        VBox section4 = buildSection(
            "4", "💡", "Synthèse et recommandations",
            "Indicateurs clés générés automatiquement à partir des données",
            buildInsightsContent()
        );

        sectionsContainer.getChildren().addAll(
            headerSection, section1, section2, section3, section4);

        // Animation d'entrée séquentielle de chaque section
        List<VBox> sections = List.of(section1, section2, section3, section4);
        for (int i = 0; i < sections.size(); i++) {
            VBox s = sections.get(i);
            s.setOpacity(0);
            s.setTranslateY(20);
            FadeTransition ft = new FadeTransition(Duration.millis(400), s);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(i * 150));
            TranslateTransition tt = new TranslateTransition(
                Duration.millis(400), s);
            tt.setToY(0);
            tt.setDelay(Duration.millis(i * 150));
            ft.play(); tt.play();
        }
    }

    // ═══════════════════════════════════════════════════════
    // HEADER avec filtre période + résumé en une phrase
    // ═══════════════════════════════════════════════════════
    private VBox buildHeaderSection() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(32, 32, 0, 32));

        HBox titleRow = new HBox(16);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Text title = new Text("Statistiques globales");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 26));
        title.setFill(Color.web("#F1F5F9"));
        Text subtitle = new Text(
            "Analyse complète de l'activité pédagogique de l'établissement");
        subtitle.setFont(Font.font(13));
        subtitle.setFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox periodFilter = ChartComponents.createPeriodFilter(period -> {
            currentPeriod = period;
            showPeriodChangeToast(period);
        });

        titleRow.getChildren().addAll(titleBox, spacer, periodFilter);

        // Barre de progression narrative (montre qu'on va lire 4 sections)
        HBox progressNav = buildSectionNav();

        box.getChildren().addAll(titleRow, progressNav);
        return box;
    }

    private HBox buildSectionNav() {
        HBox nav = new HBox(0);
        nav.setAlignment(Pos.CENTER_LEFT);
        nav.setPadding(new Insets(8, 0, 0, 0));

        String[][] steps = {
            {"1", "Vue d'ensemble", "#3B82F6"},
            {"2", "Tendances", "#8B5CF6"},
            {"3", "Comparatif", "#10B981"},
            {"4", "Synthèse", "#F59E0B"}
        };

        for (int i = 0; i < steps.length; i++) {
            String[] s = steps[i];
            HBox item = new HBox(6);
            item.setAlignment(Pos.CENTER_LEFT);
            Circle dot = new Circle(4, Color.web(s[2]));
            Label lbl = new Label(s[1]);
            lbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
            item.getChildren().addAll(dot, lbl);
            nav.getChildren().add(item);

            if (i < steps.length - 1) {
                Region line = new Region();
                line.setPrefWidth(24);
                line.setPrefHeight(1);
                line.setStyle("-fx-background-color: #1E293B;");
                HBox.setMargin(line, new Insets(0, 10, 0, 10));
                nav.getChildren().add(line);
            }
        }
        return nav;
    }

    // ═══════════════════════════════════════════════════════
    // Wrapper de section réutilisable (numéro + titre + contenu)
    // ═══════════════════════════════════════════════════════
    private VBox buildSection(String number, String icon,
            String title, String description, javafx.scene.Node content) {
        VBox section = new VBox(16);
        section.setPadding(new Insets(0, 32, 0, 32));

        HBox sectionHeader = new HBox(14);
        sectionHeader.setAlignment(Pos.CENTER_LEFT);

        StackPane numberBadge = new StackPane();
        Circle badgeBg = new Circle(16, Color.web("#161B2C"));
        badgeBg.setStroke(Color.web("#3B82F6", 0.4));
        badgeBg.setStrokeWidth(1.5);
        Label numberLbl = new Label(number);
        numberLbl.setStyle(
            "-fx-text-fill: #3B82F6; -fx-font-size: 13px; -fx-font-weight: bold;");
        numberBadge.getChildren().addAll(badgeBg, numberLbl);

        Text iconTxt = new Text(icon);
        iconTxt.setFont(Font.font(18));

        VBox titleBox = new VBox(2);
        Label titleLbl = new Label(title);
        titleLbl.setStyle(
            "-fx-text-fill: #F1F5F9; -fx-font-size: 17px; -fx-font-weight: bold;");
        Label descLbl = new Label(description);
        descLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        titleBox.getChildren().addAll(titleLbl, descLbl);

        sectionHeader.getChildren().addAll(numberBadge, iconTxt, titleBox);

        // Ligne séparatrice avec dégradé
        Region sepLine = new Region();
        sepLine.setPrefHeight(1);
        sepLine.setStyle(
            "-fx-background-color: linear-gradient(to right," +
            "#1E293B, transparent);"
        );

        section.getChildren().addAll(sectionHeader, content, sepLine);
        return section;
    }

    // ═══════════════════════════════════════════════════════
    // SECTION 1 : Vue d'ensemble
    // ═══════════════════════════════════════════════════════
    private VBox buildOverviewContent() {
        VBox box = new VBox(16);

        SeanceDAO sdao = new SeanceDAO();
        int validees = sdao.countByStatut("VALIDEE");
        int attente  = sdao.countByStatut("EN_ATTENTE");
        int rejetees = sdao.countByStatut("REJETEE");
        int total    = sdao.countTotal();
        double tauxVal = total > 0 ? (double) validees / total * 100 : 0;

        // Phrase contextuelle générée
        Label contextPhrase = new Label(
            "📌  Sur " + total + " séances enregistrées, " +
            String.format("%.0f%%", tauxVal) +
            " ont été validées par les responsables de classe."
        );
        contextPhrase.setWrapText(true);
        contextPhrase.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 13px;" +
            "-fx-background-color: rgba(59,130,246,0.06);" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: rgba(59,130,246,0.15);" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;" +
            "-fx-padding: 12px 16px;"
        );

        // Stats cards avec animation compteur
        HBox statsRow = new HBox(16);
        List<VBox> cards = List.of(
            animatedCard("✅", validees, "Validées", "#10B981",
                total > 0 ? validees * 100.0 / total : 0),
            animatedCard("⏳", attente, "En attente", "#EAB308",
                total > 0 ? attente * 100.0 / total : 0),
            animatedCard("❌", rejetees, "Rejetées", "#EF4444",
                total > 0 ? rejetees * 100.0 / total : 0),
            animatedCard("📖", total, "Total séances", "#3B82F6", 100)
        );
        statsRow.getChildren().addAll(cards);
        RippleEffect.staggerFadeIn(cards, 80);

        // Gauge + Donut côte à côte avec légende explicative
        HBox visualRow = new HBox(20);
        visualRow.setAlignment(Pos.TOP_CENTER);

        VBox gaugeBox = new VBox(8);
        gaugeBox.setAlignment(Pos.CENTER);
        gaugeBox.getChildren().add(
            ChartComponents.createGauge(
                "Taux global de validation", validees, Math.max(total, 1), ""));
        Label gaugeNote = new Label(
            tauxVal >= 80 ? "🎉 Performance excellente"
            : tauxVal >= 50 ? "👍 Performance correcte"
            : "⚠️ Nécessite une attention particulière");
        gaugeNote.setStyle(
            "-fx-text-fill: #64748B; -fx-font-size: 11px;" +
            "-fx-font-style: italic;");
        gaugeBox.getChildren().add(gaugeNote);

        VBox pieBox = wrapChart(
            ChartService.createPieChart(360, 280),
            "Répartition visuelle par statut");

        visualRow.getChildren().addAll(gaugeBox, pieBox);
        HBox.setHgrow(pieBox, Priority.ALWAYS);

        box.getChildren().addAll(contextPhrase, statsRow, visualRow);
        return box;
    }

    // ═══════════════════════════════════════════════════════
    // SECTION 2 : Tendances temporelles
    // ═══════════════════════════════════════════════════════
    private VBox buildTrendsContent() {
        VBox box = new VBox(16);

        Label contextPhrase = new Label(
            "📌  L'activité pédagogique suit un rythme hebdomadaire. " +
            "La heatmap ci-dessous révèle les périodes les plus actives."
        );
        contextPhrase.setWrapText(true);
        contextPhrase.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 13px;" +
            "-fx-background-color: rgba(139,92,246,0.06);" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: rgba(139,92,246,0.15);" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;" +
            "-fx-padding: 12px 16px;"
        );

        // Courbe d'évolution en pleine largeur
        VBox lineBox = wrapChart(
            ChartService.createLineChart(860, 260),
            "Évolution du nombre de séances par semaine");

        // Heatmap juste après pour montrer le détail jour par jour
        VBox heatmap = ChartComponents.createHeatmap();

        box.getChildren().addAll(contextPhrase, lineBox, heatmap);
        return box;
    }

    // ═══════════════════════════════════════════════════════
    // SECTION 3 : Comparatif enseignants
    // ═══════════════════════════════════════════════════════
    private VBox buildComparativeContent() {
        VBox box = new VBox(16);

        Label contextPhrase = new Label(
            "📌  Comparaison multi-critères pour identifier les forces " +
            "et axes d'amélioration de chaque enseignant."
        );
        contextPhrase.setWrapText(true);
        contextPhrase.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 13px;" +
            "-fx-background-color: rgba(16,185,129,0.06);" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: rgba(16,185,129,0.15);" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;" +
            "-fx-padding: 12px 16px;"
        );

        HBox compareRow = new HBox(16);
        VBox radar = ChartComponents.createRadarChart();
        VBox barBox = wrapChart(
            ChartService.createBarChart(420, 320),
            "Progression des heures par matière");

        HBox.setHgrow(radar, Priority.ALWAYS);
        HBox.setHgrow(barBox, Priority.ALWAYS);
        compareRow.getChildren().addAll(radar, barBox);

        box.getChildren().addAll(contextPhrase, compareRow);
        return box;
    }

    // ═══════════════════════════════════════════════════════
    // SECTION 4 : Synthèse / KPI / Recommandations
    // ═══════════════════════════════════════════════════════
    private VBox buildInsightsContent() {
        VBox box = new VBox(16);

        Label contextPhrase = new Label(
            "📌  Indicateurs calculés automatiquement à partir de " +
            "l'ensemble des données pour orienter les décisions."
        );
        contextPhrase.setWrapText(true);
        contextPhrase.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 13px;" +
            "-fx-background-color: rgba(245,158,11,0.06);" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: rgba(245,158,11,0.15);" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;" +
            "-fx-padding: 12px 16px;"
        );

        VBox kpiPanel = ChartComponents.createKpiPanel();

        box.getChildren().addAll(contextPhrase, kpiPanel);
        return box;
    }

    // ═══════════════════════════════════════════════════════
    // Helpers
    // ═══════════════════════════════════════════════════════
    private VBox animatedCard(String icon, int value, String label,
            String color, double pct) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setPrefWidth(200);
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Text iconTxt = new Text(icon);
        iconTxt.setFont(Font.font(20));
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label pctLbl = new Label(String.format("%.0f%%", pct));
        pctLbl.setStyle(
            "-fx-text-fill: " + color + "; -fx-font-size: 11px;" +
            "-fx-font-weight: bold; -fx-background-color: " + color + "15;" +
            "-fx-background-radius: 10px; -fx-padding: 2px 8px;");
        topRow.getChildren().addAll(iconTxt, sp, pctLbl);

        Text valueTxt = new Text("0");
        valueTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 30));
        valueTxt.setFill(Color.web(color));

        Text labelTxt = new Text(label);
        labelTxt.setFont(Font.font(11));
        labelTxt.setFill(Color.web("#64748B"));

        // Mini barre de progression
        StackPane miniBar = new StackPane();
        miniBar.setAlignment(Pos.CENTER_LEFT);
        Rectangle barBg = new Rectangle(0, 4);
        barBg.setFill(Color.web("#1E293B"));
        barBg.setArcWidth(4); barBg.setArcHeight(4);
        Rectangle barFill = new Rectangle(0, 4);
        barFill.setFill(Color.web(color));
        barFill.setArcWidth(4); barFill.setArcHeight(4);
        miniBar.getChildren().addAll(barBg, barFill);
        miniBar.widthProperty().addListener((obs, o, w) -> {
            barBg.setWidth(w.doubleValue());
            Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(barFill.widthProperty(), 0)),
                new KeyFrame(Duration.millis(1000),
                    new KeyValue(barFill.widthProperty(),
                        w.doubleValue() * pct / 100,
                        Interpolator.EASE_OUT))
            );
            tl.play();
        });

        card.getChildren().addAll(topRow, valueTxt, labelTxt, miniBar);

        // Animation compteur
        Timeline counter = new Timeline();
        int steps = Math.max(1, value);
        for (int i = 0; i <= steps; i++) {
            final int v = (int)((double) value * i / steps);
            counter.getKeyFrames().add(new KeyFrame(
                Duration.millis(800.0 * i / steps),
                e -> valueTxt.setText(String.valueOf(v))
            ));
        }
        card.sceneProperty().addListener((obs, o, s) -> {
            if (s != null) counter.play();
        });

        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: " + color + ";" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;" +
            "-fx-effect: dropshadow(gaussian," + color + "33,15,0,0,4);"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        ));

        return card;
    }

    private VBox wrapChart(javafx.scene.Node chart, String title) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));
        box.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );
        Label lbl = new Label(title);
        lbl.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 12px; -fx-font-weight: bold;");
        box.getChildren().addAll(lbl, chart);
        return box;
    }

    private void showPeriodChangeToast(String period) {
        // Recharge avec animation pour montrer le changement de période
        FadeTransition fadeOut = new FadeTransition(
            Duration.millis(200), sectionsContainer);
        fadeOut.setToValue(0.3);
        fadeOut.setOnFinished(e -> {
            PauseTransition pause = new PauseTransition(Duration.millis(300));
            pause.setOnFinished(ev -> {
                renderContent();
                FadeTransition fadeIn = new FadeTransition(
                    Duration.millis(300), sectionsContainer);
                fadeIn.setToValue(1);
                fadeIn.play();
            });
            pause.play();
        });
        fadeOut.play();
    }
}
