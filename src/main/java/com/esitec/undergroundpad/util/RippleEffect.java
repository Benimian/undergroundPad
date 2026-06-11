package com.esitec.undergroundpad.util;

import javafx.animation.*;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Effet ripple (vague) sur les boutons au clic.
 * S'applique à n'importe quel bouton JavaFX.
 */
public class RippleEffect {

    /**
     * Applique l'effet ripple à un bouton
     */
    public static void apply(Button btn, String rippleColor) {
        // Créer un StackPane wrapper
        StackPane wrapper = new StackPane();
        wrapper.getChildren().add(btn);
        wrapper.setStyle("-fx-background-radius: 8px; -fx-background-color: transparent;");

        btn.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
            // Créer le cercle ripple
            Circle ripple = new Circle(0);
            ripple.setFill(Color.web(rippleColor, 0.25));
            ripple.setCenterX(event.getX());
            ripple.setCenterY(event.getY());
            ripple.setMouseTransparent(true);

            wrapper.getChildren().add(ripple);

            // Animation expansion
            Timeline expand = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(ripple.radiusProperty(), 0),
                    new KeyValue(ripple.opacityProperty(), 0.35)),
                new KeyFrame(Duration.millis(500),
                    new KeyValue(ripple.radiusProperty(),
                        Math.max(btn.getWidth(), btn.getHeight()) * 1.5,
                        Interpolator.EASE_OUT),
                    new KeyValue(ripple.opacityProperty(), 0,
                        Interpolator.EASE_OUT))
            );
            expand.setOnFinished(e -> wrapper.getChildren().remove(ripple));
            expand.play();
        });

        // Hover glow
        btn.setOnMouseEntered(e -> {
            DropShadow glow = new DropShadow(12, Color.web(rippleColor, 0.4));
            btn.setEffect(glow);
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.02); st.setToY(1.02); st.play();
        });
        btn.setOnMouseExited(e -> {
            btn.setEffect(null);
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
    }

    /**
     * Applique ripple + checkmark animé après succès
     */
    public static void applyWithSuccess(Button btn, String rippleColor,
            Runnable onAction) {
        apply(btn, rippleColor);
        String originalText = btn.getText();
        String originalStyle = btn.getStyle();

        btn.setOnAction(e -> {
            btn.setText("⏳");
            btn.setDisable(true);

            javafx.concurrent.Task<Void> task = new javafx.concurrent.Task<>() {
                @Override protected Void call() throws Exception {
                    onAction.run();
                    Thread.sleep(500);
                    return null;
                }
            };
            task.setOnSucceeded(ev -> {
                btn.setText("✅");
                btn.setStyle(originalStyle.replace(rippleColor,
                    "#10B981") + "-fx-background-color: #10B981;");

                // Pulse animation sur le checkmark
                ScaleTransition pulse = new ScaleTransition(
                    Duration.millis(200), btn);
                pulse.setFromX(0.8); pulse.setToX(1.0);
                pulse.setFromY(0.8); pulse.setToY(1.0);
                pulse.play();

                // Revenir à l'état normal après 1.5s
                PauseTransition pause = new PauseTransition(Duration.millis(1500));
                pause.setOnFinished(ev2 -> {
                    btn.setText(originalText);
                    btn.setStyle(originalStyle);
                    btn.setDisable(false);
                });
                pause.play();
            });
            new Thread(task).start();
        });
    }

    /**
     * Applique stagger animation sur une liste de nodes
     * (apparaissent un par un depuis le bas)
     */
    public static void staggerFadeIn(java.util.List<? extends javafx.scene.Node> nodes,
            int delayBetween) {
        for (int i = 0; i < nodes.size(); i++) {
            javafx.scene.Node node = nodes.get(i);
            node.setOpacity(0);
            node.setTranslateY(20);

            FadeTransition ft = new FadeTransition(Duration.millis(400), node);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(i * delayBetween));

            TranslateTransition tt = new TranslateTransition(
                Duration.millis(400), node);
            tt.setToY(0);
            tt.setDelay(Duration.millis(i * delayBetween));
            tt.setInterpolator(Interpolator.EASE_OUT);

            ft.play(); tt.play();
        }
    }
}
