package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.io.Console;
import java.util.Arrays;
import java.util.Optional;

/**
 * Development-only command-line utility for resetting an existing user's
 * password without changing profile or role information.
 */
public final class DevelopmentPasswordReset {
    private DevelopmentPasswordReset() {
    }

    /**
     * Prompts for an account email and replacement password, then updates only
     * the stored password hash.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println(
                    "An interactive console is required to enter the password securely.");
            return;
        }

        console.printf(
                "Development password reset: stop all running application instances first.%n");
        String confirmation = console.readLine(
                "Type STOPPED to confirm the application is stopped: ");
        if (!"STOPPED".equals(confirmation)) {
            console.printf("Reset cancelled. No account was changed.%n");
            return;
        }

        ApplicationContext context;
        try {
            context = new ApplicationContext();
        } catch (IllegalStateException databaseFailure) {
            console.printf(
                    "Unable to connect to the database. Check MySQL and the application's database settings.%n");
            return;
        }

        String email = console.readLine("Account email: ");
        if (email == null || email.isBlank()) {
            console.printf("A valid account email is required. No account was changed.%n");
            return;
        }
        email = email.trim();
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            console.printf("Enter a valid account email. No account was changed.%n");
            return;
        }

        UserRepository userRepository = context.getUserRepository();
        Optional<User> matchingUser;
        try {
            matchingUser = userRepository.findByEmail(email);
        } catch (IllegalStateException databaseFailure) {
            console.printf(
                    "Unable to look up the account. No account was changed.%n");
            return;
        }

        if (matchingUser.isEmpty()) {
            console.printf("No account was found for that email.%n");
            return;
        }

        User user = matchingUser.get();
        String expectedPasswordHash = user.getPasswordHash();
        if (user.getId() == null
                || expectedPasswordHash == null
                || expectedPasswordHash.isBlank()) {
            console.printf(
                    "The account has no usable stored password hash. No account was changed.%n");
            return;
        }

        char[] newPassword = console.readPassword("New password: ");
        if (newPassword == null) {
            console.printf("Password input was not received. No account was changed.%n");
            return;
        }

        String newPasswordHash;
        try {
            newPasswordHash =
                    context.getPasswordHasher().hashPassword(newPassword);
        } catch (IllegalArgumentException invalidPassword) {
            console.printf(
                    "The password must be non-empty and contain non-whitespace characters.%n");
            return;
        } catch (IllegalStateException hashingFailure) {
            console.printf(
                    "Password hashing is unavailable. No account was changed.%n");
            return;
        } finally {
            Arrays.fill(newPassword, '\0');
        }

        boolean updated;
        try {
            updated = userRepository.updatePasswordHash(
                    user.getId(),
                    expectedPasswordHash,
                    newPasswordHash);
        } catch (IllegalStateException databaseFailure) {
            console.printf(
                    "The password could not be updated. No account was confirmed as changed.%n");
            return;
        }

        if (!updated) {
            console.printf(
                    "The account changed during the reset. No password was updated; run the utility again if appropriate.%n");
            return;
        }

        console.printf(
                "Password reset successfully. Restart the application before signing in.%n");
    }
}
