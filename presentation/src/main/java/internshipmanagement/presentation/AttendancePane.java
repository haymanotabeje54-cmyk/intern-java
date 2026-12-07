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
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;

/**
 * View for recording and managing student internship attendance.
 */
final class AttendancePane extends VBox {
    private final ApplicationContext context;
    private final ObservableList<Attendance> rows = FXCollections.observableArrayList();
    private final TableView<Attendance> table = new TableView<>(rows);
    private final ComboBox<String> statusFilter = new ComboBox<>();

    private final TextField studentIdField = new TextField();
    private final TextField supervisorIdField = new TextField();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final ComboBox<String> statusBox = new ComboBox<>();

    AttendancePane(ApplicationContext context) {
        this.context = context;
        setSpacing(16);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        statusFilter.getItems().addAll("ALL", "PRESENT", "ABSENT", "LATE", "EXCUSED");
        statusFilter.setValue("ALL");
        statusFilter.setOnAction(e -> refresh());

        Button refreshBtn = UiStyles.secondaryButton("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        HBox filterBar = new HBox(8, UiStyles.fieldLabel("Filter Status:"), statusFilter, refreshBtn);
        filterBar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().add(UiStyles.headerBar(
                "Attendance",
                "Record daily internship attendance and update attendance statuses.",
                filterBar));

        buildTable();
        getChildren().add(UiStyles.card(table, buildActionBar()));
        getChildren().add(buildCreateForm());

        refresh();
    }

    private void buildTable() {
        TableColumn<Attendance, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(80);

        TableColumn<Attendance, Long> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStudentId()));

        TableColumn<Attendance, Long> supervisorCol = new TableColumn<>("Supervisor ID");
        supervisorCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getSupervisorId()));

        TableColumn<Attendance, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getDate()));

        TableColumn<Attendance, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        table.getColumns().addAll(idCol, studentCol, supervisorCol, dateCol, statusCol);
        UiStyles.configureTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private HBox buildActionBar() {
        Button presentBtn = UiStyles.primaryButton("Mark Present");
        presentBtn.setOnAction(e -> updateSelectedStatus("PRESENT"));

        Button absentBtn = UiStyles.secondaryButton("Mark Absent");
        absentBtn.setOnAction(e -> updateSelectedStatus("ABSENT"));

        Button excusedBtn = UiStyles.secondaryButton("Mark Excused");
        excusedBtn.setOnAction(e -> updateSelectedStatus("EXCUSED"));

        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelected());

        HBox actions = new HBox(10, presentBtn, absentBtn, excusedBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private VBox buildCreateForm() {
        studentIdField.setPromptText("e.g. 1");
        supervisorIdField.setPromptText("e.g. 1");
        statusBox.getItems().addAll("PRESENT", "ABSENT", "LATE", "EXCUSED");
        statusBox.setValue("PRESENT");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(8);

        form.add(UiStyles.fieldLabel("Student ID"), 0, 0);
        form.add(studentIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Supervisor ID"), 1, 0);
        form.add(supervisorIdField, 1, 1);
        form.add(UiStyles.fieldLabel("Date"), 2, 0);
        form.add(datePicker, 2, 1);
        form.add(UiStyles.fieldLabel("Status"), 3, 0);
        form.add(statusBox, 3, 1);

        Button recordBtn = UiStyles.primaryButton("Record Attendance");
        recordBtn.setOnAction(e -> recordAttendance());
        form.add(recordBtn, 4, 1);

        return UiStyles.card(UiStyles.sectionTitle("Record Attendance"), form);
    }

    void refresh() {
        try {
            String filter = statusFilter.getValue();
            List<Attendance> list = (filter == null || "ALL".equals(filter))
                    ? context.getAttendanceService().findAll()
                    : context.getAttendanceService().findByStatus(filter);
            rows.setAll(list);
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Failed", ex.getMessage());
        }
    }

    private void recordAttendance() {
        try {
            Long studentId = UiStyles.parseLongOrNull(studentIdField.getText(), "Student ID");
            Long supervisorId = UiStyles.parseLongOrNull(supervisorIdField.getText(), "Supervisor ID");
            LocalDate date = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();
            String status = statusBox.getValue();

            Attendance attendance = new Attendance(null, studentId, supervisorId, date, status);
            context.getAttendanceService().recordAttendance(attendance);
            studentIdField.clear();
            supervisorIdField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Record Attendance Failed", ex.getMessage());
        }
    }

    private void updateSelectedStatus(String status) {
        Attendance selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select an attendance record first.");
            return;
        }
        try {
            selected.setStatus(status);
            context.getAttendanceService().updateAttendance(selected);
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Update Failed", ex.getMessage());
        }
    }

    private void deleteSelected() {
        Attendance selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select an attendance record to delete.");
            return;
        }
        try {
            context.getAttendanceService().deleteAttendance(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }
}

