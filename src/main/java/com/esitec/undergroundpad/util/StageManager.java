package com.esitec.undergroundpad.util;

import javafx.stage.Stage;

/**
 * Gestionnaire de fenêtre — préserve la taille
 * même après déconnexion/reconnexion.
 */
public class StageManager {

    private static StageManager instance;
    private static Stage primaryStage;
    private static double width  = 1100;
    private static double height = 700;
    private static double x = -1;
    private static double y = -1;
    private static boolean maximized = false;

    private StageManager() {}

    public static StageManager getInstance() {
        if (instance == null) instance = new StageManager();
        return instance;
    }

    public static void setStage(Stage stage) {
        primaryStage = stage;

        // Écouter les changements de taille
        stage.widthProperty().addListener((obs, o, w) -> {
            if (!stage.isMaximized()) width = w.doubleValue();
        });
        stage.heightProperty().addListener((obs, o, h) -> {
            if (!stage.isMaximized()) height = h.doubleValue();
        });
        stage.xProperty().addListener((obs, o, px) -> x = px.doubleValue());
        stage.yProperty().addListener((obs, o, py) -> y = py.doubleValue());
        stage.maximizedProperty().addListener((obs, o, max) -> maximized = max);
    }

    public static Stage getStage() { return primaryStage; }

    /**
     * Applique la taille mémorisée au stage
     */
    public static void applySize() {
        if (primaryStage == null) return;
        primaryStage.setWidth(width);
        primaryStage.setHeight(height);
        if (maximized) primaryStage.setMaximized(true);
        if (x >= 0 && y >= 0) {
            primaryStage.setX(x);
            primaryStage.setY(y);
        } else {
            primaryStage.centerOnScreen();
        }
    }

    /**
     * Change de scène SANS changer la taille
     */
    public static void setScene(javafx.scene.Scene scene) {
        if (primaryStage == null) return;
        double w = primaryStage.getWidth();
        double h = primaryStage.getHeight();
        double px = primaryStage.getX();
        double py = primaryStage.getY();
        boolean max = primaryStage.isMaximized();

        primaryStage.setScene(scene);

        if (max) {
            primaryStage.setMaximized(true);
        } else {
            primaryStage.setWidth(w);
            primaryStage.setHeight(h);
            primaryStage.setX(px);
            primaryStage.setY(py);
        }
        ThemeManager.setScene(scene);
        ThemeManager.applyTheme();
    }

    public static double getWidth()  { return width; }
    public static double getHeight() { return height; }
}
