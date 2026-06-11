package com.esitec.undergroundpad.util;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Dialogs de confirmation stylisés — remplacent les Alert JavaFX basiques.
 */
public class ConfirmDialog {

    public enum DialogType { SUCCESS, WARNING, DANGER, INFO }

    /**
     * Dialog de confirmation avec callback
     */
    public static void confirm(
            Stage owner,
            String title,
            String message,
            String confirmText,
            DialogType type,
            Runnable onConfirm) {

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.TRANSPARENT);
        dialog.setResizable(false);

        // Overlay sombre
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");
        overlay.setPrefSize(owner.getWidth(), owner.getHeight());

        // Card dialog
        VBox card = new VBox(20);
        card.setPadding(new Insets(32));
        card.setMaxWidth(400);
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 20px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 20px; -fx-border-width: 1px;"
        );
        DropShadow shadow = new DropShadow(40, Color.web("#000000", 0.6));
        card.setEffect(shadow);

        // Icône type
        String[] typeConfig = switch (type) {
            case SUCCESS -> new String[]{"✅", "#10B981", "rgba(16,185,129,0.1)"};
            case WARNING -> new String[]{"⚠️", "#EAB308", "rgba(234,179,8,0.1)"};
            case DANGER  -> new String[]{"🗑️", "#EF4444", "rgba(239,68,68,0.1)"};
            case INFO    -> new String[]{"ℹ️", "#3B82F6", "rgba(59,130,246,0.1)"};
        };

        StackPane iconPane = new StackPane();
        Circle iconBg = new Circle(32, Color.web(typeConfig[2]));
        iconBg.setStroke(Color.web(typeConfig[1], 0.3));
        iconBg.setStrokeWidth(1.5);
        Text iconTxt = new Text(typeConfig[0]);
        iconTxt.setFont(Font.font(28));
        iconPane.getChildren().addAll(iconBg, iconTxt);

        // Pulse sur l'icône
        ScaleTransition pulse = new ScaleTransition(
            Duration.millis(1000), iconPane);
        pulse.setFromX(0.95); pulse.setToX(1.05);
        pulse.setFromY(0.95); pulse.setToY(1.05);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        // Textes
        Text titleTxt = new Text(title);
        titleTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 18));
        titleTxt.setFill(Color.web("#F1F5F9"));
        titleTxt.setTextAlignment(TextAlignment.CENTER);

        Text msgTxt = new Text(message);
        msgTxt.setFont(Font.font(13));
        msgTxt.setFill(Color.web("#94A3B8"));
        msgTxt.setTextAlignment(TextAlignment.CENTER);
        msgTxt.setWrappingWidth(320);

        // Boutons
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER);

        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 10px;" +
            "-fx-background-radius: 10px; -fx-text-fill: #94A3B8;" +
            "-fx-font-size: 13px; -fx-padding: 10px 24px; -fx-cursor: hand;"
        );
        cancelBtn.setOnMouseEntered(e -> cancelBtn.setStyle(
            "-fx-background-color: #161B2C;" +
            "-fx-border-color: #2D3748; -fx-border-radius: 10px;" +
            "-fx-background-radius: 10px; -fx-text-fill: #CBD5E1;" +
            "-fx-font-size: 13px; -fx-padding: 10px 24px; -fx-cursor: hand;"
        ));
        cancelBtn.setOnMouseExited(e -> cancelBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 10px;" +
            "-fx-background-radius: 10px; -fx-text-fill: #94A3B8;" +
            "-fx-font-size: 13px; -fx-padding: 10px 24px; -fx-cursor: hand;"
        ));

        Button confirmBtn = new Button(confirmText);
        confirmBtn.setStyle(
            "-fx-background-color: " + typeConfig[1] + ";" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 10px 24px; -fx-cursor: hand;"
        );
        confirmBtn.setOnMouseEntered(e -> {
            DropShadow glow = new DropShadow(12, Color.web(typeConfig[1], 0.5));
            confirmBtn.setEffect(glow);
            ScaleTransition st = new ScaleTransition(Duration.millis(100), confirmBtn);
            st.setToX(1.03); st.setToY(1.03); st.play();
        });
        confirmBtn.setOnMouseExited(e -> {
            confirmBtn.setEffect(null);
            ScaleTransition st = new ScaleTransition(Duration.millis(100), confirmBtn);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });

        cancelBtn.setOnAction(e -> closeDialog(dialog, card));
        confirmBtn.setOnAction(e -> {
            closeDialog(dialog, card);
            if (onConfirm != null) onConfirm.run();
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);
        card.getChildren().addAll(iconPane, titleTxt, msgTxt, btnRow);

        overlay.getChildren().add(card);
        overlay.setOnMouseClicked(e -> {
            if (e.getTarget() == overlay) closeDialog(dialog, card);
        });

        Scene scene = new Scene(overlay);
        scene.setFill(Color.TRANSPARENT);
        dialog.setScene(scene);

        // Animation d'entrée
        card.setScaleX(0.8); card.setScaleY(0.8); card.setOpacity(0);
        dialog.show();

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(250), card);
        scaleIn.setToX(1.0); scaleIn.setToY(1.0);
        scaleIn.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(250), card);
        fadeIn.setToValue(1);
        scaleIn.play(); fadeIn.play();
    }

    /**
     * Dialog de saisie de texte (pour rejet avec commentaire)
     */
    public static void prompt(
            Stage owner,
            String title,
            String placeholder,
            Consumer<String> onConfirm) {

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.TRANSPARENT);

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");

        VBox card = new VBox(20);
        card.setPadding(new Insets(32));
        card.setMaxWidth(420);
        card.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 20px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 20px; -fx-border-width: 1px;"
        );
        card.setEffect(new DropShadow(40, Color.web("#000000", 0.6)));

        Text titleTxt = new Text(title);
        titleTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 18));
        titleTxt.setFill(Color.web("#F1F5F9"));

        TextArea inputArea = new TextArea();
        inputArea.setPromptText(placeholder);
        inputArea.setPrefRowCount(4);
        inputArea.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 12px; -fx-font-size: 13px;"
        );
        inputArea.focusedProperty().addListener((obs, o, f) ->
            inputArea.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-border-color: " + (f ? "#3B82F6" : "#1E293B") + ";" +
                "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
                "-fx-text-fill: #E2E8F0; -fx-padding: 12px; -fx-font-size: 13px;"
            )
        );

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle(
            "-fx-background-color: transparent; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
            "-fx-text-fill: #94A3B8; -fx-padding: 9px 20px; -fx-cursor: hand;"
        );

        Button confirmBtn = new Button("❌  Rejeter");
        confirmBtn.setStyle(
            "-fx-background-color: #DC2626; -fx-text-fill: white;" +
            "-fx-font-weight: bold; -fx-background-radius: 10px;" +
            "-fx-padding: 9px 20px; -fx-cursor: hand;"
        );

        cancelBtn.setOnAction(e -> closeDialog(dialog, card));
        confirmBtn.setOnAction(e -> {
            String text = inputArea.getText().trim();
            if (!text.isEmpty()) {
                closeDialog(dialog, card);
                onConfirm.accept(text);
            } else {
                inputArea.setStyle(
                    "-fx-background-color: #161B2C; -fx-border-color: #EF4444;" +
                    "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
                    "-fx-text-fill: #E2E8F0; -fx-padding: 12px; -fx-font-size: 13px;"
                );
            }
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);
        card.getChildren().addAll(titleTxt, inputArea, btnRow);
        overlay.getChildren().add(card);

        Scene scene = new Scene(overlay);
        scene.setFill(Color.TRANSPARENT);
        dialog.setScene(scene);

        card.setScaleX(0.85); card.setScaleY(0.85); card.setOpacity(0);
        dialog.show();

        ScaleTransition st = new ScaleTransition(Duration.millis(250), card);
        st.setToX(1.0); st.setToY(1.0); st.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition ft = new FadeTransition(Duration.millis(250), card);
        ft.setToValue(1);
        st.play(); ft.play();
    }

    /**
     * Toast notification (coin bas droite)
     */
    public static void toast(StackPane root, String message,
            String color, int durationMs) {
        Label toast = new Label(message);
        toast.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 12px 20px;" +
            "-fx-effect: dropshadow(gaussian," + color + "88,15,0,0,4);"
        );
        StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(toast, new Insets(0, 24, 24, 0));

        toast.setTranslateY(60);
        toast.setOpacity(0);
        root.getChildren().add(toast);

        // Slide up + fade in
        TranslateTransition slideUp = new TranslateTransition(
            Duration.millis(300), toast);
        slideUp.setToY(0);
        slideUp.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), toast);
        fadeIn.setToValue(1);

        // Fade out après délai
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), toast);
        fadeOut.setToValue(0);
        fadeOut.setDelay(Duration.millis(durationMs));
        fadeOut.setOnFinished(e -> root.getChildren().remove(toast));

        slideUp.play(); fadeIn.play(); fadeOut.play();
    }

    private static void closeDialog(Stage dialog, VBox card) {
        ScaleTransition st = new ScaleTransition(Duration.millis(200), card);
        st.setToX(0.85); st.setToY(0.85);
        FadeTransition ft = new FadeTransition(Duration.millis(200), card);
        ft.setToValue(0);
        ft.setOnFinished(e -> dialog.close());
        st.play(); ft.play();
    }
}
