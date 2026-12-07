package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Feedback} records.
 */
public interface FeedbackRepository {

    /**
     * Saves new feedback or updates existing feedback.
     *
     * @param feedback the feedback to save
     * @return the saved feedback
     */
    Feedback save(Feedback feedback);

    /**
     * Finds feedback by its identifier.
     *
     * @param id the feedback identifier
     * @return an optional containing the feedback if found
     */
    Optional<Feedback> findById(Long id);

    /**
     * Retrieves all feedback records.
     *
     * @return all feedback records
     */
    List<Feedback> findAll();

    /**
     * Retrieves feedback associated with a work plan.
     *
     * @param workPlanId the work plan identifier
     * @return the feedback records associated with the work plan
     */
    List<Feedback> findByWorkPlanId(Long workPlanId);

    /**
     * Retrieves feedback provided by a mentor.
     *
     * @param mentorId the mentor identifier
     * @return the feedback records associated with the mentor
     */
    List<Feedback> findByMentorId(Long mentorId);

    /**
     * Deletes feedback by its identifier.
     *
     * @param id the feedback identifier
     */
    void deleteById(Long id);
}
