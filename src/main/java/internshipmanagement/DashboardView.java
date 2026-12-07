package internshipmanagement;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.function.Predicate;

/**
 * Presents a sample dashboard for an authenticated user.
 */
public final class DashboardView extends BorderPane {
    private final AuthenticationSession authenticationSession;
    private final Predicate<AuthenticationSession> onLogout;

    /**
     * Creates the dashboard using the authenticated session and a logout
     * handler that reports whether session invalidation succeeded.
     *
     * @param authenticationSession authenticated session
     * @param onLogout handler that invalidates the session and returns whether
     *                 it succeeded
     * @throws IllegalArgumentException if either argument is null
     */
    public DashboardView(
            AuthenticationSession authenticationSession,
            Predicate<AuthenticationSession> onLogout
    ) {
        if (authenticationSession == null) {
            throw new IllegalArgumentException(
                    "authenticationSession must not be null");
        }
        if (onLogout == null) {
            throw new IllegalArgumentException("onLogout must not be null");
        }
        this.authenticationSession = authenticationSession;
        this.onLogout = onLogout;

        setStyle("-fx-background-color: #F3F6FB;");
        setTop(createHeader(authenticationSession.user()));
        setLeft(createSidebar());
        setCenter(createDashboardContent());
        setPrefSize(1000, 650);
    }

    private HBox createHeader(AuthenticatedUser authenticatedUser) {
        Label title = new Label("Student Internship Management System");
        title.setStyle(
                "-fx-font-size: 19px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #14213D;");

        String name = authenticatedUser.name();
        if (name == null || name.isBlank()) {
            name = "there";
        }
        Label welcome = new Label("Welcome, " + name);
        welcome.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: #526174;");

        VBox identity = new VBox(5, title, welcome);
        HBox.setHgrow(identity, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle(
                "-fx-background-color: #B42318;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 10px 20px;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-cursor: hand;");
        logoutButton.setOnAction(event -> requestLogout());

        HBox header = new HBox(20, identity, logoutButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 28, 18, 28));
        header.setStyle(
                "-fx-background-color: white;"
                        + "-fx-border-color: transparent transparent #E2E8F0 transparent;");
        return header;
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
        button.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: #334155;"
                        + "-fx-font-size: 13px;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-cursor: hand;");
        button.setOnAction(event -> showPlaceholder(label));
        return button;
    }

    private ScrollPane createDashboardContent() {
        Label heading = new Label("Dashboard overview");
        heading.setStyle(
                "-fx-font-size: 25px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #14213D;");

        Label description = new Label(
                "Sample data only. These values are not live database statistics.");
        description.setWrapText(true);
        description.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-text-fill: #64748B;");

        GridPane summaryCards = new GridPane();
        summaryCards.setHgap(18);
        summaryCards.setVgap(18);
        summaryCards.getColumnConstraints().addAll(
                createFlexibleColumn(),
                createFlexibleColumn());
        summaryCards.add(createSummaryCard("Internship Applications"), 0, 0);
        summaryCards.add(createSummaryCard("Active Internships"), 1, 0);
        summaryCards.add(createSummaryCard("Attendance"), 0, 1);
        summaryCards.add(createSummaryCard("Evaluations"), 1, 1);

        VBox content = new VBox(18, heading, description, summaryCards);
        content.setPadding(new Insets(34));
        content.setFillWidth(true);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-background: #F3F6FB;");
        return scrollPane;
    }

    private ColumnConstraints createFlexibleColumn() {
        ColumnConstraints constraints = new ColumnConstraints();
        constraints.setPercentWidth(50);
        constraints.setHgrow(Priority.ALWAYS);
        return constraints;
    }

    private VBox createSummaryCard(String title) {
        Label cardTitle = new Label(title);
        cardTitle.setWrapText(true);
        cardTitle.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #334155;");

        Label sampleValue = new Label("Sample");
        sampleValue.setStyle(
                "-fx-font-size: 27px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #2563EB;");

        Label sampleNote = new Label("Placeholder value - not live data");
        sampleNote.setWrapText(true);
        sampleNote.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: #64748B;");

        VBox card = new VBox(12, cardTitle, sampleValue, sampleNote);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(22));
        card.setMinHeight(150);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 10px;"
                        + "-fx-border-color: #E2E8F0;"
                        + "-fx-border-radius: 10px;");
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void showPlaceholder(String feature) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Feature placeholder");
        alert.setHeaderText(feature);
        alert.setContentText(
                feature + " is an informational placeholder in this phase.");
        showAlert(alert);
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
