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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * View for managing weekly student work plans and mentor feedback.
 */
final class WorkPlansPane extends VBox {
    private final ApplicationContext context;
    private final ObservableList<WorkPlan> rows = FXCollections.observableArrayList();
    private final TableView<WorkPlan> table = new TableView<>(rows);
    private final ObservableList<Feedback> feedbackRows = FXCollections.observableArrayList();
    private final TableView<Feedback> feedbackTable = new TableView<>(feedbackRows);

    private final TextField studentIdField = new TextField();
    private final TextField mentorIdField = new TextField();
    private final TextField weekField = new TextField();
    private final TextField fileField = new TextField();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final TextField feedbackCommentField = new TextField();
    private final Label feedbackHeader = UiStyles.sectionTitle("Mentor Feedback (select a work plan)");

    WorkPlansPane(ApplicationContext context) {
        this.context = context;
        setSpacing(14);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        Button refreshBtn = UiStyles.secondaryButton("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        getChildren().add(UiStyles.headerBar(
                "Work Plans & Feedback",
                "Track weekly student work plans, approve submissions, and record mentor feedback.",
                refreshBtn));

        buildWorkPlanTable();
        buildFeedbackTable();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) ->
                loadFeedbackFor(selected));

        getChildren().add(UiStyles.card(table, buildActionBar()));
        getChildren().add(buildCreateForm());
        getChildren().add(buildFeedbackSection());

        refresh();
    }

    private void buildWorkPlanTable() {
        TableColumn<WorkPlan, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(70);

        TableColumn<WorkPlan, Long> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStudentId()));

        TableColumn<WorkPlan, Long> mentorCol = new TableColumn<>("Mentor ID");
        mentorCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getMentorId()));

        TableColumn<WorkPlan, Integer> weekCol = new TableColumn<>("Week");
        weekCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getWeek()));
        weekCol.setMaxWidth(80);

        TableColumn<WorkPlan, String> fileCol = new TableColumn<>("File Path");
        fileCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFile()));

        TableColumn<WorkPlan, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        table.getColumns().addAll(idCol, studentCol, mentorCol, weekCol, fileCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(200);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private void buildFeedbackTable() {
        TableColumn<Feedback, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(70);

        TableColumn<Feedback, Long> mentorCol = new TableColumn<>("Mentor ID");
        mentorCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getMentorId()));
        mentorCol.setMaxWidth(100);

        TableColumn<Feedback, String> commentCol = new TableColumn<>("Comments");
        commentCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getComments()));

        feedbackTable.getColumns().addAll(idCol, mentorCol, commentCol);
        feedbackTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        feedbackTable.setPrefHeight(130);
    }

    private HBox buildActionBar() {
        Button approveBtn = UiStyles.primaryButton("Approve Selected");
        approveBtn.setOnAction(e -> updateSelectedStatus("APPROVED"));

        Button revisionBtn = UiStyles.secondaryButton("Request Revision");
        revisionBtn.setOnAction(e -> updateSelectedStatus("REVISION_REQUIRED"));

        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelected());

        HBox actions = new HBox(10, approveBtn, revisionBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private VBox buildCreateForm() {
        studentIdField.setPromptText("e.g. 1");
        mentorIdField.setPromptText("e.g. 1");
        weekField.setPromptText("e.g. 1");
        fileField.setPromptText("/plans/week1.pdf");
        statusBox.getItems().addAll("SUBMITTED", "APPROVED", "REVISION_REQUIRED");
        statusBox.setValue("SUBMITTED");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);

        form.add(UiStyles.fieldLabel("Student ID"), 0, 0);
        form.add(studentIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Mentor ID"), 1, 0);
        form.add(mentorIdField, 1, 1);
        form.add(UiStyles.fieldLabel("Week"), 2, 0);
        form.add(weekField, 2, 1);
        form.add(UiStyles.fieldLabel("File Path"), 3, 0);
        form.add(fileField, 3, 1);
        form.add(UiStyles.fieldLabel("Status"), 4, 0);
        form.add(statusBox, 4, 1);

        Button createBtn = UiStyles.primaryButton("Create Work Plan");
        createBtn.setOnAction(e -> createWorkPlan());
        form.add(createBtn, 5, 1);

        return UiStyles.card(UiStyles.sectionTitle("New Work Plan"), form);
    }

    private VBox buildFeedbackSection() {
        feedbackCommentField.setPromptText("Enter mentor feedback for selected work plan...");
        HBox.setHgrow(feedbackCommentField, Priority.ALWAYS);

        Button addFeedbackBtn = UiStyles.primaryButton("Add Feedback");
        addFeedbackBtn.setOnAction(e -> addFeedback());

        HBox inputBar = new HBox(10, feedbackCommentField, addFeedbackBtn);
        inputBar.setAlignment(Pos.CENTER_LEFT);

        return UiStyles.card(feedbackHeader, feedbackTable, inputBar);
    }

    void refresh() {
        try {
            rows.setAll(context.getWorkPlanService().findAll());
            WorkPlan selected = table.getSelectionModel().getSelectedItem();
            loadFeedbackFor(selected);
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Failed", ex.getMessage());
        }
    }

    private void loadFeedbackFor(WorkPlan selected) {
        if (selected == null || selected.getId() == null) {
            feedbackHeader.setText("Mentor Feedback (select a work plan)");
            feedbackRows.clear();
            return;
        }
        feedbackHeader.setText("Mentor Feedback for Work Plan #" + selected.getId());
        try {
            List<Feedback> list = context.getFeedbackService().findByWorkPlanId(selected.getId());
            feedbackRows.setAll(list);
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Feedback Failed", ex.getMessage());
        }
    }

    private void createWorkPlan() {
        try {
            Long studentId = UiStyles.parseLongOrNull(studentIdField.getText(), "Student ID");
            Long mentorId = UiStyles.parseLongOrNull(mentorIdField.getText(), "Mentor ID");
            Integer week = UiStyles.parseIntOrNull(weekField.getText(), "Week");
            String file = fileField.getText() == null ? "" : fileField.getText().trim();
            String status = statusBox.getValue();

            WorkPlan plan = new WorkPlan(null, studentId, mentorId, week, file, status);
            context.getWorkPlanService().createWorkPlan(plan);
            studentIdField.clear();
            mentorIdField.clear();
            weekField.clear();
            fileField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Create Work Plan Failed", ex.getMessage());
        }
    }

    private void updateSelectedStatus(String status) {
        WorkPlan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a work plan first.");
            return;
        }
        try {
            selected.setStatus(status);
            context.getWorkPlanService().updateWorkPlan(selected);
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Update Failed", ex.getMessage());
        }
    }

    private void deleteSelected() {
        WorkPlan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a work plan to delete.");
            return;
        }
        try {
            context.getWorkPlanService().deleteWorkPlan(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }

    private void addFeedback() {
        WorkPlan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a work plan first.");
            return;
        }
        try {
            String comment = feedbackCommentField.getText();
            if (comment == null || comment.isBlank()) {
                throw new IllegalArgumentException("Feedback comment is required.");
            }
            Feedback feedback = new Feedback(null, selected.getId(), selected.getMentorId(), comment.trim());
            context.getFeedbackService().createFeedback(feedback);
            feedbackCommentField.clear();
            loadFeedbackFor(selected);
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Add Feedback Failed", ex.getMessage());
        }
    }
}

