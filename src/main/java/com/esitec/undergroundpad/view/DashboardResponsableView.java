package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.util.StageManager;

import com.esitec.undergroundpad.controller.ResponsableController;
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

public class DashboardResponsableView {

    private Utilisateur user;
    private ResponsableController controller;
    private BorderPane mainLayout;
    private StackPane contentArea;

    public DashboardResponsableView(Utilisateur user) {
        this.user = user;
        this.controller = new ResponsableController(user.getId());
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
        Label userRole = new Label("🏫  Responsable de classe");
        userRole.setStyle(
            "-fx-background-color: rgba(16,185,129,0.2);" +
            "-fx-text-fill: #34D399; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20px; -fx-padding: 3px 12px;");
        userBox.getChildren().addAll(userName, userRole);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1E293B;");
        VBox.setMargin(sep, new Insets(0, 0, 12, 0));

        String[][] menuItems = {
            {"🏠", "Tableau de bord"},
            {"📖", "Cahier de texte"},
            {"✅", "Validation séances"},
            {"📊", "Avancement du programme"},
            {"📅", "Calendrier"}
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
                "-fx-background-color: transparent; -fx-text-fill: #CBD5E1;" +
                "-fx-font-size: 13px; -fx-padding: 12px 20px; -fx-cursor: hand;"
            );
        }
    }

    private void handleMenu(int idx) {
        switch (idx) {
            case 0 -> showHome();
            case 1 -> showCahierDeTexte();
            case 2 -> showValidation();
            case 3 -> showAvancement();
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

        Classe maClasse = controller.getMaClasse();
        String classeNom = maClasse != null ? maClasse.getNom() : "Non assignée";

        HBox statsRow = new HBox(16);
        long nbAttente = controller.getSeancesClasse().stream()
            .filter(s -> s.getStatut() == Seance.Statut.EN_ATTENTE).count();
        long nbValidees = controller.getSeancesClasse().stream()
            .filter(s -> s.getStatut() == Seance.Statut.VALIDEE).count();

        statsRow.getChildren().addAll(
            createStatCard("🏫", classeNom, "Ma classe"),
            createStatCard("⏳", String.valueOf(nbAttente), "En attente"),
            createStatCard("✅", String.valueOf(nbValidees), "Validées")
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
        card.setPrefWidth(200);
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
        valueTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        valueTxt.setFill(Color.web("#3B82F6"));
        Text labelTxt = new Text(label);
        labelTxt.setFont(Font.font(12));
        labelTxt.setFill(Color.web("#64748B"));
        card.getChildren().addAll(iconTxt, valueTxt, labelTxt);
        return card;
    }

    private void showCahierDeTexte() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Cahier de texte");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        TableView<Seance> table = buildSeanceTable(false);
        table.getItems().addAll(controller.getSeancesClasse());
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(title, table);
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(sp);
    }

    private void showValidation() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Validation des séances");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        TableView<Seance> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 8px;"
        );

        TableColumn<Seance, String> c1 = new TableColumn<>("Matière");
        c1.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getMatiereNom()));
        c1.setPrefWidth(150);

        TableColumn<Seance, String> c2 = new TableColumn<>("Date");
        c2.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDateSeance().toString()));
        c2.setPrefWidth(110);

        TableColumn<Seance, String> c3 = new TableColumn<>("Contenu");
        c3.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getContenu()));
        c3.setPrefWidth(220);

        TableColumn<Seance, Void> c4 = new TableColumn<>("Actions");
        c4.setPrefWidth(220);
        c4.setCellFactory(col -> new TableCell<>() {
            final Button valBtn = new Button("✅ Valider");
            final Button rejBtn = new Button("❌ Rejeter");
            {
                valBtn.setStyle(
                    "-fx-background-color: #059669; -fx-text-fill: white;" +
                    "-fx-background-radius: 6px; -fx-cursor: hand; -fx-font-size: 11px;");
                rejBtn.setStyle(
                    "-fx-background-color: #DC2626; -fx-text-fill: white;" +
                    "-fx-background-radius: 6px; -fx-cursor: hand; -fx-font-size: 11px;");
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Seance s = getTableView().getItems().get(getIndex());
                if (s.getStatut() != Seance.Statut.EN_ATTENTE) {
                    setGraphic(null); return;
                }
                HBox btnBox = new HBox(8, valBtn, rejBtn);
                setGraphic(btnBox);

                valBtn.setOnAction(e -> {
                    controller.validerSeance(s.getId());
                    showValidation();
                });
                rejBtn.setOnAction(e -> {
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.setTitle("Motif de rejet");
                    dialog.setHeaderText("Veuillez saisir le motif du rejet");
                    dialog.setContentText("Commentaire :");
                    dialog.getDialogPane().setStyle(
                        "-fx-background-color: #0D1117;" +
                        "-fx-border-color: #1E293B;");
                    dialog.showAndWait().ifPresent(comment -> {
                        controller.rejeterSeance(s.getId(), comment);
                        showValidation();
                    });
                });
            }
        });

        table.getColumns().addAll(c1, c2, c3, c4);
        var attente = controller.getSeancesClasse().stream()
            .filter(s -> s.getStatut() == Seance.Statut.EN_ATTENTE)
            .collect(java.util.stream.Collectors.toList());
        table.getItems().addAll(attente);
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(title, table);
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(sp);
    }

    private void showAvancement() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);
        content.setMaxWidth(Double.MAX_VALUE);

        Text title = new Text("Avancement du programme");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        var seances = controller.getSeancesClasse();
        long total = seances.size();
        long validees = seances.stream()
            .filter(s -> s.getStatut() == Seance.Statut.VALIDEE).count();
        double pct = total == 0 ? 0 : (double) validees / total * 100;

        VBox statsCard = new VBox(16);
        statsCard.setPadding(new Insets(24));
        statsCard.setMaxWidth(400);
        statsCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 12px;" +
            "-fx-border-width: 1px;"
        );

        Text pctText = new Text(String.format("%.0f%%", pct));
        pctText.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 48));
        pctText.setFill(Color.web("#3B82F6"));

        Label pctLabel = new Label("des séances validées");
        pctLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 14px;");

        ProgressBar bar = new ProgressBar(pct / 100.0);
        bar.setPrefWidth(350);
        bar.setPrefHeight(10);
        bar.setStyle("-fx-accent: #3B82F6; -fx-background-color: #1E293B;" +
            "-fx-background-radius: 5px;");

        Label detail = new Label(validees + " validées sur " + total + " séances");
        detail.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");

        statsCard.getChildren().addAll(pctText, pctLabel, bar, detail);
        content.getChildren().addAll(title, statsCard);
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(sp);
    }

    private TableView<Seance> buildSeanceTable(boolean withActions) {
        TableView<Seance> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 8px;"
        );

        TableColumn<Seance, String> c1 = new TableColumn<>("Matière");
        c1.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getMatiereNom()));
        c1.setPrefWidth(150);

        TableColumn<Seance, String> c2 = new TableColumn<>("Date");
        c2.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDateSeance().toString()));
        c2.setPrefWidth(110);

        TableColumn<Seance, String> c3 = new TableColumn<>("Durée");
        c3.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDuree() + " min"));
        c3.setPrefWidth(90);

        TableColumn<Seance, String> c4 = new TableColumn<>("Contenu");
        c4.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(d.getValue().getContenu()));
        c4.setPrefWidth(250);

        TableColumn<Seance, String> c5 = new TableColumn<>("Statut");
        c5.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getStatut().name()));
        c5.setPrefWidth(110);

        table.getColumns().addAll(c1, c2, c3, c4, c5);
        return table;
    }

    private void showCalendrier() {
        CalendrierView cv = new CalendrierView(0);
        VBox calView = cv.build();
        calView.setPrefWidth(Double.MAX_VALUE);
        ScrollPane sp = new ScrollPane(calView);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentArea.getChildren().setAll(sp);
    }
}