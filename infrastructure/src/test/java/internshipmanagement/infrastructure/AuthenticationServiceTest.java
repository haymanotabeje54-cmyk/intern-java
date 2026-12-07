package internshipmanagement.infrastructure;

import internshipmanagement.application.*;

import internshipmanagement.domain.*;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationServiceTest {
    private static final String EMAIL = "student@example.com";
    private static final String PASSWORD = "correct horse battery staple";

    private UserRepositoryImpl userRepository;
    private PasswordHasher passwordHasher;
    private InMemorySessionManager sessionManager;
    private AuthenticationService authenticationService;
    private User user;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepositoryImpl();
        passwordHasher = new PasswordHasher();
        sessionManager = new InMemorySessionManager();
        authenticationService = new AuthenticationService(
                userRepository, passwordHasher, sessionManager);
        user = userRepository.save(new User(
                null,
                "Test Student",
                EMAIL,
                passwordHasher.hashPassword(PASSWORD.toCharArray()),
                "STUDENT"
        ));
    }

    @Test
    void successfulAuthenticationCreatesSession() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());

        assertEquals(user.getId(), session.user().id());
        assertTrue(session.expiresAt().isAfter(session.createdAt()));
        assertTrue(sessionManager.findSession(session.sessionId()).isPresent());
    }

    @Test
    void incorrectPasswordIsRejectedWithGenericMessage() {
        AuthenticationException exception = assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        EMAIL, "incorrect password".toCharArray()));

        assertEquals("Invalid email or password.", exception.getMessage());
    }

    @Test
    void unknownEmailIsRejectedWithGenericMessage() {
        AuthenticationException exception = assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(
                        "unknown@example.com", PASSWORD.toCharArray()));

        assertEquals("Invalid email or password.", exception.getMessage());
    }

    @Test
    void nullEmailIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(null, PASSWORD.toCharArray()));
    }

    @Test
    void blankEmailIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(" ", PASSWORD.toCharArray()));
    }

    @Test
    void nullPasswordIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(EMAIL, null));
    }

    @Test
    void emptyPasswordIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.login(EMAIL, new char[0]));
    }

    @Test
    void userWithoutStoredPasswordHashIsRejected() {
        user.setPasswordHash(null);

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(EMAIL, PASSWORD.toCharArray()));
    }

    @Test
    void invalidStoredPasswordHashIsRejected() {
        user.setPasswordHash("invalid-hash");

        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login(EMAIL, PASSWORD.toCharArray()));
    }

    @Test
    void nullUserRepositoryIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AuthenticationService(
                        null, passwordHasher, sessionManager));
    }

    @Test
    void nullPasswordHasherIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AuthenticationService(
                        userRepository, null, sessionManager));
    }

    @Test
    void nullSessionManagerIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AuthenticationService(
                        userRepository, passwordHasher, null));
    }

    @Test
    void authenticatedUserDoesNotExposePasswordHash() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());

        assertNotEquals(user.getPasswordHash(), session.user().toString());
        assertFalse(session.user().toString().contains(user.getPasswordHash()));
    }

    @Test
    void authenticatedRoleComesFromTheSession() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());
        AuthorizationService authorizationService =
                new AuthorizationService(sessionManager, PermissionPolicy.denyAll());

        assertEquals("STUDENT", authorizationService
                .getAuthenticatedRole(session.sessionId()).orElseThrow());
    }

    @Test
    void unauthorizedOperationIsRejected() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());
        AuthorizationService authorizationService =
                new AuthorizationService(sessionManager, PermissionPolicy.denyAll());

        assertFalse(authorizationService.isAuthorized(
                session.sessionId(), "payments.manage"));
        assertThrows(
                SecurityException.class,
                () -> authorizationService.requireAuthorized(
                        session.sessionId(), "payments.manage"));
    }

    @Test
    void logoutInvalidatesExistingSession() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());

        assertTrue(authenticationService.logout(session.sessionId()));
        assertTrue(sessionManager.findSession(session.sessionId()).isEmpty());
        assertFalse(authenticationService.logout(session.sessionId()));
    }

    @Test
    void profileUpdatesPreservePasswordAndRole() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());
        String existingHash = user.getPasswordHash();

        AuthenticatedUser updated = new AccountService(
                userRepository, passwordHasher, sessionManager)
                .updateProfile(session.sessionId(), "Updated Student", null);

        assertEquals("Updated Student", updated.name());
        assertEquals("STUDENT", updated.role());
        assertEquals(existingHash, user.getPasswordHash());
    }

    @Test
    void passwordChangeHashesNewPasswordAndInvalidatesSession() {
        AuthenticationSession session =
                authenticationService.login(EMAIL, PASSWORD.toCharArray());
        AccountService accountService =
                new AccountService(userRepository, passwordHasher, sessionManager);
        String newPassword = "a new secure password";

        accountService.changePassword(
                session.sessionId(),
                PASSWORD.toCharArray(),
                newPassword.toCharArray());

        assertNotEquals(newPassword, user.getPasswordHash());
        assertTrue(passwordHasher.verifyPassword(
                newPassword.toCharArray(), user.getPasswordHash()));
        assertTrue(sessionManager.findSession(session.sessionId()).isEmpty());
    }

    @Test
    void passwordChangeInvalidatesAllSessionsForTheUserOnly() {
        AuthenticationSession firstSession = sessionManager.createSession(user);
        AuthenticationSession secondSession = sessionManager.createSession(user);
        User otherUser = userRepository.save(new User(
                null,
                "Another Student",
                "another@example.com",
                passwordHasher.hashPassword("another password".toCharArray()),
                "STUDENT"
        ));
        AuthenticationSession otherUsersSession =
                sessionManager.createSession(otherUser);

        new AccountService(userRepository, passwordHasher, sessionManager)
                .changePassword(
                        firstSession.sessionId(),
                        PASSWORD.toCharArray(),
                        "replacement password".toCharArray());

        assertTrue(sessionManager.findSession(firstSession.sessionId()).isEmpty());
        assertTrue(sessionManager.findSession(secondSession.sessionId()).isEmpty());
        assertTrue(sessionManager.findSession(
                otherUsersSession.sessionId()).isPresent());
    }

    @Test
    void failedPasswordChangeDoesNotInvalidateAnySession() {
        AuthenticationSession firstSession = sessionManager.createSession(user);
        AuthenticationSession secondSession = sessionManager.createSession(user);
        String oldHash = user.getPasswordHash();

        assertThrows(
                SecurityException.class,
                () -> new AccountService(
                        userRepository, passwordHasher, sessionManager)
                        .changePassword(
                                firstSession.sessionId(),
                                "wrong current password".toCharArray(),
                                "replacement password".toCharArray()));

        assertEquals(oldHash, user.getPasswordHash());
        assertTrue(sessionManager.findSession(firstSession.sessionId()).isPresent());
        assertTrue(sessionManager.findSession(secondSession.sessionId()).isPresent());
    }

    @Test
    void rejectedConcurrentPasswordUpdateDoesNotInvalidateSessions() {
        UserRepositoryImpl conflictingRepository = new UserRepositoryImpl() {
            @Override
            public synchronized boolean updatePasswordHash(
                    Long id,
                    String expectedPasswordHash,
                    String newPasswordHash
            ) {
                return false;
            }
        };
        User conflictingUser = conflictingRepository.save(new User(
                null,
                "Test Student",
                EMAIL,
                passwordHasher.hashPassword(PASSWORD.toCharArray()),
                "STUDENT"
        ));
        InMemorySessionManager sessions = new InMemorySessionManager();
        AuthenticationSession firstSession =
                sessions.createSession(conflictingUser);
        AuthenticationSession secondSession =
                sessions.createSession(conflictingUser);
        AccountService accountService =
                new AccountService(
                        conflictingRepository, passwordHasher, sessions);

        assertThrows(
                SecurityException.class,
                () -> accountService.changePassword(
                        firstSession.sessionId(),
                        PASSWORD.toCharArray(),
                        "replacement password".toCharArray()));

        assertTrue(sessions.findSession(firstSession.sessionId()).isPresent());
        assertTrue(sessions.findSession(secondSession.sessionId()).isPresent());
    }

    @Test
    void expectedPasswordHashComparisonIsCaseSensitive() {
        String currentHash = "AbCdEf0123+/=";
        User storedUser = userRepository.save(new User(
                null,
                "Hash Case User",
                "hash-case@example.com",
                currentHash,
                "STUDENT"
        ));

        assertFalse(userRepository.updatePasswordHash(
                storedUser.getId(),
                "aBcDeF0123+/=",
                "replacement-hash"));
        assertEquals(
                currentHash,
                userRepository.findById(storedUser.getId())
                        .orElseThrow()
                        .getPasswordHash());
        assertTrue(userRepository.updatePasswordHash(
                storedUser.getId(), currentHash, "replacement-hash"));
    }

    @Test
    void loginUsingOldHashCannotCreateSessionAfterPasswordChange()
            throws Exception {
        BlockingEmailLookupUserRepository repository =
                new BlockingEmailLookupUserRepository("login-race");
        User storedUser = repository.save(new User(
                null,
                "Test Student",
                EMAIL,
                passwordHasher.hashPassword(PASSWORD.toCharArray()),
                "STUDENT"
        ));
        InMemorySessionManager sessions = new InMemorySessionManager();
        AuthenticationSession existingSession =
                sessions.createSession(storedUser);
        AuthenticationService authentication =
                new AuthenticationService(repository, passwordHasher, sessions);
        AccountService account =
                new AccountService(repository, passwordHasher, sessions);
        ExecutorService executor = Executors.newSingleThreadExecutor(
                task -> new Thread(task, "login-race"));

        try {
            Future<Boolean> loginAttempt = executor.submit(() -> {
                try {
                    authentication.login(EMAIL, PASSWORD.toCharArray());
                    return true;
                } catch (AuthenticationException exception) {
                    return false;
                }
            });
            assertTrue(repository.awaitLookup());

            account.changePassword(
                    existingSession.sessionId(),
                    PASSWORD.toCharArray(),
                    "replacement password".toCharArray());
            repository.releaseLookup();

            assertFalse(loginAttempt.get(10, TimeUnit.SECONDS));
            assertTrue(sessions
                    .findSession(existingSession.sessionId()).isEmpty());
        } finally {
            repository.releaseLookup();
            executor.shutdownNow();
        }
    }

    @Test
    void profileUpdateCannotRestoreThePasswordHashAfterPasswordChange() {
        AuthenticationSession initialSession =
                sessionManager.createSession(user);
        String replacementPassword = "replacement password";
        AccountService accountService =
                new AccountService(userRepository, passwordHasher, sessionManager);

        accountService.changePassword(
                initialSession.sessionId(),
                PASSWORD.toCharArray(),
                replacementPassword.toCharArray());
        AuthenticationSession currentSession =
                sessionManager.createSession(userRepository
                        .findById(user.getId()).orElseThrow());

        accountService.updateProfile(
                currentSession.sessionId(), "Renamed Student", null);

        User updatedUser =
                userRepository.findById(user.getId()).orElseThrow();
        assertEquals("Renamed Student", updatedUser.getName());
        assertTrue(passwordHasher.verifyPassword(
                replacementPassword.toCharArray(),
                updatedUser.getPasswordHash()));
        assertFalse(passwordHasher.verifyPassword(
                PASSWORD.toCharArray(), updatedUser.getPasswordHash()));
    }

    @Test
    void concurrentProfileUpdateCannotRestoreAStalePasswordHash()
            throws Exception {
        BlockingReadUserRepository repository =
                new BlockingReadUserRepository("profile-update");
        User storedUser = repository.save(new User(
                null,
                "Test Student",
                EMAIL,
                passwordHasher.hashPassword(PASSWORD.toCharArray()),
                "STUDENT"
        ));
        InMemorySessionManager sessions = new InMemorySessionManager();
        AuthenticationSession session = sessions.createSession(storedUser);
        AccountService accountService =
                new AccountService(repository, passwordHasher, sessions);
        String replacementPassword = "replacement password";
        ExecutorService executor = Executors.newSingleThreadExecutor(
                task -> new Thread(task, "profile-update"));

        try {
            Future<AuthenticatedUser> profileUpdate = executor.submit(
                    () -> accountService.updateProfile(
                            session.sessionId(), "Updated Student", null));
            assertTrue(repository.awaitBlockedRead());

            accountService.changePassword(
                    session.sessionId(),
                    PASSWORD.toCharArray(),
                    replacementPassword.toCharArray());
            repository.releaseBlockedRead();
            profileUpdate.get(5, TimeUnit.SECONDS);

            User updatedUser =
                    repository.findById(storedUser.getId()).orElseThrow();
            assertEquals("Updated Student", updatedUser.getName());
            assertTrue(passwordHasher.verifyPassword(
                    replacementPassword.toCharArray(),
                    updatedUser.getPasswordHash()));
            assertFalse(passwordHasher.verifyPassword(
                    PASSWORD.toCharArray(), updatedUser.getPasswordHash()));
        } finally {
            repository.releaseBlockedRead();
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentPasswordChangeCannotRestoreAStaleProfile()
            throws Exception {
        BlockingReadUserRepository repository =
                new BlockingReadUserRepository("password-update");
        User storedUser = repository.save(new User(
                null,
                "Test Student",
                EMAIL,
                passwordHasher.hashPassword(PASSWORD.toCharArray()),
                "STUDENT"
        ));
        InMemorySessionManager sessions = new InMemorySessionManager();
        AuthenticationSession session = sessions.createSession(storedUser);
        AccountService accountService =
                new AccountService(repository, passwordHasher, sessions);
        String replacementPassword = "replacement password";
        ExecutorService executor = Executors.newSingleThreadExecutor(
                task -> new Thread(task, "password-update"));

        try {
            Future<?> passwordChange = executor.submit(
                    () -> accountService.changePassword(
                            session.sessionId(),
                            PASSWORD.toCharArray(),
                            replacementPassword.toCharArray()));
            assertTrue(repository.awaitBlockedRead());

            accountService.updateProfile(
                    session.sessionId(), "Updated Student", null);
            repository.releaseBlockedRead();
            passwordChange.get(5, TimeUnit.SECONDS);

            User updatedUser =
                    repository.findById(storedUser.getId()).orElseThrow();
            assertEquals("Updated Student", updatedUser.getName());
            assertTrue(passwordHasher.verifyPassword(
                    replacementPassword.toCharArray(),
                    updatedUser.getPasswordHash()));
        } finally {
            repository.releaseBlockedRead();
            executor.shutdownNow();
        }
    }

    @Test
    void validSessionIsAcceptedBeforeConfiguredExpiration() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        Duration expiration = Duration.ofMinutes(5);
        InMemorySessionManager expiringSessionManager =
                new InMemorySessionManager(expiration, clock);
        AuthenticationSession session =
                expiringSessionManager.createSession(user);

        assertEquals(clock.instant(), session.createdAt());
        assertEquals(clock.instant().plus(expiration), session.expiresAt());
        assertTrue(expiringSessionManager
                .findSession(session.sessionId()).isPresent());
    }

    @Test
    void expiredSessionIsRejectedByAuthorizationAndRemovedOnLookup() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        InMemorySessionManager expiringSessionManager =
                new InMemorySessionManager(Duration.ofMinutes(5), clock);
        AuthenticationSession session =
                expiringSessionManager.createSession(user);
        AuthorizationService authorizationService =
                new AuthorizationService(
                        expiringSessionManager, (role, operation) -> true);

        assertTrue(authorizationService.isAuthorized(
                session.sessionId(), "test.operation"));
        clock.advance(Duration.ofMinutes(5));

        assertFalse(authorizationService.isAuthorized(
                session.sessionId(), "test.operation"));
        assertTrue(expiringSessionManager
                .findSession(session.sessionId()).isEmpty());
        assertEquals(0, expiringSessionManager.purgeExpiredSessions());
    }

    @Test
    void expirationCleanupRemovesAllExpiredSessions() {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        InMemorySessionManager expiringSessionManager =
                new InMemorySessionManager(Duration.ofMinutes(5), clock);
        AuthenticationSession firstSession =
                expiringSessionManager.createSession(user);
        AuthenticationSession secondSession =
                expiringSessionManager.createSession(user);
        clock.advance(Duration.ofMinutes(6));

        assertEquals(2, expiringSessionManager.purgeExpiredSessions());
        assertTrue(expiringSessionManager
                .findSession(firstSession.sessionId()).isEmpty());
        assertTrue(expiringSessionManager
                .findSession(secondSession.sessionId()).isEmpty());
    }

    @Test
    void sessionExpirationMustBePositive() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new InMemorySessionManager(Duration.ZERO));
        assertThrows(
                IllegalArgumentException.class,
                () -> new InMemorySessionManager(Duration.ofSeconds(-1)));
    }

    private static final class MutableClock extends Clock {
        private final AtomicReference<Instant> currentInstant;

        private MutableClock(Instant initialInstant) {
            currentInstant = new AtomicReference<>(initialInstant);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            if (!ZoneOffset.UTC.equals(zone)) {
                throw new IllegalArgumentException("Only UTC is supported");
            }
            return this;
        }

        @Override
        public Instant instant() {
            return currentInstant.get();
        }

        private void advance(Duration duration) {
            currentInstant.updateAndGet(instant -> instant.plus(duration));
        }
    }

    private static final class BlockingReadUserRepository
            extends UserRepositoryImpl {
        private final String blockedThreadName;
        private final CountDownLatch blockedRead = new CountDownLatch(1);
        private final CountDownLatch continueRead = new CountDownLatch(1);

        private BlockingReadUserRepository(String blockedThreadName) {
            this.blockedThreadName = blockedThreadName;
        }

        @Override
        public Optional<User> findById(Long id) {
            Optional<User> snapshot = super.findById(id).map(this::copy);
            if (Thread.currentThread().getName().equals(blockedThreadName)) {
                blockedRead.countDown();
                try {
                    if (!continueRead.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException(
                                "Timed out waiting to resume repository read.");
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(
                            "Repository read was interrupted.", exception);
                }
            }
            return snapshot;
        }

        private boolean awaitBlockedRead() throws InterruptedException {
            return blockedRead.await(5, TimeUnit.SECONDS);
        }

        private void releaseBlockedRead() {
            continueRead.countDown();
        }

        private User copy(User source) {
            return new User(
                    source.getId(),
                    source.getName(),
                    source.getEmail(),
                    source.getPasswordHash(),
                    source.getRole()
            );
        }
    }

    private static final class BlockingEmailLookupUserRepository
            extends UserRepositoryImpl {
        private final String blockedThreadName;
        private final CountDownLatch blockedLookup = new CountDownLatch(1);
        private final CountDownLatch continueLookup = new CountDownLatch(1);

        private BlockingEmailLookupUserRepository(String blockedThreadName) {
            this.blockedThreadName = blockedThreadName;
        }

        @Override
        public Optional<User> findByEmail(String email) {
            Optional<User> snapshot = super.findByEmail(email).map(this::copy);
            if (Thread.currentThread().getName().equals(blockedThreadName)) {
                blockedLookup.countDown();
                try {
                    if (!continueLookup.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException(
                                "Timed out waiting to resume email lookup.");
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(
                            "Email lookup was interrupted.", exception);
                }
            }
            return snapshot;
        }

        private boolean awaitLookup() throws InterruptedException {
            return blockedLookup.await(5, TimeUnit.SECONDS);
        }

        private void releaseLookup() {
            continueLookup.countDown();
        }

        private User copy(User source) {
            return new User(
                    source.getId(),
                    source.getName(),
                    source.getEmail(),
                    source.getPasswordHash(),
                    source.getRole()
            );
        }
    }
}
