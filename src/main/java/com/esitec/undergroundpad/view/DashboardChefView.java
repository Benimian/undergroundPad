package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.controller.ChefController;
import com.esitec.undergroundpad.dao.*;
import com.esitec.undergroundpad.model.*;
import com.esitec.undergroundpad.service.AuthService;
import com.esitec.undergroundpad.service.NotificationService;
import com.esitec.undergroundpad.util.ChartService;
import com.esitec.undergroundpad.util.ChartComponents;
import com.esitec.undergroundpad.service.PresentationModeService;
import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import com.esitec.undergroundpad.util.StatusBar;
import com.esitec.undergroundpad.util.RippleEffect;
import com.esitec.undergroundpad.util.EmptyState;
import com.esitec.undergroundpad.util.ConfirmDialog;
import com.esitec.undergroundpad.util.SkeletonLoader;
import com.esitec.undergroundpad.util.StageManager;
import javafx.util.Duration;
import java.io.File;
import java.util.List;

public class DashboardChefView {

    private Utilisateur user;
    private ChefController controller;
    private BorderPane mainLayout;
    private StackPane contentArea;
    private Button[] menuBtns;
    private StackPane presentationOverlay;
    private Label badgeLabel;

    public DashboardChefView(Utilisateur user) {
        this.user = user;
        this.controller = new ChefController();
    }

    public Scene createScene() {
        mainLayout = new BorderPane();
        mainLayout.setMaxWidth(Double.MAX_VALUE);
        mainLayout.setMaxHeight(Double.MAX_VALUE);
        mainLayout.setStyle("-fx-background-color: #0A0E1A;");
        mainLayout.setLeft(createSidebar());
        contentArea = new StackPane();
        contentArea.setAlignment(javafx.geometry.Pos.TOP_LEFT);
        contentArea.setStyle("-fx-background-color: #0A0E1A;");
        HBox.setHgrow(contentArea, javafx.scene.layout.Priority.ALWAYS);
        mainLayout.setCenter(contentArea);
        StatusBar statusBar = new StatusBar();
        mainLayout.setBottom(statusBar.build());

        // Démarrer notifications
        NotificationService.getInstance().start(user.getId(), user.getRole().name());
        NotificationService.getInstance().badgeCountProperty().addListener(
            (obs, old, val) -> updateBadge(val.intValue()));

        showHome();

        Scene scene = new Scene(mainLayout, 1100, 700);
        try {
            scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm());
        } catch (Exception ignored) {}
        this.presentationOverlay = contentArea;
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

        // ── LOGO
        HBox logoBox = new HBox(10);
        logoBox.setPadding(new Insets(24, 20, 20, 20));
        logoBox.setAlignment(Pos.CENTER_LEFT);
        StackPane logoIcon = new StackPane();
        Rectangle r = new Rectangle(28, 34);
        r.setFill(Color.web("#1E293B"));
        r.setArcWidth(6); r.setArcHeight(6);
        r.setStroke(Color.web("#3B82F6")); r.setStrokeWidth(2);
        Rectangle spine = new Rectangle(6, 34);
        spine.setFill(Color.web("#3B82F6"));
        spine.setArcWidth(3); spine.setArcHeight(3);
        StackPane.setAlignment(spine, Pos.CENTER_LEFT);
        logoIcon.getChildren().addAll(r, spine);
        DropShadow glow = new DropShadow(10, Color.web("#3B82F6", 0.8));
        logoIcon.setEffect(glow);
        Text logoTxt = new Text("undergroundPad");
        logoTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 17));
        logoTxt.setFill(Color.WHITE);
        logoTxt.getStyleClass().add("sidebar-title");

