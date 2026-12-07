package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.io.Console;
import java.util.Arrays;

/**
 * Temporary command-line utility for registering an initial test user.
 */
public final class InitialUserBootstrap {
    private InitialUserBootstrap() {
    }

    /**
     * Prompts for initial user details and stores a password hash through the
     * existing repository.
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

        ApplicationContext context;
        try {
            context = new ApplicationContext();
        } catch (IllegalStateException databaseFailure) {
            console.printf(
                    "Unable to connect to the database. Check MySQL and the application's database settings.%n");
            return;
        }

        String name = console.readLine("Name: ");
        String email = console.readLine("Email: ");
        if (name == null || name.isBlank()
                || email == null || email.isBlank()) {
            console.printf("Name and email are required.%n");
            return;
        }

        name = name.trim();
        email = email.trim();
        UserRepository userRepository = context.getUserRepository();
        try {
            if (userRepository.existsByEmail(email)) {
                console.printf("A user with that email already exists.%n");
                return;
            }
        } catch (IllegalStateException databaseFailure) {
            console.printf(
                    "Unable to check for an existing account. No user was created.%n");
            return;
        }

        char[] password = console.readPassword("Password: ");
        if (password == null) {
            console.printf("Password input was not received. No user was created.%n");
            return;
        }

        String passwordHash;
        try {
            passwordHash = context.getPasswordHasher().hashPassword(password);
        } catch (IllegalArgumentException invalidPassword) {
            console.printf(
                    "The password must be non-empty and contain non-whitespace characters.%n");
            return;
        } finally {
            Arrays.fill(password, '\0');
        }

        User user;
        try {
            user = new User(null, name, email, passwordHash, null);
        } catch (IllegalArgumentException invalidUser) {
            console.printf("Enter a valid name and email address.%n");
            return;
        }

        try {
            userRepository.save(user);
        } catch (IllegalStateException saveFailure) {
            console.printf(
                    "The account could not be created. The email may already exist, or the database operation failed.%n");
            return;
        }

        console.printf("Initial test user registered successfully.%n");
    }
}
