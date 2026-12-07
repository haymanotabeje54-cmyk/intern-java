package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.time.Instant;

/**
 * A server-side authenticated session handle and its safe user view.
 *
 * @param sessionId opaque bearer token used to refer to the session
 * @param user authenticated user information without password credentials
 * @param createdAt session creation time
 * @param expiresAt time after which the session is no longer valid
 */
public record AuthenticationSession(
        String sessionId,
        AuthenticatedUser user,
        Instant createdAt,
        Instant expiresAt
) {
    public AuthenticationSession {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("sessionId must not be null or blank");
        }
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        if (createdAt == null || expiresAt == null
                || !expiresAt.isAfter(createdAt)) {
            throw new IllegalArgumentException(
                    "session expiration must be after its creation time");
        }
    }
}
