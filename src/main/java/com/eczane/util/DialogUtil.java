package com.eczane.util;

import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.net.URL;
import java.util.Optional;

/**
 * JavaFX pencere, stil ve uyarı kutuları için yardımcı sınıf.
 */
public final class DialogUtil {

    private static final String STYLESHEET_PATH = "/style.css";

    private DialogUtil() {
    }

    public static void applyStylesheet(Scene scene) {
        if (scene == null) {
            return;
        }
        URL url = DialogUtil.class.getResource(STYLESHEET_PATH);
        if (url != null) {
            String css = url.toExternalForm();
            if (!scene.getStylesheets().contains(css)) {
                scene.getStylesheets().add(css);
            }
        }
    }

    public static void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message);
    }

    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    public static boolean showConfirmation(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        applyStylesheet(alert.getDialogPane().getScene());
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyStylesheet(alert.getDialogPane().getScene());
        alert.showAndWait();
    }
}
