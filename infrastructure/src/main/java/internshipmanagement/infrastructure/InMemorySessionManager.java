package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Process-local session store suitable for a single running application
 * instance. Replace with a shared store when sessions must survive restarts
 * or be shared across application instances.
 */
public final class InMemorySessionManager implements SessionManager {
    private static final int SESSION_ID_BYTES = 32;
    private static final int USER_LOCK_STRIPES = 64;
    public static final Duration DEFAULT_SESSION_EXPIRATION =
            Duration.ofMinutes(30);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final ConcurrentMap<String, AuthenticationSession> sessions =
            new ConcurrentHashMap<>();
    private final ReentrantLock[] userLocks;
    private final Duration sessionExpiration;
    private final Clock clock;

    /**
     * Creates a session store with the default 30-minute expiration.
     */
    public InMemorySessionManager() {
        this(DEFAULT_SESSION_EXPIRATION, Clock.systemUTC());
    }

    /**
     * Creates a session store with a configurable expiration duration.
     *
     * @param sessionExpiration positive duration for each session
     */
    public InMemorySessionManager(Duration sessionExpiration) {
        this(sessionExpiration, Clock.systemUTC());
    }

    /**
     * Creates a session store with configurable time and expiration sources.
     *
     * @param sessionExpiration positive duration for each session
     * @param clock clock used to create and validate timestamps
     */
    public InMemorySessionManager(Duration sessionExpiration, Clock clock) {
        if (sessionExpiration == null || sessionExpiration.isZero()
                || sessionExpiration.isNegative()) {
            throw new IllegalArgumentException(
                    "sessionExpiration must be a positive duration");
        }
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        this.sessionExpiration = sessionExpiration;
        this.clock = clock;
        this.userLocks = createUserLocks();
    }

    @Override
    public AuthenticationSession createSession(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        if (user.getId() == null) {
            throw new IllegalArgumentException("user must have a persisted ID");
        }

        purgeExpiredSessions();
        AuthenticatedUser authenticatedUser = AuthenticatedUser.from(user);
        while (true) {
            byte[] randomBytes = new byte[SESSION_ID_BYTES];
            SECURE_RANDOM.nextBytes(randomBytes);
            String sessionId = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);
            Instant createdAt = clock.instant();
            AuthenticationSession session =
                    new AuthenticationSession(
                            sessionId,
                            authenticatedUser,
                            createdAt,
                            createdAt.plus(sessionExpiration));

            if (sessions.putIfAbsent(sessionId, session) == null) {
                return session;
            }
        }
    }

    @Override
    public Optional<AuthenticationSession> findSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return Optional.empty();
        }
        AuthenticationSession session = sessions.get(sessionId);
        if (session == null) {
            return Optional.empty();
        }
        if (!session.expiresAt().isAfter(clock.instant())) {
            sessions.remove(sessionId, session);
            return Optional.empty();
        }
        return Optional.of(session);
    }

    @Override
    public boolean invalidateSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return false;
        }
        Optional<AuthenticationSession> session = findSession(sessionId);
        return session.isPresent()
                && sessions.remove(sessionId, session.get());
    }

    @Override
    public int invalidateSessionsForUser(Long userId) {
        if (userId == null) {
            return 0;
        }

        purgeExpiredSessions();
        int invalidated = 0;
        for (Map.Entry<String, AuthenticationSession> entry
                : sessions.entrySet()) {
            if (Objects.equals(entry.getValue().user().id(), userId)
                    && sessions.remove(entry.getKey(), entry.getValue())) {
                invalidated++;
            }
        }
        return invalidated;
    }

    @Override
    public int purgeExpiredSessions() {
        Instant now = clock.instant();
        int removed = 0;
        for (Map.Entry<String, AuthenticationSession> entry
                : sessions.entrySet()) {
            if (!entry.getValue().expiresAt().isAfter(now)
                    && sessions.remove(entry.getKey(), entry.getValue())) {
                removed++;
            }
        }
        return removed;
    }

    @Override
    public <T> T withUserLock(Long userId, Supplier<T> operation) {
        if (userId == null || userId < 0) {
            throw new IllegalArgumentException("userId must be a valid user ID");
        }
        if (operation == null) {
            throw new IllegalArgumentException("operation must not be null");
        }

        int stripe = Math.floorMod(
                Long.hashCode(userId), USER_LOCK_STRIPES);
        ReentrantLock lock = userLocks[stripe];
        lock.lock();
        try {
            return operation.get();
        } finally {
            lock.unlock();
        }
    }

    private ReentrantLock[] createUserLocks() {
        ReentrantLock[] locks = new ReentrantLock[USER_LOCK_STRIPES];
        for (int index = 0; index < locks.length; index++) {
            locks[index] = new ReentrantLock();
        }
        return locks;
    }
}
