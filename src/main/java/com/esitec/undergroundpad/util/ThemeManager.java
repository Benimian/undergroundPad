package com.esitec.undergroundpad.util;

import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * Gestionnaire de thème dark/light.
 * Singleton — gère le thème globalement.
 */
public class ThemeManager {

    private static ThemeManager instance;
    private static final BooleanProperty isDark =
        new SimpleBooleanProperty(true);
    private static Scene currentScene;

    private ThemeManager() {}

    public static ThemeManager getInstance() {
        if (instance == null) instance = new ThemeManager();
        return instance;
    }

    public static boolean isDark() { return isDark.get(); }
    public static BooleanProperty isDarkProperty() { return isDark; }

    public static void setScene(Scene scene) {
        currentScene = scene;
    }

    public static void toggle() {
        isDark.set(!isDark.get());
        applyTheme();
    }

    public static void applyTheme() {
        if (currentScene == null) return;
        if (isDark.get()) {
            currentScene.getRoot().getStyleClass().remove("light-theme");
        } else {
            if (!currentScene.getRoot().getStyleClass().contains("light-theme")) {
                currentScene.getRoot().getStyleClass().add("light-theme");
            }
        }
    }

    /**
     * Crée le bouton toggle dark/light stylisé
     */
    public static StackPane createToggle() {
        StackPane container = new StackPane();
        container.setPrefSize(68, 32);

        // Track (fond)
        Rectangle track = new Rectangle(60, 28);
        track.setArcWidth(28); track.setArcHeight(28);
        track.setFill(isDark.get()
            ? Color.web("#3B82F6") : Color.web("#CBD5E1"));

        // Icônes
        Text moonIcon = new Text("🌙");
        moonIcon.setStyle("-fx-font-size: 12px;");
        moonIcon.setTranslateX(-12);

        Text sunIcon = new Text("☀️");
        sunIcon.setStyle("-fx-font-size: 12px;");
        sunIcon.setTranslateX(12);

        // Thumb (cercle blanc)
        Circle thumb = new Circle(11, Color.WHITE);
        thumb.setEffect(new javafx.scene.effect.DropShadow(
            4, Color.web("rgba(0,0,0,0.3)")));
        thumb.setTranslateX(isDark.get() ? 14 : -14);

        container.getChildren().addAll(track, moonIcon, sunIcon, thumb);
        container.setStyle("-fx-cursor: hand;");

        // Animation au clic
        container.setOnMouseClicked(e -> {
            boolean nowDark = !isDark.get();

            TranslateTransition tt = new TranslateTransition(
                Duration.millis(200), thumb);
            tt.setToX(nowDark ? 14 : -14);
            tt.play();

            track.setFill(nowDark
                ? Color.web("#3B82F6") : Color.web("#CBD5E1"));

            toggle();
        });

        // Hover
        container.setOnMouseEntered(e ->
            track.setOpacity(0.85));
        container.setOnMouseExited(e ->
            track.setOpacity(1.0));

        // Sync avec le thème global
        isDark.addListener((obs, o, dark) -> {
            track.setFill(dark
                ? Color.web("#3B82F6") : Color.web("#CBD5E1"));
            thumb.setTranslateX(dark ? 14 : -14);
        });

        return container;
    }

    // Couleurs dynamiques selon thème
    public static String getBg()        { return isDark.get() ? "#0A0E1A" : "#F1F5F9"; }
    public static String getSidebarBg() { return isDark.get() ? "#0D1117" : "#FFFFFF"; }
    public static String getCardBg()    { return isDark.get() ? "#111827" : "#FFFFFF"; }
    public static String getBorder()    { return isDark.get() ? "#1E293B" : "#E2E8F0"; }
    public static String getInputBg()   { return isDark.get() ? "#161B2C" : "#F1F5F9"; }
    public static String getTextPrimary()   { return isDark.get() ? "#F1F5F9" : "#0F172A"; }
    public static String getTextSecondary() { return isDark.get() ? "#94A3B8" : "#64748B"; }
    public static String getTextMuted()     { return isDark.get() ? "#64748B" : "#94A3B8"; }
    public static String getMenuHover()     { return isDark.get() ? "#161B2C" : "#F8FAFC"; }
    public static String getRowHover()      { return isDark.get() ? "#161B2C" : "#F8FAFC"; }
}
