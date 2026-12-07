package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * View for managing student internship placements.
 */
final class PlacementsPane extends VBox {
    private final ApplicationContext context;
    private final ObservableList<Placement> rows = FXCollections.observableArrayList();
    private final TableView<Placement> table = new TableView<>(rows);

    private final TextField studentIdField = new TextField();
    private final TextField companyIdField = new TextField();
    private final DatePicker assignmentDatePicker = new DatePicker(LocalDate.now());

    PlacementsPane(ApplicationContext context) {
        this.context = context;
        setSpacing(16);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        Button refreshBtn = UiStyles.secondaryButton("Refresh");
        refreshBtn.setOnAction(e -> refresh());

        getChildren().add(UiStyles.headerBar(
                "Internship Placements",
                "Assign students to partner companies and manage active placements.",
                refreshBtn));

        buildTable();
        getChildren().add(UiStyles.card(table, buildActionBar()));
        getChildren().add(buildCreateForm());

        refresh();
    }

    private void buildTable() {
        TableColumn<Placement, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        idCol.setMaxWidth(80);

        TableColumn<Placement, Long> studentCol = new TableColumn<>("Student ID");
        studentCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStudentId()));

        TableColumn<Placement, Long> companyCol = new TableColumn<>("Company ID");
        companyCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCompanyId()));

        TableColumn<Placement, LocalDate> dateCol = new TableColumn<>("Assignment Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getAssignmentDate()));

        table.getColumns().addAll(idCol, studentCol, companyCol, dateCol);
        UiStyles.configureTable(table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private HBox buildActionBar() {
        Button deleteBtn = UiStyles.dangerButton("Delete Selected");
        deleteBtn.setOnAction(e -> deleteSelected());

        HBox actions = new HBox(10, deleteBtn);
        actions.setAlignment(Pos.CENTER_LEFT);
        return actions;
    }

    private VBox buildCreateForm() {
        studentIdField.setPromptText("e.g. 1");
        companyIdField.setPromptText("e.g. 1");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(8);

        form.add(UiStyles.fieldLabel("Student ID"), 0, 0);
        form.add(studentIdField, 0, 1);
        form.add(UiStyles.fieldLabel("Company ID"), 1, 0);
        form.add(companyIdField, 1, 1);
        form.add(UiStyles.fieldLabel("Assignment Date"), 2, 0);
        form.add(assignmentDatePicker, 2, 1);

        Button createBtn = UiStyles.primaryButton("Assign Placement");
        createBtn.setOnAction(e -> createPlacement());
        form.add(createBtn, 3, 1);

        return UiStyles.card(UiStyles.sectionTitle("New Placement"), form);
    }

    void refresh() {
        try {
            rows.setAll(context.getPlacementService().findAll());
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Load Failed", ex.getMessage());
        }
    }

    private void createPlacement() {
        try {
            Long studentId = UiStyles.parseLongOrNull(studentIdField.getText(), "Student ID");
            Long companyId = UiStyles.parseLongOrNull(companyIdField.getText(), "Company ID");
            LocalDate date = assignmentDatePicker.getValue() != null
                    ? assignmentDatePicker.getValue()
                    : LocalDate.now();

            Placement placement = new Placement(null, studentId, companyId, date);
            context.getPlacementService().createPlacement(placement);
            studentIdField.clear();
            companyIdField.clear();
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Create Placement Failed", ex.getMessage());
        }
    }

    private void deleteSelected() {
        Placement selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiStyles.showInfo(this, "No Selection", "Please select a placement to delete.");
            return;
        }
        try {
            context.getPlacementService().deletePlacement(selected.getId());
            refresh();
        } catch (RuntimeException ex) {
            UiStyles.showError(this, "Delete Failed", ex.getMessage());
        }
    }
}

