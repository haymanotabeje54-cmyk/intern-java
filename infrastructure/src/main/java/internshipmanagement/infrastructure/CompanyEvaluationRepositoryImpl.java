package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link CompanyEvaluationRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class CompanyEvaluationRepositoryImpl implements CompanyEvaluationRepository {
    private final Map<Long, CompanyEvaluation> evaluations = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new company evaluation or updates an existing evaluation.
     *
     * @param evaluation the evaluation to save
     * @return the saved evaluation
     * @throws IllegalArgumentException if evaluation is {@code null}
     * @throws IllegalStateException if no evaluation identifiers remain
     */
    @Override
    public synchronized CompanyEvaluation save(CompanyEvaluation evaluation) {
        if (evaluation == null) {
            throw new IllegalArgumentException("evaluation must not be null");
        }

        Long id = evaluation.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No company evaluation identifiers remain");
            }
            while (evaluations.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No company evaluation identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            evaluation.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        evaluations.put(id, evaluation);
        return evaluation;
    }

    /**
     * Finds a company evaluation by its identifier.
     *
     * @param id the evaluation identifier
     * @return an optional containing the evaluation if found
     */
    @Override
    public synchronized Optional<CompanyEvaluation> findById(Long id) {
        return Optional.ofNullable(evaluations.get(id));
    }

    /**
     * Retrieves all company evaluations in insertion order.
     *
     * @return a snapshot list of all evaluations
     */
    @Override
    public synchronized List<CompanyEvaluation> findAll() {
        return new ArrayList<>(evaluations.values());
    }

    /**
     * Retrieves evaluations associated with a student.
     *
     * @param studentId the student identifier
     * @return a list of matching evaluations in insertion order
     */
    @Override
    public synchronized List<CompanyEvaluation> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }
        List<CompanyEvaluation> matchingEvaluations = new ArrayList<>();
        for (CompanyEvaluation evaluation : evaluations.values()) {
            if (studentId.equals(evaluation.getStudentId())) {
                matchingEvaluations.add(evaluation);
            }
        }
        return matchingEvaluations;
    }

    /**
     * Retrieves evaluations submitted by a supervisor.
     *
     * @param supervisorId the supervisor identifier
     * @return a list of matching evaluations in insertion order
     */
    @Override
    public synchronized List<CompanyEvaluation> findBySupervisorId(Long supervisorId) {
        if (supervisorId == null) {
            return List.of();
        }
        List<CompanyEvaluation> matchingEvaluations = new ArrayList<>();
        for (CompanyEvaluation evaluation : evaluations.values()) {
            if (supervisorId.equals(evaluation.getSupervisorId())) {
                matchingEvaluations.add(evaluation);
            }
        }
        return matchingEvaluations;
    }

    /**
     * Deletes a company evaluation by its identifier. Does nothing if no
     * matching evaluation exists.
     *
     * @param id the evaluation identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        evaluations.remove(id);
    }
}
