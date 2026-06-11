package com.esitec.undergroundpad.util;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Skeleton Loading — effet shimmer pendant le chargement des données.
 * S'utilise comme placeholder avant que les vraies données arrivent.
 */
public class SkeletonLoader {

    /**
     * Crée un skeleton card (placeholder animé)
     */
    public static VBox createSkeletonCard(double width, double height) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setPrefWidth(width);
        card.setPrefHeight(height);
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        // Ligne titre
        card.getChildren().add(shimmerRect(width * 0.4, 14));
        // Ligne valeur grande
        card.getChildren().add(shimmerRect(width * 0.6, 32));
        // Ligne label
        card.getChildren().add(shimmerRect(width * 0.5, 10));

        return card;
    }

    /**
     * Crée un skeleton table row
     */
    public static HBox createSkeletonRow(double width) {
        HBox row = new HBox(16);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: transparent transparent #1E293B transparent;" +
            "-fx-border-width: 1px;"
        );

        // Avatar
        Rectangle avatar = shimmerCircle(36);
        // Colonnes de texte
        VBox textCols = new VBox(6);
        textCols.getChildren().addAll(
            shimmerRect(180, 12),
            shimmerRect(120, 10)
        );
        HBox.setHgrow(textCols, Priority.ALWAYS);

        row.getChildren().addAll(
            avatar, textCols,
            shimmerRect(80, 24),
            shimmerRect(80, 24),
            shimmerRect(100, 32)
        );
        return row;
    }

    /**
     * Dashboard home skeleton — stats + graphiques
     */
    public static VBox createDashboardSkeleton() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(32));
        root.setStyle("-fx-background-color: #0A0E1A;");

        // Header skeleton
        VBox header = new VBox(8);
        header.getChildren().addAll(
            shimmerRect(280, 28),
            shimmerRect(200, 16)
        );

        // Stats cards skeleton
        HBox statsRow = new HBox(16);
        for (int i = 0; i < 4; i++) {
            statsRow.getChildren().add(createSkeletonCard(190, 110));
        }

        // Chart skeleton
        HBox chartsRow = new HBox(16);
        chartsRow.getChildren().addAll(
            createSkeletonCard(340, 260),
            createSkeletonCard(380, 260)
        );

        // Bar chart skeleton
        VBox barSkeleton = createSkeletonCard(740, 220);

        root.getChildren().addAll(header, statsRow, chartsRow, barSkeleton);
        return root;
    }

    /**
     * Rectangle shimmer animé
     */
    public static Rectangle shimmerRect(double w, double h) {
        Rectangle rect = new Rectangle(w, h);
        rect.setFill(Color.web("#1E293B"));
        rect.setArcWidth(6); rect.setArcHeight(6);
        animateShimmer(rect);
        return rect;
    }

    /**
     * Cercle shimmer animé (pour avatars)
     */
    public static Rectangle shimmerCircle(double size) {
        Rectangle rect = new Rectangle(size, size);
        rect.setFill(Color.web("#1E293B"));
        rect.setArcWidth(size); rect.setArcHeight(size);
        animateShimmer(rect);
        return rect;
    }

    private static void animateShimmer(Rectangle rect) {
        // Pulse de luminosité
        FadeTransition ft = new FadeTransition(Duration.millis(900), rect);
        ft.setFromValue(0.4);
        ft.setToValue(1.0);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.setInterpolator(Interpolator.EASE_BOTH);

        // Délai aléatoire pour décaler les animations
        ft.setDelay(Duration.millis(Math.random() * 400));
        ft.play();
    }

    /**
     * Affiche le skeleton puis remplace par le vrai contenu après délai
     */
    public static void showThenLoad(
            javafx.scene.layout.StackPane container,
            VBox skeleton,
            java.util.function.Supplier<javafx.scene.Node> contentSupplier,
            int delayMs) {

        container.getChildren().setAll(skeleton);

        javafx.concurrent.Task<javafx.scene.Node> task =
            new javafx.concurrent.Task<>() {
            @Override
            protected javafx.scene.Node call() throws Exception {
                Thread.sleep(delayMs);
                return contentSupplier.get();
            }
        };

        task.setOnSucceeded(e -> {
            javafx.scene.Node content = task.getValue();
            FadeTransition ft = new FadeTransition(Duration.millis(300), content);
            ft.setFromValue(0); ft.setToValue(1);
            container.getChildren().setAll(content);
            ft.play();
        });

        new Thread(task).start();
    }
}
