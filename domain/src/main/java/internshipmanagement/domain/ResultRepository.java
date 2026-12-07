package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Result} records.
 */
public interface ResultRepository {

    /**
     * Saves a new result or updates an existing result.
     *
     * @param result the result to save
     * @return the saved result
     */
    Result save(Result result);

    /**
     * Finds a result by its identifier.
     *
     * @param id the result identifier
     * @return an optional containing the result if found
     */
    Optional<Result> findById(Long id);

    /**
     * Retrieves all results.
     *
     * @return all results
     */
    List<Result> findAll();

    /**
     * Retrieves results associated with a student.
     *
     * @param studentId the student identifier
     * @return the results associated with the student
     */
    List<Result> findByStudentId(Long studentId);

    /**
     * Deletes a result by its identifier.
     *
     * @param id the result identifier
     */
    void deleteById(Long id);
}
