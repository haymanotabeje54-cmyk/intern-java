package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link CompanyEvaluation} records.
 */
public interface CompanyEvaluationRepository {

    /**
     * Saves a new company evaluation or updates an existing evaluation.
     *
     * @param evaluation the evaluation to save
     * @return the saved evaluation
     */
    CompanyEvaluation save(CompanyEvaluation evaluation);

    /**
     * Finds an evaluation by its identifier.
     *
     * @param id the evaluation identifier
     * @return an optional containing the evaluation if found
     */
    Optional<CompanyEvaluation> findById(Long id);

    /**
     * Retrieves all company evaluations.
     *
     * @return all company evaluations
     */
    List<CompanyEvaluation> findAll();

    /**
     * Retrieves company evaluations associated with a student.
     *
     * @param studentId the student identifier
     * @return the evaluations associated with the student
     */
    List<CompanyEvaluation> findByStudentId(Long studentId);

    /**
     * Retrieves company evaluations submitted by a supervisor.
     *
     * @param supervisorId the supervisor identifier
     * @return the evaluations associated with the supervisor
     */
    List<CompanyEvaluation> findBySupervisorId(Long supervisorId);

    /**
     * Deletes a company evaluation by its identifier.
     *
     * @param id the evaluation identifier
     */
    void deleteById(Long id);
}
