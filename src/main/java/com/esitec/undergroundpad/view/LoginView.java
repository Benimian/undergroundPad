package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.controller.LoginController;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

public class LoginView {

    private LoginController controller = new LoginController();

    public Scene createScene() {
        HBox root = new HBox();
        root.setStyle("-fx-background-color: #0A0E1A;");

        // ── CÔTÉ GAUCHE — Illustration SVG
        StackPane leftPanel = createLeftPanel();
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        leftPanel.setMinWidth(380);

        // ── CÔTÉ DROIT — Formulaire
        StackPane rightPanel = createRightPanel(root);
        rightPanel.setMinWidth(420);
        rightPanel.setMaxWidth(500);

        root.getChildren().addAll(leftPanel, rightPanel);

        Scene scene = new Scene(root);
        scene.setFill(Color.web("#0A0E1A"));
        try {
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm());
        } catch (Exception ignored) {}
        return scene;
    }

    private StackPane createLeftPanel() {
        StackPane panel = new StackPane();
        panel.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, " +
            "#0D1117, #0A1628);"
        );

        // Particules décoratives
        for (int i = 0; i < 30; i++) {
            double size = Math.random() * 3 + 1;
            Circle p = new Circle(size, Color.web("#3B82F6",
                Math.random() * 0.3 + 0.05));
            p.setTranslateX((Math.random() - 0.5) * 320);
            p.setTranslateY((Math.random() - 0.5) * 500);
            FadeTransition ft = new FadeTransition(
                Duration.seconds(Math.random() * 3 + 2), p);
            ft.setFromValue(0.1); ft.setToValue(0.5);
            ft.setAutoReverse(true);
            ft.setCycleCount(Animation.INDEFINITE);
            ft.play();
            panel.getChildren().add(p);
        }

        // Illustration carnet SVG stylisé
        VBox illustration = new VBox(24);
        illustration.setAlignment(Pos.CENTER);
        illustration.setPadding(new Insets(40));

        // Carnet principal
        StackPane notebook = buildNotebookIllustration();

        // Texte
        Text headline = new Text("Gérez vos cours\nde façon moderne");
        headline.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 26));
        headline.setFill(Color.WHITE);
        headline.setTextAlignment(TextAlignment.CENTER);
        headline.setLineSpacing(6);

        Text desc = new Text(
            "Planifiez, suivez et validez\nvos séances pédagogiques\nen temps réel.");
        desc.setFont(Font.font(14));
        desc.setFill(Color.web("#64748B"));
        desc.setTextAlignment(TextAlignment.CENTER);
        desc.setLineSpacing(4);

        // Features pills
        HBox pills = new HBox(10);
        pills.setAlignment(Pos.CENTER);
        String[] features = {"📊 Stats", "📄 PDF", "🔔 Alertes"};
        for (String f : features) {
            Label pill = new Label(f);
            pill.setStyle(
                "-fx-background-color: rgba(59,130,246,0.12);" +
                "-fx-text-fill: #60A5FA;" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: rgba(59,130,246,0.25);" +
                "-fx-border-radius: 20px;" +
                "-fx-border-width: 1px;" +
                "-fx-padding: 6px 14px;" +
                "-fx-font-size: 12px;"
            );
            pills.getChildren().add(pill);
        }

        illustration.getChildren().addAll(notebook, headline, desc, pills);

        // Animation flottante du carnet
        TranslateTransition float1 = new TranslateTransition(
            Duration.seconds(3), notebook);
        float1.setByY(-12);
        float1.setAutoReverse(true);
        float1.setCycleCount(Animation.INDEFINITE);
        float1.setInterpolator(Interpolator.EASE_BOTH);
        float1.play();

        panel.getChildren().add(illustration);
        return panel;
    }

    private StackPane buildNotebookIllustration() {
        StackPane stack = new StackPane();
        stack.setPrefSize(160, 200);

        // Ombre portée
        Rectangle shadow = new Rectangle(140, 185);
        shadow.setFill(Color.web("#3B82F6", 0.08));
        shadow.setArcWidth(16); shadow.setArcHeight(16);
        shadow.setTranslateX(8); shadow.setTranslateY(8);

        // Corps carnet
        Rectangle body = new Rectangle(140, 185);
        body.setFill(Color.web("#1E293B"));
        body.setArcWidth(14); body.setArcHeight(14);
        body.setStroke(Color.web("#3B82F6", 0.4));
        body.setStrokeWidth(1.5);

        // Reliure
        Rectangle binding = new Rectangle(14, 185);
        binding.setFill(Color.web("#3B82F6"));
        binding.setArcWidth(6); binding.setArcHeight(6);
        StackPane.setAlignment(binding, Pos.CENTER_LEFT);

        // Lignes de texte
        VBox linesBox = new VBox(10);
        linesBox.setAlignment(Pos.CENTER);
        linesBox.setPadding(new Insets(20, 16, 20, 28));
        String[] lineColors = {
            "#3B82F6", "#64748B", "#64748B", "#3B82F6",
            "#64748B", "#64748B", "#64748B", "#3B82F6"
        };
        double[] lineWidths = {100, 80, 90, 60, 85, 70, 95, 50};
        for (int i = 0; i < lineColors.length; i++) {
            Rectangle line = new Rectangle(lineWidths[i], 2.5);
            line.setFill(Color.web(lineColors[i], 0.6));
            line.setArcWidth(3); line.setArcHeight(3);
            linesBox.getChildren().add(line);
        }

        // Icône check en bas
        StackPane checkPane = new StackPane();
        Circle checkBg = new Circle(14, Color.web("#3B82F6", 0.2));
        checkBg.setStroke(Color.web("#3B82F6", 0.5));
        checkBg.setStrokeWidth(1);
        Text checkTxt = new Text("✓");
        checkTxt.setFill(Color.web("#3B82F6"));
        checkTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 14));
        checkPane.getChildren().addAll(checkBg, checkTxt);
        StackPane.setAlignment(checkPane, Pos.BOTTOM_RIGHT);
        checkPane.setTranslateX(-16);
        checkPane.setTranslateY(-16);

        // Glow
        DropShadow glow = new DropShadow(20, Color.web("#3B82F6", 0.4));
        body.setEffect(glow);

        stack.getChildren().addAll(shadow, body, binding, linesBox, checkPane);
        return stack;
    }

    private StackPane createRightPanel(HBox root) {
        StackPane panel = new StackPane();
        panel.setStyle("-fx-background-color: #0A0E1A;");

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(400);
        card.setPadding(new Insets(44, 44, 44, 44));
        card.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 20px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 20px;" +
            "-fx-border-width: 1px;"
        );
        DropShadow shadow = new DropShadow(40, Color.web("#3B82F6", 0.15));
        card.setEffect(shadow);

        // Logo
        HBox logoBox = new HBox(8);
        logoBox.setAlignment(Pos.CENTER);
        Rectangle logoIcon = new Rectangle(20, 24);
        logoIcon.setFill(Color.web("#3B82F6"));
        logoIcon.setArcWidth(4); logoIcon.setArcHeight(4);
        Text logoTxt = new Text("undergroundPad");
        logoTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 18));
        logoTxt.setFill(Color.WHITE);
        logoBox.getChildren().addAll(logoIcon, logoTxt);

        Text title = new Text("By beni & Maxime");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 26));
        title.setFill(Color.web("#F1F5F9"));

        Text subtitle = new Text("Connectez-vous à votre espace");
        subtitle.setFont(Font.font(13));
        subtitle.setFill(Color.web("#64748B"));

        // Email
        VBox emailBox = new VBox(8);
        Label emailLbl = new Label("Email");
        emailLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        TextField emailField = new TextField();
        emailField.setPromptText("votre@email.com");
        styleInput(emailField);
        emailBox.getChildren().addAll(emailLbl, emailField);

        // Mot de passe
        VBox pwdBox = new VBox(8);
        Label pwdLbl = new Label("Mot de passe");
        pwdLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        PasswordField pwdField = new PasswordField();
        pwdField.setPromptText("••••••••");
        styleInput(pwdField);
        pwdBox.getChildren().addAll(pwdLbl, pwdField);

        // Erreur
        Label errorLabel = new Label("");
        errorLabel.setStyle(
            "-fx-text-fill: #EF4444; -fx-font-size: 12px;");
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        // Bouton login
        Button loginBtn = gradientBtn("Se connecter");

        // Séparateur
        HBox sepBox = new HBox(12);
        sepBox.setAlignment(Pos.CENTER);
        Separator s1 = new Separator();
        HBox.setHgrow(s1, Priority.ALWAYS);
        Label orLbl = new Label("ou");
        orLbl.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");
        Separator s2 = new Separator();
        HBox.setHgrow(s2, Priority.ALWAYS);
        s1.setStyle("-fx-background-color: #1E293B;");
        s2.setStyle("-fx-background-color: #1E293B;");
        sepBox.getChildren().addAll(s1, orLbl, s2);

        // Bouton Google
        Button googleBtn = new Button("  Continuer avec Google");
        googleBtn.setMaxWidth(Double.MAX_VALUE);
        googleBtn.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
            "-fx-text-fill: #E2E8F0; -fx-font-size: 13px;" +
            "-fx-padding: 12px 24px; -fx-cursor: hand; -fx-pref-height: 46px;"
        );
        googleBtn.setOnMouseEntered(e -> googleBtn.setStyle(
            "-fx-background-color: #1E293B; -fx-border-color: #3B82F6;" +
            "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
            "-fx-text-fill: #E2E8F0; -fx-font-size: 13px;" +
            "-fx-padding: 12px 24px; -fx-cursor: hand; -fx-pref-height: 46px;"
        ));
        googleBtn.setOnMouseExited(e -> googleBtn.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
            "-fx-text-fill: #E2E8F0; -fx-font-size: 13px;" +
            "-fx-padding: 12px 24px; -fx-cursor: hand; -fx-pref-height: 46px;"
        ));

        // Inscription
        HBox signupBox = new HBox(4);
        signupBox.setAlignment(Pos.CENTER);
        Label signupLbl = new Label("Pas de compte ?");
        signupLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
        Button signupBtn = new Button("S'inscrire");
        signupBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #3B82F6;" +
            "-fx-font-size: 13px; -fx-cursor: hand; -fx-underline: true;" +
            "-fx-font-weight: bold;"
        );
        signupBox.getChildren().addAll(signupLbl, signupBtn);

        card.getChildren().addAll(logoBox, title, subtitle,
            emailBox, pwdBox, errorLabel, loginBtn, sepBox, googleBtn, signupBox);
        panel.getChildren().add(card);

        // ── ACTIONS
        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String pwd   = pwdField.getText();
            if (email.isEmpty() || pwd.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs.");
                errorLabel.setVisible(true);
                shakeCard(card);
                return;
            }
            loginBtn.setText("Connexion...");
            loginBtn.setDisable(true);
            boolean ok = controller.login(email, pwd,
                panel.getScene().getWindow(), errorLabel);
            if (!ok) {
                loginBtn.setText("Se connecter");
                loginBtn.setDisable(false);
                errorLabel.setText(
                    "Email ou mot de passe incorrect.");
                errorLabel.setVisible(true);
                shakeCard(card);
                pwdField.clear();
            }
        });

        pwdField.setOnAction(e -> loginBtn.fire());

        googleBtn.setOnAction(e ->
            controller.loginWithGoogle(
                panel.getScene().getWindow(), errorLabel));

        signupBtn.setOnAction(e -> {
            InscriptionView iv = new InscriptionView();
            panel.getScene().setRoot(
                iv.createRoot(panel.getScene()));
        });

        return panel;
    }

    /**
     * Animation shake si mot de passe incorrect
     */
    private void shakeCard(VBox card) {
        TranslateTransition shake = new TranslateTransition(
            Duration.millis(60), card);
        shake.setAutoReverse(true);
        shake.setCycleCount(6);

        Timeline shakeTimeline = new Timeline(
            new KeyFrame(Duration.millis(0),
                new KeyValue(card.translateXProperty(), 0)),
            new KeyFrame(Duration.millis(60),
                new KeyValue(card.translateXProperty(), -10)),
            new KeyFrame(Duration.millis(120),
                new KeyValue(card.translateXProperty(), 10)),
            new KeyFrame(Duration.millis(180),
                new KeyValue(card.translateXProperty(), -8)),
            new KeyFrame(Duration.millis(240),
                new KeyValue(card.translateXProperty(), 8)),
            new KeyFrame(Duration.millis(300),
                new KeyValue(card.translateXProperty(), -4)),
            new KeyFrame(Duration.millis(360),
                new KeyValue(card.translateXProperty(), 4)),
            new KeyFrame(Duration.millis(420),
                new KeyValue(card.translateXProperty(), 0))
        );
        shakeTimeline.play();
    }

    private void styleInput(Control field) {
        field.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 12px 16px; -fx-font-size: 14px;" +
            "-fx-pref-height: 46px;"
        );
        field.focusedProperty().addListener((obs, o, focused) ->
            field.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-border-color: " + (focused ? "#3B82F6" : "#1E293B") + ";" +
                "-fx-border-radius: 10px; -fx-background-radius: 10px;" +
                "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
                "-fx-padding: 12px 16px; -fx-font-size: 14px;" +
                "-fx-pref-height: 46px;" +
                (focused ? "-fx-effect: dropshadow(gaussian," +
                    "rgba(59,130,246,0.3),8,0,0,0);" : "")
            )
        );
    }

    private Button gradientBtn(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 12px 24px;" +
            "-fx-cursor: hand; -fx-pref-height: 46px;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: linear-gradient(to right, #1D4ED8, #4338CA);" +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 12px 24px;" +
            "-fx-cursor: hand; -fx-pref-height: 46px;" +
            "-fx-effect: dropshadow(gaussian,rgba(59,130,246,0.5),15,0,0,4);"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 12px 24px;" +
            "-fx-cursor: hand; -fx-pref-height: 46px;"
        ));
        return btn;
    }
}
