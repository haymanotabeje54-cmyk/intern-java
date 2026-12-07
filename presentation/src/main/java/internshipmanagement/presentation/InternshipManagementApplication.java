package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * JavaFX entry point for the Student Internship Tracking Management System.
 */
public class InternshipManagementApplication extends Application {
    private static final String APPLICATION_TITLE =
            "Student Internship Tracking Management System";
    private static final String DATABASE_UNAVAILABLE_MESSAGE =
            "Unable to connect to the internship database. "
                    + "Please ensure MySQL is running and the application's "
                    + "database settings are configured.";

    private ApplicationContext applicationContext;

    /**
     * Initializes application services and displays the welcome screen.
     *
     * @param primaryStage primary JavaFX application window
     */
    @Override
    public void start(Stage primaryStage) {
        boolean databaseAvailable = true;
        try {
            applicationContext = new ApplicationContext();
        } catch (IllegalStateException initializationFailure) {
            applicationContext = null;
            databaseAvailable = false;
        }

        primaryStage.setTitle(APPLICATION_TITLE);
        primaryStage.setWidth(1000);
        primaryStage.setHeight(650);
        primaryStage.setResizable(true);
        showWelcomeScreen(primaryStage);
        primaryStage.show();

        if (!databaseAvailable) {
            showDatabaseUnavailableAlert(primaryStage);
        }
    }

    private void showWelcomeScreen(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F3F6FB;");

        Label brand = new Label("STUDENT INTERNSHIP MANAGEMENT");
        brand.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #334155;"
                        + "-fx-letter-spacing: 1.2px;");
        HBox topBar = new HBox(brand);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(24, 56, 24, 56));
        root.setTop(topBar);

        Label eyebrow = new Label("WELCOME");
        eyebrow.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #2563EB;"
                        + "-fx-letter-spacing: 1.5px;");

        Label heading = new Label("Student Internship Management System");
        heading.setWrapText(true);
        heading.setStyle(
                "-fx-font-size: 36px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #14213D;");

        Label description = new Label(
                "Manage student internships, placements, attendance, and evaluations.");
        description.setWrapText(true);
        description.setStyle(
                "-fx-font-size: 17px;"
                        + "-fx-text-fill: #526174;"
                        + "-fx-line-spacing: 5px;");

        Button continueButton = new Button("Continue");
        continueButton.setDefaultButton(true);
        continueButton.setStyle(
                "-fx-background-color: #2563EB;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 12px 30px;"
                        + "-fx-background-radius: 7px;"
                        + "-fx-cursor: hand;");
        continueButton.setOnAction(
                event -> showLoginScreen(primaryStage));

        VBox welcomeCard = new VBox(20, eyebrow, heading, description, continueButton);
        welcomeCard.setAlignment(Pos.CENTER_LEFT);
        welcomeCard.setPadding(new Insets(52));
        welcomeCard.setMaxWidth(760);
        welcomeCard.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 14px;"
                        + "-fx-effect: dropshadow(gaussian, rgba(20, 33, 61, 0.12),"
                        + " 28, 0, 0, 10);");

        StackPane content = new StackPane(welcomeCard);
        content.setPadding(new Insets(32, 56, 56, 56));
        root.setCenter(content);

        primaryStage.setScene(new Scene(root));
    }

    private void showLoginScreen(Stage primaryStage) {
        if (applicationContext == null) {
            showDatabaseUnavailableAlert(primaryStage);
            return;
        }

        LoginView loginView = new LoginView(
                applicationContext.getAuthenticationService(),
                session -> showDashboard(primaryStage, session));
        primaryStage.setScene(new Scene(loginView));
    }

    private void showDashboard(
            Stage primaryStage,
            AuthenticationSession authenticationSession
    ) {
        DashboardView dashboardView = new DashboardView(
                authenticationSession,
                applicationContext,
                session -> {
                    boolean invalidated = applicationContext
                            .getAuthenticationService()
                            .logout(session.sessionId());
                    if (invalidated) {
                        showLoginScreen(primaryStage);
                    }
                    return invalidated;
                },
                () -> showLoginScreen(primaryStage));
        primaryStage.setScene(new Scene(dashboardView));
    }

    private void showDatabaseUnavailableAlert(Stage primaryStage) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(primaryStage);
        alert.setTitle("Database unavailable");
        alert.setHeaderText("The application could not initialize.");
        alert.setContentText(DATABASE_UNAVAILABLE_MESSAGE);
        alert.showAndWait();
    }

    /**
     * Shuts down the MySQL driver's cleanup thread when the JavaFX
     * application exits.
     */
    @Override
    public void stop() {
        if (applicationContext != null) {
            applicationContext.shutdown();
        }
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
