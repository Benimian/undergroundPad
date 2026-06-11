package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.util.StageManager;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Random;

public class SplashScreen {

    private static final Random RNG = new Random();

    public void show(Stage stage) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #0A0E1A;");
        root.setPrefSize(600, 400);

        // ── PARTICULES FLOTTANTES
        Pane particlesPane = new Pane();
        particlesPane.setPrefSize(600, 400);
        particlesPane.setMouseTransparent(true);
        addParticles(particlesPane, 60);

        // ── CERCLES DÉCORATIFS
        for (int i = 0; i < 3; i++) {
            Circle circle = new Circle(80 + i * 60);
            circle.setFill(Color.TRANSPARENT);
            circle.setStroke(Color.web("#3B82F6", 0.06 + i * 0.02));
            circle.setStrokeWidth(1);
            ScaleTransition st = new ScaleTransition(
                Duration.seconds(3 + i), circle);
            st.setFromX(0.8); st.setToX(1.2);
            st.setFromY(0.8); st.setToY(1.2);
            st.setAutoReverse(true);
            st.setCycleCount(Animation.INDEFINITE);
            st.play();
            root.getChildren().add(circle);
        }

        root.getChildren().add(particlesPane);

        // ── ICÔNE LOGO
        StackPane iconPane = new StackPane();
        Rectangle book = new Rectangle(60, 72);
        book.setFill(Color.web("#1E293B"));
        book.setArcWidth(8); book.setArcHeight(8);
        book.setStroke(Color.web("#3B82F6")); book.setStrokeWidth(2);

        Rectangle spine = new Rectangle(8, 72);
        spine.setFill(Color.web("#3B82F6"));
        spine.setArcWidth(4); spine.setArcHeight(4);
        StackPane.setAlignment(spine, Pos.CENTER_LEFT);

        VBox lines = new VBox(8);
        lines.setAlignment(Pos.CENTER);
        lines.setPadding(new javafx.geometry.Insets(0, 0, 0, 12));
        for (int i = 0; i < 4; i++) {
            Rectangle line = new Rectangle(32, 2);
            line.setFill(Color.web("#3B82F6", 0.5));
            line.setArcWidth(2); line.setArcHeight(2);
            lines.getChildren().add(line);
        }

        Circle dot = new Circle(4, Color.web("#3B82F6"));
        StackPane.setAlignment(dot, Pos.TOP_RIGHT);
        dot.setTranslateX(-8); dot.setTranslateY(8);
        ScaleTransition dotPulse = new ScaleTransition(
            Duration.millis(800), dot);
        dotPulse.setFromX(0.5); dotPulse.setToX(1.5);
        dotPulse.setFromY(0.5); dotPulse.setToY(1.5);
        dotPulse.setAutoReverse(true);
        dotPulse.setCycleCount(Animation.INDEFINITE);
        dotPulse.play();

        iconPane.getChildren().addAll(book, spine, lines, dot);
        DropShadow iconGlow = new DropShadow(20, Color.web("#3B82F6", 0.8));
        iconPane.setEffect(iconGlow);

