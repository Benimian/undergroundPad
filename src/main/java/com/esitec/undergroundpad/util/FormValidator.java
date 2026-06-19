package com.esitec.undergroundpad.util;

import javafx.animation.*;
import javafx.scene.control.*;
import javafx.util.Duration;

public class FormValidator {

    public enum Rule { NOT_EMPTY, EMAIL, MIN_LENGTH, TIME_FORMAT, NUMBER }

    public static void attach(TextField field, Rule rule,
            String errorMsg, Runnable onChange) {
        field.textProperty().addListener((obs, oldVal, val) -> {
            boolean valid = validate(val, rule);
            updateFieldStyle(field, valid, val.isEmpty());
            if (onChange != null) onChange.run();
        });
        field.focusedProperty().addListener((obs, o, focused) -> {
            if (!focused && !field.getText().isEmpty()) {
                if (!validate(field.getText(), rule)) shakeField(field);
            }
        });
    }

    public static void attachWithLabel(TextField field, Label errorLabel,
            Rule rule, String errorMsg) {
        field.textProperty().addListener((obs, old, val) -> {
            if (val.isEmpty()) {
                updateFieldStyle(field, true, true);
                errorLabel.setVisible(false);
                return;
            }
            boolean valid = validate(val, rule);
            updateFieldStyle(field, valid, false);
            if (!valid) {
                errorLabel.setText("⚠️  " + errorMsg);
                errorLabel.setStyle(
                    "-fx-text-fill: #EF4444; -fx-font-size: 11px;");
                errorLabel.setVisible(true);
            } else {
                errorLabel.setVisible(false);
            }
        });
    }

    public static void attachCharCounter(TextArea area,
            Label counterLabel, int maxChars) {
        area.textProperty().addListener((obs, old, val) -> {
            int len = val.length();
            double pct = (double) len / maxChars;
            String color = pct > 0.9 ? "#EF4444"
                : pct > 0.7 ? "#EAB308" : "#64748B";
            counterLabel.setText(len + "/" + maxChars);
            counterLabel.setStyle(
                "-fx-text-fill: " + color + "; -fx-font-size: 11px;");
            if (len > maxChars)
                area.setText(val.substring(0, maxChars));
        });
    }

    public static boolean isFormValid(Control... fields) {
        for (Control f : fields) {
            if (f.getStyle().contains("#EF4444")) return false;
            if (f instanceof TextField tf && tf.getText().isEmpty())
                return false;
        }
        return true;
    }

    private static boolean validate(String value, Rule rule) {
        if (value == null || value.isEmpty()) return false;
        return switch (rule) {
            case NOT_EMPTY   -> !value.trim().isEmpty();
            case EMAIL       -> value.matches(
                "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
            case MIN_LENGTH  -> value.trim().length() >= 6;
            case TIME_FORMAT -> value.matches(
                "^([01]?[0-9]|2[0-3]):[0-5][0-9]$");
            case NUMBER      -> value.matches("^\\d+$");
        };
    }

    public static void updateFieldStyle(Control field,
            boolean valid, boolean empty) {
        String borderColor = empty ? "#1E293B"
            : valid ? "#10B981" : "#EF4444";
        String glow = empty ? ""
            : valid
            ? "-fx-effect: dropshadow(gaussian,rgba(16,185,129,0.3),8,0,0,0);"
            : "-fx-effect: dropshadow(gaussian,rgba(239,68,68,0.3),8,0,0,0);";
        field.setStyle(
            "-fx-background-color: #161B2C;" +
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-radius: 8px; -fx-background-radius: 8px;" +
            "-fx-text-fill: #E2E8F0; -fx-prompt-text-fill: #475569;" +
            "-fx-padding: 10px 14px; -fx-font-size: 13px;" +
            "-fx-pref-height: 42px;" + glow
        );
    }

    public static void shakeField(Control field) {
        Timeline shake = new Timeline(
            new KeyFrame(Duration.millis(0),
                new KeyValue(field.translateXProperty(), 0)),
            new KeyFrame(Duration.millis(50),
                new KeyValue(field.translateXProperty(), -8)),
            new KeyFrame(Duration.millis(100),
                new KeyValue(field.translateXProperty(), 8)),
            new KeyFrame(Duration.millis(150),
                new KeyValue(field.translateXProperty(), -6)),
            new KeyFrame(Duration.millis(200),
                new KeyValue(field.translateXProperty(), 6)),
            new KeyFrame(Duration.millis(250),
                new KeyValue(field.translateXProperty(), 0))
        );
        shake.play();
    }
}
