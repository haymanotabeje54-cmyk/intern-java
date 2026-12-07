package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link WorkPlan} records.
 */
public interface WorkPlanRepository {

    /**
     * Saves a new work plan or updates an existing work plan.
     *
     * @param workPlan the work plan to save
     * @return the saved work plan
     */
    WorkPlan save(WorkPlan workPlan);

    /**
     * Finds a work plan by its identifier.
     *
     * @param id the work plan identifier
     * @return an optional containing the work plan if found
     */
    Optional<WorkPlan> findById(Long id);

    /**
     * Retrieves all work plans.
     *
     * @return all work plans
     */
    List<WorkPlan> findAll();

    /**
     * Retrieves work plans associated with a student.
     *
     * @param studentId the student identifier
     * @return the work plans associated with the student
     */
    List<WorkPlan> findByStudentId(Long studentId);

    /**
     * Retrieves work plans associated with a mentor.
     *
     * @param mentorId the mentor identifier
     * @return the work plans associated with the mentor
     */
    List<WorkPlan> findByMentorId(Long mentorId);

    /**
     * Retrieves work plans with the specified status.
     *
     * @param status the work plan status
     * @return the work plans with the status
     */
    List<WorkPlan> findByStatus(String status);

    /**
     * Deletes a work plan by its identifier.
     *
     * @param id the work plan identifier
     */
    void deleteById(Long id);
}
