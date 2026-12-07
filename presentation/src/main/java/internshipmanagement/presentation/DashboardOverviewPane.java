package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Live overview dashboard displaying summary counts from application services.
 */
final class DashboardOverviewPane extends ScrollPane {
    private final ApplicationContext context;
    private final AuthenticatedUser currentUser;

    private final Label applicationsCount = metricValueLabel();
    private final Label applicationsDetail = metricDetailLabel();
    private final Label placementsCount = metricValueLabel();
    private final Label placementsDetail = metricDetailLabel();
    private final Label workPlansCount = metricValueLabel();
    private final Label workPlansDetail = metricDetailLabel();
    private final Label attendanceCount = metricValueLabel();
    private final Label attendanceDetail = metricDetailLabel();
    private final Label evaluationsCount = metricValueLabel();
    private final Label evaluationsDetail = metricDetailLabel();
    private final Label notificationsCount = metricValueLabel();
    private final Label notificationsDetail = metricDetailLabel();
    private final Label statusBanner = new Label();

    DashboardOverviewPane(ApplicationContext context, AuthenticatedUser currentUser) {
        this.context = context;
        this.currentUser = currentUser;

        setFitToWidth(true);
        setPannable(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        setStyle("-fx-background-color: transparent; -fx-background: " + UiStyles.BG_APP + ";");

        Button refreshButton = UiStyles.secondaryButton("Refresh");
        refreshButton.setOnAction(event -> refresh());

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(18);
        grid.getColumnConstraints().addAll(createColumn(), createColumn());

        grid.add(createMetricCard("Internship Applications", applicationsCount, applicationsDetail), 0, 0);
        grid.add(createMetricCard("Active Placements", placementsCount, placementsDetail), 1, 0);
        grid.add(createMetricCard("Work Plans", workPlansCount, workPlansDetail), 0, 1);
        grid.add(createMetricCard("Attendance Records", attendanceCount, attendanceDetail), 1, 1);
        grid.add(createMetricCard("Company Evaluations", evaluationsCount, evaluationsDetail), 0, 2);
        grid.add(createMetricCard("Notifications", notificationsCount, notificationsDetail), 1, 2);

        statusBanner.setWrapText(true);
        statusBanner.setStyle("-fx-font-size: 12px; -fx-text-fill: " + UiStyles.TEXT_MUTED + ";");

        VBox content = new VBox(
                18,
                UiStyles.headerBar(
                        "Dashboard overview",
                        "Live statistics from the internship management database.",
                        refreshButton),
                grid,
                statusBanner);
        content.setPadding(new Insets(28));
        content.setFillWidth(true);
        setContent(content);

        refresh();
    }

    void refresh() {
        try {
            var applications = context.getApplicationService().findAll();
            long pendingApps = applications.stream()
                    .filter(a -> "PENDING".equalsIgnoreCase(a.getStatus()))
                    .count();
            applicationsCount.setText(String.valueOf(applications.size()));
            applicationsDetail.setText(pendingApps + " pending review");

            var placements = context.getPlacementService().findAll();
            var companies = context.getCompanyService().findAll();
            placementsCount.setText(String.valueOf(placements.size()));
            placementsDetail.setText("Across " + companies.size() + " partner companies");

            var workPlans = context.getWorkPlanService().findAll();
            long approvedPlans = workPlans.stream()
                    .filter(wp -> "APPROVED".equalsIgnoreCase(wp.getStatus()))
                    .count();
            workPlansCount.setText(String.valueOf(workPlans.size()));
            workPlansDetail.setText(approvedPlans + " approved");

            var attendance = context.getAttendanceService().findAll();
            long presentCount = attendance.stream()
                    .filter(att -> "PRESENT".equalsIgnoreCase(att.getStatus()))
                    .count();
            attendanceCount.setText(String.valueOf(attendance.size()));
            attendanceDetail.setText(presentCount + " marked present");

            var evaluations = context.getCompanyEvaluationService().findAll();
            var results = context.getResultService().findAll();
            evaluationsCount.setText(String.valueOf(evaluations.size()));
            evaluationsDetail.setText(results.size() + " final results recorded");

            var notifications = currentUser.id() != null
                    ? context.getNotificationService().findByUserId(currentUser.id())
                    : context.getNotificationService().findAll();
            long unreadCount = notifications.stream()
                    .filter(n -> "UNREAD".equalsIgnoreCase(n.getStatus()))
                    .count();
            notificationsCount.setText(String.valueOf(notifications.size()));
            notificationsDetail.setText(unreadCount + " unread for your account");

            statusBanner.setText("Connected to database. All metrics up to date.");
        } catch (RuntimeException ex) {
            statusBanner.setText("Unable to load live metrics: " + ex.getMessage());
        }
    }

    private static ColumnConstraints createColumn() {
        ColumnConstraints col = new ColumnConstraints();
        col.setPercentWidth(50);
        col.setHgrow(Priority.ALWAYS);
        return col;
    }

    private static Label metricValueLabel() {
        Label label = new Label("0");
        label.setStyle(
                "-fx-font-size: 28px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + UiStyles.ACCENT_BLUE + ";");
        return label;
    }

    private static Label metricDetailLabel() {
        Label label = new Label("");
        label.setWrapText(true);
        label.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: " + UiStyles.TEXT_MUTED + ";");
        return label;
    }

    private static VBox createMetricCard(String title, Label valueLabel, Label detailLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setWrapText(true);
        titleLabel.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + UiStyles.TEXT_SECONDARY + ";");

        VBox card = new VBox(10, titleLabel, valueLabel, detailLabel);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setMinHeight(130);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: " + UiStyles.BG_CARD + ";"
                        + "-fx-background-radius: 10px;"
                        + "-fx-border-color: " + UiStyles.BORDER_COLOR + ";"
                        + "-fx-border-radius: 10px;");
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}

