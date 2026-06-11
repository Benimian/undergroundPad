package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.util.StageManager;

import com.esitec.undergroundpad.controller.EnseignantController;
import com.esitec.undergroundpad.model.*;
import com.esitec.undergroundpad.service.AuthService;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import com.esitec.undergroundpad.util.StatusBar;
import com.esitec.undergroundpad.util.RippleEffect;
import com.esitec.undergroundpad.util.EmptyState;
import com.esitec.undergroundpad.util.ConfirmDialog;
import com.esitec.undergroundpad.util.SkeletonLoader;

public class DashboardEnseignantView {

    private Utilisateur user;
    private EnseignantController controller;
    private BorderPane mainLayout;
    private StackPane contentArea;

    public DashboardEnseignantView(Utilisateur user) {
        this.user = user;
        this.controller = new EnseignantController(user.getId());
    }

    public Scene createScene() {
        mainLayout = new BorderPane();
        mainLayout.setMaxWidth(Double.MAX_VALUE);
        mainLayout.setMaxHeight(Double.MAX_VALUE);
        mainLayout.setStyle("-fx-background-color: #0A0E1A;");
        mainLayout.setLeft(createSidebar());
        contentArea = new StackPane();
        contentArea.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        mainLayout.setCenter(contentArea);
        StatusBar statusBar = new StatusBar();
        mainLayout.setBottom(statusBar.build());
        showHome();
        Scene scene = new Scene(mainLayout, 1100, 700);
        try {
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm());
        } catch (Exception ignored) {}
        return scene;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(240);
        sidebar.setMinWidth(240);
        sidebar.setMaxWidth(240);
        sidebar.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-border-color: transparent #1E293B transparent transparent;" +
            "-fx-border-width: 0 1px 0 0;"
        );

        HBox logoBox = new HBox(8);
        logoBox.setPadding(new Insets(28, 20, 28, 20));
        logoBox.setAlignment(Pos.CENTER_LEFT);
        Rectangle logoIcon = new Rectangle(18, 22);
        logoIcon.setFill(Color.web("#3B82F6"));
        logoIcon.setArcWidth(3); logoIcon.setArcHeight(3);
        Text logoText = new Text("undergroundPad");
        logoText.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 16));
        logoText.setFill(Color.WHITE);
        logoBox.getChildren().addAll(logoIcon, logoText);

        VBox userBox = new VBox(4);
        userBox.setPadding(new Insets(0, 20, 20, 20));
        Label userName = new Label(user.getNomComplet());
        userName.setStyle(
            "-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px;");
        Label userRole = new Label("✏️  Enseignant");
        userRole.setStyle(
            "-fx-background-color: rgba(59,130,246,0.2);" +
            "-fx-text-fill: #60A5FA; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20px; -fx-padding: 3px 12px;");
        userBox.getChildren().addAll(userName, userRole);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1E293B;");
        VBox.setMargin(sep, new Insets(0, 0, 12, 0));

        String[][] menuItems = {
            {"🏠", "Tableau de bord"},
            {"📚", "Mes cours"},
            {"➕", "Ajouter une séance"},
            {"📋", "Historique des séances"},
            {"📅", "Mon calendrier"}
        };

        Button[] menuBtns = new Button[menuItems.length];
        for (int i = 0; i < menuItems.length; i++) {
            final int idx = i;
            Button btn = new Button(menuItems[i][0] + "  " + menuItems[i][1]);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            styleMenuBtn(btn, false);
            btn.setOnAction(e -> {
                for (Button b : menuBtns) styleMenuBtn(b, false);
                styleMenuBtn(btn, true);
                handleMenu(idx);
            });
            menuBtns[i] = btn;
            sidebar.getChildren().add(btn);
        }
        styleMenuBtn(menuBtns[0], true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("🚪  Déconnexion");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #EF4444;" +
            "-fx-font-size: 13px; -fx-padding: 12px 20px; -fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> {
            AuthService.getInstance().deconnecter();
            StageManager.setScene(new LoginView().createScene());
        });

        sidebar.getChildren().addAll(logoBox, userBox, sep, spacer, logoutBtn);
        return sidebar;
    }

    private void styleMenuBtn(Button btn, boolean active) {
        if (active) {
            btn.setStyle(
                "-fx-background-color: rgba(59,130,246,0.1);" +
                "-fx-text-fill: #3B82F6; -fx-font-size: 13px;" +
                "-fx-padding: 12px 20px; -fx-cursor: hand;" +
                "-fx-border-color: #3B82F6 transparent transparent transparent;" +
                "-fx-border-width: 0 0 0 3px; -fx-font-weight: bold;"
            );
        } else {
            btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #64748B;" +
                "-fx-font-size: 13px; -fx-padding: 12px 20px; -fx-cursor: hand;"
            );
        }
    }

    private void handleMenu(int idx) {
        switch (idx) {
            case 0 -> showHome();
            case 1 -> showMesCours();
            case 2 -> showAjoutSeance();
            case 3 -> showHistorique();
            case 4 -> showCalendrier();
        }
    }

    private void showHome() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Tableau de bord");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 28));
        title.setFill(Color.web("#F1F5F9"));

        Text subtitle = new Text("Bienvenue, " + user.getNomComplet());
        subtitle.setFont(Font.font(14));
        subtitle.setFill(Color.web("#64748B"));

        HBox statsRow = new HBox(16);
        int nbCours = controller.getMesCours().size();
        int nbSeances = controller.getMesSeances().size();
        long nbValidees = controller.getMesSeances().stream()
            .filter(s -> s.getStatut() == Seance.Statut.VALIDEE).count();
        long nbAttente = controller.getMesSeances().stream()
            .filter(s -> s.getStatut() == Seance.Statut.EN_ATTENTE).count();

        statsRow.getChildren().addAll(
            createStatCard("📚", String.valueOf(nbCours), "Mes cours"),
            createStatCard("📖", String.valueOf(nbSeances), "Total séances"),
            createStatCard("✅", String.valueOf(nbValidees), "Validées"),
            createStatCard("⏳", String.valueOf(nbAttente), "En attente")
        );

        content.getChildren().addAll(title, subtitle, statsRow);
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(sp);
    }

    private VBox createStatCard(String icon, String value, String label) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setPrefWidth(180);
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 12px;" +
            "-fx-border-width: 1px;"
        );
        Text iconTxt = new Text(icon);
        iconTxt.setFont(Font.font(24));
        Text valueTxt = new Text(value);
        valueTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 32));
        valueTxt.setFill(Color.web("#3B82F6"));
        Text labelTxt = new Text(label);
        labelTxt.setFont(Font.font(12));
        labelTxt.setFill(Color.web("#64748B"));
        card.getChildren().addAll(iconTxt, valueTxt, labelTxt);
        return card;
    }

    private void showMesCours() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Mes cours");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        TableView<Cours> table = new TableView<>();
        table.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 8px;"
        );

        TableColumn<Cours, String> c1 = new TableColumn<>("Matière");
        c1.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getMatiere()));
        c1.setPrefWidth(220);

        TableColumn<Cours, String> c2 = new TableColumn<>("Classe");
        c2.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getNomClasse()));
        c2.setPrefWidth(180);

        TableColumn<Cours, String> c3 = new TableColumn<>("Volume horaire");
        c3.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getVolumeHoraireTotal() + "h"));
        c3.setPrefWidth(140);

        table.getColumns().addAll(c1, c2, c3);
        table.getItems().addAll(controller.getMesCours());
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(title, table);
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(sp);
    }

    private void showAjoutSeance() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Ajouter une séance");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        VBox formCard = new VBox(16);
        formCard.setPadding(new Insets(24));
        formCard.setMaxWidth(520);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 12px;" +
            "-fx-border-width: 1px;"
        );

        // Cours combo
        ComboBox<String> coursCombo = new ComboBox<>();
        coursCombo.setPromptText("Sélectionner un cours");
        coursCombo.setMaxWidth(Double.MAX_VALUE);
        var mesCours = controller.getMesCours();
        mesCours.forEach(c ->
            coursCombo.getItems().add(c.getId() + " - " + c.getMatiere()
                + " (" + c.getNomClasse() + ")"));
        styleCombo(coursCombo);

        // Date
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Date de la séance");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-pref-height: 42px;"
        );

        // Heure
        TextField heureField = new TextField();
        heureField.setPromptText("Heure de début (ex: 08:00)");
        styleInput(heureField);

        // Durée
        TextField dureeField = new TextField();
        dureeField.setPromptText("Durée en minutes (ex: 90)");
        styleInput(dureeField);

        // Contenu
        Label contenuLbl = new Label("Contenu du cours");
        contenuLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        TextArea contenuArea = new TextArea();
        contenuArea.setPromptText("Décrivez le contenu de la séance...");
        contenuArea.setPrefRowCount(4);
        contenuArea.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px;"
        );

        // Observations
        Label obsLbl = new Label("Observations");
        obsLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");
        TextArea obsArea = new TextArea();
        obsArea.setPromptText("Observations éventuelles...");
        obsArea.setPrefRowCount(2);
        obsArea.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px;"
        );

        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-text-fill: #10B981; -fx-font-size: 12px;");
        msgLbl.setWrapText(true);

        Button addBtn = new Button("➕  Ajouter la séance");
        addBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px; -fx-cursor: hand;"
        );

        addBtn.setOnAction(e -> {
            String coursStr = coursCombo.getValue();
            String heure = heureField.getText().trim();
            String dureeStr = dureeField.getText().trim();
            String contenu = contenuArea.getText().trim();

            if (coursStr == null || datePicker.getValue() == null
                    || heure.isEmpty() || dureeStr.isEmpty() || contenu.isEmpty()) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Veuillez remplir tous les champs obligatoires.");
                return;
            }

            try {
                int coursId = Integer.parseInt(coursStr.split(" - ")[0]);
                Seance s = new Seance();
                s.setCoursId(coursId);
                s.setDateSeance(datePicker.getValue());
                s.setHeureDebut(java.time.LocalTime.parse(heure));
                s.setDuree(Integer.parseInt(dureeStr));
                s.setContenu(contenu);
                s.setObservations(obsArea.getText().trim());

                boolean ok = controller.ajouterSeance(s);
                if (ok) {
                    msgLbl.setStyle("-fx-text-fill: #10B981;");
                    msgLbl.setText("✅ Séance ajoutée avec succès !");
                    coursCombo.setValue(null);
                    datePicker.setValue(null);
                    heureField.clear(); dureeField.clear();
                    contenuArea.clear(); obsArea.clear();
                } else {
                    msgLbl.setStyle("-fx-text-fill: #EF4444;");
                    msgLbl.setText("Erreur lors de l'ajout.");
                }
            } catch (Exception ex) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Format invalide. Heure: HH:mm, Durée: nombre entier.");
            }
        });

        formCard.getChildren().addAll(
            coursCombo, datePicker, heureField, dureeField,
            contenuLbl, contenuArea, obsLbl, obsArea, msgLbl, addBtn
        );

        content.getChildren().addAll(title, formCard);
        contentArea.getChildren().setAll(
            new ScrollPane(content) {{
                setStyle("-fx-background: transparent; -fx-background-color: transparent;");
                setFitToWidth(true);
            }}
        );
    }

    private void showHistorique() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Historique de mes séances");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        TableView<Seance> table = new TableView<>();
        table.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 8px;"
        );

        TableColumn<Seance, String> c1 = new TableColumn<>("Matière");
        c1.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getMatiereNom()));
        c1.setPrefWidth(150);

        TableColumn<Seance, String> c2 = new TableColumn<>("Classe");
        c2.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getClasseNom()));
        c2.setPrefWidth(120);

        TableColumn<Seance, String> c3 = new TableColumn<>("Date");
        c3.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDateSeance().toString()));
        c3.setPrefWidth(110);

        TableColumn<Seance, String> c4 = new TableColumn<>("Durée");
        c4.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDuree() + " min"));
        c4.setPrefWidth(90);

        TableColumn<Seance, String> c5 = new TableColumn<>("Statut");
        c5.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getStatut().name()));
        c5.setPrefWidth(120);
        c5.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setGraphic(null); return; }
                Label badge = new Label(item);
                String style = switch (item) {
                    case "VALIDEE" ->
                        "-fx-background-color: rgba(16,185,129,0.15);" +
                        "-fx-text-fill: #10B981;";
                    case "REJETEE" ->
                        "-fx-background-color: rgba(239,68,68,0.15);" +
                        "-fx-text-fill: #EF4444;";
                    default ->
                        "-fx-background-color: rgba(234,179,8,0.15);" +
                        "-fx-text-fill: #EAB308;";
                };
                badge.setStyle(style +
                    "-fx-background-radius: 20px; -fx-padding: 3px 10px;" +
                    "-fx-font-size: 11px; -fx-font-weight: bold;");
                setGraphic(badge); setText(null);
            }
        });

        TableColumn<Seance, Void> c6 = new TableColumn<>("Actions");
        c6.setPrefWidth(100);
        c6.setCellFactory(col -> new TableCell<>() {
            final Button editBtn = new Button("Modifier");
            { editBtn.setStyle(
                "-fx-background-color: #2563EB; -fx-text-fill: white;" +
                "-fx-background-radius: 6px; -fx-cursor: hand; -fx-font-size: 11px;"
            ); }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Seance s = getTableView().getItems().get(getIndex());
                if (s.getStatut() == Seance.Statut.EN_ATTENTE) {
                    setGraphic(editBtn);
                    editBtn.setOnAction(e -> showModifierSeance(s));
                } else {
                    setGraphic(null);
                }
            }
        });

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6);
        table.getItems().addAll(controller.getMesSeances());
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(title, table);
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(sp);
    }

    private void showModifierSeance(Seance seance) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Modifier la séance");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        VBox formCard = new VBox(16);
        formCard.setPadding(new Insets(24));
        formCard.setMaxWidth(520);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 12px;" +
            "-fx-border-width: 1px;"
        );

        DatePicker datePicker = new DatePicker(seance.getDateSeance());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px; -fx-pref-height: 42px;"
        );

        TextField heureField = new TextField(seance.getHeureDebut().toString());
        styleInput(heureField);

        TextField dureeField = new TextField(String.valueOf(seance.getDuree()));
        styleInput(dureeField);

        TextArea contenuArea = new TextArea(seance.getContenu());
        contenuArea.setPrefRowCount(4);
        contenuArea.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-padding: 10px;"
        );

        TextArea obsArea = new TextArea(
            seance.getObservations() != null ? seance.getObservations() : "");
        obsArea.setPrefRowCount(2);
        obsArea.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-padding: 10px;"
        );

        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-text-fill: #10B981; -fx-font-size: 12px;");

        Button saveBtn = new Button("💾  Enregistrer");
        saveBtn.setStyle(
            "-fx-background-color: linear-gradient(to right, #2563EB, #4F46E5);" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px; -fx-cursor: hand;"
        );

        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle(
            "-fx-background-color: transparent; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #94A3B8; -fx-padding: 10px 20px; -fx-cursor: hand;"
        );
        cancelBtn.setOnAction(e -> showHistorique());

        saveBtn.setOnAction(e -> {
            try {
                seance.setDateSeance(datePicker.getValue());
                seance.setHeureDebut(
                    java.time.LocalTime.parse(heureField.getText().trim()));
                seance.setDuree(Integer.parseInt(dureeField.getText().trim()));
                seance.setContenu(contenuArea.getText().trim());
                seance.setObservations(obsArea.getText().trim());
                boolean ok = controller.modifierSeance(seance);
                if (ok) {
                    msgLbl.setStyle("-fx-text-fill: #10B981;");
                    msgLbl.setText("✅ Séance modifiée !");
                } else {
                    msgLbl.setStyle("-fx-text-fill: #EF4444;");
                    msgLbl.setText("Erreur lors de la modification.");
                }
            } catch (Exception ex) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Format invalide.");
            }
        });

        HBox btnRow = new HBox(12, saveBtn, cancelBtn);
        formCard.getChildren().addAll(
            datePicker, heureField, dureeField,
            contenuArea, obsArea, msgLbl, btnRow
        );
        content.getChildren().addAll(title, formCard);
        contentArea.getChildren().setAll(
            new ScrollPane(content) {{
                setStyle("-fx-background: transparent; -fx-background-color: transparent;");
                setFitToWidth(true);
            }}
        );
    }

    private void styleInput(TextField f) {
        f.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px 14px; -fx-font-size: 13px; -fx-pref-height: 42px;"
        );
    }

    private void styleCombo(ComboBox<?> combo) {
        combo.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px; -fx-pref-height: 42px;"
        );
    }

    private void showCalendrier() {
        CalendrierView cv = new CalendrierView(user.getId());
        VBox calView = cv.build();
        calView.setPrefWidth(Double.MAX_VALUE);
        ScrollPane sp = new ScrollPane(calView);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setPrefViewportWidth(800);
        contentArea.getChildren().setAll(sp);
    }
}