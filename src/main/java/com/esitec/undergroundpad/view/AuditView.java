package com.esitec.undergroundpad.view;

import com.esitec.undergroundpad.dao.AuditDAO;
import com.esitec.undergroundpad.model.AuditLog;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AuditView {

    private AuditDAO dao = new AuditDAO();

    public VBox build() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #0A0E1A;");

        // Header
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Text title = new Text("🔐  Logs d'audit");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        title.setFill(Color.web("#F1F5F9"));
        Text subtitle = new Text("Traçabilité de toutes les actions");
        subtitle.setFont(Font.font(13));
        subtitle.setFill(Color.web("#64748B"));
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Stats rapides
        HBox statsRow = new HBox(12);
        statsRow.setAlignment(Pos.CENTER_RIGHT);

        String[] actions = {"CONNEXION", "AJOUT_SEANCE", "VALIDATION", "REJET"};
        String[] colors  = {"#3B82F6", "#8B5CF6", "#10B981", "#EF4444"};
        String[] icons   = {"🔑", "📝", "✅", "❌"};

        for (int i = 0; i < actions.length; i++) {
            int count = dao.countByAction(actions[i]);
            VBox stat = new VBox(2);
            stat.setAlignment(Pos.CENTER);
            stat.setPadding(new Insets(8, 14, 8, 14));
            stat.setStyle(
                "-fx-background-color: " + colors[i] + "15;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: " + colors[i] + "33;" +
                "-fx-border-radius: 10px; -fx-border-width: 1px;"
            );
            Label countLbl = new Label(String.valueOf(count));
            countLbl.setStyle(
                "-fx-text-fill: " + colors[i] + ";" +
                "-fx-font-size: 16px; -fx-font-weight: bold;");
            Label nameLbl = new Label(icons[i] + " " + actions[i]);
            nameLbl.setStyle(
                "-fx-text-fill: #64748B; -fx-font-size: 9px;");
            stat.getChildren().addAll(countLbl, nameLbl);
            statsRow.getChildren().add(stat);
        }

        header.getChildren().addAll(titleBox, spacer, statsRow);

        // Filtre
        HBox filterRow = new HBox(12);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll(
            "Toutes les actions", "CONNEXION", "DECONNEXION",
            "AJOUT_SEANCE", "MODIF_SEANCE", "VALIDATION",
            "REJET", "VALIDATION_COMPTE", "SUPPRESSION",
            "ASSIGNATION_COURS", "GENERATION_PDF");
        filterCombo.setValue("Toutes les actions");
        filterCombo.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-pref-height: 38px;"
        );

        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Rechercher un utilisateur...");
        searchField.setPrefWidth(260);
        searchField.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 8px 14px; -fx-pref-height: 38px;"
        );
        filterRow.getChildren().addAll(filterCombo, searchField);

        // Liste des logs
        VBox logsList = new VBox(8);
        List<AuditLog> logs = dao.findAll();
        renderLogs(logsList, logs, "", "Toutes les actions");

        // Filtres dynamiques
        filterCombo.setOnAction(e -> {
            String action = filterCombo.getValue();
            String search = searchField.getText().trim();
            renderLogs(logsList,
                "Toutes les actions".equals(action)
                    ? dao.findAll() : dao.findByAction(action),
                search, action);
        });

        searchField.textProperty().addListener((obs, o, val) -> {
            String action = filterCombo.getValue();
            renderLogs(logsList,
                "Toutes les actions".equals(action)
                    ? dao.findAll() : dao.findByAction(action),
                val.trim(), action);
        });

        ScrollPane scrollLogs = new ScrollPane(logsList);
        scrollLogs.setStyle(
            "-fx-background: transparent; -fx-background-color: transparent;");
        scrollLogs.setFitToWidth(true);
        scrollLogs.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scrollLogs, Priority.ALWAYS);

        content.getChildren().addAll(header, filterRow, scrollLogs);
        return content;
    }

    private void renderLogs(VBox container, List<AuditLog> logs,
            String search, String actionFilter) {
        container.getChildren().clear();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        for (AuditLog log : logs) {
            if (!search.isEmpty() && !log.getUserNom().toLowerCase()
                    .contains(search.toLowerCase())) continue;

            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(12, 16, 12, 16));
            row.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: #1E293B;" +
                "-fx-border-radius: 10px; -fx-border-width: 1px;"
            );

            // Indicateur couleur action
            String color = getActionColor(log.getAction());
            Circle dot = new Circle(5, Color.web(color));

            // Avatar initiales
            StackPane av = new StackPane();
            Circle bg = new Circle(16, Color.web(color + "22"));
            bg.setStroke(Color.web(color + "55")); bg.setStrokeWidth(1);
            Label ini = new Label(log.getUserNom().isEmpty() ? "?" :
                String.valueOf(log.getUserNom().charAt(0)));
            ini.setStyle("-fx-text-fill: " + color + ";" +
                "-fx-font-size: 12px; -fx-font-weight: bold;");
            av.getChildren().addAll(bg, ini);

            // Infos
            VBox info = new VBox(3);
            HBox topRow = new HBox(8);
            topRow.setAlignment(Pos.CENTER_LEFT);
            Label userLbl = new Label(log.getUserNom());
            userLbl.setStyle(
                "-fx-text-fill: #E2E8F0; -fx-font-weight: bold; -fx-font-size: 13px;");

            Label actionBadge = new Label(
                getActionEmoji(log.getAction()) + "  " + log.getAction());
            actionBadge.setStyle(
                "-fx-background-color: " + color + "15;" +
                "-fx-text-fill: " + color + ";" +
                "-fx-background-radius: 20px; -fx-padding: 2px 8px;" +
                "-fx-font-size: 10px; -fx-font-weight: bold;"
            );
            topRow.getChildren().addAll(userLbl, actionBadge);

            Label detailsLbl = new Label(
                log.getDetails() != null ? log.getDetails() : "");
            detailsLbl.setStyle(
                "-fx-text-fill: #64748B; -fx-font-size: 12px;");
            detailsLbl.setWrapText(true);
            info.getChildren().addAll(topRow, detailsLbl);

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            // Timestamp
            Label timeLbl = new Label(log.getTimestamp().format(fmt));
            timeLbl.setStyle(
                "-fx-text-fill: #475569; -fx-font-size: 11px;");

            row.getChildren().addAll(dot, av, info, sp, timeLbl);

            // Hover
            row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color: #161B2C;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: " + color + "33;" +
                "-fx-border-radius: 10px; -fx-border-width: 1px;"
            ));
            row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color: #111827;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: #1E293B;" +
                "-fx-border-radius: 10px; -fx-border-width: 1px;"
            ));

            container.getChildren().add(row);
        }

        if (container.getChildren().isEmpty()) {
            Label empty = new Label("Aucun log trouvé");
            empty.setStyle(
                "-fx-text-fill: #475569; -fx-font-size: 14px; -fx-padding: 20px;");
            container.getChildren().add(empty);
        }
    }

    private String getActionColor(String action) {
        return switch (action) {
            case "CONNEXION", "DECONNEXION" -> "#3B82F6";
            case "AJOUT_SEANCE", "MODIF_SEANCE" -> "#8B5CF6";
            case "VALIDATION", "VALIDATION_COMPTE" -> "#10B981";
            case "REJET" -> "#EF4444";
            case "SUPPRESSION" -> "#F59E0B";
            case "ASSIGNATION_COURS" -> "#06B6D4";
            case "GENERATION_PDF" -> "#EC4899";
            default -> "#64748B";
        };
    }

    private String getActionEmoji(String action) {
        return switch (action) {
            case "CONNEXION"          -> "🔑";
            case "DECONNEXION"        -> "🚪";
            case "AJOUT_SEANCE"       -> "📝";
            case "MODIF_SEANCE"       -> "✏️";
            case "VALIDATION"         -> "✅";
            case "VALIDATION_COMPTE"  -> "👤";
            case "REJET"              -> "❌";
            case "SUPPRESSION"        -> "🗑";
            case "ASSIGNATION_COURS"  -> "📚";
            case "GENERATION_PDF"     -> "📄";
            default -> "⚙️";
        };
    }
}
