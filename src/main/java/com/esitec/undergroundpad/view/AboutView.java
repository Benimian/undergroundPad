package com.esitec.undergroundpad.view;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.util.Duration;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Page "À propos" — carte de visite technique du projet.
 */
public class AboutView {

    public VBox build() {
        VBox root = new VBox(28);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #0A0E1A;");
        root.setAlignment(Pos.TOP_CENTER);

        // ── Header avec logo
        VBox header = buildHeader();

        // ── Stats du projet
        HBox statsRow = buildStatsRow();

        // ── Stack technique
        VBox techStack = buildTechStack();

        // ── Architecture
        VBox architecture = buildArchitecture();

        // ── Footer
        VBox footer = buildFooter();

        root.getChildren().addAll(
            header, statsRow, techStack, architecture, footer);
        return root;
    }

    private VBox buildHeader() {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);

        StackPane logoIcon = new StackPane();
        Rectangle book = new Rectangle(56, 68);
        book.setFill(Color.web("#1E293B"));
        book.setArcWidth(8); book.setArcHeight(8);
        book.setStroke(Color.web("#3B82F6")); book.setStrokeWidth(2);
        Rectangle spine = new Rectangle(8, 68);
        spine.setFill(Color.web("#3B82F6"));
        spine.setArcWidth(4); spine.setArcHeight(4);
        StackPane.setAlignment(spine, Pos.CENTER_LEFT);
        DropShadow glow = new DropShadow(25, Color.web("#3B82F6", 0.6));
        logoIcon.setEffect(glow);
        logoIcon.getChildren().addAll(book, spine);

        // Animation flottante
        TranslateTransition floatAnim = new TranslateTransition(
            Duration.seconds(2.5), logoIcon);
        floatAnim.setByY(-8);
        floatAnim.setAutoReverse(true);
        floatAnim.setCycleCount(Animation.INDEFINITE);
        floatAnim.play();

