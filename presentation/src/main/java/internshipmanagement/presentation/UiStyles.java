package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Shared JavaFX styling constants and UI component helpers.
 */
final class UiStyles {
    static final String BG_APP = "#F3F6FB";
    static final String BG_CARD = "#FFFFFF";
    static final String BORDER_COLOR = "#E2E8F0";
    static final String TEXT_PRIMARY = "#14213D";
    static final String TEXT_SECONDARY = "#334155";
    static final String TEXT_MUTED = "#64748B";
    static final String ACCENT_BLUE = "#2563EB";
    static final String DANGER_RED = "#B42318";
    static final String SUCCESS_GREEN = "#15803D";

    private UiStyles() {
    }

    static Label pageHeading(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 24px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_PRIMARY + ";");
        return label;
    }

    static Label pageSubtitle(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: " + TEXT_MUTED + ";");
        return label;
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_SECONDARY + ";");
        return label;
    }

    static Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_SECONDARY + ";");
        return label;
    }

    static Button primaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + ACCENT_BLUE + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 8px 16px;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-cursor: hand;");
        return button;
    }

    static Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: white;"
                        + "-fx-text-fill: " + TEXT_SECONDARY + ";"
                        + "-fx-font-weight: bold;"
                        + "-fx-border-color: #CBD5E1;"
                        + "-fx-border-radius: 6px;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-padding: 8px 16px;"
                        + "-fx-cursor: hand;");
        return button;
    }

    static Button dangerButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + DANGER_RED + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 8px 16px;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-cursor: hand;");
        return button;
    }

    static VBox card(Node... children) {
        VBox box = new VBox(12, children);
        box.setPadding(new Insets(18));
        box.setStyle(
                "-fx-background-color: " + BG_CARD + ";"
                        + "-fx-background-radius: 10px;"
                        + "-fx-border-color: " + BORDER_COLOR + ";"
                        + "-fx-border-radius: 10px;");
        return box;
    }

    static <T> void configureTable(TableView<T> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(340);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    static HBox headerBar(String title, String subtitle, Node... rightActions) {
        VBox titles = new VBox(4, pageHeading(title), pageSubtitle(subtitle));
        HBox.setHgrow(titles, Priority.ALWAYS);
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getChildren().add(titles);
        bar.getChildren().addAll(rightActions);
        return bar;
    }

    static void showInfo(Node ownerNode, String title, String message) {
        showAlert(ownerNode, Alert.AlertType.INFORMATION, title, message);
    }

    static void showError(Node ownerNode, String title, String message) {
        showAlert(ownerNode, Alert.AlertType.ERROR, title, message);
    }

    static void showAlert(
            Node ownerNode,
            Alert.AlertType type,
            String title,
            String message
    ) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        if (ownerNode != null) {
            Scene scene = ownerNode.getScene();
            if (scene != null) {
                Window window = scene.getWindow();
                if (window != null) {
                    alert.initOwner(window);
                }
            }
        }
        alert.showAndWait();
    }

    static Long parseLongOrNull(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }

    static Integer parseIntOrNull(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer.");
        }
    }
}

