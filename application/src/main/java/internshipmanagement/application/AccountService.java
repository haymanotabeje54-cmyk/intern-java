package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.Arrays;
import java.util.Optional;

/**
 * Supports authenticated users managing their own account details.
 */
public final class AccountService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionManager sessionManager;

    /**
     * Creates an account service.
     *
     * @param userRepository user data access
     * @param passwordHasher password verification and hashing
     * @param sessionManager authenticated session lookup and invalidation
     */
    public AccountService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            SessionManager sessionManager
    ) {
        if (userRepository == null) {
            throw new IllegalArgumentException("userRepository must not be null");
        }
        if (passwordHasher == null) {
            throw new IllegalArgumentException("passwordHasher must not be null");
        }
        if (sessionManager == null) {
            throw new IllegalArgumentException("sessionManager must not be null");
        }
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.sessionManager = sessionManager;
    }

    /**
     * Updates the authenticated user's name and/or email. A {@code null}
     * field is left unchanged; role and password are never accepted here.
     *
     * @param sessionId authenticated session bearer token
     * @param name new name, or {@code null} to preserve the current name
     * @param email new email, or {@code null} to preserve the current email
     * @return safe view of the updated user
     */
    public AuthenticatedUser updateProfile(
            String sessionId,
            String name,
            String email
    ) {
        if (name == null && email == null) {
            throw new IllegalArgumentException(
                    "At least one account field must be provided.");
        }
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (email != null) {
            validateEmail(email);
        }

        User user = findSessionUser(sessionId);
        if (email != null && !email.equals(user.getEmail())
                && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("email is already in use");
        }
        if (!userRepository.updateProfile(user.getId(), name, email)) {
            throw new SecurityException("Authentication required.");
        }

        return userRepository.findById(user.getId())
                .map(AuthenticatedUser::from)
                .orElseThrow(() ->
                        new SecurityException("Authentication required."));
    }

    /**
     * Changes the authenticated user's password after verifying the current
     * password, and invalidates the session used to perform the change.
     *
     * @param sessionId authenticated session bearer token
     * @param currentPassword current password characters; cleared before return
     * @param newPassword new password characters; cleared before return
     */
    public void changePassword(
            String sessionId,
            char[] currentPassword,
            char[] newPassword
    ) {
        try {
            validatePassword(currentPassword, "currentPassword");
            validatePassword(newPassword, "newPassword");

            User sessionUser = findSessionUser(sessionId);
            sessionManager.withUserLock(sessionUser.getId(), () -> {
                User user = findSessionUser(sessionId);
                String existingHash = user.getPasswordHash();
                boolean currentPasswordMatches = false;
                if (existingHash != null && !existingHash.isBlank()) {
                    try {
                        currentPasswordMatches = passwordHasher.verifyPassword(
                                currentPassword, existingHash);
                    } catch (IllegalArgumentException invalidPassword) {
                        currentPasswordMatches = false;
                    }
                }
                if (!currentPasswordMatches) {
                    throw new SecurityException(
                            "Current password is incorrect.");
                }

                String newPasswordHash =
                        passwordHasher.hashPassword(newPassword);
                if (!userRepository.updatePasswordHash(
                        user.getId(), existingHash, newPasswordHash)) {
                    throw new SecurityException(
                            "Password changed concurrently; authenticate again.");
                }
                sessionManager.invalidateSessionsForUser(user.getId());
                return null;
            });
        } finally {
            clear(currentPassword);
            clear(newPassword);
        }
    }

    private User findSessionUser(String sessionId) {
        Optional<AuthenticationSession> session =
                sessionManager.findSession(sessionId);
        if (session.isEmpty()) {
            throw new SecurityException("Authentication required.");
        }

        return userRepository.findById(session.get().user().id())
                .orElseThrow(() ->
                        new SecurityException("Authentication required."));
    }

    private void validateEmail(String email) {
        if (email.isBlank()
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("email must be a valid address");
        }
    }

    private void validatePassword(char[] password, String fieldName) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException(
                    fieldName + " must not be null or empty");
        }
    }

    private void clear(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
