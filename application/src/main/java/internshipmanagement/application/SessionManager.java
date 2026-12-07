package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Manages server-side authenticated sessions.
 *
 * Implementations must treat session IDs as bearer credentials and must not
 * store password hashes in session state.
 */
public interface SessionManager {

    /**
     * Creates a session for a persisted user.
     *
     * @param user authenticated user
     * @return the new session
     */
    AuthenticationSession createSession(User user);

    /**
     * Finds an active session by its opaque identifier.
     *
     * @param sessionId session bearer token
     * @return the active session, if present
     */
    Optional<AuthenticationSession> findSession(String sessionId);

    /**
     * Invalidates a session.
     *
     * @param sessionId session bearer token
     * @return {@code true} if an active session was invalidated
     */
    boolean invalidateSession(String sessionId);

    /**
     * Invalidates every session belonging to a user.
     *
     * @param userId user identifier
     * @return the number of active sessions invalidated
     */
    int invalidateSessionsForUser(Long userId);

    /**
     * Removes all expired sessions from the store.
     *
     * @return the number of expired sessions removed
     */
    int purgeExpiredSessions();

    /**
     * Executes a user-scoped operation while holding the same lock used by
     * other authentication and password-change operations for that user.
     *
     * @param userId user identifier
     * @param operation operation to execute
     * @param <T> operation result type
     * @return operation result
     */
    <T> T withUserLock(Long userId, Supplier<T> operation);
}
