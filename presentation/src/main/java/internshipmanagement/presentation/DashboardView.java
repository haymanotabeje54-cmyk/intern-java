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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Main authenticated dashboard shell with sidebar navigation and live feature views.
 */
public final class DashboardView extends BorderPane {
    private static final String NAV_INACTIVE_STYLE =
            "-fx-background-color: transparent;"
                    + "-fx-text-fill: #334155;"
                    + "-fx-font-size: 13px;"
                    + "-fx-background-radius: 6px;"
                    + "-fx-cursor: hand;";
    private static final String NAV_ACTIVE_STYLE =
            "-fx-background-color: #EFF6FF;"
                    + "-fx-text-fill: #1D4ED8;"
                    + "-fx-font-size: 13px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-background-radius: 6px;"
                    + "-fx-cursor: hand;";

    private final AuthenticationSession authenticationSession;
    private final ApplicationContext applicationContext;
    private final Predicate<AuthenticationSession> onLogout;
    private final Runnable onSessionInvalidated;
    private final Map<String, Button> navigationButtons = new LinkedHashMap<>();

    private Label welcomeLabel;
    private DashboardOverviewPane overviewPane;
    private ApplicationsPane applicationsPane;
    private PlacementsPane placementsPane;
    private WorkPlansPane workPlansPane;
    private AttendancePane attendancePane;
    private EvaluationsPane evaluationsPane;
    private NotificationsPane notificationsPane;
    private AccountPane accountPane;

    /**
     * Creates the dashboard using the authenticated session, application context,
     * and session lifecycle callbacks.
     *
     * @param authenticationSession authenticated session
     * @param applicationContext initialized application services
     * @param onLogout handler that invalidates the session and returns whether
     *                 it succeeded
     * @param onSessionInvalidated callback invoked when the session is invalidated
     *                             (e.g. after password change)
     * @throws IllegalArgumentException if any argument is null
     */
    public DashboardView(
            AuthenticationSession authenticationSession,
            ApplicationContext applicationContext,
            Predicate<AuthenticationSession> onLogout,
            Runnable onSessionInvalidated
    ) {
        if (authenticationSession == null) {
            throw new IllegalArgumentException(
                    "authenticationSession must not be null");
        }
        if (applicationContext == null) {
            throw new IllegalArgumentException(
                    "applicationContext must not be null");
        }
        if (onLogout == null) {
            throw new IllegalArgumentException("onLogout must not be null");
        }
        if (onSessionInvalidated == null) {
            throw new IllegalArgumentException(
                    "onSessionInvalidated must not be null");
        }
        this.authenticationSession = authenticationSession;
        this.applicationContext = applicationContext;
        this.onLogout = onLogout;
        this.onSessionInvalidated = onSessionInvalidated;

        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");
        setTop(createHeader(authenticationSession.user()));
        setLeft(createSidebar());
        setPrefSize(1080, 700);

        selectSection("Dashboard");
    }

    private HBox createHeader(AuthenticatedUser authenticatedUser) {
        Label title = new Label("Student Internship Management System");
        title.setStyle(
                "-fx-font-size: 19px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + UiStyles.TEXT_PRIMARY + ";");

        welcomeLabel = new Label(formatWelcomeText(authenticatedUser.name()));
        welcomeLabel.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: #526174;");

        VBox identity = new VBox(5, title, welcomeLabel);
        HBox.setHgrow(identity, Priority.ALWAYS);

        Button logoutButton = UiStyles.dangerButton("Logout");
        logoutButton.setPadding(new Insets(10, 20, 10, 20));
        logoutButton.setOnAction(event -> requestLogout());

        HBox header = new HBox(20, identity, logoutButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 28, 18, 28));
        header.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: transparent transparent #E2E8F0 transparent;");
        return header;
    }

    private static String formatWelcomeText(String name) {
        if (name == null || name.isBlank()) {
            return "Welcome, there";
        }
        return "Welcome, " + name;
    }

