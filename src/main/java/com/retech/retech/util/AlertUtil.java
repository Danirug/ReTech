package com.retech.retech.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Shared dialogs so every screen shows feedback and confirmations the same way.
 */
public final class AlertUtil {

    private AlertUtil() {
    }

    public static void showInfo(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    public static void showWarning(String title, String message) {
        show(Alert.AlertType.WARNING, title, message);
    }

    public static void showError(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    /** Asks the user to confirm an action; returns true only if OK was clicked. */
    public static boolean confirm(String title, String message) {
        Alert alert = create(Alert.AlertType.CONFIRMATION, title, message);
        alert.getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void show(Alert.AlertType type, String title, String message) {
        create(type, title, message).showAndWait();
    }

    /** Builds an alert that uses the app stylesheet and is centred over the main window. */
    private static Alert create(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.getDialogPane().getStylesheets().add(SceneManager.stylesheetUrl());
        alert.getDialogPane().setMinWidth(420);
        if (SceneManager.getPrimaryStage() != null && SceneManager.getPrimaryStage().isShowing()) {
            alert.initOwner(SceneManager.getPrimaryStage());
        }
        return alert;
    }
}
