package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.controller.InscriptionController;
import com.esitec.undergroundpad.model.Role;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class InscriptionView {

    private InscriptionController controller = new InscriptionController();

    public StackPane createRoot(Scene scene) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #0A0E1A;");

        for (int i = 0; i < 4; i++) {
            Circle c = new Circle(120 + i * 80);
            c.setFill(Color.TRANSPARENT);
            c.setStroke(Color.web("#3B82F6", 0.03 + i * 0.01));
            c.setStrokeWidth(1);
            root.getChildren().add(c);
        }

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setFitToWidth(true);

        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(460);
        card.setPadding(new Insets(40, 48, 40, 48));
        card.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 16px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 16px;" +
            "-fx-border-width: 1px;"
        );
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#3B82F6", 0.2));
        shadow.setRadius(40);
        card.setEffect(shadow);

        Text logoTxt = new Text("undergroundPad");
        logoTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 20));
        logoTxt.setFill(Color.WHITE);

        Text title = new Text("Créer un compte");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        Text subtitle = new Text("Votre compte sera validé par un administrateur");
        subtitle.setFont(Font.font(12));
        subtitle.setFill(Color.web("#64748B"));

        HBox nameRow = new HBox(12);
        VBox nomBox = new VBox(6);
        Label nomLbl = new Label("Nom");
        nomLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        TextField nomField = createField("Dupont");
        nomBox.getChildren().addAll(nomLbl, nomField);
        HBox.setHgrow(nomBox, Priority.ALWAYS);

        VBox prenomBox = new VBox(6);
        Label prenomLbl = new Label("Prénom");
        prenomLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        TextField prenomField = createField("Jean");
        prenomBox.getChildren().addAll(prenomLbl, prenomField);
        HBox.setHgrow(prenomBox, Priority.ALWAYS);
        nameRow.getChildren().addAll(nomBox, prenomBox);

        VBox emailBox = new VBox(6);
        Label emailLbl = new Label("Email");
        emailLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        TextField emailField = createField("votre@email.com");
        emailBox.getChildren().addAll(emailLbl, emailField);

        VBox pwdBox = new VBox(6);
        Label pwdLbl = new Label("Mot de passe");
        pwdLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        PasswordField pwdField = new PasswordField();
        pwdField.setPromptText("••••••••");
        styleField(pwdField);
        pwdBox.getChildren().addAll(pwdLbl, pwdField);

        VBox pwd2Box = new VBox(6);
        Label pwd2Lbl = new Label("Confirmer le mot de passe");
        pwd2Lbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        PasswordField pwd2Field = new PasswordField();
        pwd2Field.setPromptText("••••••••");
        styleField(pwd2Field);
        pwd2Box.getChildren().addAll(pwd2Lbl, pwd2Field);

        VBox roleBox = new VBox(6);
        Label roleLbl = new Label("Rôle");
        roleLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("Enseignant", "Responsable de classe");
        roleCombo.setValue("Enseignant");
        roleCombo.setMaxWidth(Double.MAX_VALUE);
        roleCombo.setStyle(
            "-fx-background-color: #161B2C;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;" +
            "-fx-pref-height: 46px;"
        );
        roleBox.getChildren().addAll(roleLbl, roleCombo);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);

        Label successLabel = new Label("");
        successLabel.setStyle("-fx-text-fill: #10B981; -fx-font-size: 12px;");
        successLabel.setWrapText(true);
        successLabel.setVisible(false);

        Button registerBtn = new Button("Créer mon compte");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px;" +
            "-fx-cursor: hand; -fx-pref-height: 46px;"
        );

        HBox loginBox = new HBox(4);
        loginBox.setAlignment(Pos.CENTER);
        Label loginLbl = new Label("Déjà un compte ?");
        loginLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 13px;");
        Button loginBtn = new Button("Se connecter");
        loginBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #3B82F6;" +
            "-fx-font-size: 13px; -fx-cursor: hand; -fx-underline: true;"
        );
        loginBox.getChildren().addAll(loginLbl, loginBtn);

        card.getChildren().addAll(
            logoTxt, title, subtitle,
            nameRow, emailBox, pwdBox, pwd2Box, roleBox,
            errorLabel, successLabel, registerBtn, loginBox
        );

        StackPane cardWrapper = new StackPane(card);
        cardWrapper.setPadding(new Insets(40));
        scrollPane.setContent(cardWrapper);
        root.getChildren().add(scrollPane);

        // ── ACTION inscription
        registerBtn.setOnAction(e -> {
            String nom    = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            String email  = emailField.getText().trim();
            String pwd    = pwdField.getText();
            String pwd2   = pwd2Field.getText();
            String roleStr = roleCombo.getValue();

            errorLabel.setVisible(false);
            successLabel.setVisible(false);

            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs.");
                errorLabel.setVisible(true); return;
            }
            if (!pwd.equals(pwd2)) {
                errorLabel.setText("Les mots de passe ne correspondent pas.");
                errorLabel.setVisible(true); return;
            }
            if (pwd.length() < 6) {
                errorLabel.setText("Mot de passe trop court (min. 6 caractères).");
                errorLabel.setVisible(true); return;
            }
            Role role = roleStr.equals("Enseignant") ? Role.ENSEIGNANT : Role.RESPONSABLE;
            boolean ok = controller.inscrire(nom, prenom, email, pwd, role);
            if (ok) {
                successLabel.setText("✅ Compte créé ! En attente de validation.");
                successLabel.setVisible(true);
                registerBtn.setDisable(true);
            } else {
                errorLabel.setText("Erreur : email déjà utilisé.");
                errorLabel.setVisible(true);
            }
        });

        // ── ACTION retour login — on remplace la scène proprement
        loginBtn.setOnAction(e -> {
            try {
                Stage stage = (Stage) scene.getWindow();
                LoginView loginView = new LoginView();
                Scene loginScene = loginView.createScene();
                stage.setScene(loginScene);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        return root;
    }

    private TextField createField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        styleField(tf);
        return tf;
    }

    private void styleField(Control field) {
        field.setStyle(
            "-fx-background-color: #161B2C;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0;" +
            "-fx-prompt-text-fill: #475569;" +
            "-fx-padding: 12px 16px;" +
            "-fx-font-size: 14px;" +
            "-fx-pref-height: 46px;"
        );
    }
}
