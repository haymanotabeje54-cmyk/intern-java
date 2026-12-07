package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import java.util.Arrays;
import java.util.function.Consumer;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Centered JavaFX login form backed by the application's authentication
 * service.
 */
public final class LoginView extends StackPane {
    private static final String INVALID_CREDENTIALS =
            "Invalid email or password.";
    private static final String SERVICE_UNAVAILABLE =
            "Sign-in is temporarily unavailable. Please try again.";

    private final AuthenticationService authenticationService;
    private final Consumer<AuthenticationSession> onLoginSuccess;
    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("Login");
    private final Label errorLabel = new Label();

    /**
     * Creates the login view using the existing authentication service and a
     * callback for successfully authenticated sessions.
     *
     * @param authenticationService existing authentication service
     * @param onLoginSuccess callback receiving the authenticated session
     * @throws IllegalArgumentException if either dependency is {@code null}
     */
    public LoginView(
            AuthenticationService authenticationService,
            Consumer<AuthenticationSession> onLoginSuccess
    ) {
        if (authenticationService == null) {
            throw new IllegalArgumentException(
                    "authenticationService must not be null");
        }
        if (onLoginSuccess == null) {
            throw new IllegalArgumentException(
                    "onLoginSuccess must not be null");
        }
        this.authenticationService = authenticationService;
        this.onLoginSuccess = onLoginSuccess;

        buildView();
    }

    private void buildView() {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: #F3F6FB;");

        Label title = new Label("Student Internship Management System");
        title.setWrapText(true);
        title.setStyle(
                "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #526174;");

        Label welcome = new Label("Welcome Back");
        welcome.setStyle(
                "-fx-font-size: 32px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #14213D;");

        Label emailLabel = new Label("Email address");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        emailField.setPromptText("name@example.com");
        emailField.setPrefHeight(44);
        emailField.setMaxWidth(Double.MAX_VALUE);
        emailField.setStyle(fieldStyle());

        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(44);
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.setStyle(fieldStyle());

        errorLabel.setWrapText(true);
        errorLabel.setMinHeight(20);
        errorLabel.setStyle("-fx-text-fill: #B42318; -fx-font-size: 13px;");

        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(46);
        loginButton.setStyle(
                "-fx-background-color: #2563EB;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 7px;"
                        + "-fx-cursor: hand;");
        loginButton.setOnAction(event -> submitLogin());

        VBox form = new VBox(
                12,
                title,
                welcome,
                emailLabel,
                emailField,
                passwordLabel,
                passwordField,
                errorLabel,
                loginButton
        );
        form.setAlignment(Pos.CENTER_LEFT);
        form.setMaxWidth(440);
        form.setPadding(new Insets(40));
        form.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 14px;"
                        + "-fx-effect: dropshadow(gaussian, rgba(20, 33, 61, 0.12),"
                        + " 24, 0, 0, 8);");

        getChildren().add(form);
    }

    private void submitLogin() {
        String email = emailField.getText();
        if (email == null || email.isBlank() || passwordField.getText().isEmpty()) {
            passwordField.clear();
            errorLabel.setText("Enter your email and password.");
            return;
        }

        char[] password = passwordField.getText().toCharArray();
        passwordField.clear();
        errorLabel.setText("");
        loginButton.setDisable(true);

        Task<AuthenticationSession> loginTask =
                new Task<>() {
                    @Override
                    protected AuthenticationSession call() {
                        try {
                            return authenticationService.login(
                                    email.trim(), password);
                        } finally {
                            Arrays.fill(password, '\0');
                        }
                    }
                };

        loginTask.setOnSucceeded(event -> {
            loginButton.setDisable(false);
            try {
                onLoginSuccess.accept(loginTask.getValue());
            } catch (RuntimeException callbackFailure) {
                errorLabel.setText(
                        "Sign-in succeeded, but the next screen could not be opened.");
            }
        });
        loginTask.setOnFailed(event -> {
            loginButton.setDisable(false);
            Throwable failure = loginTask.getException();
            if (failure instanceof AuthenticationException
                    || failure instanceof IllegalArgumentException) {
                errorLabel.setText(INVALID_CREDENTIALS);
            } else {
                errorLabel.setText(SERVICE_UNAVAILABLE);
            }
        });

        try {
            Thread loginThread = new Thread(loginTask, "internship-login");
            loginThread.setDaemon(true);
            loginThread.start();
        } catch (RuntimeException threadFailure) {
            Arrays.fill(password, '\0');
            loginButton.setDisable(false);
            errorLabel.setText(SERVICE_UNAVAILABLE);
        }
    }

    private String fieldStyle() {
        return "-fx-background-color: #F8FAFC;"
                + "-fx-border-color: #CBD5E1;"
                + "-fx-border-radius: 6px;"
                + "-fx-background-radius: 6px;"
                + "-fx-padding: 10px;";
    }
}
