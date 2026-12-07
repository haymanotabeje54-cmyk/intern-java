
package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.Optional;

/**
 * Tests UserRepositoryJDBC against MySQL.
 */
public class UserRepositoryJDBCTest {

    public static void main(String[] args) {

        UserRepositoryJDBC repository =
                new UserRepositoryJDBC();

        String email =
                "jdbc-test-" + System.currentTimeMillis()
                        + "@example.com";

        User user = new User(
                null,
                "JDBC Test User",
                email,
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT"
        );

        Long savedId = null;

        try {
            System.out.println("Testing User JDBC Repository...");

            // 1. Save user
            User savedUser = repository.save(user);
            savedId = savedUser.getId();

            System.out.println("1. Save user: SUCCESS");
            System.out.println("Generated ID: " + savedId);

            // 2. Find by ID
            Optional<User> foundById =
                    repository.findById(savedId);

            if (foundById.isEmpty()) {
                throw new RuntimeException("User not found by ID.");
            }

            System.out.println("2. Find by ID: SUCCESS");

            // 3. Find by email
            if (repository.findByEmail(email).isEmpty()) {
                throw new RuntimeException("User not found by email.");
            }

            System.out.println("3. Find by email: SUCCESS");

            // 4. Find all users
            Long searchId = savedId;

            boolean foundInList = repository.findAll()
                    .stream()
                    .anyMatch(u -> searchId.equals(u.getId()));

            if (!foundInList) {
                throw new RuntimeException(
                        "User not found in user list."
                );
            }

            System.out.println("4. Find all users: SUCCESS");

            // 5. Check email
            if (!repository.existsByEmail(email)) {
                throw new RuntimeException(
                        "Email existence check failed."
                );
            }

            System.out.println("5. Check email: SUCCESS");

            // 6. Update user
            user.setName("Updated JDBC Test User");
            repository.save(user);

            Optional<User> updatedUser =
                    repository.findById(savedId);

            if (updatedUser.isEmpty()
                    || !"Updated JDBC Test User".equals(
                            updatedUser.get().getName())) {

                throw new RuntimeException("User update failed.");
            }

            System.out.println("6. Update user: SUCCESS");

            // 7. Delete user
            repository.deleteById(savedId);

            if (repository.findById(savedId).isPresent()) {
                throw new RuntimeException("User was not deleted.");
            }

            savedId = null;

            System.out.println("7. Delete user: SUCCESS");
            System.out.println();
            System.out.println("ALL USER JDBC CHECKS PASSED!");

        } catch (Exception e) {

            System.out.println("USER JDBC TEST FAILED!");
            System.out.println("Reason: " + e.getMessage());

        } finally {

            // Clean up if a test fails before deletion.
            if (savedId != null) {
                try {
                    repository.deleteById(savedId);
                    System.out.println(
                            "Temporary test user cleaned up."
                    );
                } catch (Exception cleanupError) {
                    System.out.println(
                            "Cleanup failed. Check the temporary test user."
                    );
                }
            }
        }
    }
}
