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
import java.util.*;

/**
 * Chatbot flottant — répond aux questions sur l'app via règles simples.
 * Pas d'API externe — système de mots-clés + réponses prédéfinies.
 */
public class ChatbotWidget {

    private StackPane bubble;
    private VBox chatPanel;
    private VBox messagesBox;
    private boolean isOpen = false;
    private StackPane rootContainer;

    // Base de connaissances — mots-clés → réponse
    private static final Map<String[], String> KNOWLEDGE_BASE = new LinkedHashMap<>();
    static {
        KNOWLEDGE_BASE.put(
            new String[]{"ajouter", "séance", "creer", "nouvelle"},
            "Pour ajouter une séance : allez dans le menu **➕ Ajouter une séance**, " +
            "sélectionnez votre cours, la date, l'heure et décrivez le contenu. " +
            "Cliquez ensuite sur **Ajouter la séance** 📝"
        );
        KNOWLEDGE_BASE.put(
            new String[]{"valider", "validation", "approuver"},
            "Les responsables de classe peuvent valider une séance depuis le menu " +
            "**✅ Validation séances**. Cliquez sur le bouton ✅ Valider à côté " +
            "de la séance souhaitée."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"rejeter", "refuser", "rejet"},
            "Pour rejeter une séance, cliquez sur **❌ Rejeter** dans la liste " +
            "des validations. Un commentaire expliquant le motif sera demandé."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"pdf", "fiche", "export", "imprimer"},
            "La génération de PDF se fait depuis le menu **📄 Fiche de suivi** " +
            "(côté Chef). Choisissez un enseignant et cliquez sur **Générer le PDF**. " +
            "Le fichier sera sauvegardé sur votre Bureau."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"email", "mail", "envoyer", "gmail"},
            "Pour envoyer un email, allez dans **📧 Envoyer un email** (menu Chef). " +
            "Vous pouvez choisir des enseignants ou saisir une adresse manuellement."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"calendrier", "agenda", "planning"},
            "Le calendrier mensuel affiche toutes vos séances colorées par matière. " +
            "Cliquez sur **◀** ou **▶** pour naviguer entre les mois."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"mot de passe", "password", "connexion", "login"},
            "Comptes de test disponibles :\n" +
            "• Chef : admin@undergroundpad.com / admin123\n" +
            "• Enseignant : mamadou@ugpad.com / prof123\n" +
            "• Responsable : aminata@ugpad.com / resp123"
        );
        KNOWLEDGE_BASE.put(
            new String[]{"notification", "badge", "alerte"},
            "Les notifications apparaissent automatiquement avec un badge rouge " +
            "sur le menu Utilisateurs. Le système vérifie les nouveautés toutes " +
            "les 30 secondes en arrière-plan."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"graphique", "statistique", "chart"},
            "Le menu **📊 Statistiques** affiche des graphiques JFreeChart : " +
            "camembert, courbes, barres, jauges, heatmap et radar comparatif."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"hors ligne", "offline", "sqlite", "deconnecte"},
            "Si MySQL devient inaccessible, l'app bascule automatiquement sur " +
            "SQLite en local — aucune perte de données, synchronisation au retour."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"audit", "log", "trace", "historique action"},
            "Le menu **🔐 Logs d'audit** trace toutes les actions importantes : " +
            "connexions, validations, rejets, avec horodatage précis."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"role", "chef", "enseignant", "responsable"},
            "3 rôles existent : **Chef** (gestion globale), **Enseignant** " +
            "(ajout de séances), **Responsable de classe** (validation des séances)."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"api", "rest", "localhost"},
            "Une API REST tourne sur **http://localhost:4567** — accessible " +
            "depuis n'importe quel navigateur après connexion à l'app."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"merci", "thanks", "ok", "super"},
            "Avec plaisir ! 😊 N'hésitez pas si vous avez d'autres questions."
        );
        KNOWLEDGE_BASE.put(
            new String[]{"bonjour", "salut", "hello", "coucou"},
            "Bonjour ! 👋 Je suis l'assistant undergroundPad. Posez-moi une " +
            "question sur l'utilisation de l'application."
        );
    }

    public StackPane attach(StackPane root) {
        this.rootContainer = root;

        // Bulle flottante
        bubble = createBubble();
        bubble.setPickOnBounds(true);
        StackPane.setAlignment(bubble, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(bubble, new Insets(0, 24, 24, 0));

        // Panel chat (caché par défaut)
        chatPanel = createChatPanel();
        chatPanel.setVisible(false);
        chatPanel.setOpacity(0);
        chatPanel.setPickOnBounds(true);
        StackPane.setAlignment(chatPanel, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(chatPanel, new Insets(0, 24, 90, 0));

        root.getChildren().addAll(chatPanel, bubble);

        // Le StackPane root ne doit JAMAIS intercepter les clics
        // sauf exactement sur la bulle ou le panel ouvert.
        root.setPickOnBounds(false);
        chatPanel.setManaged(false);
        bubble.setManaged(false);

        return root;
    }

    private StackPane createBubble() {
        StackPane pane = new StackPane();
        pane.setPrefSize(56, 56);
        pane.setStyle("-fx-cursor: hand;");

        Circle bg = new Circle(28);
        bg.setFill(Color.web("#2563EB"));
        DropShadow shadow = new DropShadow(15, Color.web("#3B82F6", 0.5));
        bg.setEffect(shadow);

        Text icon = new Text("💬");
        icon.setFont(Font.font(22));

        // Badge "1" pour attirer l'attention au début
        Circle notifDot = new Circle(7, Color.web("#EF4444"));
        notifDot.setStroke(Color.web("#0A0E1A")); notifDot.setStrokeWidth(2);
        StackPane.setAlignment(notifDot, Pos.TOP_RIGHT);
        notifDot.setTranslateX(4); notifDot.setTranslateY(-4);

        pane.getChildren().addAll(bg, icon, notifDot);

        // Animation pulse douce en continu
        ScaleTransition pulse = new ScaleTransition(Duration.millis(1500), bg);
        pulse.setFromX(1.0); pulse.setToX(1.06);
        pulse.setFromY(1.0); pulse.setToY(1.06);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        // Hover
        pane.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), pane);
            st.setToX(1.1); st.setToY(1.1); st.play();
        });
        pane.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), pane);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });

        pane.setOnMouseClicked(e -> {
            notifDot.setVisible(false);
            toggleChat();
        });

        return pane;
    }

    private VBox createChatPanel() {
        VBox panel = new VBox(0);
        panel.setPrefWidth(340);
        panel.setPrefHeight(440);
        panel.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 16px;" +
            "-fx-border-color: #1E293B;" +
            "-fx-border-radius: 16px; -fx-border-width: 1px;"
        );
        DropShadow shadow = new DropShadow(30, Color.web("#000000", 0.5));
        panel.setEffect(shadow);

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16));
        header.setStyle(
            "-fx-background-color: linear-gradient(to right, #1E3A8A, #312E81);" +
            "-fx-background-radius: 16px 16px 0 0;"
        );

        StackPane avatarPane = new StackPane();
        Circle avBg = new Circle(16, Color.web("#3B82F6"));
        Text avIcon = new Text("🤖");
        avIcon.setFont(Font.font(14));
        avatarPane.getChildren().addAll(avBg, avIcon);

        VBox titleBox = new VBox(1);
        Label title = new Label("Assistant undergroundPad");
        title.setStyle(
            "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        HBox statusRow = new HBox(4);
        statusRow.setAlignment(Pos.CENTER_LEFT);
        Circle onlineDot = new Circle(3, Color.web("#10B981"));
        Label statusLbl = new Label("En ligne");
        statusLbl.setStyle(
            "-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 10px;");
        statusRow.getChildren().addAll(onlineDot, statusLbl);
        titleBox.getChildren().addAll(title, statusRow);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: white;" +
            "-fx-font-size: 14px; -fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> toggleChat());

        header.getChildren().addAll(avatarPane, titleBox, spacer, closeBtn);

        // Zone messages
        messagesBox = new VBox(10);
        messagesBox.setPadding(new Insets(16));

        ScrollPane scrollPane = new ScrollPane(messagesBox);
        scrollPane.setStyle(
            "-fx-background: #0A0E1A; -fx-background-color: #0A0E1A;");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Message d'accueil
        addBotMessage(
            "👋 Bonjour ! Je suis l'assistant undergroundPad.\n\n" +
            "Posez-moi une question, par exemple :\n" +
            "• Comment ajouter une séance ?\n" +
            "• Comment valider une séance ?\n" +
            "• Quels sont les comptes de test ?"
        );

        // Zone saisie
        HBox inputRow = new HBox(8);
        inputRow.setPadding(new Insets(12));
        inputRow.setAlignment(Pos.CENTER);
        inputRow.setStyle(
            "-fx-background-color: #0D1117;" +
            "-fx-background-radius: 0 0 16px 16px;" +
            "-fx-border-color: #1E293B transparent transparent transparent;" +
            "-fx-border-width: 1px 0 0 0;"
        );

        TextField inputField = new TextField();
        inputField.setPromptText("Posez votre question...");
        inputField.setStyle(
            "-fx-background-color: #161B2C; -fx-border-color: #1E293B;" +
            "-fx-border-radius: 20px; -fx-background-radius: 20px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 8px 16px; -fx-font-size: 12px;"
        );
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Button sendBtn = new Button("➤");
        sendBtn.setStyle(
            "-fx-background-color: #2563EB; -fx-text-fill: white;" +
            "-fx-background-radius: 50%; -fx-min-width: 36px;" +
            "-fx-min-height: 36px; -fx-cursor: hand; -fx-font-size: 14px;"
        );

        Runnable sendAction = () -> {
            String text = inputField.getText().trim();
            if (text.isEmpty()) return;
            addUserMessage(text);
            inputField.clear();

            // Réponse avec petit délai pour simuler "réflexion"
            PauseTransition delay = new PauseTransition(Duration.millis(500));
            delay.setOnFinished(e -> {
                String response = findResponse(text);
                addBotMessage(response);
            });
            delay.play();
        };

        sendBtn.setOnAction(e -> sendAction.run());
        inputField.setOnAction(e -> sendAction.run());

        inputRow.getChildren().addAll(inputField, sendBtn);

        panel.getChildren().addAll(header, scrollPane, inputRow);
        return panel;
    }

    private void toggleChat() {
        isOpen = !isOpen;
        if (isOpen) {
            chatPanel.setVisible(true);
            chatPanel.setScaleY(0.8);
            chatPanel.setTranslateY(20);
            ParallelTransition pt = new ParallelTransition(
                fadeAnim(chatPanel, 1, 250),
                scaleAnim(chatPanel, 1.0, 250),
                translateAnim(chatPanel, 0, 250)
            );
            pt.play();
        } else {
            ParallelTransition pt = new ParallelTransition(
                fadeAnim(chatPanel, 0, 200),
                scaleAnim(chatPanel, 0.8, 200),
                translateAnim(chatPanel, 20, 200)
            );
            pt.setOnFinished(e -> chatPanel.setVisible(false));
            pt.play();
        }
    }

    private void addUserMessage(String text) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_RIGHT);
        Label msg = new Label(text);
        msg.setWrapText(true);
        msg.setMaxWidth(220);
        msg.setStyle(
            "-fx-background-color: #2563EB; -fx-text-fill: white;" +
            "-fx-background-radius: 14px 14px 4px 14px;" +
            "-fx-padding: 10px 14px; -fx-font-size: 12px;"
        );
        row.getChildren().add(msg);
        animateMessageIn(row);
        messagesBox.getChildren().add(row);
        scrollToBottom();
    }

    private void addBotMessage(String text) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane avatarPane = new StackPane();
        Circle avBg = new Circle(12, Color.web("#1E293B"));
        Text avIcon = new Text("🤖");
        avIcon.setFont(Font.font(10));
        avatarPane.getChildren().addAll(avBg, avIcon);

        Label msg = new Label(text);
        msg.setWrapText(true);
        msg.setMaxWidth(220);
        msg.setStyle(
            "-fx-background-color: #161B2C; -fx-text-fill: #E2E8F0;" +
            "-fx-background-radius: 14px 14px 14px 4px;" +
            "-fx-padding: 10px 14px; -fx-font-size: 12px;" +
            "-fx-border-color: #1E293B; -fx-border-radius: 14px 14px 14px 4px;" +
            "-fx-border-width: 1px;"
        );
        row.getChildren().addAll(avatarPane, msg);
        animateMessageIn(row);
        messagesBox.getChildren().add(row);
        scrollToBottom();
    }

    private void animateMessageIn(javafx.scene.Node node) {
        node.setOpacity(0);
        node.setTranslateY(10);
        FadeTransition ft = new FadeTransition(Duration.millis(250), node);
        ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(
            Duration.millis(250), node);
        tt.setToY(0);
        ft.play(); tt.play();
    }

    private void scrollToBottom() {
        PauseTransition p = new PauseTransition(Duration.millis(50));
        p.setOnFinished(e -> {
            if (messagesBox.getParent() instanceof ScrollPane sp) {
                sp.setVvalue(1.0);
            } else if (messagesBox.getParent() != null
                    && messagesBox.getParent().getParent() instanceof ScrollPane sp) {
                sp.setVvalue(1.0);
            }
        });
        p.play();
    }

    /**
     * Cherche la meilleure réponse selon mots-clés
     */
    private String findResponse(String question) {
        String q = question.toLowerCase();
        for (Map.Entry<String[], String> entry : KNOWLEDGE_BASE.entrySet()) {
            for (String keyword : entry.getKey()) {
                if (q.contains(keyword)) {
                    return entry.getValue();
                }
            }
        }
        return "🤔 Je n'ai pas bien compris votre question.\n\n" +
            "Essayez avec des mots comme : *séance*, *valider*, *PDF*, " +
            "*email*, *calendrier*, *mot de passe*, *notification*...";
    }

    private FadeTransition fadeAnim(javafx.scene.Node n, double to, int ms) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), n);
        ft.setToValue(to);
        return ft;
    }

    private ScaleTransition scaleAnim(javafx.scene.Node n, double to, int ms) {
        ScaleTransition st = new ScaleTransition(Duration.millis(ms), n);
        st.setToX(to); st.setToY(to);
        return st;
    }

    private TranslateTransition translateAnim(javafx.scene.Node n, double to, int ms) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(ms), n);
        tt.setToY(to);
        return tt;
    }
}
