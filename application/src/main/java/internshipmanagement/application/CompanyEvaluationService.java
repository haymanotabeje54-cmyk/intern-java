package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides company-evaluation-related application operations.
 */
public class CompanyEvaluationService {
    private final CompanyEvaluationRepository companyEvaluationRepository;

    /**
     * Creates a company evaluation service using the supplied repository.
     *
     * @param companyEvaluationRepository the company evaluation repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public CompanyEvaluationService(CompanyEvaluationRepository companyEvaluationRepository) {
        if (companyEvaluationRepository == null) {
            throw new IllegalArgumentException("companyEvaluationRepository must not be null");
        }
        this.companyEvaluationRepository = companyEvaluationRepository;
    }

    /**
     * Saves a company evaluation.
     *
     * @param evaluation the evaluation to save
     * @return the saved evaluation
     */
    public CompanyEvaluation saveEvaluation(CompanyEvaluation evaluation) {
        validateEvaluation(evaluation);
        return companyEvaluationRepository.save(evaluation);
    }

    /**
     * Finds a company evaluation by its identifier.
     *
     * @param id the evaluation identifier
     * @return the matching evaluation, if found
     */
    public Optional<CompanyEvaluation> findById(Long id) {
        validateId(id);
        return companyEvaluationRepository.findById(id);
    }

    /**
     * Retrieves all company evaluations.
     *
     * @return all company evaluations
     */
    public List<CompanyEvaluation> findAll() {
        return companyEvaluationRepository.findAll();
    }

    /**
     * Retrieves evaluations associated with a student.
     *
     * @param studentId the student identifier
     * @return the matching evaluations
     */
    public List<CompanyEvaluation> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return companyEvaluationRepository.findByStudentId(studentId);
    }

    /**
     * Retrieves evaluations submitted by a supervisor.
     *
     * @param supervisorId the supervisor identifier
     * @return the matching evaluations
     */
    public List<CompanyEvaluation> findBySupervisorId(Long supervisorId) {
        validateOptionalId(supervisorId, "supervisorId");
        return companyEvaluationRepository.findBySupervisorId(supervisorId);
    }

    /**
     * Deletes a company evaluation by its identifier.
     *
     * @param id the evaluation identifier
     */
    public void deleteEvaluation(Long id) {
        validateId(id);
        companyEvaluationRepository.deleteById(id);
    }

    private void validateEvaluation(CompanyEvaluation evaluation) {
        if (evaluation == null) {
            throw new IllegalArgumentException("evaluation must not be null");
        }
        if (evaluation.getId() != null) {
            evaluation.setId(evaluation.getId());
        }
        if (evaluation.getStudentId() != null) {
            evaluation.setStudentId(evaluation.getStudentId());
        }
        if (evaluation.getSupervisorId() != null) {
            evaluation.setSupervisorId(evaluation.getSupervisorId());
        }
        evaluation.setEvaluationDate(evaluation.getEvaluationDate());
        evaluation.setScores(evaluation.getScores());
        evaluation.setFeedback(evaluation.getFeedback());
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
