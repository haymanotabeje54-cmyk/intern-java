package internshipmanagement.application;

import internshipmanagement.domain.*;

/**
 * Public, non-sensitive view of an authenticated user.
 *
 * @param id the user identifier
 * @param name the user's name
 * @param email the user's email address
 * @param role the role assigned to the user
 */
public record AuthenticatedUser(Long id, String name, String email, String role) {

    public static AuthenticatedUser from(User user) {
        return new AuthenticatedUser(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
