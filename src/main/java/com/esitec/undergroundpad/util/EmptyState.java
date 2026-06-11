package com.esitec.undergroundpad.util;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.util.Duration;

/**
 * Empty states illustrés — affichés quand une liste est vide.
 */
public class EmptyState {

    public enum Type {
        NO_SEANCES, NO_COURS, NO_USERS, NO_NOTIFICATIONS, NO_RESULTS
    }

    public static VBox create(Type type, String actionLabel,
            Runnable onAction) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new javafx.geometry.Insets(60, 40, 60, 40));

        // Illustration SVG
        StackPane illustration = buildIllustration(type);

        // Animation flottante
        TranslateTransition float1 = new TranslateTransition(
            Duration.seconds(2.5), illustration);
        float1.setByY(-10);
        float1.setAutoReverse(true);
        float1.setCycleCount(Animation.INDEFINITE);
        float1.setInterpolator(Interpolator.EASE_BOTH);
        float1.play();

        // Textes
        Text emoji = new Text(getEmoji(type));
        emoji.setFont(Font.font(52));

        Text title = new Text(getTitle(type));
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 20));
        title.setFill(Color.web("#CBD5E1"));
        title.setTextAlignment(TextAlignment.CENTER);

        Text subtitle = new Text(getSubtitle(type));
        subtitle.setFont(Font.font(14));
        subtitle.setFill(Color.web("#64748B"));
        subtitle.setTextAlignment(TextAlignment.CENTER);
        subtitle.setWrappingWidth(320);

        root.getChildren().addAll(illustration, title, subtitle);

        // Bouton action optionnel
        if (actionLabel != null && onAction != null) {
            Button actionBtn = new Button(actionLabel);
            actionBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
                "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
                "-fx-background-radius: 10px; -fx-padding: 10px 24px; -fx-cursor: hand;"
            );
            actionBtn.setOnAction(e -> onAction.run());
            RippleEffect.apply(actionBtn, "#3B82F6");
            root.getChildren().add(actionBtn);
        }

        // Animation d'entrée
        root.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(500), root);
        ft.setToValue(1);
        ft.setDelay(Duration.millis(200));
        ft.play();

        return root;
    }

    private static StackPane buildIllustration(Type type) {
        StackPane pane = new StackPane();
        pane.setPrefSize(120, 120);

        // Fond cercle
        Circle bg = new Circle(55, Color.web("#111827"));
        bg.setStroke(Color.web("#1E293B")); bg.setStrokeWidth(2);

        // Icône centrale selon type
        Text icon = new Text(getEmoji(type));
        icon.setFont(Font.font(44));

        // Cercles décoratifs
        Circle dec1 = new Circle(8, Color.web("#3B82F6", 0.15));
        dec1.setTranslateX(-45); dec1.setTranslateY(-30);
        Circle dec2 = new Circle(5, Color.web("#8B5CF6", 0.15));
        dec2.setTranslateX(40); dec2.setTranslateY(-35);
        Circle dec3 = new Circle(6, Color.web("#10B981", 0.15));
        dec3.setTranslateX(42); dec3.setTranslateY(28);

        pane.getChildren().addAll(bg, dec1, dec2, dec3, icon);

        // Glow effect
        javafx.scene.effect.DropShadow glow =
            new javafx.scene.effect.DropShadow(20, Color.web("#3B82F6", 0.2));
        pane.setEffect(glow);

        return pane;
    }

    private static String getEmoji(Type type) {
        return switch (type) {
            case NO_SEANCES       -> "📭";
            case NO_COURS         -> "📚";
            case NO_USERS         -> "👥";
            case NO_NOTIFICATIONS -> "🔔";
            case NO_RESULTS       -> "🔍";
        };
    }

    private static String getTitle(Type type) {
        return switch (type) {
            case NO_SEANCES       -> "Aucune séance pour l'instant";
            case NO_COURS         -> "Aucun cours assigné";
            case NO_USERS         -> "Aucun utilisateur trouvé";
            case NO_NOTIFICATIONS -> "Tout est à jour !";
            case NO_RESULTS       -> "Aucun résultat trouvé";
        };
    }

    private static String getSubtitle(Type type) {
        return switch (type) {
            case NO_SEANCES ->
                "Commencez par ajouter votre première séance\npour qu'elle apparaisse ici.";
            case NO_COURS ->
                "Aucun cours ne vous a encore été assigné.\nContactez le chef de département.";
            case NO_USERS ->
                "Aucun utilisateur ne correspond\nà votre recherche.";
            case NO_NOTIFICATIONS ->
                "Vous n'avez aucune notification\nen attente. Bravo !";
            case NO_RESULTS ->
                "Essayez avec des termes différents\nou élargissez votre recherche.";
        };
    }
}
