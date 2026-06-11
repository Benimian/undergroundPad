package com.esitec.undergroundpad;

import com.esitec.undergroundpad.util.StageManager;
import com.esitec.undergroundpad.view.SplashScreen;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Enregistrer le stage global
        StageManager.setStage(primaryStage);
        primaryStage.setTitle("undergroundPad");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        SplashScreen splash = new SplashScreen();
        splash.show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
