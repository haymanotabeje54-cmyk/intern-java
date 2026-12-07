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
 * View for creating, filtering, updating, and deleting internship applications.
 */
final class ApplicationsPane extends VBox {
    private final ApplicationContext context;
    private final ObservableList<Application> rows = FXCollections.observableArrayList();
    private final TableView<Application> table = new TableView<>(rows);
    private final ComboBox<String> statusFilter = new ComboBox<>();

    private final TextField studentIdField = new TextField();
    private final TextField companyIdField = new TextField();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());

    ApplicationsPane(ApplicationContext context) {
        this.context = context;
        setSpacing(16);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        statusFilter.getItems().addAll("ALL", "PENDING", "APPROVED", "REJECTED");
        statusFilter.setValue("ALL");
        statusFilter.setOnAction(e -> refresh());

        Button refreshBtn = UiStyles.secondaryButton("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        HBox filterBar = new HBox(8, UiStyles.fieldLabel("Filter Status:"), statusFilter, refreshBtn);
        filterBar.setAlignment(Pos.CENTER_RIGHT);

        getChildren().add(UiStyles.headerBar(
                "Internship Applications",
                "Review student applications, update approval statuses, or submit a new application.",
                filterBar));

        buildTable();
        getChildren().add(UiStyles.card(table, buildActionBar()));
        getChildren().add(buildCreateForm());

        refresh();
    }

    private void buildTable() {
        TableColumn<Application, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(80);

        TableColumn<Application, Long> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStudentId()));

        TableColumn<Application, Long> companyCol = new TableColumn<>("Company ID");
        companyCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCompanyId()));

        TableColumn<Application, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        TableColumn<Application, LocalDate> dateCol = new TableColumn<>("Application Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getApplicationDate()));

        table.getColumns().addAll(idCol, studentCol, companyCol, statusCol, dateCol);
        UiStyles.configureTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private HBox buildActionBar() {
        Button approveBtn = UiStyles.primaryButton("Approve Selected");
        approveBtn.setOnAction(e -> updateSelectedStatus("APPROVED"));

        Button rejectBtn = UiStyles.secondaryButton("Reject Selected");
        rejectBtn.setOnAction(e -> updateSelectedStatus("REJECTED"));

        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelected());

        HBox actions = new HBox(10, approveBtn, rejectBtn, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private VBox buildCreateForm() {
        studentIdField.setPromptText("e.g. 1");
        companyIdField.setPromptText("e.g. 1");
        statusBox.getItems().addAll("PENDING", "APPROVED", "REJECTED");
        statusBox.setValue("PENDING");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(8);

        form.add(UiStyles.fieldLabel("Student ID"), 0, 0);
        form.add(studentIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Company ID"), 1, 0);
        form.add(companyIdField, 1, 1);
        form.add(UiStyles.fieldLabel("Status"), 2, 0);
        form.add(statusBox, 2, 1);
        form.add(UiStyles.fieldLabel("Application Date"), 3, 0);
        form.add(datePicker, 3, 1);

        Button createBtn = UiStyles.primaryButton("Submit Application");
        createBtn.setOnAction(e -> createApplication());
        form.add(createBtn, 4, 1);

        return UiStyles.card(UiStyles.sectionTitle("New Application"), form);
    }

    void refresh() {
        try {
            String filter = statusFilter.getValue();
            List<Application> list = (filter == null || "ALL".equals(filter))
                    ? context.getApplicationService().findAll()
                    : context.getApplicationService().findByStatus(filter);
            rows.setAll(list);
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Failed", ex.getMessage());
        }
    }

    private void createApplication() {
        try {
            Long studentId = UiStyles.parseLongOrNull(studentIdField.getText(), "Student ID");
            Long companyId = UiStyles.parseLongOrNull(companyIdField.getText(), "Company ID");
            String status = statusBox.getValue();
            LocalDate date = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();

            Application app = new Application(null, studentId, companyId, status, date);
            context.getApplicationService().createApplication(app);
            studentIdField.clear();
            companyIdField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Create Application Failed", ex.getMessage());
        }
    }

    private void updateSelectedStatus(String newStatus) {
        Application selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select an application first.");
            return;
        }
        try {
            selected.setStatus(newStatus);
            context.getApplicationService().updateApplication(selected);
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Update Failed", ex.getMessage());
        }
    }

    private void deleteSelected() {
        Application selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select an application to delete.");
            return;
        }
        try {
            context.getApplicationService().deleteApplication(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }
}