        Text title = new Text("undergroundPad");
        title.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);

        Text subtitle = new Text(
            "Application de gestion numérique du cahier de texte");
        subtitle.setFont(Font.font(13));
        subtitle.setFill(Color.web("#64748B"));

        HBox badges = new HBox(8);
        badges.setAlignment(Pos.CENTER);
        badges.getChildren().addAll(
            pillBadge("🎓 ESITEC 2026", "#3B82F6"),
            pillBadge("☕ Java 21", "#F59E0B"),
            pillBadge("✅ v1.0.0", "#10B981")
        );

        box.getChildren().addAll(logoIcon, title, subtitle, badges);
        return box;
    }

    private HBox buildStatsRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER);

        Map<String, Object> stats = computeProjectStats();

        List<VBox> cards = List.of(
            statCard("📁", String.valueOf(stats.get("files")),
                "Fichiers Java", "#3B82F6"),
            statCard("📝", String.format("%,d",
                (int) stats.get("lines")), "Lignes de code", "#8B5CF6"),
            statCard("🗂️", "6", "Packages Maven", "#10B981"),
            statCard("⚙️", "10", "Technologies", "#F59E0B"),
            statCard("👥", "3", "Rôles utilisateurs", "#EF4444"),
            statCard("🌟", "15+", "Fonctionnalités", "#EC4899")
        );

        row.getChildren().addAll(cards);

        // Animation stagger
        for (int i = 0; i < cards.size(); i++) {
            javafx.scene.Node card = cards.get(i);
            card.setOpacity(0);
            card.setTranslateY(15);
            FadeTransition ft = new FadeTransition(Duration.millis(400), card);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(i * 100));
            TranslateTransition tt = new TranslateTransition(
                Duration.millis(400), card);
            tt.setToY(0);
            tt.setDelay(Duration.millis(i * 100));
            ft.play(); tt.play();
        }

        return row;
    }

    private VBox buildTechStack() {
        VBox box = new VBox(16);
        box.setMaxWidth(900);
        box.setPadding(new Insets(24));
        box.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 16px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 16px; -fx-border-width: 1px;"
        );

        Label title = new Label("🛠️  Stack technique");
        title.setStyle(
            "-fx-text-fill: #F1F5F9; -fx-font-size: 16px; -fx-font-weight: bold;");

        String[][] techs = {
            {"☕", "Java 21", "Langage principal — JVM, POO, records", "#F59E0B"},
            {"🎨", "JavaFX 17", "UI dark theme, animations, transitions", "#3B82F6"},
            {"🗄️", "MySQL 8", "Base de données principale via XAMPP", "#06B6D4"},
            {"💾", "SQLite", "Fallback hors-ligne automatique", "#8B5CF6"},
            {"📄", "iText 5", "Génération PDF fiches de suivi", "#EF4444"},
            {"📊", "JFreeChart", "Graphiques interactifs, radar, heatmap", "#10B981"},
            {"📧", "JavaMail SMTP", "Envoi emails réels via Gmail", "#EC4899"},
            {"🌐", "Spark Java", "API REST JSON — http://localhost:4567", "#F97316"},
            {"🔐", "Google OAuth2", "Authentification Google intégrée", "#3B82F6"},
            {"📦", "Maven 3.8", "Gestion des dépendances et build", "#DC2626"},
        };

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        for (int i = 0; i < techs.length; i++) {
            String[] t = techs[i];
            HBox techItem = new HBox(10);
            techItem.setAlignment(Pos.CENTER_LEFT);
            techItem.setPadding(new Insets(10, 14, 10, 14));
            techItem.setStyle(
                "-fx-background-color: #0D1117;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-color: " + t[3] + "30;" +
                "-fx-border-radius: 10px; -fx-border-width: 1px;"
            );
            Text icon = new Text(t[0]);
            icon.setFont(Font.font(16));
            VBox txtBox = new VBox(1);
            Label name = new Label(t[1]);
            name.setStyle(
                "-fx-text-fill: #E2E8F0; -fx-font-size: 12px; -fx-font-weight: bold;");
            Label desc = new Label(t[2]);
            desc.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px;");
            txtBox.getChildren().addAll(name, desc);
            techItem.getChildren().addAll(icon, txtBox);
            grid.add(techItem, i % 2, i / 2);
            GridPane.setHgrow(techItem, Priority.ALWAYS);
        }

        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(50);
        grid.getColumnConstraints().addAll(cc, cc);

        box.getChildren().addAll(title, grid);
        return box;
    }

    private VBox buildArchitecture() {
        VBox box = new VBox(16);
        box.setMaxWidth(900);
        box.setPadding(new Insets(24));
        box.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 16px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 16px; -fx-border-width: 1px;"
        );

        Label title = new Label("🏗️  Architecture du projet");
        title.setStyle(
            "-fx-text-fill: #F1F5F9; -fx-font-size: 16px; -fx-font-weight: bold;");

        VBox tree = new VBox(6);
        String[][] packages = {
            {"📦 model/", "Entités métier — héritage POO (Utilisateur abstract)"},
            {"🖼️ view/", "Interfaces JavaFX — Dashboards, Login, Calendrier..."},
            {"🎮 controller/", "Logique métier par rôle (Chef, Enseignant, Responsable)"},
            {"🗄️ dao/", "Accès données — MySQL + fallback SQLite automatique"},
            {"⚙️ service/", "Auth, Email, Notifications, API REST, Audit"},
            {"🔧 util/", "PDF, Charts, Skeleton, Ripple, StatusBar, Dialogs"},
        };

        for (String[] pkg : packages) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(8, 0, 8, 0));
            Label name = new Label(pkg[0]);
            name.setStyle(
                "-fx-text-fill: #60A5FA; -fx-font-size: 13px;" +
                "-fx-font-weight: bold; -fx-min-width: 140px;");
            Label desc = new Label(pkg[1]);
            desc.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
            row.getChildren().addAll(name, desc);
            tree.getChildren().add(row);
        }

        // Pattern POO
        Label patternTitle = new Label("Pattern d'héritage appliqué :");
        patternTitle.setStyle(
            "-fx-text-fill: #CBD5E1; -fx-font-size: 13px;" +
            "-fx-font-weight: bold; -fx-padding: 8px 0 0 0;");

        VBox patternBox = new VBox(4);
        patternBox.setPadding(new Insets(12));
        patternBox.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 8px;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 8px;"
        );
        String[] patternLines = {
            "Utilisateur (abstract)",
            "  ├── Chef",
            "  ├── Enseignant",
            "  └── ResponsableClasse"
        };
        for (String line : patternLines) {
            Label l = new Label(line);
            l.setStyle(
                "-fx-text-fill: #10B981; -fx-font-size: 12px;" +
                "-fx-font-family: monospace;");
            patternBox.getChildren().add(l);
        }

        box.getChildren().addAll(title, tree, patternTitle, patternBox);
        return box;
    }

    private VBox buildFooter() {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20, 0, 0, 0));

        Label line1 = new Label(
            "Projet POO Java — Architecture MVC — ESITEC 2026");
        line1.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        Label line2 = new Label(
            "GitHub : github.com/benimian/undergroundPad");
        line2.setStyle(
            "-fx-text-fill: #3B82F6; -fx-font-size: 11px; -fx-underline: true;");

        Label line3 = new Label("© 2026 undergroundPad — ESITEC Dakar, Sénégal");
        line3.setStyle("-fx-text-fill: #334155; -fx-font-size: 10px;");

        box.getChildren().addAll(line1, line2, line3);
        return box;
    }

    private VBox statCard(String icon, String value,
            String label, String color) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setPrefWidth(150);
        card.setStyle(
            "-fx-background-color: #111827;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 14px; -fx-border-width: 1px;"
        );
        Text iconTxt = new Text(icon);
        iconTxt.setFont(Font.font(22));
        Text valueTxt = new Text(value);
        valueTxt.setFont(Font.font("SF Pro Display", FontWeight.BOLD, 24));
        valueTxt.setFill(Color.web(color));
        Text labelTxt = new Text(label);
        labelTxt.setFont(Font.font(10));
        labelTxt.setFill(Color.web("#64748B"));
        labelTxt.setTextAlignment(TextAlignment.CENTER);
        card.getChildren().addAll(iconTxt, valueTxt, labelTxt);
        return card;
    }

    private Label pillBadge(String text, String color) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-background-color: " + color + "18;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-radius: 20px;" +
            "-fx-border-color: " + color + "33;" +
            "-fx-border-radius: 20px; -fx-border-width: 1px;" +
            "-fx-padding: 5px 14px; -fx-font-size: 11px; -fx-font-weight: bold;"
        );
        return lbl;
    }

    /**
     * Calcule les vraies stats du projet (compte fichiers + lignes)
     */
    private Map<String, Object> computeProjectStats() {
        Map<String, Object> stats = new HashMap<>();
        try {
            java.nio.file.Path srcPath = Paths.get(System.getProperty("user.home"),
                "undergroundPad1", "src");
            if (!Files.exists(srcPath)) {
                srcPath = Paths.get(System.getProperty("user.home"),
                    "undergroundPad", "src");
            }
            if (Files.exists(srcPath)) {
                List<java.nio.file.Path> javaFiles = Files.walk(srcPath)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());

                int totalLines = 0;
                for (java.nio.file.Path p : javaFiles) {
                    totalLines += Files.lines(p).count();
                }
                stats.put("files", javaFiles.size());
                stats.put("lines", totalLines);
            } else {
                stats.put("files", 50);
                stats.put("lines", 8500);
            }
        } catch (Exception e) {
            stats.put("files", 50);
            stats.put("lines", 8500);
        }
        return stats;
    }
}