logoBox.getChildren().addAll(logoIcon, logoTxt);

        // ── AVATAR + USER INFO
        VBox userBox = new VBox(8);
        userBox.setPadding(new Insets(4, 16, 16, 16));
        userBox.setAlignment(Pos.CENTER);
        userBox.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 12px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 12px;" +
            "-fx-border-width: 1px;"
        );
        userBox.setMaxWidth(218);

        // Photo de profil cliquable
        StackPane avatarPane = createAvatarPane(52);
        avatarPane.setOnMouseClicked(e -> choisirPhoto());
        Tooltip.install(avatarPane, new Tooltip("Cliquer pour changer la photo"));

        Label userName = new Label(user.getNomComplet());
        userName.getStyleClass().add("sidebar-user-name");
        userName.setStyle(
            "-fx-text-fill: #FFFFFF; -fx-font-weight: bold;" +
            "-fx-font-size: 14px; -fx-effect: null;");
        Label userRole = new Label("Chef de Département");
        userRole.getStyleClass().add("sidebar-user-role");
        userRole.setStyle(
            "-fx-background-color: rgba(59,130,246,0.2);" +
            "-fx-text-fill: #60A5FA; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-background-radius: 20px; -fx-padding: 3px 12px;"
        );
        userBox.getChildren().addAll(avatarPane, userName, userRole);
        VBox.setMargin(userBox, new Insets(0, 16, 12, 16));

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1E293B;");
        VBox.setMargin(sep, new Insets(0, 0, 8, 0));

        // ── MENU
        String[][] items = {
            {"🏠", "Tableau de bord", ""},
            {"👥", "Utilisateurs", "badge"},
            {"📚", "Cours & Assignations", ""},
            {"🏫", "Classes", ""},
            {"📊", "Statistiques", ""},
            {"📄", "Fiche de suivi", ""},
            {"🎯", "Progression", ""},
            {"🔐", "Logs d\'audit", ""},
            {"📅", "Calendrier", ""},
            {"📧", "Envoyer un email", ""},
            {"🎬", "Mode Présentation", ""},
            {"ℹ️", "À propos", ""}
        };

        menuBtns = new Button[items.length];
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            HBox btnContent = new HBox(10);
            btnContent.setAlignment(Pos.CENTER_LEFT);
            Text icon = new Text(items[i][0]);
            icon.setFont(Font.font(14));
            Label lbl = new Label(items[i][1]);
            lbl.setStyle(
                "-fx-text-fill: #CBD5E1; -fx-font-size: 13px; -fx-font-weight: normal;");
            btnContent.getChildren().addAll(icon, lbl);

            // Badge notification
            if (items[i][2].equals("badge")) {
                StackPane badgePane = new StackPane();
                badgeLabel = new Label("0");
                badgeLabel.setStyle(
                    "-fx-background-color: #EF4444;" +
                    "-fx-text-fill: white; -fx-font-size: 9px;" +
                    "-fx-font-weight: bold; -fx-background-radius: 10px;" +
                    "-fx-padding: 1px 5px; -fx-min-width: 16px;"
                );
                badgeLabel.setVisible(false);
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                btnContent.getChildren().addAll(spacer, badgeLabel);
            }

            Button btn = new Button();
            btn.setGraphic(btnContent);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            styleMenuBtn(btn, false);
            btn.setOnAction(e -> {
                for (Button b : menuBtns) styleMenuBtn(b, false);
                styleMenuBtn(btn, true);
                if (idx == 1 && badgeLabel != null) {
                    badgeLabel.setVisible(false);
                    NotificationService.getInstance().resetBadge();
                }
                handleMenu(idx);
            });
            menuBtns[i] = btn;

            // Hover animation
            btn.setOnMouseEntered(e -> {
                if (!btn.getStyle().contains("#3B82F6")) {
                    ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
                    st.setToX(1.02); st.setToY(1.02); st.play();
                }
            });
            btn.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(100), btn);
                st.setToX(1.0); st.setToY(1.0); st.play();
            });
            sidebar.getChildren().add(btn);
        }
        styleMenuBtn(menuBtns[0], true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // ── LOGOUT
        Button logoutBtn = new Button("🚪  Déconnexion");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setStyle(
            "-fx-background-color: rgba(239,68,68,0.1);" +
            "-fx-text-fill: #EF4444; -fx-font-size: 13px;" +
            "-fx-padding: 12px 20px; -fx-cursor: hand;" +
            "-fx-border-color: transparent; -fx-background-radius: 0;"
        );
        logoutBtn.setOnAction(e -> {
            NotificationService.getInstance().stop();
            AuthService.getInstance().deconnecter();
            Stage stage = (Stage) mainLayout.getScene().getWindow();
            FadeTransition ft = new FadeTransition(Duration.millis(300), mainLayout);
            ft.setToValue(0);
            ft.setOnFinished(ev -> stage.setScene(new LoginView().createScene()));
            ft.play();
        });
        VBox.setMargin(logoutBtn, new Insets(0, 0, 8, 0));

        sidebar.getChildren().addAll(logoBox, userBox, sep, spacer, logoutBtn);
        return sidebar;
    }

    private StackPane createAvatarPane(double size) {
        StackPane pane = new StackPane();
        pane.setPrefSize(size, size);
        Circle clip = new Circle(size / 2, size / 2, size / 2);

        if (user.getPhotoPath() != null && !user.getPhotoPath().isEmpty()) {
            try {
                Image img = new Image("file:" + user.getPhotoPath(),
                    size, size, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(size); iv.setFitHeight(size);
                iv.setClip(new Circle(size / 2, size / 2, size / 2));
                pane.getChildren().add(iv);
            } catch (Exception e) { addDefaultAvatar(pane, size); }
        } else {
            addDefaultAvatar(pane, size);
        }

        Circle border = new Circle(size / 2);
        border.setFill(Color.TRANSPARENT);
        border.setStroke(Color.web("#3B82F6")); border.setStrokeWidth(2);
        pane.getChildren().add(border);
        pane.setStyle("-fx-cursor: hand;");
        return pane;
    }

    private void addDefaultAvatar(StackPane pane, double size) {
        Circle bg = new Circle(size / 2, Color.web("#1E293B"));
        Text initials = new Text(
            String.valueOf(user.getPrenom().charAt(0)) +
            String.valueOf(user.getNom().charAt(0)));
        initials.setFont(Font.font("SF Pro Display", FontWeight.BOLD, size * 0.35));
        initials.setFill(Color.web("#3B82F6"));
        pane.getChildren().addAll(bg, initials);
    }

    private void choisirPhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une photo de profil");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fc.showOpenDialog(mainLayout.getScene().getWindow());
        if (file != null) {
            boolean ok = controller.updatePhoto(user.getId(), file.getAbsolutePath());
            if (ok) {
                user.setPhotoPath(file.getAbsolutePath());
                // Refresh sidebar
                mainLayout.setLeft(createSidebar());
                showNotification("✅ Photo mise à jour !", "#10B981");
            }
        }
    }

    private void updateBadge(int count) {
        if (badgeLabel != null) {
            badgeLabel.setText(String.valueOf(count));
            badgeLabel.setVisible(count > 0);
            if (count > 0) {
                ScaleTransition pulse = new ScaleTransition(
                    Duration.millis(300), badgeLabel);
                pulse.setFromX(0.5); pulse.setToX(1.0);
                pulse.setFromY(0.5); pulse.setToY(1.0);
                pulse.play();
            }
        }
    }

    private void showNotification(String message, String color) {
        Label notif = new Label(message);
        notif.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px;"
        );
        DropShadow shadow = new DropShadow(15, Color.web(color, 0.5));
        notif.setEffect(shadow);
        StackPane.setAlignment(notif, Pos.TOP_CENTER);
        StackPane.setMargin(notif, new Insets(20, 0, 0, 0));
        contentArea.getChildren().add(notif);
        FadeTransition ft = new FadeTransition(Duration.millis(2500), notif);
        ft.setFromValue(1); ft.setToValue(0);
        ft.setDelay(Duration.millis(1500));
        ft.setOnFinished(e -> contentArea.getChildren().remove(notif));
        ft.play();
    }

    private void styleMenuBtn(Button btn, boolean active) {
        if (active) {
            btn.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(59,130,246,0.18), transparent);" +
                "-fx-text-fill: #60A5FA; -fx-font-size: 13px;" +
                "-fx-padding: 11px 20px; -fx-cursor: hand;" +
                "-fx-border-color: #3B82F6 transparent transparent transparent;" +
                "-fx-border-width: 0 0 0 3px; -fx-font-weight: bold;" +
                "-fx-background-radius: 0;"
            );
        } else {
            btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #94A3B8;" +
                "-fx-font-size: 13px; -fx-padding: 11px 20px;" +
                "-fx-cursor: hand; -fx-background-radius: 0;"
            );
        }
    }

    private void handleMenu(int idx) {
        FadeTransition ft = new FadeTransition(Duration.millis(200), contentArea);
        ft.setFromValue(1); ft.setToValue(0);
        ft.setOnFinished(e -> {
            switch (idx) {
                case 0 -> showHome();
                case 1 -> showUtilisateurs();
                case 2 -> showCours();
                case 3 -> showClasses();
                case 4 -> showStats();
                case 5 -> showFicheSuivi();
                case 6 -> showProgression();
                case 7 -> showAudit();
                case 8 -> showCalendrier();
                case 9 -> showEmailComposer();
                case 10 -> startPresentationMode();
                case 11 -> showAbout();
            }
            FadeTransition fi = new FadeTransition(Duration.millis(200), contentArea);
            fi.setFromValue(0); fi.setToValue(1); fi.play();
        });
        ft.play();
    }

    private ScrollPane wrapScroll(javafx.scene.Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        sp.setFitToWidth(true);
        sp.setFitToHeight(false);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(sp, javafx.geometry.Pos.TOP_LEFT);
        return sp;
    }

    private void showHome() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Text title = new Text("Tableau de bord");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 28));
        title.setFill(Color.web("#F1F5F9"));
        Text subtitle = new Text("Bienvenue, " + user.getNomComplet() + " 👋");
        subtitle.setFont(Font.font(14));
        subtitle.setFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);
        header.getChildren().add(titleBox);

        // Stat cards animées
        HBox statsRow = new HBox(16);
        int[] vals = {
            controller.countEnseignants(),
            controller.countSeances(),
            controller.countCours(),
            controller.countClasses()
        };
        String[] labels = {"Enseignants", "Séances", "Cours", "Classes"};
        String[] icons  = {"👨‍🏫", "📖", "📚", "🏫"};
        String[] colors = {"#3B82F6", "#10B981", "#8B5CF6", "#F59E0B"};

        for (int i = 0; i < 4; i++) {
            VBox card = createAnimatedStatCard(icons[i],
                String.valueOf(vals[i]), labels[i], colors[i]);
            statsRow.getChildren().add(card);
        }

        // Alerte comptes en attente
        int nbAttente = controller.countComptesEnAttente();
        if (nbAttente > 0) {
            HBox alert = new HBox(12);
            alert.setAlignment(Pos.CENTER_LEFT);
            alert.setPadding(new Insets(14, 20, 14, 20));
            alert.setStyle(
                "-fx-background-color: rgba(234,179,8,0.08);" +
                "-fx-border-color: rgba(234,179,8,0.25);" +
                "-fx-border-radius: 10px; -fx-background-radius: 10px;"
            );
            Text alertIcon = new Text("⚠️");
            alertIcon.setFont(Font.font(18));
            Label alertTxt = new Label(nbAttente +
                " compte(s) en attente de validation");
            alertTxt.setStyle(
                "-fx-text-fill: #EAB308; -fx-font-size: 13px; -fx-font-weight: bold;");
            Button goBtn = new Button("Voir →");
            goBtn.setStyle(
                "-fx-background-color: rgba(234,179,8,0.2); -fx-text-fill: #EAB308;" +
                "-fx-background-radius: 6px; -fx-cursor: hand; -fx-font-size: 12px;");
            goBtn.setOnAction(e -> {
                for (Button b : menuBtns) styleMenuBtn(b, false);
                styleMenuBtn(menuBtns[1], true);
                handleMenu(1);
            });
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
            alert.getChildren().addAll(alertIcon, alertTxt, sp, goBtn);
            content.getChildren().addAll(header, statsRow, alert);
        } else {
            content.getChildren().addAll(header, statsRow);
        }

        // Graphiques
        Label chartTitle = new Label("Aperçu global");
        chartTitle.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 16px; -fx-font-weight: bold;");

        HBox chartsRow = new HBox(16);
        chartsRow.getChildren().addAll(
            wrapChart(ChartService.createPieChart(340, 240), "Statuts des séances"),
            wrapChart(ChartService.createLineChart(380, 240), "Évolution hebdomadaire")
        );

        VBox barChartBox = wrapChart(
            ChartService.createBarChart(740, 220), "Progression par matière");

        content.getChildren().addAll(chartTitle, chartsRow, barChartBox);
        contentArea.getChildren().setAll(wrapScroll(content));
    }

    private VBox createAnimatedStatCard(String icon, String value,
            String label, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setPrefWidth(200);
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px;" +
            "-fx-border-width: 1px;" +
            "-fx-cursor: hand;"
        );

        // Icône avec fond coloré
        StackPane iconPane = new StackPane();
        Circle iconBg = new Circle(20, Color.web(color, 0.15));
        Text iconTxt = new Text(icon);
        iconTxt.setFont(Font.font(18));
        iconPane.getChildren().addAll(iconBg, iconTxt);
        iconPane.setMaxWidth(40); iconPane.setMaxHeight(40);

        Text valueTxt = new Text(value);
        valueTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 34));
        valueTxt.setFill(Color.web(color));

        // Animation compteur
        animateCounter(valueTxt, 0, Integer.parseInt(value), color);

        Text labelTxt = new Text(label);
        labelTxt.setFont(Font.font(12));
        labelTxt.setFill(Color.web("#64748B"));

        card.getChildren().addAll(iconPane, valueTxt, labelTxt);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
            "-fx-background-color: #1A2235;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: " + color + ";" +
            "-fx-border-radius: 14px;" +
            "-fx-border-width: 1px;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, " + color + "44, 15, 0, 0, 4);"
        ));
        card.setOnMouseExited(e -> card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px;" +
            "-fx-border-width: 1px; -fx-cursor: hand;"
        ));
        return card;
    }

    private void animateCounter(Text text, int from, int to, String color) {
        Timeline tl = new Timeline();
        tl.getKeyFrames().add(new KeyFrame(Duration.millis(800),
            e -> text.setText(String.valueOf(to))));
        int steps = Math.max(1, to);
        for (int i = 0; i <= steps; i++) {
            final int val = (int)(from + (to - from) * ((double)i / steps));
            tl.getKeyFrames().add(new KeyFrame(
                Duration.millis(800.0 * i / steps),
                e -> {
                    text.setText(String.valueOf(val));
                    text.setFill(Color.web(color));
                }
            ));
        }
        tl.play();
    }

    private VBox wrapChart(javafx.scene.Node chart, String title) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(16));
        box.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px;" +
            "-fx-border-width: 1px;"
        );
        Label lbl = new Label(title);
        lbl.setStyle(
            "-fx-text-fill: #94A3B8; -fx-font-size: 12px; -fx-font-weight: bold;");
        box.getChildren().addAll(lbl, chart);
        return box;
    }

    private void showUtilisateurs() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        Text title = new Text("Gestion des utilisateurs");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        TabPane tabs = new TabPane();
        tabs.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-tab-min-height: 38px;"
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        Tab t1 = new Tab("⏳  En attente de validation");
        t1.setContent(buildUsersTable(false));

        Tab t2 = new Tab("👥  Tous les utilisateurs");
        t2.setContent(buildUsersTable(true));

        tabs.getTabs().addAll(t1, t2);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        content.getChildren().addAll(title, tabs);
        contentArea.getChildren().setAll(content);
    }

    private VBox buildUsersTable(boolean tous) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(16, 0, 0, 0));

        TableView<Utilisateur> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 10px;" +
            "-fx-table-cell-border-color: #1E293B;"
        );
        table.setRowFactory(tv -> {
            TableRow<Utilisateur> row = new TableRow<>();
            row.setStyle("-fx-background-color: transparent;");
            row.setOnMouseEntered(e ->
                row.setStyle("-fx-background-color: #161B2C;"));
            row.setOnMouseExited(e ->
                row.setStyle("-fx-background-color: transparent;"));
            return row;
        });

        // Colonne avatar + nom
        TableColumn<Utilisateur, Utilisateur> colNom = new TableColumn<>("Utilisateur");
        colNom.setCellValueFactory(d ->
            new javafx.beans.property.SimpleObjectProperty<>(d.getValue()));
        colNom.setPrefWidth(220);
        colNom.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Utilisateur u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) { setGraphic(null); return; }
                HBox hb = new HBox(10);
                hb.setAlignment(Pos.CENTER_LEFT);
                // Mini avatar
                StackPane av = new StackPane();
                Circle bg = new Circle(18, Color.web("#1E293B"));
                bg.setStroke(Color.web("#3B82F6")); bg.setStrokeWidth(1.5);
                if (u.getPhotoPath() != null && !u.getPhotoPath().isEmpty()) {
                    try {
                        ImageView iv = new ImageView(
                            new Image("file:" + u.getPhotoPath(), 36, 36, true, true));
                        iv.setClip(new Circle(18, 18, 18));
                        av.getChildren().addAll(bg, iv);
                    } catch (Exception ex) {
                        Text ini = new Text(String.valueOf(
                            u.getPrenom().charAt(0)));
                        ini.setFill(Color.web("#3B82F6"));
                        ini.setFont(Font.font("Arial", FontWeight.BOLD, 13));
                        av.getChildren().addAll(bg, ini);
                    }
                } else {
                    Text ini = new Text(String.valueOf(u.getPrenom().charAt(0)));
                    ini.setFill(Color.web("#3B82F6"));
                    ini.setFont(Font.font("Arial", FontWeight.BOLD, 13));
                    av.getChildren().addAll(bg, ini);
                }
                VBox nameBox = new VBox(2);
                Label name = new Label(u.getNomComplet());
                name.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13px;");
                Label email = new Label(u.getEmail());
                email.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
                nameBox.getChildren().addAll(name, email);
                hb.getChildren().addAll(av, nameBox);
                setGraphic(hb);
            }
        });

        TableColumn<Utilisateur, String> colRole = new TableColumn<>("Rôle");
        colRole.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getRole().name()));
        colRole.setPrefWidth(130);
        colRole.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                String color = switch (item) {
                    case "CHEF"        -> "#8B5CF6";
                    case "ENSEIGNANT"  -> "#3B82F6";
                    case "RESPONSABLE" -> "#10B981";
                    default -> "#64748B";
                };
                Label badge = new Label(item);
                badge.setStyle(
                    "-fx-background-color: " + color + "22;" +
                    "-fx-text-fill: " + color + ";" +
                    "-fx-background-radius: 20px; -fx-padding: 3px 10px;" +
                    "-fx-font-size: 11px; -fx-font-weight: bold;");
                setGraphic(badge);
            }
        });

        TableColumn<Utilisateur, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().isValide() ? "VALIDÉ" : "EN ATTENTE"));
        colStatut.setPrefWidth(120);
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label badge = new Label(item);
                String style = item.equals("VALIDÉ")
                    ? "-fx-background-color: rgba(16,185,129,0.15); -fx-text-fill: #10B981;"
                    : "-fx-background-color: rgba(234,179,8,0.15); -fx-text-fill: #EAB308;";
                badge.setStyle(style +
                    "-fx-background-radius: 20px; -fx-padding: 3px 10px;" +
                    "-fx-font-size: 11px; -fx-font-weight: bold;");
                setGraphic(badge);
            }
        });

        TableColumn<Utilisateur, Void> colAction = new TableColumn<>("Actions");
        colAction.setPrefWidth(180);
        colAction.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Utilisateur u = getTableView().getItems().get(getIndex());
                HBox hb = new HBox(8);
                if (!u.isValide()) {
                    Button valBtn = styledBtn("✅ Valider", "#059669");
                    valBtn.setOnAction(e -> {
                        controller.validerCompte(u.getId());
                        com.esitec.undergroundpad.service.EmailService
                            .sendCompteValide(u.getEmail(), u.getPrenom());
                        showNotification(
                            "✅ Compte validé — email envoyé !", "#10B981");
                        showUtilisateurs();
                    });
                    hb.getChildren().add(valBtn);
                }
                Button supBtn = styledBtn("🗑 Suppr.", "#DC2626");
                supBtn.setOnAction(e -> {
                    Stage currentStage = (Stage) mainLayout.getScene().getWindow();
                    ConfirmDialog.confirm(
                        currentStage,
                        "Supprimer l'utilisateur",
                        "Voulez-vous vraiment supprimer " +
                            u.getNomComplet() + " ? Cette action est irreversible.",
                        "🗑  Supprimer",
                        ConfirmDialog.DialogType.DANGER,
                        () -> {
                            boolean ok = controller.supprimerUtilisateur(u.getId());
                            if (ok) {
                                com.esitec.undergroundpad.service.AuditService
                                    .getInstance().log(
                                        com.esitec.undergroundpad.service.AuthService
                                            .getUtilisateurConnecte(),
                                        com.esitec.undergroundpad.service.AuditService
                                            .SUPPRESSION,
                                        "Utilisateur supprimé : " + u.getEmail()
                                    );
                                showNotification(
                                    "🗑  Utilisateur supprimé", "#EF4444");
                                showUtilisateurs();
                            } else {
                                showNotification(
                                    "❌ Erreur lors de la suppression", "#EF4444");
                            }
                        }
                    );
                });
                hb.getChildren().add(supBtn);
                setGraphic(hb);
            }
        });

        table.getColumns().addAll(colNom, colRole, colStatut, colAction);
        var users = tous
            ? controller.getTousUtilisateurs()
            : controller.getComptesEnAttente();
        table.getItems().addAll(users);
        table.setFixedCellSize(54);
        int rowCount = Math.max(table.getItems().size() + 1, 6);
        table.setPrefHeight(54 * rowCount);
        VBox.setVgrow(table, Priority.ALWAYS);

        if (users.isEmpty()) {
            box.getChildren().add(
                EmptyState.create(EmptyState.Type.NO_USERS, null, null));
        } else {
            box.getChildren().add(table);
        }
        return box;
    }

    private Button styledBtn(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + color + "22;" +
            "-fx-text-fill: " + color + "; -fx-font-size: 11px;" +
            "-fx-background-radius: 6px; -fx-cursor: hand;" +
            "-fx-padding: 5px 10px; -fx-font-weight: bold;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white; -fx-font-size: 11px;" +
            "-fx-background-radius: 6px; -fx-cursor: hand;" +
            "-fx-padding: 5px 10px; -fx-font-weight: bold;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: " + color + "22;" +
            "-fx-text-fill: " + color + "; -fx-font-size: 11px;" +
            "-fx-background-radius: 6px; -fx-cursor: hand;" +
            "-fx-padding: 5px 10px; -fx-font-weight: bold;"
        ));
        return btn;
    }

    private void showCours() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        Text title = new Text("Cours & Assignations");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        VBox formCard = new VBox(14);
        formCard.setPadding(new Insets(20));
        formCard.setMaxWidth(520);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        Label ft = new Label("➕  Assigner un cours");
        ft.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 15px; -fx-font-weight: bold;");

        TextField matiereField = styledField("Matière (ex: Mathématiques)");
        ComboBox<String> ensCombo = styledCombo("Choisir un enseignant");
        controller.getEnseignants().forEach(e ->
            ensCombo.getItems().add(e.getId() + " — " + e.getNomComplet()));
        ComboBox<String> clsCombo = styledCombo("Choisir une classe");
        controller.getClasses().forEach(c ->
            clsCombo.getItems().add(c.getId() + " — " + c.getNom()));
        TextField volField = styledField("Volume horaire total (heures)");

        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-font-size: 12px;");
        msgLbl.setWrapText(true);

        Button assignBtn = gradientBtn("Assigner le cours", "#2563EB", "#4F46E5");
        assignBtn.setOnAction(e -> {
            String mat = matiereField.getText().trim();
            if (mat.isEmpty() || ensCombo.getValue() == null
                    || clsCombo.getValue() == null) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Veuillez remplir tous les champs.");
                return;
            }
            int ensId = Integer.parseInt(
                ensCombo.getValue().split(" — ")[0]);
            int clsId = Integer.parseInt(
                clsCombo.getValue().split(" — ")[0]);
            int vol = volField.getText().isEmpty()
                ? 0 : Integer.parseInt(volField.getText().trim());
            boolean ok = controller.assignerCours(mat, ensId, clsId, vol);
            if (ok) {
                msgLbl.setStyle("-fx-text-fill: #10B981;");
                msgLbl.setText("✅ Cours assigné !");
                matiereField.clear(); volField.clear();
                showNotification("✅ Cours assigné avec succès !", "#10B981");
            } else {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Erreur lors de l'assignation.");
            }
        });

        formCard.getChildren().addAll(ft, matiereField, ensCombo,
            clsCombo, volField, msgLbl, assignBtn);

        // Table cours
        TableView<Cours> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 10px;");
        table.setRowFactory(tv -> {
            TableRow<Cours> row = new TableRow<>();
            row.setOnMouseEntered(e ->
                row.setStyle("-fx-background-color: #161B2C;"));
            row.setOnMouseExited(e ->
                row.setStyle("-fx-background-color: transparent;"));
            return row;
        });

        TableColumn<Cours, String> c1 = new TableColumn<>("Matière");
        c1.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getMatiere()));
        c1.setPrefWidth(200);
        TableColumn<Cours, String> c2 = new TableColumn<>("Enseignant");
        c2.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getNomEnseignant()));
        c2.setPrefWidth(180);
        TableColumn<Cours, String> c3 = new TableColumn<>("Classe");
        c3.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getNomClasse()));
        c3.setPrefWidth(150);
        TableColumn<Cours, String> c4 = new TableColumn<>("Volume (h)");
        c4.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getVolumeHoraireTotal() + "h"));
        c4.setPrefWidth(100);

        table.getColumns().addAll(c1, c2, c3, c4);
        table.getItems().addAll(controller.getTousCours());
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(title, formCard, table);
        contentArea.getChildren().setAll(wrapScroll(content));
    }

    private void showClasses() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        Text title = new Text("Gestion des classes");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        VBox formCard = new VBox(14);
        formCard.setPadding(new Insets(20));
        formCard.setMaxWidth(420);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        Label ft = new Label("🏫  Ajouter une classe");
        ft.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 15px; -fx-font-weight: bold;");

        TextField nomField = styledField("Nom (ex: L1 INFO)");
        ComboBox<String> respCombo = styledCombo("Responsable de classe");
        controller.getResponsables().forEach(r ->
            respCombo.getItems().add(r.getId() + " — " + r.getNomComplet()));

        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-font-size: 12px;");

        Button addBtn = gradientBtn("Ajouter la classe", "#2563EB", "#4F46E5");
        addBtn.setOnAction(e -> {
            String nom = nomField.getText().trim();
            if (nom.isEmpty() || respCombo.getValue() == null) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Champs requis manquants.");
                return;
            }
            int respId = Integer.parseInt(respCombo.getValue().split(" — ")[0]);
            boolean ok = controller.ajouterClasse(nom, respId);
            if (ok) {
                msgLbl.setStyle("-fx-text-fill: #10B981;");
                msgLbl.setText("✅ Classe ajoutée !");
                nomField.clear();
                showNotification("✅ Classe ajoutée !", "#10B981");
            } else {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Erreur lors de l'ajout.");
            }
        });

        formCard.getChildren().addAll(ft, nomField, respCombo, msgLbl, addBtn);
        content.getChildren().addAll(title, formCard);
        contentArea.getChildren().setAll(wrapScroll(content));
    }

    private void showStats() {
        StatistiquesView sv = new StatistiquesView();
        contentArea.getChildren().setAll(sv.build());
    }

    private void showFicheSuivi() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        Text title = new Text("Générer une fiche de suivi");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));

        VBox formCard = new VBox(16);
        formCard.setPadding(new Insets(24));
        formCard.setMaxWidth(420);
        formCard.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );

        Label ft = new Label("📄  Exporter en PDF");
        ft.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 15px; -fx-font-weight: bold;");

        ComboBox<String> ensCombo = styledCombo("Choisir un enseignant");
        controller.getEnseignants().forEach(e ->
            ensCombo.getItems().add(e.getId() + " — " + e.getNomComplet()));

        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-font-size: 12px;");
        msgLbl.setWrapText(true);

        Button genBtn = gradientBtn("📄  Générer le PDF", "#2563EB", "#4F46E5");
        genBtn.setOnAction(e -> {
            if (ensCombo.getValue() == null) {
                msgLbl.setStyle("-fx-text-fill: #EF4444;");
                msgLbl.setText("Choisissez un enseignant.");
                return;
            }
            int ensId = Integer.parseInt(ensCombo.getValue().split(" — ")[0]);
            genBtn.setText("⏳  Génération...");
            genBtn.setDisable(true);
            new Thread(() -> {
                String path = controller.genererFicheSuivi(ensId);
                javafx.application.Platform.runLater(() -> {
                    genBtn.setText("📄  Générer le PDF");
                    genBtn.setDisable(false);
                    if (path != null) {
                        msgLbl.setStyle("-fx-text-fill: #10B981;");
                        msgLbl.setText("✅ PDF sauvegardé sur le Bureau !");
                        showNotification("📄 PDF généré sur le Bureau !", "#3B82F6");
                    } else {
                        msgLbl.setStyle("-fx-text-fill: #EF4444;");
                        msgLbl.setText("Erreur lors de la génération.");
                    }
                });
            }).start();
        });

        formCard.getChildren().addAll(ft, ensCombo, msgLbl, genBtn);
        content.getChildren().addAll(title, formCard);
        contentArea.getChildren().setAll(content);
    }

    // ── Helpers UI
    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px 14px; -fx-font-size: 13px; -fx-pref-height: 42px;"
        );
        tf.focusedProperty().addListener((obs, o, focused) -> tf.setStyle(
            "-fx-background-color: #161B2C;" +
            "-fx-border-color: " + (focused ? "#3B82F6" : "#1E293B") + ";" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px 14px; -fx-font-size: 13px; -fx-pref-height: 42px;"
        ));
        return tf;
    }

    private ComboBox<String> styledCombo(String prompt) {
        ComboBox<String> cb = new ComboBox<>();
        cb.setPromptText(prompt);
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-pref-height: 42px;"
        );
        return cb;
    }

    private Button gradientBtn(String text, String c1, String c2) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + c1 + ", " + c2 + ");" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px; -fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + c2 + ", " + c1 + ");" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px; -fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, " + c1 + "88, 15, 0, 0, 4);"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: linear-gradient(to right, " + c1 + ", " + c2 + ");" +
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-background-radius: 8px; -fx-padding: 12px 24px; -fx-cursor: hand;"
        ));
        return btn;
    }

    private void showProgression() {
        ProgressionView pv = new ProgressionView();
        contentArea.getChildren().setAll(wrapScroll(pv.build()));
    }

    private void showAudit() {
        AuditView av = new AuditView();
        contentArea.getChildren().setAll(wrapScroll(av.build()));
    }

    private void showCalendrier() {
        CalendrierView cv = new CalendrierView(0);
        VBox calView = cv.build();
        calView.setPrefWidth(Double.MAX_VALUE);
        contentArea.getChildren().setAll(wrapScroll(calView));
    }

    private void showEmailComposer() {
        EmailComposerView ecv = new EmailComposerView();
        contentArea.getChildren().setAll(wrapScroll(ecv.build()));
    }

    private void startPresentationMode() {
        if (PresentationModeService.getInstance().isRunning()) {
            ConfirmDialog.toast(contentArea,
                "⚠️  Mode présentation déjà en cours", "#EAB308", 2000);
            return;
        }
        PresentationModeService.getInstance().start(contentArea, idx -> {
            for (Button b : menuBtns) styleMenuBtn(b, false);
            if (idx >= 0 && idx < menuBtns.length) {
                styleMenuBtn(menuBtns[idx], true);
            }
            handleMenu(idx);
        });
    }

    private void showAbout() {
        AboutView av = new AboutView();
        contentArea.getChildren().setAll(wrapScroll(av.build()));
    }
}