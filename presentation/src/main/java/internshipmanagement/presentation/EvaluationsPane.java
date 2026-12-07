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
import javafx.scene.control.DatePicker;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * View for managing company evaluations and final internship results.
 */
final class EvaluationsPane extends VBox {
    private final ApplicationContext context;

    private final ObservableList<CompanyEvaluation> evalRows = FXCollections.observableArrayList();
    private final TableView<CompanyEvaluation> evalTable = new TableView<>(evalRows);
    private final TextField evalStudentIdField = new TextField();
    private final TextField evalSupervisorIdField = new TextField();
    private final DatePicker evalDatePicker = new DatePicker(LocalDate.now());
    private final TextField evalScoresField = new TextField();
    private final TextField evalFeedbackField = new TextField();

    private final ObservableList<Result> resultRows = FXCollections.observableArrayList();
    private final TableView<Result> resultTable = new TableView<>(resultRows);
    private final TextField resultStudentIdField = new TextField();
    private final TextField resultDetailsField = new TextField();
    private final DatePicker resultDatePicker = new DatePicker(LocalDate.now());

    EvaluationsPane(ApplicationContext context) {
        this.context = context;
        setSpacing(16);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        Button refreshBtn = UiStyles.secondaryButton("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        getChildren().add(UiStyles.headerBar(
                "Evaluations & Results",
                "Manage company supervisor evaluations and final internship results.",
                refreshBtn));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("Company Evaluations", buildEvaluationsTab()),
                new Tab("Final Results", buildResultsTab()));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        getChildren().add(tabs);

        refresh();
    }

    private VBox buildEvaluationsTab() {
        TableColumn<CompanyEvaluation, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(70);

        TableColumn<CompanyEvaluation, Long> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStudentId()));

        TableColumn<CompanyEvaluation, Long> supervisorCol = new TableColumn<>("Supervisor ID");
        supervisorCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSupervisorId()));

        TableColumn<CompanyEvaluation, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getEvaluationDate()));

        TableColumn<CompanyEvaluation, String> scoresCol = new TableColumn<>("Scores");
        scoresCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getScores()));

        TableColumn<CompanyEvaluation, String> feedbackCol = new TableColumn<>("Feedback");
        feedbackCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFeedback()));

        evalTable.getColumns().addAll(idCol, studentCol, supervisorCol, dateCol, scoresCol, feedbackCol);
        UiStyles.configureTable(evalTable);

        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelectedEvaluation());
        HBox actions = new HBox(10, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        evalStudentIdField.setPromptText("e.g. 1");
        evalSupervisorIdField.setPromptText("e.g. 1");
        evalScoresField.setPromptText("e.g. Technical: 90, Teamwork: 95");
        evalFeedbackField.setPromptText("Overall supervisor feedback...");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(UiStyles.fieldLabel("Student ID"), 0, 0);
        form.add(evalStudentIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Supervisor ID"), 1, 0);
        form.add(evalSupervisorIdField, 1, 1);
        form.add(UiStyles.fieldLabel("Date"), 2, 0);
        form.add(evalDatePicker, 2, 1);
        form.add(UiStyles.fieldLabel("Scores"), 3, 0);
        form.add(evalScoresField, 3, 1);
        form.add(UiStyles.fieldLabel("Feedback"), 4, 0);
        form.add(evalFeedbackField, 4, 1);

        Button saveBtn = UiStyles.primaryButton("Save Evaluation");
        saveBtn.setOnAction(e -> saveEvaluation());
        form.add(saveBtn, 5, 1);

        VBox content = new VBox(14, UiStyles.card(evalTable, actions), UiStyles.card(UiStyles.sectionTitle("New Evaluation"), form));
        content.setPadding(new Insets(14, 0, 0, 0));
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    private VBox buildResultsTab() {
        TableColumn<Result, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(70);

        TableColumn<Result, Long> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStudentId()));

        TableColumn<Result, String> detailsCol = new TableColumn<>("Result Details");
        detailsCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getResultDetails()));

        TableColumn<Result, LocalDate> dateCol = new TableColumn<>("Submission Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSubmissionDate()));

        resultTable.getColumns().addAll(idCol, studentCol, detailsCol, dateCol);
        UiStyles.configureTable(resultTable);

        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelectedResult());
        HBox actions = new HBox(10, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        resultStudentIdField.setPromptText("e.g. 1");
        resultDetailsField.setPromptText("e.g. Grade: A, Passed with distinction");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(UiStyles.fieldLabel("Student ID"), 0, 0);
        form.add(resultStudentIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Result Details"), 1, 0);
        form.add(resultDetailsField, 1, 1);
        form.add(UiStyles.fieldLabel("Submission Date"), 2, 0);
        form.add(resultDatePicker, 2, 1);

        Button createBtn = UiStyles.primaryButton("Record Result");
        createBtn.setOnAction(e -> createResult());
        form.add(createBtn, 3, 1);

        VBox content = new VBox(14, UiStyles.card(resultTable, actions), UiStyles.card(UiStyles.sectionTitle("Record Final Result"), form));
        content.setPadding(new Insets(14, 0, 0, 0));
        VBox.setVgrow(content, Priority.ALWAYS);
        return content;
    }

    void refresh() {
        try {
            evalRows.setAll(context.getCompanyEvaluationService().findAll());
            resultRows.setAll(context.getResultService().findAll());
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Failed", ex.getMessage());
        }
    }

    private void saveEvaluation() {
        try {
            Long studentId = UiStyles.parseLongOrNull(evalStudentIdField.getText(), "Student ID");
            Long supervisorId = UiStyles.parseLongOrNull(evalSupervisorIdField.getText(), "Supervisor ID");
            LocalDate date = evalDatePicker.getValue() != null ? evalDatePicker.getValue() : LocalDate.now();
            String scores = evalScoresField.getText() == null ? "" : evalScoresField.getText().trim();
            String feedback = evalFeedbackField.getText() == null ? "" : evalFeedbackField.getText().trim();

            CompanyEvaluation evaluation = new CompanyEvaluation(
                    null, studentId, supervisorId, date, scores, feedback);
            context.getCompanyEvaluationService().saveEvaluation(evaluation);
            evalStudentIdField.clear();
            evalSupervisorIdField.clear();
            evalScoresField.clear();
            evalFeedbackField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Save Evaluation Failed", ex.getMessage());
        }
    }

    private void deleteSelectedEvaluation() {
        CompanyEvaluation selected = evalTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select an evaluation to delete.");
            return;
        }
        try {
            context.getCompanyEvaluationService().deleteEvaluation(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }

    private void createResult() {
        try {
            Long studentId = UiStyles.parseLongOrNull(resultStudentIdField.getText(), "Student ID");
            String details = resultDetailsField.getText() == null ? "" : resultDetailsField.getText().trim();
            LocalDate date = resultDatePicker.getValue() != null ? resultDatePicker.getValue() : LocalDate.now();

            Result result = new Result(null, studentId, details, date);
            context.getResultService().createResult(result);
            resultStudentIdField.clear();
            resultDetailsField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Record Result Failed", ex.getMessage());
        }
    }

    private void deleteSelectedResult() {
        Result selected = resultTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a result to delete.");
            return;
        }
        try {
            context.getResultService().deleteResult(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }
}