        // ── TYPEWRITER TEXT
        Text logoText = new Text();
        logoText.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 36));
        logoText.setFill(Color.WHITE);
        DropShadow textGlow = new DropShadow(15, Color.web("#3B82F6", 0.6));
        logoText.setEffect(textGlow);

        Text subtitleText = new Text();
        subtitleText.setFont(Font.font("SF Pro Display", FontWeight.NORMAL, 11));
        subtitleText.setFill(Color.web("#64748B"));

        // Curseur clignotant
        Text cursor = new Text("|");
        cursor.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 36));
        cursor.setFill(Color.web("#3B82F6"));
        Timeline cursorBlink = new Timeline(
            new KeyFrame(Duration.millis(500),
                e -> cursor.setVisible(!cursor.isVisible())));
        cursorBlink.setCycleCount(Animation.INDEFINITE);
        cursorBlink.play();

        HBox logoLine = new HBox(0, logoText, cursor);
        logoLine.setAlignment(Pos.CENTER);

        VBox logoBox = new VBox(12);
        logoBox.setAlignment(Pos.CENTER);
        logoBox.getChildren().addAll(iconPane, logoLine, subtitleText);

        // ── PROGRESS BAR
        VBox bottomBox = new VBox(10);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setMaxWidth(320);

        Text loadingText = new Text("Initialisation...");
        loadingText.setFont(Font.font(12));
        loadingText.setFill(Color.web("#475569"));

        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(320);
        progressBar.setPrefHeight(4);
        progressBar.setStyle(
            "-fx-accent: #3B82F6;" +
            "-fx-background-color: #1E293B;" +
            "-fx-background-radius: 4px;"
        );

        bottomBox.getChildren().addAll(loadingText, progressBar);
        StackPane.setAlignment(bottomBox, Pos.BOTTOM_CENTER);
        StackPane.setMargin(bottomBox, new javafx.geometry.Insets(0,0,40,0));

        root.getChildren().addAll(logoBox, bottomBox);

        Scene scene = new Scene(root, 600, 400);
        scene.setFill(Color.web("#0A0E1A"));
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();

        // ── ANIMATIONS
        // Fade in global
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), root);
        fadeIn.setFromValue(0); fadeIn.setToValue(1);

        // Typewriter "undergroundPad"
        String fullText = "undergroundPad";
        Timeline typewriter = new Timeline();
        for (int i = 1; i <= fullText.length(); i++) {
            final String partial = fullText.substring(0, i);
            typewriter.getKeyFrames().add(new KeyFrame(
                Duration.millis(i * 80),
                e -> logoText.setText(partial)
            ));
        }
        typewriter.setOnFinished(e -> {
            cursor.setVisible(false);
            cursorBlink.stop();
            subtitleText.setText("CAHIER DE TEXTE NUMÉRIQUE");
        });

        // Typewriter subtitle
        String subText = "CAHIER DE TEXTE NUMÉRIQUE";
        Timeline subTypewriter = new Timeline();
        for (int i = 1; i <= subText.length(); i++) {
            final String partial = subText.substring(0, i);
            subTypewriter.getKeyFrames().add(new KeyFrame(
                Duration.millis(i * 40),
                e -> subtitleText.setText(partial)
            ));
        }

        typewriter.setOnFinished(e -> {
            cursor.setVisible(false);
            cursorBlink.stop();
            subTypewriter.play();
        });

        // Progress 3 secondes
        Timeline progress = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(progressBar.progressProperty(), 0)),
            new KeyFrame(Duration.seconds(3),
                new KeyValue(progressBar.progressProperty(), 1,
                Interpolator.EASE_BOTH))
        );

        Timeline loadingMsgs = new Timeline(
            new KeyFrame(Duration.seconds(0.8),
                e -> loadingText.setText("Chargement des modules...")),
            new KeyFrame(Duration.seconds(1.6),
                e -> loadingText.setText("Connexion base de données...")),
            new KeyFrame(Duration.seconds(2.3),
                e -> loadingText.setText("Prêt ✓"))
        );

        progress.setOnFinished(e -> slideToLogin(stage, root));

        stage.show();
        fadeIn.play();
        typewriter.play();
        progress.play();
        loadingMsgs.play();
    }

    private void addParticles(Pane pane, int count) {
        for (int i = 0; i < count; i++) {
            double size = RNG.nextDouble() * 3 + 1;
            Circle particle = new Circle(size);
            double opacity = RNG.nextDouble() * 0.5 + 0.1;
            particle.setFill(Color.web("#3B82F6", opacity));

            double startX = RNG.nextDouble() * 600;
            double startY = RNG.nextDouble() * 400;
            particle.setTranslateX(startX);
            particle.setTranslateY(startY);

            // Mouvement flottant
            double durationSec = RNG.nextDouble() * 6 + 4;
            double deltaX = (RNG.nextDouble() - 0.5) * 80;
            double deltaY = (RNG.nextDouble() - 0.5) * 80;

            TranslateTransition tt = new TranslateTransition(
                Duration.seconds(durationSec), particle);
            tt.setByX(deltaX);
            tt.setByY(deltaY);
            tt.setAutoReverse(true);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setInterpolator(Interpolator.EASE_BOTH);

            // Fade pulsation
            FadeTransition ft = new FadeTransition(
                Duration.seconds(durationSec / 2), particle);
            ft.setFromValue(opacity);
            ft.setToValue(opacity * 0.3);
            ft.setAutoReverse(true);
            ft.setCycleCount(Animation.INDEFINITE);

            // Délai aléatoire
            tt.setDelay(Duration.millis(RNG.nextDouble() * 2000));
            ft.setDelay(Duration.millis(RNG.nextDouble() * 2000));

            tt.play();
            ft.play();
            pane.getChildren().add(particle);
        }
    }

    private void slideToLogin(Stage stage, StackPane splashRoot) {
        TranslateTransition slideOut = new TranslateTransition(
            Duration.millis(500), splashRoot);
        slideOut.setFromY(0);
        slideOut.setToY(-400);
        slideOut.setInterpolator(Interpolator.EASE_IN);
        slideOut.setOnFinished(ev -> {
            try {
                LoginView loginView = new LoginView();
                Scene loginScene = loginView.createScene();
                stage.setResizable(true);
                StageManager.setScene(loginScene);
                stage.setWidth(960);
                stage.setHeight(640);
                stage.centerOnScreen();
                // Root est un HBox (illustration + formulaire)
                javafx.scene.layout.Pane loginRoot =
                    (javafx.scene.layout.Pane) loginScene.getRoot();
                loginRoot.setTranslateY(400);
                TranslateTransition slideIn = new TranslateTransition(
                    Duration.millis(500), loginRoot);
                slideIn.setFromY(400);
                slideIn.setToY(0);
                slideIn.setInterpolator(Interpolator.EASE_OUT);
                slideIn.play();
            } catch (Exception e) { e.printStackTrace(); }
        });
        slideOut.play();
    }
}
