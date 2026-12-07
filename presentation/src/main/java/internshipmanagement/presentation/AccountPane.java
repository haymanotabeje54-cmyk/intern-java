package internshipmanagement.presentation;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * View for managing the authenticated user's profile details and password.
 */
final class AccountPane extends VBox {
    private final ApplicationContext context;
    private final AuthenticationSession session;
    private final Consumer<AuthenticatedUser> onProfileUpdated;
    private final Runnable onPasswordChanged;

    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final Label roleValueLabel = new Label();
    private final Label profileStatusLabel = new Label();

    private final PasswordField currentPasswordField = new PasswordField();
    private final PasswordField newPasswordField = new PasswordField();
    private final PasswordField confirmPasswordField = new PasswordField();
    private final Label passwordStatusLabel = new Label();

    AccountPane(
            ApplicationContext context,
            AuthenticationSession session,
            Consumer<AuthenticatedUser> onProfileUpdated,
            Runnable onPasswordChanged
    ) {
        this.context = context;
        this.session = session;
        this.onProfileUpdated = onProfileUpdated;
        this.onPasswordChanged = onPasswordChanged;

        setSpacing(18);
        setPadding(new Insets(28));
        setStyle("-fx-background-color: " + UiStyles.BG_APP + ";");

        getChildren().add(UiStyles.headerBar(
                "Account Settings",
                "Update your profile information or change your password."));
        getChildren().add(buildProfileCard());
        getChildren().add(buildPasswordCard());
    }

    private VBox buildProfileCard() {
        AuthenticatedUser user = session.user();
        nameField.setText(user.name() != null ? user.name() : "");
        emailField.setText(user.email() != null ? user.email() : "");
        roleValueLabel.setText(user.role() != null && !user.role().isBlank() ? user.role() : "Standard User");
        roleValueLabel.setStyle("-fx-text-fill: " + UiStyles.TEXT_MUTED + "; -fx-font-size: 13px;");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.add(UiStyles.fieldLabel("Full Name"), 0, 0);
        grid.add(nameField, 0, 1);
        grid.add(UiStyles.fieldLabel("Email Address"), 1, 0);
        grid.add(emailField, 1, 1);
        grid.add(UiStyles.fieldLabel("Role"), 2, 0);
        grid.add(roleValueLabel, 2, 1);

        Button saveProfileBtn = UiStyles.primaryButton("Save Profile");
        saveProfileBtn.setOnAction(e -> saveProfile());

        profileStatusLabel.setWrapText(true);
        return UiStyles.card(
                UiStyles.sectionTitle("Profile Information"),
                grid,
                saveProfileBtn,
                profileStatusLabel);
    }

    private VBox buildPasswordCard() {
        currentPasswordField.setPromptText("Current password");
        newPasswordField.setPromptText("New password");
        confirmPasswordField.setPromptText("Confirm new password");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.add(UiStyles.fieldLabel("Current Password"), 0, 0);
        grid.add(currentPasswordField, 0, 1);
        grid.add(UiStyles.fieldLabel("New Password"), 1, 0);
        grid.add(newPasswordField, 1, 1);
        grid.add(UiStyles.fieldLabel("Confirm New Password"), 2, 0);
        grid.add(confirmPasswordField, 2, 1);

        Button changePasswordBtn = UiStyles.primaryButton("Change Password");
        changePasswordBtn.setOnAction(e -> changePassword());

        passwordStatusLabel.setWrapText(true);
        return UiStyles.card(
                UiStyles.sectionTitle("Change Password"),
                grid,
                changePasswordBtn,
                passwordStatusLabel);
    }

    private void saveProfile() {
        try {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            String email = emailField.getText() == null ? "" : emailField.getText().trim();
            AuthenticatedUser updated = context.getAccountService().updateProfile(
                    session.sessionId(),
                    name,
                    email);
            profileStatusLabel.setStyle("-fx-text-fill: " + UiStyles.SUCCESS_GREEN + ";");
            profileStatusLabel.setText("Profile updated successfully.");
            onProfileUpdated.accept(updated);
        } catch (RuntimeException ex) {
            profileStatusLabel.setStyle("-fx-text-fill: " + UiStyles.DANGER_RED + ";");
            profileStatusLabel.setText(ex.getMessage());
        }
    }

    private void changePassword() {
        char[] currentChars = currentPasswordField.getText().toCharArray();
        char[] newChars = newPasswordField.getText().toCharArray();
        char[] confirmChars = confirmPasswordField.getText().toCharArray();
        try {
            if (!Arrays.equals(newChars, confirmChars)) {
                throw new IllegalArgumentException("New password and confirmation do not match.");
            }
            context.getAccountService().changePassword(
                    session.sessionId(),
                    currentChars,
                    newChars);
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            UiStyles.showInfo(
                    this,
                    "Password Changed",
                    "Your password has been updated. Please sign in again.");
            onPasswordChanged.run();
        } catch (RuntimeException ex) {
            passwordStatusLabel.setStyle("-fx-text-fill: " + UiStyles.DANGER_RED + ";");
            passwordStatusLabel.setText(ex.getMessage());
        } finally {
            Arrays.fill(currentChars, '\0');
            Arrays.fill(newChars, '\0');
            Arrays.fill(confirmChars, '\0');
        }
    }
}

