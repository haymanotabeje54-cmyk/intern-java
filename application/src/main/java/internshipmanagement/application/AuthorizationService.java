package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.Optional;

/**
 * Performs role-based authorization using role information held in an
 * authenticated server-side session.
 */
public final class AuthorizationService {
    private final SessionManager sessionManager;
    private final PermissionPolicy permissionPolicy;

    /**
     * Creates an authorization service.
     *
     * @param sessionManager source of trusted authenticated sessions
     * @param permissionPolicy approved role-to-operation policy
     */
    public AuthorizationService(
            SessionManager sessionManager,
            PermissionPolicy permissionPolicy
    ) {
        if (sessionManager == null) {
            throw new IllegalArgumentException("sessionManager must not be null");
        }
        if (permissionPolicy == null) {
            throw new IllegalArgumentException("permissionPolicy must not be null");
        }
        this.sessionManager = sessionManager;
        this.permissionPolicy = permissionPolicy;
    }

    /**
     * Returns the role assigned to the user represented by an active session.
     *
     * @param sessionId session bearer token
     * @return the assigned role, if the session has one
     */
    public Optional<String> getAuthenticatedRole(String sessionId) {
        return sessionManager.findSession(sessionId)
                .map(AuthenticationSession::user)
                .map(AuthenticatedUser::role)
                .filter(role -> role != null && !role.isBlank());
    }

    /**
     * Checks an operation against the role stored in the active session.
     * A role supplied separately by a caller is never accepted.
     *
     * @param sessionId session bearer token
     * @param operation application operation identifier
     * @return {@code true} only when the session and policy allow the operation
     */
    public boolean isAuthorized(String sessionId, String operation) {
        if (operation == null || operation.isBlank()) {
            throw new IllegalArgumentException(
                    "operation must not be null or blank");
        }

        return getAuthenticatedRole(sessionId)
                .map(role -> permissionPolicy.allows(role, operation))
                .orElse(false);
    }

    /**
     * Rejects the request unless the active session's role is permitted.
     *
     * @param sessionId session bearer token
     * @param operation application operation identifier
     * @throws SecurityException if the session is missing or unauthorized
     */
    public void requireAuthorized(String sessionId, String operation) {
        if (!isAuthorized(sessionId, operation)) {
            throw new SecurityException("Access denied.");
        }
    }
}
