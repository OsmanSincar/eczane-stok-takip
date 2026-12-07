package com.eczane.controller;

import com.eczane.util.FormatUtil;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

/**
 * Tablo hücre biçimlendirme yardımcıları.
 */
final class ControllerUtil {

    private ControllerUtil() {
    }

    static <T> Callback<TableColumn<T, Double>, TableCell<T, Double>> currencyCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(FormatUtil.formatCurrency(item));
                }
            }
        };
    }

    static <T> Callback<TableColumn<T, String>, TableCell<T, String>> stockStatusCellFactory() {
        return column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("status-ok", "status-warning", "status-danger");
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                setText(item);
                switch (item) {
                    case "Bitti" -> getStyleClass().add("status-danger");
                    case "Kritik" -> getStyleClass().add("status-warning");
                    default -> getStyleClass().add("status-ok");
                }
            }
        };
    }
}
