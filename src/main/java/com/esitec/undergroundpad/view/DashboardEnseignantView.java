package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.controller.EnseignantController;
import com.esitec.undergroundpad.model.*;
import com.esitec.undergroundpad.service.AuthService;
import com.esitec.undergroundpad.util.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.time.LocalTime;
import java.util.List;

public class DashboardEnseignantView {

    private Utilisateur user;
    private EnseignantController controller;
    private BorderPane mainLayout;
    private StackPane contentArea;
    private Button[] menuBtns;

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
        contentArea.setAlignment(Pos.TOP_LEFT);
        contentArea.setStyle("-fx-background-color: #0A0E1A;");
        HBox.setHgrow(contentArea, Priority.ALWAYS);
        mainLayout.setCenter(contentArea);

        // Status bar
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
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        sidebar.setMaxWidth(250);
        sidebar.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-border-color: transparent #1E293B transparent transparent;" +
            "-fx-border-width: 0 1px 0 0;"
        );

        // Logo
        HBox logoBox = new HBox(10);
        logoBox.setPadding(new Insets(24, 20, 20, 20));
        logoBox.setAlignment(Pos.CENTER_LEFT);
        Rectangle logoIcon = new Rectangle(20, 26);
        logoIcon.setFill(Color.web("#3B82F6"));
        logoIcon.setArcWidth(4); logoIcon.setArcHeight(4);
        javafx.scene.effect.DropShadow glow =
            new javafx.scene.effect.DropShadow(10, Color.web("#3B82F6", 0.7));
        logoIcon.setEffect(glow);
        Text logoText = new Text("undergroundPad");
        logoText.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 16));
        logoText.setFill(Color.WHITE);
        logoBox.getChildren().addAll(logoIcon, logoText);

        // User card
        VBox userBox = new VBox(6);
        userBox.setAlignment(Pos.CENTER);
        userBox.setPadding(new Insets(16));
        userBox.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 12px; -fx-border-width: 1px;"
        );
        userBox.setMaxWidth(218);

        // Avatar
        StackPane avatar = new StackPane();
        Circle avBg = new Circle(24, Color.web("#1E293B"));
        avBg.setStroke(Color.web("#3B82F6")); avBg.setStrokeWidth(2);
        Text avText = new Text(String.valueOf(user.getPrenom().charAt(0)));
        avText.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 18));
        avText.setFill(Color.web("#3B82F6"));
        avatar.getChildren().addAll(avBg, avText);

        // Indicateur en ligne
        StackPane onlinePane = new StackPane();
        Circle onlineDot = new Circle(5, Color.web("#10B981"));
        onlineDot.setStroke(Color.web("#0D1117")); onlineDot.setStrokeWidth(2);
        StackPane.setAlignment(onlineDot, Pos.BOTTOM_RIGHT);
        onlineDot.setTranslateX(16); onlineDot.setTranslateY(16);
        ScaleTransition pulse = new ScaleTransition(Duration.millis(1000), onlineDot);
        pulse.setFromX(0.8); pulse.setToX(1.2);
        pulse.setFromY(0.8); pulse.setToY(1.2);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
        onlinePane.getChildren().addAll(avatar, onlineDot);

        Label userName = new Label(user.getNomComplet());
        userName.setStyle(
            "-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label userRole = new Label("✏️  Enseignant");
        userRole.setStyle(
            "-fx-background-color: rgba(59,130,246,0.2);" +
            "-fx-text-fill: #60A5FA; -fx-font-size: 10px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20px; -fx-padding: 2px 10px;"
        );
        userBox.getChildren().addAll(onlinePane, userName, userRole);
        VBox.setMargin(userBox, new Insets(0, 16, 8, 16));

        // Section labels + menu
        String[][] sections = {
            {"NAVIGATION", null},
            {"🏠", "Tableau de bord"},
            {"📚", "Mes cours"},
            {"SÉANCES", null},
            {"➕", "Ajouter une séance"},
            {"📋", "Historique"},
            {"OUTILS", null},
            {"📅", "Mon calendrier"},
        };

        menuBtns = new Button[5];
        int btnIdx = 0;

        for (String[] item : sections) {
            if (item[1] == null) {
                // Section label
                Label sectionLbl = new Label("── " + item[0] + " ──");
                sectionLbl.setStyle(
                    "-fx-text-fill: #334155; -fx-font-size: 10px;" +
                    "-fx-font-weight: bold; -fx-padding: 12px 20px 4px 20px;"
                );
                sidebar.getChildren().add(sectionLbl);
            } else {
                final int idx = btnIdx;
                Button btn = new Button(item[0] + "  " + item[1]);
                btn.setMaxWidth(Double.MAX_VALUE);
                btn.setAlignment(Pos.CENTER_LEFT);
                styleMenuBtn(btn, false);
                btn.setOnAction(e -> {
                    for (Button b : menuBtns) styleMenuBtn(b, false);
                    styleMenuBtn(btn, true);
                    handleMenu(idx);
                });
                menuBtns[btnIdx] = btn;
                btnIdx++;
                sidebar.getChildren().add(btn);
            }
        }
        styleMenuBtn(menuBtns[0], true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("🚪  Déconnexion");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setStyle(
            "-fx-background-color: rgba(239,68,68,0.08);" +
            "-fx-text-fill: #EF4444; -fx-font-size: 13px;" +
            "-fx-padding: 12px 20px; -fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> {
            AuthService.getInstance().deconnecter();
            FadeTransition ft = new FadeTransition(
                Duration.millis(300), mainLayout);
            ft.setToValue(0);
            ft.setOnFinished(ev ->
                StageManager.setScene(new LoginView().createScene()));
            ft.play();
        });
        VBox.setMargin(logoutBtn, new Insets(0, 0, 8, 0));

        sidebar.getChildren().addAll(logoBox, userBox, spacer, logoutBtn);
        return sidebar;
    }

    private void styleMenuBtn(Button btn, boolean active) {
        if (active) {
            btn.setStyle(
                "-fx-background-color: linear-gradient(to right," +
                "rgba(59,130,246,0.18), transparent);" +
                "-fx-text-fill: #60A5FA; -fx-font-size: 13px;" +
                "-fx-padding: 11px 20px; -fx-cursor: hand;" +
                "-fx-border-color: #3B82F6 transparent transparent transparent;" +
                "-fx-border-width: 0 0 0 3px; -fx-font-weight: bold;"
            );
        } else {
            btn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #CBD5E1; -fx-font-size: 13px;" +
                "-fx-padding: 11px 20px; -fx-cursor: hand;"
            );
        }
    }

    private void handleMenu(int idx) {
        FadeTransition ft = new FadeTransition(
            Duration.millis(150), contentArea);
        ft.setFromValue(1); ft.setToValue(0);
        ft.setOnFinished(e -> {
            switch (idx) {
                case 0 -> showHome();
                case 1 -> showMesCours();
                case 2 -> showAjoutSeance();
                case 3 -> showHistorique();
                case 4 -> showCalendrier();
            }
            FadeTransition fi = new FadeTransition(
                Duration.millis(150), contentArea);
            fi.setFromValue(0); fi.setToValue(1); fi.play();
        });
        ft.play();
    }

    private ScrollPane wrapScroll(javafx.scene.Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setMaxWidth(Double.MAX_VALUE);
        return sp;
    }

    private void showHome() {
        // Skeleton d'abord
        contentArea.getChildren().setAll(
            SkeletonLoader.createDashboardSkeleton());

        new Thread(() -> {
            try { Thread.sleep(600); } catch (Exception ignored) {}
            Platform.runLater(() -> {
                VBox content = new VBox(24);
                content.setPadding(new Insets(32));
                content.setStyle("-fx-background-color: #0A0E1A;");
                content.setPrefWidth(Double.MAX_VALUE);

                // Header avec heure
                HBox header = new HBox(16);
                header.setAlignment(Pos.CENTER_LEFT);
                VBox titleBox = new VBox(4);
                Text title = new Text("Tableau de bord");
                title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 26));
                title.setFill(Color.web("#F1F5F9"));
                Text subtitle = new Text("Bonjour, " + user.getNomComplet() + " 👋");
                subtitle.setFont(Font.font(13));
                subtitle.setFill(Color.web("#64748B"));
                titleBox.getChildren().addAll(title, subtitle);
                Region hSpacer = new Region();
                HBox.setHgrow(hSpacer, Priority.ALWAYS);

                // Heure temps réel
                Label clockLabel = new Label();
                clockLabel.setStyle(
                    "-fx-text-fill: #3B82F6; -fx-font-size: 22px;" +
                    "-fx-font-weight: bold;"
                );
                Timeline clock = new Timeline(
                    new KeyFrame(Duration.seconds(1), e -> {
                        java.time.LocalTime now = java.time.LocalTime.now();
                        clockLabel.setText(now.format(
                            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
                    })
                );
                clock.setCycleCount(Animation.INDEFINITE);
                clock.play();
                clockLabel.setText(java.time.LocalTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));

                header.getChildren().addAll(titleBox, hSpacer, clockLabel);

                // Stats cards
                HBox statsRow = new HBox(16);
                int nbCours   = controller.getMesCours().size();
                int nbSeances = controller.getMesSeances().size();
                long validees = controller.getMesSeances().stream()
                    .filter(s -> s.getStatut() == Seance.Statut.VALIDEE).count();
                long attente  = controller.getMesSeances().stream()
                    .filter(s -> s.getStatut() == Seance.Statut.EN_ATTENTE).count();

                List<VBox> cards = List.of(
                    statCard("📚", String.valueOf(nbCours),
                        "Mes cours", "#3B82F6"),
                    statCard("📖", String.valueOf(nbSeances),
                        "Total séances", "#8B5CF6"),
                    statCard("✅", String.valueOf(validees),
                        "Validées", "#10B981"),
                    statCard("⏳", String.valueOf(attente),
                        "En attente", "#EAB308")
                );
                statsRow.getChildren().addAll(cards);
                RippleEffect.staggerFadeIn(cards, 80);

                // Séances récentes
                Label recentTitle = new Label("📋  Séances récentes");
                recentTitle.setStyle(
                    "-fx-text-fill: #CBD5E1; -fx-font-size: 15px;" +
                    "-fx-font-weight: bold;"
                );

                VBox recentList = new VBox(8);
                var seances = controller.getMesSeances();
                if (seances.isEmpty()) {
                    recentList.getChildren().add(
                        EmptyState.create(EmptyState.Type.NO_SEANCES,
                            "➕  Ajouter une séance",
                            () -> handleMenu(2))
                    );
                } else {
                    seances.stream().limit(5).forEach(s -> {
                        HBox row = seanceRow(s);
                        recentList.getChildren().add(row);
                    });
                    RippleEffect.staggerFadeIn(recentList.getChildren()
                        .stream().toList(), 60);
                }

                content.getChildren().addAll(
                    header, statsRow, recentTitle, recentList);
                contentArea.getChildren().setAll(wrapScroll(content));
            });
        }).start();
    }

    private HBox seanceRow(Seance s) {
        HBox row = new HBox(16);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;"
        );

        String statutColor = switch (s.getStatut()) {
            case VALIDEE    -> "#10B981";
            case REJETEE    -> "#EF4444";
            default         -> "#EAB308";
        };

        Circle dot = new Circle(5, Color.web(statutColor));
        // Pulse sur EN_ATTENTE
        if (s.getStatut() == Seance.Statut.EN_ATTENTE) {
            ScaleTransition pt = new ScaleTransition(Duration.millis(800), dot);
            pt.setFromX(0.7); pt.setToX(1.3);
            pt.setFromY(0.7); pt.setToY(1.3);
            pt.setAutoReverse(true);
            pt.setCycleCount(Animation.INDEFINITE);
            pt.play();
        }

        VBox info = new VBox(3);
        Label matiere = new Label(
            s.getMatiereNom() != null ? s.getMatiereNom() : "—");
        matiere.setStyle(
            "-fx-text-fill: #E2E8F0; -fx-font-weight: bold; -fx-font-size: 13px;");
        Label detail = new Label(
            (s.getDateSeance() != null ? s.getDateSeance().toString() : "") +
            "  •  " + s.getDuree() + " min" +
            (s.getClasseNom() != null ? "  •  " + s.getClasseNom() : ""));
        detail.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        info.getChildren().addAll(matiere, detail);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label(s.getStatut().name());
        badge.setStyle(
            "-fx-background-color: " + statutColor + "18;" +
            "-fx-text-fill: " + statutColor + ";" +
            "-fx-background-radius: 20px; -fx-padding: 3px 10px;" +
            "-fx-font-size: 10px; -fx-font-weight: bold;"
        );

        row.getChildren().addAll(dot, info, spacer, badge);

        row.setOnMouseEntered(e -> row.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: #3B82F6;" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;" +
            "-fx-cursor: hand;"
        ));
        row.setOnMouseExited(e -> row.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 10px; -fx-border-width: 1px;"
        ));
        return row;
    }

    private void showMesCours() {
        contentArea.getChildren().setAll(
            SkeletonLoader.createDashboardSkeleton());

        new Thread(() -> {
            try { Thread.sleep(500); } catch (Exception ignored) {}
            Platform.runLater(() -> {
                VBox content = new VBox(20);
                content.setPadding(new Insets(32));
                content.setStyle("-fx-background-color: #0A0E1A;");
                content.setPrefWidth(Double.MAX_VALUE);

                Text title = new Text("📚  Mes cours");
                title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
                title.setFill(Color.web("#F1F5F9"));

                var cours = controller.getMesCours();
                if (cours.isEmpty()) {
                    content.getChildren().addAll(title,
                        EmptyState.create(EmptyState.Type.NO_COURS, null, null));
                    contentArea.getChildren().setAll(wrapScroll(content));
                    return;
                }

                VBox courseList = new VBox(12);
                String[] colors = {"#3B82F6","#8B5CF6","#10B981","#F59E0B"};
                for (int i = 0; i < cours.size(); i++) {
                    Cours c = cours.get(i);
                    String color = colors[i % colors.length];
                    VBox card = coursCard(c, color);
                    courseList.getChildren().add(card);
                }
                RippleEffect.staggerFadeIn(
                    courseList.getChildren().stream().toList(), 80);

                content.getChildren().addAll(title, courseList);
                contentArea.getChildren().setAll(wrapScroll(content));
            });
        }).start();
    }

    private VBox coursCard(Cours c, String color) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconPane = new StackPane();
        Circle iconBg = new Circle(20, Color.web(color + "20"));
        iconBg.setStroke(Color.web(color + "40")); iconBg.setStrokeWidth(1);
        Text iconTxt = new Text("📚");
        iconTxt.setFont(Font.font(16));
        iconPane.getChildren().addAll(iconBg, iconTxt);

        VBox info = new VBox(3);
        Label matiere = new Label(c.getMatiere());
        matiere.setStyle(
            "-fx-text-fill: #F1F5F9; -fx-font-size: 15px; -fx-font-weight: bold;");
        Label classe = new Label(
            (c.getNomClasse() != null ? c.getNomClasse() : "") +
            "  •  " + c.getVolumeHoraireTotal() + "h prévues");
        classe.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        info.getChildren().addAll(matiere, classe);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Calcul progression
        long heuresEff = controller.getMesSeances().stream()
            .filter(s -> s.getCoursId() == c.getId()
                && s.getStatut() == Seance.Statut.VALIDEE)
            .mapToLong(s -> s.getDuree())
            .sum() / 60;
        double pct = c.getVolumeHoraireTotal() > 0
            ? Math.min(100, (double) heuresEff / c.getVolumeHoraireTotal() * 100) : 0;
        String pctColor = pct >= 80 ? "#10B981" : pct >= 50 ? "#EAB308" : "#EF4444";

        Label pctLbl = new Label(String.format("%.0f%%", pct));
        pctLbl.setStyle(
            "-fx-text-fill: " + pctColor + ";" +
            "-fx-font-size: 18px; -fx-font-weight: bold;");

        header.getChildren().addAll(iconPane, info, pctLbl);

        // Barre progression animée
        StackPane progressBar = new StackPane();
        progressBar.setAlignment(Pos.CENTER_LEFT);
        Rectangle barBg = new Rectangle(0, 6);
        barBg.setFill(Color.web("#1E293B"));
        barBg.setArcWidth(6); barBg.setArcHeight(6);
        Rectangle barFill = new Rectangle(0, 6);
        barFill.setFill(Color.web(pctColor));
        barFill.setArcWidth(6); barFill.setArcHeight(6);
        progressBar.getChildren().addAll(barBg, barFill);
        progressBar.widthProperty().addListener((obs, o, w) -> {
            barBg.setWidth(w.doubleValue());
            Timeline tl = new Timeline(
                new KeyFrame(Duration.ZERO,
                    new KeyValue(barFill.widthProperty(), 0)),
                new KeyFrame(Duration.millis(800),
                    new KeyValue(barFill.widthProperty(),
                        w.doubleValue() * pct / 100,
                        Interpolator.EASE_OUT))
            );
            tl.play();
        });

        card.getChildren().addAll(header, progressBar);

        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: " + color + ";" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;" +
            "-fx-effect: dropshadow(gaussian," + color + "44,15,0,0,4);"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        ));
        return card;
    }

    private void showAjoutSeance() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");
        content.setPrefWidth(Double.MAX_VALUE);

        Text title = new Text("➕  Ajouter une séance");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        // ── STEPPER
        HBox stepper = createStepper(
            new String[]{"Cours", "Date & Heure", "Contenu", "Confirmation"},
            0);

        // ── FORMULAIRE
        VBox formCard = new VBox(16);
        formCard.setPadding(new Insets(24));
        formCard.setMaxWidth(560);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        // Cours
        Label coursLbl = new Label("📚  Cours");
        coursLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        ComboBox<String> coursCombo = new ComboBox<>();
        coursCombo.setPromptText("Sélectionner un cours...");
        coursCombo.setMaxWidth(Double.MAX_VALUE);
        controller.getMesCours().forEach(c ->
            coursCombo.getItems().add(
                c.getId() + " — " + c.getMatiere() +
                (c.getNomClasse() != null ? " (" + c.getNomClasse() + ")" : "")));
        styleCombo(coursCombo);

        // Date + Heure sur la même ligne
        HBox dateRow = new HBox(12);
        VBox dateBox = new VBox(6);
        Label dateLbl = new Label("📅  Date");
        dateLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Choisir une date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-pref-height: 42px;"
        );
        dateBox.getChildren().addAll(dateLbl, datePicker);
        HBox.setHgrow(dateBox, Priority.ALWAYS);

        VBox heureBox = new VBox(6);
        Label heureLbl = new Label("🕐  Heure (HH:mm)");
        heureLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        TextField heureField = new TextField();
        heureField.setPromptText("08:00");
        FormValidator.attach(heureField, FormValidator.Rule.TIME_FORMAT, null, null);
        heureBox.getChildren().addAll(heureLbl, heureField);
        HBox.setHgrow(heureBox, Priority.ALWAYS);

        VBox dureeBox = new VBox(6);
        Label dureeLbl = new Label("⏱️  Durée (min)");
        dureeLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        TextField dureeField = new TextField();
        dureeField.setPromptText("90");
        FormValidator.attach(dureeField, FormValidator.Rule.NUMBER, null, null);
        dureeBox.getChildren().addAll(dureeLbl, dureeField);

        dateRow.getChildren().addAll(dateBox, heureBox, dureeBox);

        // Contenu
        VBox contenuBox = new VBox(6);
        HBox contenuHeader = new HBox(8);
        contenuHeader.setAlignment(Pos.CENTER_LEFT);
        Label contenuLbl = new Label("📝  Contenu du cours");
        contenuLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        Region cSpacer = new Region();
        HBox.setHgrow(cSpacer, Priority.ALWAYS);
        Label contenuCounter = new Label("0/500");
        contenuCounter.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        contenuHeader.getChildren().addAll(contenuLbl, cSpacer, contenuCounter);
        TextArea contenuArea = new TextArea();
        contenuArea.setPromptText("Décrivez le contenu de la séance...");
        contenuArea.setPrefRowCount(4);
        styleTextArea(contenuArea);
        FormValidator.attachCharCounter(contenuArea, contenuCounter, 500);
        contenuBox.getChildren().addAll(contenuHeader, contenuArea);

        // Observations
        VBox obsBox = new VBox(6);
        HBox obsHeader = new HBox(8);
        obsHeader.setAlignment(Pos.CENTER_LEFT);
        Label obsLbl = new Label("💬  Observations");
        obsLbl.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        Region oSpacer = new Region();
        HBox.setHgrow(oSpacer, Priority.ALWAYS);
        Label obsCounter = new Label("0/200");
        obsCounter.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
        obsHeader.getChildren().addAll(obsLbl, oSpacer, obsCounter);
        TextArea obsArea = new TextArea();
        obsArea.setPromptText("Observations éventuelles...");
        obsArea.setPrefRowCount(2);
        styleTextArea(obsArea);
        FormValidator.attachCharCounter(obsArea, obsCounter, 200);
        obsBox.getChildren().addAll(obsHeader, obsArea);

        // Message statut
        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-font-size: 12px;");
        msgLbl.setWrapText(true);

        // Bouton ajouter
        Button addBtn = gradientBtn("➕  Ajouter la séance", "#2563EB", "#4F46E5");
        RippleEffect.apply(addBtn, "#3B82F6");

        addBtn.setOnAction(e -> {
            String coursStr = coursCombo.getValue();
            String heure    = heureField.getText().trim();
            String dureeStr = dureeField.getText().trim();
            String contenu  = contenuArea.getText().trim();

            if (coursStr == null || datePicker.getValue() == null
                    || heure.isEmpty() || dureeStr.isEmpty()
                    || contenu.isEmpty()) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("❌  Veuillez remplir tous les champs obligatoires.");
                return;
            }
            if (!heure.matches("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("❌  Format heure invalide. Utilisez HH:mm (ex: 08:30)");
                return;
            }

            addBtn.setText("⏳  Ajout en cours...");
            addBtn.setDisable(true);

            new Thread(() -> {
                try {
                    int coursId = Integer.parseInt(coursStr.split(" — ")[0]);
                    Seance s = new Seance();
                    s.setCoursId(coursId);
                    s.setDateSeance(datePicker.getValue());
                    s.setHeureDebut(LocalTime.parse(heure));
                    s.setDuree(Integer.parseInt(dureeStr));
                    s.setContenu(contenu);
                    s.setObservations(obsArea.getText().trim());
                    boolean ok = controller.ajouterSeance(s);
                    Thread.sleep(300);
                    Platform.runLater(() -> {
                        addBtn.setText("➕  Ajouter la séance");
                        addBtn.setDisable(false);
                        if (ok) {
                            ConfirmDialog.toast(contentArea,
                                "✅  Séance ajoutée avec succès !",
                                "#10B981", 2500);
                            coursCombo.setValue(null);
                            datePicker.setValue(null);
                            heureField.clear(); dureeField.clear();
                            contenuArea.clear(); obsArea.clear();
                        } else {
                            msgLbl.setStyle("-fx-text-fill: #EF4444;");
                            msgLbl.setText("❌  Erreur lors de l'ajout.");
                        }
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        addBtn.setText("➕  Ajouter la séance");
                        addBtn.setDisable(false);
                        msgLbl.setStyle("-fx-text-fill: #EF4444;");
                        msgLbl.setText("❌  " + ex.getMessage());
                    });
                }
            }).start();
        });

        formCard.getChildren().addAll(
            coursLbl, coursCombo,
            dateRow, contenuBox, obsBox,
            msgLbl, addBtn
        );

        content.getChildren().addAll(title, stepper, formCard);
        contentArea.getChildren().setAll(wrapScroll(content));
    }

    private void showHistorique() {
        contentArea.getChildren().setAll(
            SkeletonLoader.createDashboardSkeleton());

        new Thread(() -> {
            try { Thread.sleep(500); } catch (Exception ignored) {}
            Platform.runLater(() -> {
                VBox content = new VBox(20);
                content.setPadding(new Insets(32));
                content.setStyle("-fx-background-color: #0A0E1A;");
                content.setPrefWidth(Double.MAX_VALUE);

                Text title = new Text("📋  Historique des séances");
                title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
                title.setFill(Color.web("#F1F5F9"));

                // Barre filtre + recherche
                HBox filterRow = new HBox(12);
                filterRow.setAlignment(Pos.CENTER_LEFT);

                TextField searchField = new TextField();
                searchField.setPromptText("🔍  Rechercher par matière, classe...");
                searchField.setPrefWidth(280);
                styleInputField(searchField);

                ComboBox<String> filterCombo = new ComboBox<>();
                filterCombo.getItems().addAll(
                    "Tous les statuts", "EN_ATTENTE", "VALIDEE", "REJETEE");
                filterCombo.setValue("Tous les statuts");
                styleCombo(filterCombo);
                filterCombo.setPrefWidth(180);

                Label countLbl = new Label();
                countLbl.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

                filterRow.getChildren().addAll(searchField, filterCombo, countLbl);

                // Table
                TableView<Seance> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
                table.setStyle(
                    "-fx-background-color: #111827;" +
                    "-fx-border-color: #1E293B; -fx-border-radius: 10px;"
                );
                table.setRowFactory(tv -> {
                    TableRow<Seance> row = new TableRow<>();
                    row.itemProperty().addListener((obs, o, item) -> {
                        if (item == null) {
                            row.setStyle("-fx-background-color: transparent;");
                            return;
                        }
                        // Striped rows
                        int idx = row.getIndex();
                        row.setStyle("-fx-background-color: " +
                            (idx % 2 == 0 ? "#111827" : "#0F172A") + ";");
                    });
                    row.setOnMouseEntered(e ->
                        row.setStyle(
                            "-fx-background-color: #1A2235;" +
                            "-fx-border-color: transparent transparent" +
                            " transparent #3B82F6;" +
                            "-fx-border-width: 0 0 0 3px;"));
                    row.setOnMouseExited(e -> {
                        int idx = row.getIndex();
                        row.setStyle("-fx-background-color: " +
                            (idx % 2 == 0 ? "#111827" : "#0F172A") + ";");
                    });
                    return row;
                });

                // Colonnes
                TableColumn<Seance, String> c1 = col("Matière", 150,
                    s -> s.getMatiereNom() != null ? s.getMatiereNom() : "—");
                TableColumn<Seance, String> c2 = col("Classe", 120,
                    s -> s.getClasseNom() != null ? s.getClasseNom() : "—");
                TableColumn<Seance, String> c3 = col("Date", 110,
                    s -> s.getDateSeance() != null
                        ? s.getDateSeance().toString() : "—");
                TableColumn<Seance, String> c4 = col("Durée", 80,
                    s -> s.getDuree() + " min");

                // Colonne statut avec badge
                TableColumn<Seance, String> c5 = new TableColumn<>("Statut");
                c5.setPrefWidth(120);
                c5.setCellValueFactory(d ->
                    new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getStatut().name()));
                c5.setCellFactory(col -> new TableCell<>() {
                    @Override protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) { setGraphic(null); return; }
                        String color = switch (item) {
                            case "VALIDEE"    -> "#10B981";
                            case "REJETEE"    -> "#EF4444";
                            default           -> "#EAB308";
                        };
                        HBox badge = new HBox(5);
                        badge.setAlignment(Pos.CENTER_LEFT);
                        Circle dot = new Circle(4, Color.web(color));
                        if (item.equals("EN_ATTENTE")) {
                            ScaleTransition pt = new ScaleTransition(
                                Duration.millis(700), dot);
                            pt.setFromX(0.6); pt.setToX(1.4);
                            pt.setAutoReverse(true);
                            pt.setCycleCount(Animation.INDEFINITE);
                            pt.play();
                        }
                        Label lbl = new Label(item);
                        lbl.setStyle(
                            "-fx-text-fill: " + color + ";" +
                            "-fx-font-size: 11px; -fx-font-weight: bold;");
                        badge.getChildren().addAll(dot, lbl);
                        setGraphic(badge);
                    }
                });

                // Colonne action
                TableColumn<Seance, Void> c6 = new TableColumn<>("Action");
                c6.setPrefWidth(100);
                c6.setCellFactory(col -> new TableCell<>() {
                    final Button editBtn = new Button("✏️ Modifier");
                    { editBtn.setStyle(
                        "-fx-background-color: rgba(59,130,246,0.15);" +
                        "-fx-text-fill: #60A5FA; -fx-font-size: 11px;" +
                        "-fx-background-radius: 6px; -fx-cursor: hand;" +
                        "-fx-padding: 4px 10px;");
                    }
                    @Override protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) { setGraphic(null); return; }
                        Seance s = getTableView().getItems().get(getIndex());
                        if (s.getStatut() == Seance.Statut.EN_ATTENTE) {
                            setGraphic(editBtn);
                            editBtn.setOnAction(e -> showModifierSeance(s));
                        } else { setGraphic(null); }
                    }
                });

                table.getColumns().addAll(c1, c2, c3, c4, c5, c6);

                // Données filtrables
                ObservableList<Seance> allSeances =
                    FXCollections.observableArrayList(controller.getMesSeances());
                FilteredList<Seance> filtered = new FilteredList<>(allSeances, p -> true);

                countLbl.setText(allSeances.size() + " séance(s)");

                // Filtre recherche
                searchField.textProperty().addListener((obs, o, val) ->
                    updateFilter(filtered, val, filterCombo.getValue(), countLbl));
                filterCombo.setOnAction(e ->
                    updateFilter(filtered, searchField.getText(),
                        filterCombo.getValue(), countLbl));

                SortedList<Seance> sorted = new SortedList<>(filtered);
                sorted.comparatorProperty().bind(table.comparatorProperty());
                table.setItems(sorted);

                if (allSeances.isEmpty()) {
                    content.getChildren().addAll(title,
                        EmptyState.create(EmptyState.Type.NO_SEANCES,
                            "➕  Ajouter une séance", () -> handleMenu(2)));
                } else {
                    VBox.setVgrow(table, Priority.ALWAYS);
                    content.getChildren().addAll(title, filterRow, table);
                }
                contentArea.getChildren().setAll(content);
            });
        }).start();
    }

    private void updateFilter(FilteredList<Seance> list,
            String search, String statut, Label countLbl) {
        list.setPredicate(s -> {
            boolean matchSearch = search == null || search.isEmpty()
                || (s.getMatiereNom() != null &&
                    s.getMatiereNom().toLowerCase().contains(search.toLowerCase()))
                || (s.getClasseNom() != null &&
                    s.getClasseNom().toLowerCase().contains(search.toLowerCase()));
            boolean matchStatut = "Tous les statuts".equals(statut)
                || s.getStatut().name().equals(statut);
            return matchSearch && matchStatut;
        });
        countLbl.setText(list.size() + " séance(s)");
    }

    private void showModifierSeance(Seance seance) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        Text title = new Text("✏️  Modifier la séance");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        VBox formCard = new VBox(16);
        formCard.setPadding(new Insets(24));
        formCard.setMaxWidth(520);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        DatePicker datePicker = new DatePicker(seance.getDateSeance());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px; -fx-pref-height: 42px;"
        );

        TextField heureField = new TextField(
            seance.getHeureDebut().toString());
        styleInputField(heureField);
        FormValidator.attach(heureField, FormValidator.Rule.TIME_FORMAT, null, null);

        TextField dureeField = new TextField(
            String.valueOf(seance.getDuree()));
        styleInputField(dureeField);
        FormValidator.attach(dureeField, FormValidator.Rule.NUMBER, null, null);

        TextArea contenuArea = new TextArea(seance.getContenu());
        contenuArea.setPrefRowCount(4);
        styleTextArea(contenuArea);

        TextArea obsArea = new TextArea(
            seance.getObservations() != null ? seance.getObservations() : "");
        obsArea.setPrefRowCount(2);
        styleTextArea(obsArea);

        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-font-size: 12px;");

        HBox btnRow = new HBox(12);
        Button saveBtn = gradientBtn("💾  Enregistrer", "#2563EB", "#4F46E5");
        Button cancelBtn = new Button("Annuler");
        cancelBtn.setStyle(
            "-fx-background-color: transparent; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #94A3B8; -fx-padding: 10px 20px; -fx-cursor: hand;"
        );
        cancelBtn.setOnAction(e -> showHistorique());
        RippleEffect.apply(saveBtn, "#3B82F6");

        saveBtn.setOnAction(e -> {
            try {
                seance.setDateSeance(datePicker.getValue());
                seance.setHeureDebut(LocalTime.parse(heureField.getText().trim()));
                seance.setDuree(Integer.parseInt(dureeField.getText().trim()));
                seance.setContenu(contenuArea.getText().trim());
                seance.setObservations(obsArea.getText().trim());
                boolean ok = controller.modifierSeance(seance);
                if (ok) {
                    ConfirmDialog.toast(contentArea,
                        "✅  Séance modifiée !", "#10B981", 2000);
                    showHistorique();
                } else {
                    msgLbl.setStyle("-fx-text-fill: #EF4444;");
                    msgLbl.setText("❌  Erreur lors de la modification.");
                }
            } catch (Exception ex) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("❌  Format invalide : " + ex.getMessage());
            }
        });

        btnRow.getChildren().addAll(saveBtn, cancelBtn);
        formCard.getChildren().addAll(
            datePicker, heureField, dureeField,
            contenuArea, obsArea, msgLbl, btnRow);
        content.getChildren().addAll(title, formCard);
        contentArea.getChildren().setAll(wrapScroll(content));
    }

    private void showCalendrier() {
        CalendrierView cv = new CalendrierView(user.getId());
        VBox cal = cv.build();
        cal.setPrefWidth(Double.MAX_VALUE);
        ScrollPane sp = new ScrollPane(cal);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        contentArea.getChildren().setAll(sp);
    }

    // ── Helpers UI
    private HBox createStepper(String[] steps, int current) {
        HBox stepper = new HBox(0);
        stepper.setAlignment(Pos.CENTER_LEFT);
        stepper.setMaxWidth(560);

        for (int i = 0; i < steps.length; i++) {
            boolean done    = i < current;
            boolean active  = i == current;
            String numColor = done ? "#10B981" : active ? "#3B82F6" : "#334155";
            String txtColor = active ? "#F1F5F9" : done ? "#10B981" : "#475569";

            VBox step = new VBox(4);
            step.setAlignment(Pos.CENTER);

            StackPane circle = new StackPane();
            Circle bg = new Circle(14, Color.web(numColor + (active ? "" : "22")));
            if (active) {
                bg.setStroke(Color.web("#3B82F6")); bg.setStrokeWidth(2);
            }
            Text num = new Text(done ? "✓" : String.valueOf(i + 1));
            num.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 11));
            num.setFill(Color.web(done ? "#10B981" : active ? "white" : "#475569"));
            circle.getChildren().addAll(bg, num);

            Label lbl = new Label(steps[i]);
            lbl.setStyle("-fx-text-fill: " + txtColor +
                "; -fx-font-size: 10px; -fx-font-weight: " +
                (active ? "bold" : "normal") + ";");
            step.getChildren().addAll(circle, lbl);
            HBox.setHgrow(step, Priority.ALWAYS);
            stepper.getChildren().add(step);

            if (i < steps.length - 1) {
                Region line = new Region();
                line.setPrefHeight(2);
                line.setPrefWidth(40);
                line.setStyle("-fx-background-color: " +
                    (i < current ? "#10B981" : "#1E293B") + ";");
                line.setTranslateY(-10);
                stepper.getChildren().add(line);
            }
        }
        return stepper;
    }

    private VBox statCard(String icon, String value,
            String label, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setPrefWidth(180);
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );
        Text iconTxt = new Text(icon);
        iconTxt.setFont(Font.font(22));
        Text valueTxt = new Text(value);
        valueTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 30));
        valueTxt.setFill(Color.web(color));
        Text labelTxt = new Text(label);
        labelTxt.setFont(Font.font(11));
        labelTxt.setFill(Color.web("#64748B"));
        card.getChildren().addAll(iconTxt, valueTxt, labelTxt);
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: " + color + ";" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        ));
        return card;
    }

    private <T> TableColumn<T, String> col(String name, double width,
            java.util.function.Function<T, String> extractor) {
        TableColumn<T, String> col = new TableColumn<>(name);
        col.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                extractor.apply(d.getValue())));
        col.setPrefWidth(width);
        col.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 12px; -fx-padding: 10px 12px;");
            }
        });
        return col;
    }

    private void styleInputField(TextField f) {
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

    private void styleTextArea(TextArea area) {
        area.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px;"
        );
        area.focusedProperty().addListener((obs, o, f) ->
            area.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-border-color: " + (f ? "#3B82F6" : "#1E293B") + ";" +
                "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
                "-fx-text-fill: #E2E8F0; -fx-padding: 10px;"
            )
        );
    }

    private Button gradientBtn(String text, String c1, String c2) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + c1 + ", " + c2 + ");" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 10px; -fx-padding: 12px 24px; -fx-cursor: hand;"
        );
        return btn;
    }
}