    private VBox createSidebar() {
        Label navigationHeading = new Label("NAVIGATION");
        navigationHeading.setStyle(
                "-fx-font-size: 11px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #64748B;"
                        + "-fx-letter-spacing: 1.2px;");

        VBox navigation = new VBox(8);
        navigation.getChildren().add(navigationHeading);
        navigation.getChildren().addAll(
                createNavigationButton("Dashboard"),
                createNavigationButton("Internship Applications"),
                createNavigationButton("Placements"),
                createNavigationButton("Work Plans"),
                createNavigationButton("Attendance"),
                createNavigationButton("Evaluations"),
                createNavigationButton("Notifications"),
                createNavigationButton("Account"));

        navigation.setAlignment(Pos.TOP_LEFT);
        navigation.setPadding(new Insets(24, 16, 24, 16));
        navigation.setPrefWidth(238);
        navigation.setMinWidth(190);
        navigation.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: transparent #E2E8F0 transparent transparent;");
        return navigation;
    }

    private Button createNavigationButton(String label) {
        Button button = new Button(label);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(11, 12, 11, 12));
        button.setStyle(NAV_INACTIVE_STYLE);
        button.setOnAction(event -> selectSection(label));
        navigationButtons.put(label, button);
        return button;
    }

    private void selectSection(String section) {
        navigationButtons.forEach((name, button) ->
                button.setStyle(name.equals(section) ? NAV_ACTIVE_STYLE : NAV_INACTIVE_STYLE));

        Node view = switch (section) {
            case "Dashboard" -> {
                if (overviewPane == null) {
                    overviewPane = new DashboardOverviewPane(
                            applicationContext, authenticationSession.user());
                } else {
                    overviewPane.refresh();
                }
                yield overviewPane;
            }
            case "Internship Applications" -> {
                if (applicationsPane == null) {
                    applicationsPane = new ApplicationsPane(applicationContext);
                } else {
                    applicationsPane.refresh();
                }
                yield applicationsPane;
            }
            case "Placements" -> {
                if (placementsPane == null) {
                    placementsPane = new PlacementsPane(applicationContext);
                } else {
                    placementsPane.refresh();
                }
                yield placementsPane;
            }
            case "Work Plans" -> {
                if (workPlansPane == null) {
                    workPlansPane = new WorkPlansPane(applicationContext);
                } else {
                    workPlansPane.refresh();
                }
                yield workPlansPane;
            }
            case "Attendance" -> {
                if (attendancePane == null) {
                    attendancePane = new AttendancePane(applicationContext);
                } else {
                    attendancePane.refresh();
                }
                yield attendancePane;
            }
            case "Evaluations" -> {
                if (evaluationsPane == null) {
                    evaluationsPane = new EvaluationsPane(applicationContext);
                } else {
                    evaluationsPane.refresh();
                }
                yield evaluationsPane;
            }
            case "Notifications" -> {
                if (notificationsPane == null) {
                    notificationsPane = new NotificationsPane(
                            applicationContext, authenticationSession.user());
                } else {
                    notificationsPane.refresh();
                }
                yield notificationsPane;
            }
            case "Account" -> {
                if (accountPane == null) {
                    accountPane = new AccountPane(
                            applicationContext,
                            authenticationSession,
                            updatedUser -> welcomeLabel.setText(formatWelcomeText(updatedUser.name())),
                            onSessionInvalidated);
                }
                yield accountPane;
            }
            default -> throw new IllegalArgumentException("Unknown section: " + section);
        };

        setCenter(view);
    }

    private void requestLogout() {
        if (!onLogout.test(authenticationSession)) {
            showLogoutFailure();
        }
    }

    private void showLogoutFailure() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Logout not confirmed");
        alert.setHeaderText("The session was not confirmed as invalidated.");
        alert.setContentText(
                "The application has not marked you as logged out. "
                        + "Please try again before continuing.");
        showAlert(alert);
    }

    private void showAlert(Alert alert) {
        Scene scene = getScene();
        if (scene != null) {
            Window owner = scene.getWindow();
            if (owner != null) {
                alert.initOwner(owner);
            }
        }
        alert.showAndWait();
    }
}
