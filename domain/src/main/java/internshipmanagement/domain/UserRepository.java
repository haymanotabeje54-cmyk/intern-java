
package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for User records.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    List<User> findAll();

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /**
     * Updates only the supplied profile fields. A {@code null} field is left
     * unchanged; password hash and role are never modified.
     *
     * @param id user identifier
     * @param name new name, or {@code null} to leave unchanged
     * @param email new email, or {@code null} to leave unchanged
     * @return {@code true} if the user exists and the update was applied
     */
    boolean updateProfile(Long id, String name, String email);

    /**
     * Replaces the password hash only if it still matches the expected hash.
     *
     * @param id user identifier
     * @param expectedPasswordHash current password hash
     * @param newPasswordHash replacement password hash
     * @return {@code true} if the expected hash matched and was replaced
     */
    boolean updatePasswordHash(
            Long id,
            String expectedPasswordHash,
            String newPasswordHash
    );

    void deleteById(Long id);
}
