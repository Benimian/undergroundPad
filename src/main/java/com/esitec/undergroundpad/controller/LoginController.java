package com.esitec.undergroundpad.controller;

import com.esitec.undergroundpad.model.*;
import com.esitec.undergroundpad.service.AuthService;
import com.esitec.undergroundpad.service.GoogleAuthService;
import com.esitec.undergroundpad.view.*;
import com.esitec.undergroundpad.util.StageManager;
import com.google.api.services.oauth2.model.Userinfo;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

public class LoginController {

    private AuthService authService = AuthService.getInstance();

    public boolean login(String email, String motDePasse,
            Window window, Label errorLabel) {
        Utilisateur u = authService.connecter(email, motDePasse);
        if (u == null) return false;
        navigateToDashboard(u, window);
        return true;
    }

    public void loginWithGoogle(Window window, Label errorLabel) {
        new Thread(() -> {
            try {
                Userinfo info = GoogleAuthService.authenticate();
                String googleId = info.getId();
                String email    = info.getEmail();
                String nom      = info.getFamilyName() != null ? info.getFamilyName() : "";
                String prenom   = info.getGivenName()  != null ? info.getGivenName()  : "";
                String photo    = info.getPicture();

                Utilisateur u = authService.connecterAvecGoogle(
                    googleId, email, nom, prenom, photo);

                Platform.runLater(() -> {
                    if (u != null) {
                        navigateToDashboard(u, window);
                    } else {
                        errorLabel.setText("Compte Google non trouvé ou non validé.");
                        errorLabel.setVisible(true);
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    errorLabel.setText("Erreur Google : " + ex.getMessage());
                    errorLabel.setVisible(true);
                });
            }
        }).start();
    }

    private void navigateToDashboard(Utilisateur u, Window window) {
        Platform.runLater(() -> {
            try {
                Stage stage = (Stage) window;

                // ── Récupérer le root actuel (StackPane login)
                javafx.scene.layout.Pane currentRoot =
                    (javafx.scene.layout.Pane) stage.getScene().getRoot();

                // ── Créer la nouvelle scène selon le rôle
                Scene newScene = switch (u.getRole()) {
                    case CHEF        -> new DashboardChefView(u).createScene();
                    case ENSEIGNANT  -> new DashboardEnseignantView(u).createScene();
                    case RESPONSABLE -> new DashboardResponsableView(u).createScene();
                };

                // ── Slide out login vers la gauche
                TranslateTransition slideOut = new TranslateTransition(
                    Duration.millis(400), currentRoot);
                slideOut.setToX(-960);
                slideOut.setInterpolator(Interpolator.EASE_IN);

                slideOut.setOnFinished(e -> {
                    // Changer la scène
                    StageManager.setScene(newScene);

                    // ── Récupérer le root du dashboard (BorderPane)
                    Pane newRoot = (Pane) newScene.getRoot();

                    // Slide in dashboard depuis la droite
                    newRoot.setTranslateX(960);
                    TranslateTransition slideIn = new TranslateTransition(
                        Duration.millis(400), newRoot);
                    slideIn.setFromX(960);
                    slideIn.setToX(0);
                    slideIn.setInterpolator(Interpolator.EASE_OUT);
                    slideIn.play();
                });

                slideOut.play();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
