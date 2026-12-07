
package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Secure password hashing and verification using PBKDF2WithHmacSHA256.
 */
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String FORMAT_VERSION = "v1";
    private static final String HASH_ALGORITHM = "pbkdf2-sha256";

    private static final int ITERATIONS = 600_000;
    private static final int MIN_ITERATIONS = 600_000;
    private static final int MAX_ITERATIONS = 2_000_000;

    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;
    private static final int MAX_ENCODED_LENGTH = 256;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Generates a secure encoded hash for a password.
     *
     * @param password raw password
     * @return encoded password hash
     * @throws IllegalArgumentException if password is null, empty, or blank
     * @throws IllegalStateException if the cryptographic algorithm is unavailable
     */
    public String hashPassword(char[] password) {

        validatePassword(password);

        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);

        char[] passwordCopy = password.clone();
        byte[] derivedKey = null;

        try {
            derivedKey = deriveKey(passwordCopy, salt, ITERATIONS);

            return FORMAT_VERSION
                    + "$" + HASH_ALGORITHM
                    + "$" + ITERATIONS
                    + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(salt)
                    + "$" + Base64.getUrlEncoder().withoutPadding().encodeToString(derivedKey);

        } finally {
            Arrays.fill(passwordCopy, '\0');
            Arrays.fill(salt, (byte) 0);

            if (derivedKey != null) {
                Arrays.fill(derivedKey, (byte) 0);
            }
        }
    }

    /**
     * Verifies a raw password against an encoded password hash.
     *
     * @param password raw password
     * @param encodedHash previously generated encoded hash
     * @return true if the password matches; false if the hash is invalid or does not match
     * @throws IllegalArgumentException if password is null, empty, or blank
     * @throws IllegalStateException if the cryptographic algorithm is unavailable
     */
    public boolean verifyPassword(char[] password, String encodedHash) {

        validatePassword(password);

        ParsedHash parsedHash = parseEncodedHash(encodedHash);

        if (parsedHash == null) {
            return false;
        }

        char[] passwordCopy = password.clone();
        byte[] actualKey = null;

        try {
            actualKey = deriveKey(
                    passwordCopy,
                    parsedHash.salt,
                    parsedHash.iterations
            );

            return MessageDigest.isEqual(
                    parsedHash.derivedKey,
                    actualKey
            );

        } finally {
            Arrays.fill(passwordCopy, '\0');

            if (actualKey != null) {
                Arrays.fill(actualKey, (byte) 0);
            }

            parsedHash.clear();
        }
    }

    /**
     * Validates a password before hashing or verification.
     */
    private void validatePassword(char[] password) {

        if (password == null || password.length == 0) {
            throw new IllegalArgumentException(
                    "Password must not be null or empty."
            );
        }

        boolean containsNonWhitespace = false;

        for (char character : password) {
            if (!Character.isWhitespace(character)) {
                containsNonWhitespace = true;
                break;
            }
        }

        if (!containsNonWhitespace) {
            throw new IllegalArgumentException(
                    "Password must not contain only whitespace."
            );
        }
    }

    /**
     * Derives a cryptographic key using PBKDF2WithHmacSHA256.
     */
    private byte[] deriveKey(
            char[] password,
            byte[] salt,
            int iterations
    ) {

        PBEKeySpec keySpec = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(keySpec).getEncoded();

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Unable to hash or verify password.",
                    exception
            );

        } finally {
            keySpec.clearPassword();
        }
    }

    /**
     * Parses and validates an encoded password hash.
     *
     * Invalid or unsupported hashes return null.
     */
    private ParsedHash parseEncodedHash(String encodedHash) {

        if (encodedHash == null
                || encodedHash.isBlank()
                || encodedHash.length() > MAX_ENCODED_LENGTH) {
            return null;
        }

        String[] parts = encodedHash.split("\\$", -1);

        if (parts.length != 5) {
            return null;
        }

        if (!FORMAT_VERSION.equals(parts[0])
                || !HASH_ALGORITHM.equals(parts[1])) {
            return null;
        }

        int iterations;

        try {
            iterations = Integer.parseInt(parts[2]);
        } catch (NumberFormatException exception) {
            return null;
        }

        if (iterations < MIN_ITERATIONS
                || iterations > MAX_ITERATIONS) {
            return null;
        }

        byte[] salt = null;
        byte[] derivedKey = null;

        try {
            Base64.Decoder decoder = Base64.getUrlDecoder();

            salt = decoder.decode(parts[3]);
            derivedKey = decoder.decode(parts[4]);

            if (salt.length != SALT_LENGTH
                    || derivedKey.length != KEY_LENGTH / 8) {

                if (salt != null) {
                    Arrays.fill(salt, (byte) 0);
                }

                if (derivedKey != null) {
                    Arrays.fill(derivedKey, (byte) 0);
                }

                return null;
            }

            return new ParsedHash(iterations, salt, derivedKey);

        } catch (IllegalArgumentException exception) {

            if (salt != null) {
                Arrays.fill(salt, (byte) 0);
            }

            if (derivedKey != null) {
                Arrays.fill(derivedKey, (byte) 0);
            }

            return null;
        }
    }

    /**
     * Holds the parsed hash information temporarily.
     */
    private static final class ParsedHash {

        private final int iterations;
        private final byte[] salt;
        private final byte[] derivedKey;

        private ParsedHash(
                int iterations,
                byte[] salt,
                byte[] derivedKey
        ) {
            this.iterations = iterations;
            this.salt = salt;
            this.derivedKey = derivedKey;
        }

        private void clear() {
            Arrays.fill(salt, (byte) 0);
            Arrays.fill(derivedKey, (byte) 0);
        }
    }
}
