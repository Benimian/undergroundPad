package com.esitec.undergroundpad.service;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Mode présentation — navigue automatiquement dans les vraies pages
 * du dashboard (pas de slides factices). Chaque étape déclenche
 * réellement le menu correspondant et affiche un bandeau discret
 * en bas indiquant ce qui est montré.
 */
public class PresentationModeService {

    private static PresentationModeService instance;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private StackPane overlay;
    private Label stepLabel;
    private HBox dotsRow;
    private List<Step> steps;
    private int currentIndex = 0;
    private SequentialTransition sequence;

    public record Step(String label, Runnable action, int durationSec) {}

    private PresentationModeService() {}

    public static PresentationModeService getInstance() {
        if (instance == null) instance = new PresentationModeService();
        return instance;
    }

    public boolean isRunning() { return running.get(); }

    /**
     * Démarre le mode présentation.
     * @param overlay      le contentArea (StackPane) du dashboard Chef
     * @param navigateTo   callback qui exécute handleMenu(idx) du dashboard
     */
    public void start(StackPane overlay, Consumer<Integer> navigateTo) {
        if (running.get()) return;
        running.set(true);
        this.overlay = overlay;
        this.currentIndex = 0;

        steps = List.of(
            new Step("Tableau de bord — vue d'ensemble",
                () -> navigateTo.accept(0), 4),
            new Step("Gestion des utilisateurs",
                () -> navigateTo.accept(1), 3),
            new Step("Cours & assignations",
                () -> navigateTo.accept(2), 3),
            new Step("Statistiques et graphiques interactifs",
                () -> navigateTo.accept(4), 5),
            new Step("Progression par cours",
                () -> navigateTo.accept(6), 3),
            new Step("Calendrier des séances",
                () -> navigateTo.accept(8), 3),
            new Step("Logs d'audit — traçabilité",
                () -> navigateTo.accept(7), 3),
            new Step("Retour au tableau de bord",
                () -> navigateTo.accept(0), 2)
        );

        buildBanner();
        runStep(0);
    }

    public void stop() {
        if (!running.get()) return;
        running.set(false);
        if (sequence != null) sequence.stop();
        removeBanner();
    }

    private void runStep(int index) {
        if (!running.get() || index >= steps.size()) {
            stop();
            return;
        }
        currentIndex = index;
        Step step = steps.get(index);

        // Exécuter la vraie navigation dans l'app
        step.action().run();
        updateBanner(step.label(), index, steps.size());

        PauseTransition pause = new PauseTransition(
            Duration.seconds(step.durationSec()));
        pause.setOnFinished(e -> runStep(index + 1));
        pause.play();
    }

    // ── Bandeau discret en bas, pas de bannière rouge plein écran
    private void buildBanner() {
        HBox banner = new HBox(14);
        banner.setId("presentation-banner");
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setPadding(new Insets(10, 20, 10, 18));
        banner.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 20, 0, 0, 6);"
        );
        banner.setMaxWidth(480);

        Circle recDot = new Circle(5, Color.web("#EF4444"));
        ScaleTransition pulse = new ScaleTransition(Duration.millis(700), recDot);
        pulse.setFromX(0.6); pulse.setToX(1.3);
        pulse.setFromY(0.6); pulse.setToY(1.3);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        stepLabel = new Label();
        stepLabel.setStyle(
            "-fx-text-fill: #E2E8F0; -fx-font-size: 12px; -fx-font-weight: bold;");
        HBox.setHgrow(stepLabel, Priority.ALWAYS);

        javafx.scene.control.Button stopBtn =
            new javafx.scene.control.Button("✕");
        stopBtn.setStyle(
            "-fx-background-color: rgba(255,255,255,0.06);" +
            "-fx-text-fill: #94A3B8; -fx-font-size: 11px;" +
            "-fx-background-radius: 50%; -fx-min-width: 22px;" +
            "-fx-min-height: 22px; -fx-cursor: hand; -fx-padding: 0;"
        );
        stopBtn.setOnAction(e -> stop());

        banner.getChildren().addAll(recDot, stepLabel, stopBtn);

        dotsRow = new HBox(5);
        dotsRow.setAlignment(Pos.CENTER);
        dotsRow.setPadding(new Insets(6, 0, 0, 0));

        VBox bannerBox = new VBox(8, banner, dotsRow);
        bannerBox.setAlignment(Pos.CENTER);
        bannerBox.setId("presentation-banner-box");

        StackPane.setAlignment(bannerBox, Pos.BOTTOM_CENTER);
        StackPane.setMargin(bannerBox, new Insets(0, 0, 20, 0));

        bannerBox.setOpacity(0);
        bannerBox.setTranslateY(20);
        overlay.getChildren().add(bannerBox);

        ParallelTransition in = new ParallelTransition(
            fade(bannerBox, 1, 350),
            translateY(bannerBox, 0, 350)
        );
        in.play();
    }

    private void updateBanner(String text, int index, int total) {
        if (stepLabel == null) return;
        stepLabel.setText("🎬  " + text);

        dotsRow.getChildren().clear();
        for (int i = 0; i < total; i++) {
            Region dot = new Region();
            boolean active = (i == index);
            dot.setPrefSize(active ? 18 : 6, 6);
            dot.setStyle(
                "-fx-background-radius: 3px; -fx-background-color: " +
                (active ? "#3B82F6" : "#1E293B") + ";"
            );
            dotsRow.getChildren().add(dot);
        }
    }

    private void removeBanner() {
        if (overlay == null) return;
        javafx.scene.Node banner = overlay.getChildren().stream()
            .filter(n -> "presentation-banner-box".equals(n.getId()))
            .findFirst().orElse(null);
        if (banner == null) return;

        FadeTransition out = new FadeTransition(Duration.millis(300), banner);
        out.setToValue(0);
        out.setOnFinished(e -> overlay.getChildren().remove(banner));
        out.play();
    }

    private FadeTransition fade(javafx.scene.Node n, double to, int ms) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), n);
        ft.setToValue(to);
        return ft;
    }

    private TranslateTransition translateY(javafx.scene.Node n,
            double to, int ms) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(ms), n);
        tt.setToY(to);
        return tt;
    }
}
