package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides result-related application operations.
 */
public class ResultService {
    private final ResultRepository resultRepository;

    /**
     * Creates a result service using the supplied repository.
     *
     * @param resultRepository the result repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public ResultService(ResultRepository resultRepository) {
        if (resultRepository == null) {
            throw new IllegalArgumentException("resultRepository must not be null");
        }
        this.resultRepository = resultRepository;
    }

    /**
     * Creates a result.
     *
     * @param result the result to create
     * @return the saved result
     */
    public Result createResult(Result result) {
        validateResult(result);
        return resultRepository.save(result);
    }

    /**
     * Finds a result by its identifier.
     *
     * @param id the result identifier
     * @return the matching result, if found
     */
    public Optional<Result> findById(Long id) {
        validateId(id);
        return resultRepository.findById(id);
    }

    /**
     * Retrieves all results.
     *
     * @return all results
     */
    public List<Result> findAll() {
        return resultRepository.findAll();
    }

    /**
     * Retrieves results associated with a student.
     *
     * @param studentId the student identifier
     * @return the matching results
     */
    public List<Result> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return resultRepository.findByStudentId(studentId);
    }

    /**
     * Updates an existing result.
     *
     * @param result the result to update
     * @return the saved result
     */
    public Result updateResult(Result result) {
        validateResult(result);
        if (result.getId() == null) {
            throw new IllegalArgumentException("result id must not be null");
        }

        Optional<Result> existingResult =
                resultRepository.findById(result.getId());
        if (existingResult.isEmpty()) {
            throw new IllegalArgumentException("result not found");
        }

        Result storedResult = existingResult.get();
        storedResult.setStudentId(result.getStudentId());
        storedResult.setResultDetails(result.getResultDetails());
        storedResult.setSubmissionDate(result.getSubmissionDate());
        return resultRepository.save(storedResult);
    }

    /**
     * Deletes a result by its identifier.
     *
     * @param id the result identifier
     */
    public void deleteResult(Long id) {
        validateId(id);
        resultRepository.deleteById(id);
    }

    private void validateResult(Result result) {
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }
        if (result.getId() != null) {
            result.setId(result.getId());
        }
        if (result.getStudentId() != null) {
            result.setStudentId(result.getStudentId());
        }
        result.setResultDetails(result.getResultDetails());
        result.setSubmissionDate(result.getSubmissionDate());
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }
}
