package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Mentor} records.
 */
public interface MentorRepository {

    /**
     * Saves a new mentor or updates an existing mentor.
     *
     * @param mentor the mentor to save
     * @return the saved mentor
     */
    Mentor save(Mentor mentor);

    /**
     * Finds a mentor by its identifier.
     *
     * @param id the mentor identifier
     * @return an optional containing the mentor if found
     */
    Optional<Mentor> findById(Long id);

    /**
     * Retrieves all mentors.
     *
     * @return all mentors
     */
    List<Mentor> findAll();

    /**
     * Finds a mentor by its associated user identifier.
     *
     * @param userId the associated user identifier
     * @return an optional containing the mentor if found
     */
    Optional<Mentor> findByUserId(Long userId);

    /**
     * Deletes a mentor by its identifier.
     *
     * @param id the mentor identifier
     */
    void deleteById(Long id);
}
