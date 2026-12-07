package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.util.List;

/**
 * View for viewing, creating, marking read, and deleting notifications.
 */
final class NotificationsPane extends VBox {
    private final ApplicationContext context;
    private final AuthenticatedUser currentUser;
    private final ObservableList<Notification> rows = FXCollections.observableArrayList();
    private final TableView<Notification> table = new TableView<>(rows);
    private final ComboBox<String> scopeBox = new ComboBox<>();

    private final TextField userIdField = new TextField();
    private final TextField messageField = new TextField();

    NotificationsPane(ApplicationContext context, AuthenticatedUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;
        setSpacing(16);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        scopeBox.getItems().addAll("My Notifications", "All Notifications");
        scopeBox.setValue("My Notifications");
        scopeBox.setOnAction(e -> refresh());

        Button refreshBtn = UiStyles.secondaryButton("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        HBox filterBar = new HBox(8, UiStyles.fieldLabel("Scope:"), scopeBox, refreshBtn);
        filterBar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().add(UiStyles.headerBar(
                "Notifications",
                "View system alerts, mark notifications as read, or send a new notification.",
                filterBar));

        buildTable();
        getChildren().add(UiStyles.card(table, buildActionBar()));
        getChildren().add(buildCreateForm());

        refresh();
    }

    private void buildTable() {
        TableColumn<Notification, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(70);

        TableColumn<Notification, Long> userCol = new TableColumn<>("User ID");
        userCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getUserId()));
        userCol.setMaxWidth(90);

        TableColumn<Notification, String> msgCol = new TableColumn<>("Message");
        msgCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMessage()));

        TableColumn<Notification, LocalDateTime> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getDate()));

        TableColumn<Notification, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        statusCol.setMaxWidth(110);

        table.getColumns().addAll(idCol, userCol, msgCol, dateCol, statusCol);
        UiStyles.configureTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private HBox buildActionBar() {
        Button markReadBtn = UiStyles.primaryButton("Mark Read");
        markReadBtn.setOnAction(e -> updateSelectedStatus("READ"));

        Button markUnreadBtn = UiStyles.secondaryButton("Mark Unread");
        markUnreadBtn.setOnAction(e -> updateSelectedStatus("UNREAD"));

        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelected());

        HBox actions = new HBox(10, markReadBtn, markUnreadBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private VBox buildCreateForm() {
        if (currentUser.id() != null) {
            userIdField.setText(String.valueOf(currentUser.id()));
        }
        userIdField.setPromptText("Recipient User ID");
        messageField.setPromptText("Notification message...");
        GridPane.setHgrow(messageField, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(8);

        form.add(UiStyles.fieldLabel("User ID"), 0, 0);
        form.add(userIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Message"), 1, 0);
        form.add(messageField, 1, 1);

        Button sendBtn = UiStyles.primaryButton("Send Notification");
        sendBtn.setOnAction(e -> createNotification());
        form.add(sendBtn, 2, 1);

        return UiStyles.card(UiStyles.sectionTitle("New Notification"), form);
    }

    void refresh() {
        try {
            boolean mineOnly = "My Notifications".equals(scopeBox.getValue()) && currentUser.id() != null;
            List<Notification> list = mineOnly
                    ? context.getNotificationService().findByUserId(currentUser.id())
                    : context.getNotificationService().findAll();
            rows.setAll(list);
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Failed", ex.getMessage());
        }
    }

    private void createNotification() {
        try {
            Long userId = UiStyles.parseLongOrNull(userIdField.getText(), "User ID");
            String message = messageField.getText() == null ? "" : messageField.getText().trim();
            if (message.isEmpty()) {
                throw new IllegalArgumentException("Message is required.");
            }
            Notification notification = new Notification(
                    null, userId, message, LocalDateTime.now(), "UNREAD");
            context.getNotificationService().createNotification(notification);
            messageField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Send Notification Failed", ex.getMessage());
        }
    }

    private void updateSelectedStatus(String status) {
        Notification selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a notification first.");
            return;
        }
        try {
            selected.setStatus(status);
            context.getNotificationService().updateNotification(selected);
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Update Failed", ex.getMessage());
        }
    }

    private void deleteSelected() {
        Notification selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a notification to delete.");
            return;
        }
        try {
            context.getNotificationService().deleteNotification(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }
}

