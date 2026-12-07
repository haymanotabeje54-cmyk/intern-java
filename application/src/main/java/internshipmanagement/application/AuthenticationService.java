package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.Arrays;
import java.util.Optional;

/**
 * Authenticates users and manages the lifecycle of their sessions.
 */
public final class AuthenticationService {
    private static final String INVALID_CREDENTIALS =
            "Invalid email or password.";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionManager sessionManager;

    /**
     * Creates an authentication service with its required dependencies.
     *
     * @param userRepository user data access
     * @param passwordHasher password verification
     * @param sessionManager server-side session management
     */
    public AuthenticationService(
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
     * Verifies credentials and creates an authenticated session.
     *
     * @param email email address
     * @param password password characters; cleared before this method returns
     * @return a session containing a safe user view and opaque session ID
     * @throws IllegalArgumentException if the input is missing or malformed
     * @throws AuthenticationException if authentication fails
     */
    public AuthenticationSession login(String email, char[] password) {
        try {
            validateEmail(email);
            validatePassword(password);

            Optional<User> matchingUser = userRepository.findByEmail(email);
            if (matchingUser.isEmpty()) {
                throw invalidCredentials();
            }

            Long userId = matchingUser.get().getId();
            if (userId == null) {
                throw invalidCredentials();
            }

            return sessionManager.withUserLock(userId, () -> {
                Optional<User> currentUser =
                        userRepository.findByEmail(email);
                if (currentUser.isEmpty()
                        || !userId.equals(currentUser.get().getId())) {
                    throw invalidCredentials();
                }

                User user = currentUser.get();
                String passwordHash = user.getPasswordHash();
                if (passwordHash == null || passwordHash.isBlank()) {
                    throw invalidCredentials();
                }

                boolean passwordMatches;
                try {
                    passwordMatches = passwordHasher.verifyPassword(
                            password, passwordHash);
                } catch (IllegalArgumentException invalidPassword) {
                    passwordMatches = false;
                }

                if (!passwordMatches) {
                    throw invalidCredentials();
                }
                return sessionManager.createSession(user);
            });
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    /**
     * Invalidates the supplied session.
     *
     * @param sessionId session bearer token
     * @return {@code true} if an active session was invalidated
     */
    public boolean logout(String sessionId) {
        return sessionManager.invalidateSession(sessionId);
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("email must be a valid address");
        }
    }

    private void validatePassword(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException(
                    "password must not be null or empty");
        }
    }

    private AuthenticationException invalidCredentials() {
        return new AuthenticationException(INVALID_CREDENTIALS);
    }
}
