package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class UserRepositoryJDBCPasswordHashTest {

    @Test
    void mysqlPasswordHashCompareAndSetIsCaseSensitive() {
        assumeTrue(
                isConfigured("DB_USER") && isConfigured("DB_PASSWORD"),
                "MySQL credentials are not configured for integration tests");

        UserRepositoryJDBC repository = new UserRepositoryJDBC();
        String currentHash = "AbCdEf0123+/=";
        String email = "auth-cas-" + UUID.randomUUID() + "@example.com";
        Long userId = null;

        try {
            User saved = repository.save(new User(
                    null,
                    "Authentication CAS Integration Test",
                    email,
                    currentHash,
                    "STUDENT"
            ));
            userId = saved.getId();

            assertFalse(repository.updatePasswordHash(
                    userId,
                    "aBcDeF0123+/=",
                    "replacement-hash"));
            assertTrue(repository.updatePasswordHash(
                    userId, currentHash, "replacement-hash"));
        } finally {
            if (userId != null) {
                repository.deleteById(userId);
            }
        }
    }

    private boolean isConfigured(String variableName) {
        String value = System.getenv(variableName);
        return value != null && !value.isBlank();
    }
}
