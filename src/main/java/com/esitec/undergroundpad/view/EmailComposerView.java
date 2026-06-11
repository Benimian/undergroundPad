package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.dao.UtilisateurDAO;
import com.esitec.undergroundpad.model.*;
import com.esitec.undergroundpad.service.EmailService;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.util.List;

public class EmailComposerView {

    private UtilisateurDAO dao = new UtilisateurDAO();

    public VBox build() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(32));
        root.setStyle("-fx-background-color: #0A0E1A;");

        // Header
        VBox titleBox = new VBox(6);
        Text title = new Text("📧  Envoyer un email");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));
        Text subtitle = new Text(
            "Envoyez des emails directement aux enseignants via Gmail");
        subtitle.setFont(Font.font(13));
        subtitle.setFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        HBox mainRow = new HBox(24);
        VBox.setVgrow(mainRow, Priority.ALWAYS);

        // ── Panneau gauche : liste destinataires
        VBox leftPanel = new VBox(12);
        leftPanel.setPrefWidth(280);
        leftPanel.setMinWidth(250);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        Label recipientsTitle = new Label("👥  Destinataires");
        recipientsTitle.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-font-weight: bold;");

        // Recherche
        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Rechercher...");
        searchField.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 8px 12px; -fx-font-size: 12px;"
        );

        // Liste enseignants
        VBox enseignantsList = new VBox(6);
        List<Utilisateur> enseignants = dao.findByRole(Role.ENSEIGNANT);
        enseignants.addAll(dao.findByRole(Role.RESPONSABLE));

        // Boutons sélection multiple
        ToggleGroup[] selections = new ToggleGroup[0];
        CheckBox[] checkBoxes = new CheckBox[enseignants.size()];

        for (int i = 0; i < enseignants.size(); i++) {
            Utilisateur u = enseignants.get(i);
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 10, 8, 10));
            row.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-background-radius: 8px; -fx-cursor: hand;"
            );

            CheckBox cb = new CheckBox();
            cb.setStyle("-fx-text-fill: #E2E8F0;");
            checkBoxes[i] = cb;

            // Avatar
            StackPane av = new StackPane();
            Circle bg = new Circle(16, Color.web("#1E293B"));
            bg.setStroke(Color.web("#3B82F6")); bg.setStrokeWidth(1.5);
            Label ini = new Label(String.valueOf(u.getPrenom().charAt(0)));
            ini.setStyle(
                "-fx-text-fill: #3B82F6; -fx-font-weight: bold; -fx-font-size: 12px;");
            av.getChildren().addAll(bg, ini);

            VBox info = new VBox(2);
            Label name = new Label(u.getNomComplet());
            name.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px; -fx-font-weight: bold;");
            Label email = new Label(u.getEmail());
            email.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
            Label roleBadge = new Label(u.getRole() == Role.ENSEIGNANT ? "Enseignant" : "Responsable");
            roleBadge.setStyle(
                "-fx-background-color: rgba(59,130,246,0.12);" +
                "-fx-text-fill: #60A5FA; -fx-font-size: 9px;" +
                "-fx-background-radius: 10px; -fx-padding: 1px 6px;"
            );
            info.getChildren().addAll(name, email, roleBadge);
            row.getChildren().addAll(cb, av, info);

            row.setOnMouseClicked(e -> cb.setSelected(!cb.isSelected()));
            row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color: #1E293B;" +
                "-fx-background-radius: 8px; -fx-cursor: hand;"
            ));
            row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-background-radius: 8px; -fx-cursor: hand;"
            ));

            enseignantsList.getChildren().add(row);
        }

        // Bouton tout sélectionner
        Button selectAllBtn = new Button("Tout sélectionner");
        selectAllBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #3B82F6; -fx-font-size: 11px;" +
            "-fx-cursor: hand; -fx-underline: true;"
        );
        selectAllBtn.setOnAction(e -> {
            boolean anyUnchecked = java.util.Arrays.stream(checkBoxes)
                .anyMatch(c -> !c.isSelected());
            for (CheckBox cb : checkBoxes) cb.setSelected(anyUnchecked);
            selectAllBtn.setText(anyUnchecked ? "Tout désélectionner" : "Tout sélectionner");
        });

        ScrollPane listScroll = new ScrollPane(enseignantsList);
        listScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        listScroll.setFitToWidth(true);
        listScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        listScroll.setPrefHeight(300);

        leftPanel.getChildren().addAll(
            recipientsTitle, searchField, selectAllBtn, listScroll);

        // Filtre recherche
        searchField.textProperty().addListener((obs, o, val) -> {
            for (int i = 0; i < enseignants.size(); i++) {
                Utilisateur u = enseignants.get(i);
                boolean visible = val.isEmpty() ||
                    u.getNomComplet().toLowerCase().contains(val.toLowerCase()) ||
                    u.getEmail().toLowerCase().contains(val.toLowerCase());
                enseignantsList.getChildren().get(i).setVisible(visible);
                enseignantsList.getChildren().get(i).setManaged(visible);
            }
        });

        // ── Panneau droit : composition email
        VBox rightPanel = new VBox(16);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        Label composeTitle = new Label("✍️  Composer le message");
        composeTitle.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-font-weight: bold;");

        // Champ email manuel
        VBox manualEmailBox = new VBox(6);
        Label manualLbl = new Label("📩  Ou saisir un email manuellement");
        manualLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        HBox manualRow = new HBox(8);
        manualRow.setAlignment(Pos.CENTER_LEFT);
        TextField manualEmailField = new TextField();
        manualEmailField.setPromptText("exemple@gmail.com");
        HBox.setHgrow(manualEmailField, Priority.ALWAYS);
        styleField(manualEmailField);
        Button addManualBtn = new Button("+ Ajouter");
        addManualBtn.setStyle(
            "-fx-background-color: rgba(59,130,246,0.15);" +
            "-fx-text-fill: #60A5FA; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-border-color: rgba(59,130,246,0.3);" +
            "-fx-border-radius: 8px; -fx-padding: 8px 14px; -fx-cursor: hand;"
        );
        addManualBtn.setOnMouseEntered(e -> addManualBtn.setStyle(
            "-fx-background-color: rgba(59,130,246,0.3);" +
            "-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-border-color: #3B82F6;" +
            "-fx-border-radius: 8px; -fx-padding: 8px 14px; -fx-cursor: hand;"
        ));
        addManualBtn.setOnMouseExited(e -> addManualBtn.setStyle(
            "-fx-background-color: rgba(59,130,246,0.15);" +
            "-fx-text-fill: #60A5FA; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-border-color: rgba(59,130,246,0.3);" +
            "-fx-border-radius: 8px; -fx-padding: 8px 14px; -fx-cursor: hand;"
        ));

        // Liste des emails manuels ajoutés
        VBox manualList = new VBox(4);
        java.util.List<String> manualEmails = new java.util.ArrayList<>();

        addManualBtn.setOnAction(e -> {
            String email = manualEmailField.getText().trim();
            if (email.isEmpty() || !email.contains("@")) {
                manualEmailField.setStyle(
                    "-fx-background-color: #161B2C;" +
                    "-fx-border-color: #EF4444;" +
                    "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
                    "-fx-text-fill: #E2E8F0; -fx-padding: 10px 14px;" +
                    "-fx-font-size: 13px; -fx-pref-height: 42px;"
                );
                return;
            }
            if (manualEmails.contains(email)) {
                manualEmailField.clear();
                return;
            }
            manualEmails.add(email);

            // Tag visuel
            HBox tag = new HBox(8);
            tag.setAlignment(Pos.CENTER_LEFT);
            tag.setPadding(new Insets(6, 10, 6, 10));
            tag.setStyle(
                "-fx-background-color: rgba(59,130,246,0.1);" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: rgba(59,130,246,0.25);" +
                "-fx-border-radius: 20px; -fx-border-width: 1px;"
            );
            Label emailTag = new Label("✉️  " + email);
            emailTag.setStyle("-fx-text-fill: #60A5FA; -fx-font-size: 11px;");
            Button removeBtn = new Button("✕");
            removeBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #EF4444; -fx-font-size: 10px; -fx-cursor: hand;" +
                "-fx-padding: 0;"
            );
            final String emailToRemove = email;
            removeBtn.setOnAction(ev -> {
                manualEmails.remove(emailToRemove);
                manualList.getChildren().remove(tag);
            });
            tag.getChildren().addAll(emailTag, removeBtn);

            javafx.animation.FadeTransition ft2 =
                new javafx.animation.FadeTransition(
                    Duration.millis(300), tag);
            ft2.setFromValue(0); ft2.setToValue(1);
            ft2.play();

            manualList.getChildren().add(tag);
            manualEmailField.clear();
            styleField(manualEmailField);
        });

        manualEmailField.setOnAction(e -> addManualBtn.fire());
        manualRow.getChildren().addAll(manualEmailField, addManualBtn);
        manualEmailBox.getChildren().addAll(manualLbl, manualRow, manualList);

        // Templates rapides
        Label templatesLbl = new Label("Templates rapides :");
        templatesLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        HBox templates = new HBox(8);
        String[][] tpls = {
            {"📢 Réunion", "Réunion pédagogique", "Bonjour,\n\nJe vous informe qu'une réunion pédagogique aura lieu prochainement.\n\nMerci de confirmer votre présence.\n\nCordialement,\nLe Chef de Département"},
            {"⚠️ Rappel", "Rappel séances", "Bonjour,\n\nJe vous rappelle de mettre à jour vos séances dans undergroundPad.\n\nMerci de votre diligence.\n\nCordialement,\nLe Chef de Département"},
            {"🎉 Félicitations", "Félicitations !", "Bonjour,\n\nJe vous adresse mes félicitations pour votre excellent suivi pédagogique.\n\nContinuez ainsi !\n\nCordialement,\nLe Chef de Département"}
        };

        // Champs email
        VBox subjectBox = new VBox(6);
        Label subjectLbl = new Label("Objet");
        subjectLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        TextField subjectField = new TextField();
        subjectField.setPromptText("Objet de l'email...");
        styleField(subjectField);
        subjectBox.getChildren().addAll(subjectLbl, subjectField);

        VBox bodyBox = new VBox(6);
        Label bodyLbl = new Label("Message");
        bodyLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        TextArea bodyArea = new TextArea();
        bodyArea.setPromptText("Rédigez votre message ici...");
        bodyArea.setPrefRowCount(10);
        bodyArea.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 12px; -fx-font-size: 13px;"
        );
        bodyArea.focusedProperty().addListener((obs, o, focused) ->
            bodyArea.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-border-color: " + (focused ? "#3B82F6" : "#1E293B") + ";" +
                "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
                "-fx-text-fill: #E2E8F0; -fx-padding: 12px; -fx-font-size: 13px;"
            )
        );
        VBox.setVgrow(bodyArea, Priority.ALWAYS);
        bodyBox.getChildren().addAll(bodyLbl, bodyArea);
        VBox.setVgrow(bodyBox, Priority.ALWAYS);

        // Templates buttons
        for (String[] tpl : tpls) {
            Button tplBtn = new Button(tpl[0]);
            tplBtn.setStyle(
                "-fx-background-color: rgba(59,130,246,0.1);" +
                "-fx-text-fill: #60A5FA; -fx-font-size: 11px;" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: rgba(59,130,246,0.2);" +
                "-fx-border-radius: 20px;" +
                "-fx-padding: 4px 12px; -fx-cursor: hand;"
            );
            tplBtn.setOnAction(e -> {
                subjectField.setText(tpl[1]);
                bodyArea.setText(tpl[2]);
            });
            tplBtn.setOnMouseEntered(e -> tplBtn.setStyle(
                "-fx-background-color: rgba(59,130,246,0.2);" +
                "-fx-text-fill: #93C5FD; -fx-font-size: 11px;" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: rgba(59,130,246,0.4);" +
                "-fx-border-radius: 20px; -fx-padding: 4px 12px; -fx-cursor: hand;"
            ));
            tplBtn.setOnMouseExited(e -> tplBtn.setStyle(
                "-fx-background-color: rgba(59,130,246,0.1);" +
                "-fx-text-fill: #60A5FA; -fx-font-size: 11px;" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: rgba(59,130,246,0.2);" +
                "-fx-border-radius: 20px; -fx-padding: 4px 12px; -fx-cursor: hand;"
            ));
            templates.getChildren().add(tplBtn);
        }

        // Statut envoi
        Label statusLbl = new Label("");
        statusLbl.setStyle("-fx-font-size: 12px;");
        statusLbl.setWrapText(true);

        // Bouton envoyer
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        Label countLbl = new Label("0 destinataire(s) sélectionné(s)");
        countLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        HBox.setHgrow(countLbl, Priority.ALWAYS);

        // Écouter les checkboxes pour le compteur
        for (CheckBox cb : checkBoxes) {
            cb.selectedProperty().addListener((obs, o, val) -> {
                long count = java.util.Arrays.stream(checkBoxes)
                    .filter(CheckBox::isSelected).count();
                countLbl.setText(count + " destinataire(s) sélectionné(s)");
            });
        }

        Button sendBtn = new Button("📨  Envoyer");
        sendBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 10px 24px; -fx-cursor: hand;"
        );
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #1D4ED8, #4338CA);" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 10px 24px; -fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian,rgba(59,130,246,0.5),12,0,0,3);"
        ));
        sendBtn.setOnMouseExited(e -> sendBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 10px 24px; -fx-cursor: hand;"
        ));

        sendBtn.setOnAction(e -> {
            String subject = subjectField.getText().trim();
            String body    = bodyArea.getText().trim();

            if (subject.isEmpty() || body.isEmpty()) {
                statusLbl.setStyle("-fx-text-fill: #EF4444;");
                statusLbl.setText("❌ Objet et message requis.");
                return;
            }

            List<String> recipients = new java.util.ArrayList<>();
            for (int i = 0; i < checkBoxes.length; i++) {
                if (checkBoxes[i].isSelected()) {
                    recipients.add(enseignants.get(i).getEmail());
                }
            }
            // Ajouter les emails manuels
            recipients.addAll(manualEmails);

            if (recipients.isEmpty()) {
                statusLbl.setStyle("-fx-text-fill: #EF4444;");
                statusLbl.setText("❌ Sélectionnez au moins un destinataire.");
                return;
            }

            sendBtn.setText("⏳  Envoi en cours...");
            sendBtn.setDisable(true);

            // Envoi async
            new Thread(() -> {
                int sent = 0, errors = 0;
                for (String email : recipients) {
                    try {
                        // Construire HTML
                        String html = buildEmailHtml(subject, body);
                        EmailService.sendAsync(email, subject, html);
                        sent++;
                        Thread.sleep(200); // Délai entre envois
                    } catch (Exception ex) { errors++; }
                }
                final int s = sent, err = errors;
                javafx.application.Platform.runLater(() -> {
                    sendBtn.setText("📨  Envoyer");
                    sendBtn.setDisable(false);
                    if (err == 0) {
                        statusLbl.setStyle("-fx-text-fill: #10B981;");
                        statusLbl.setText("✅ " + s + " email(s) envoyé(s) avec succès !");
                        // Animation succès
                        ScaleTransition st = new ScaleTransition(
                            Duration.millis(200), statusLbl);
                        st.setFromX(0.8); st.setToX(1.0);
                        st.play();
                    } else {
                        statusLbl.setStyle("-fx-text-fill: #EAB308;");
                        statusLbl.setText("⚠️ " + s + " envoyé(s), " + err + " erreur(s).");
                    }
                });
            }).start();
        });

        btnRow.getChildren().addAll(countLbl, sendBtn);

        rightPanel.getChildren().addAll(
            composeTitle, manualEmailBox, templatesLbl, templates,
            subjectBox, bodyBox, statusLbl, btnRow);

        mainRow.getChildren().addAll(leftPanel, rightPanel);
        root.getChildren().addAll(titleBox, mainRow);
        return root;
    }

    private String buildEmailHtml(String subject, String body) {
        String bodyHtml = body.replace("\n", "<br>");
        return """
        <div style="font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',sans-serif;
                    max-width:600px;margin:0 auto;background:#0A0E1A;
                    border-radius:16px;overflow:hidden;">
          <div style="background:linear-gradient(135deg,#2563EB,#4F46E5);
                      padding:28px 32px;text-align:center;">
            <h1 style="color:white;margin:0;font-size:22px;font-weight:700;">
              undergroundPad
            </h1>
            <p style="color:rgba(255,255,255,0.7);margin:6px 0 0;font-size:13px;">
              Cahier de texte numérique — ESITEC
            </p>
          </div>
          <div style="padding:32px;background:#0D1117;">
            <h2 style="color:#F1F5F9;font-size:18px;margin:0 0 20px;">%s</h2>
            <div style="color:#CBD5E1;font-size:14px;line-height:1.7;">%s</div>
          </div>
          <div style="background:#111827;padding:16px 32px;
                      border-top:1px solid #1E293B;text-align:center;">
            <p style="color:#475569;font-size:11px;margin:0;">
              © 2026 undergroundPad — ESITEC Dakar
            </p>
          </div>
        </div>
        """.formatted(subject, bodyHtml);
    }

    private void styleField(TextField field) {
        field.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px 14px; -fx-font-size: 13px; -fx-pref-height: 42px;"
        );
        field.focusedProperty().addListener((obs, o, f) ->
            field.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-border-color: " + (f ? "#3B82F6" : "#1E293B") + ";" +
                "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
                "-fx-text-fill: #E2E8F0; -fx-padding: 10px 14px;" +
                "-fx-font-size: 13px; -fx-pref-height: 42px;"
            )
        );
    }
}
