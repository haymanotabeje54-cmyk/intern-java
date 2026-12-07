package internshipmanagement.application;

import internshipmanagement.domain.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    private static final String VALID_PASSWORD =
            "correct horse battery staple";

    private static PasswordHasher passwordHasher;
    private static String encodedHash;

    @BeforeAll
    static void setUp() {
        passwordHasher = new PasswordHasher();
        encodedHash = passwordHasher.hashPassword(
                VALID_PASSWORD.toCharArray());
    }

    @Test
    void correctPasswordVerifiesAgainstItsHash() {
        assertTrue(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), encodedHash));
    }

    @Test
    void incorrectPasswordDoesNotVerify() {
        assertFalse(passwordHasher.verifyPassword(
                "incorrect password".toCharArray(), encodedHash));
    }

    @Test
    void hashingSamePasswordTwiceProducesDifferentHashes() {
        String firstHash = passwordHasher.hashPassword(
                VALID_PASSWORD.toCharArray());
        String secondHash = passwordHasher.hashPassword(
                VALID_PASSWORD.toCharArray());

        assertNotEquals(firstHash, secondHash);
    }

    @Test
    void bothIndependentlyGeneratedHashesVerifyTheOriginalPassword() {
        String firstHash = passwordHasher.hashPassword(
                VALID_PASSWORD.toCharArray());
        String secondHash = passwordHasher.hashPassword(
                VALID_PASSWORD.toCharArray());

        assertTrue(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), firstHash));
        assertTrue(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), secondHash));
    }

    @Test
    void malformedEncodedHashReturnsFalse() {
        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), "not-a-valid-encoded-hash"));
    }

    @Test
    void nullEncodedHashReturnsFalse() {
        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), null));
    }

    @Test
    void unsupportedAlgorithmReturnsFalse() {
        String[] parts = encodedHash.split("\\$", -1);
        parts[1] = "unsupported-algorithm";

        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), String.join("$", parts)));
    }

    @Test
    void unsupportedFormatVersionReturnsFalse() {
        String[] parts = encodedHash.split("\\$", -1);
        parts[0] = "v999";

        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), String.join("$", parts)));
    }

    @Test
    void incorrectSaltLengthReturnsFalse() {
        String[] parts = encodedHash.split("\\$", -1);
        parts[3] = "AQ";

        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), String.join("$", parts)));
    }

    @Test
    void incorrectDerivedHashLengthReturnsFalse() {
        String[] parts = encodedHash.split("\\$", -1);
        parts[4] = "AQ";

        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), String.join("$", parts)));
    }

    @Test
    void iterationCountBelowMinimumReturnsFalse() {
        String[] parts = encodedHash.split("\\$", -1);
        parts[2] = "599999";

        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), String.join("$", parts)));
    }

    @Test
    void iterationCountAboveMaximumReturnsFalse() {
        String[] parts = encodedHash.split("\\$", -1);
        parts[2] = "2000001";

        assertFalse(passwordHasher.verifyPassword(
                VALID_PASSWORD.toCharArray(), String.join("$", parts)));
    }

    @Test
    void nullAndEmptyPasswordsAreRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.hashPassword(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.hashPassword(new char[0]));
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.verifyPassword(null, encodedHash));
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.verifyPassword(
                        new char[0], encodedHash));
    }

    @Test
    void allWhitespacePasswordsAreRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.hashPassword(
                        " \t\r\n\u2003".toCharArray()));
        assertThrows(
                IllegalArgumentException.class,
                () -> passwordHasher.verifyPassword(
                        " \t\r\n\u2003".toCharArray(), encodedHash));
    }

    @Test
    void leadingAndTrailingSpacesArePartOfThePassword() {
        String passwordWithSpaces = "  valid password  ";
        String hash = passwordHasher.hashPassword(
                passwordWithSpaces.toCharArray());

        assertTrue(passwordHasher.verifyPassword(
                passwordWithSpaces.toCharArray(), hash));
        assertFalse(passwordHasher.verifyPassword(
                "valid password".toCharArray(), hash));
    }
}
