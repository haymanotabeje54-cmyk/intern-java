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
 * In-memory implementation of {@link ResultRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class ResultRepositoryImpl implements ResultRepository {
    private final Map<Long, Result> results = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new result or updates an existing result.
     *
     * @param result the result to save
     * @return the saved result
     * @throws IllegalArgumentException if result is {@code null}
     * @throws IllegalStateException if no result identifiers remain
     */
    @Override
    public synchronized Result save(Result result) {
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }

        Long id = result.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No result identifiers remain");
            }
            while (results.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No result identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            result.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        results.put(id, result);
        return result;
    }

    /**
     * Finds a result by its identifier.
     *
     * @param id the result identifier
     * @return an optional containing the result if found
     */
    @Override
    public synchronized Optional<Result> findById(Long id) {
        return Optional.ofNullable(results.get(id));
    }

    /**
     * Retrieves all results in insertion order.
     *
     * @return a snapshot list of all results
     */
    @Override
    public synchronized List<Result> findAll() {
        return new ArrayList<>(results.values());
    }

    /**
     * Retrieves results associated with a student.
     *
     * @param studentId the student identifier
     * @return a list of matching results in insertion order
     */
    @Override
    public synchronized List<Result> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }
        List<Result> matchingResults = new ArrayList<>();
        for (Result result : results.values()) {
            if (studentId.equals(result.getStudentId())) {
                matchingResults.add(result);
            }
        }
        return matchingResults;
    }

    /**
     * Deletes a result by its identifier. Does nothing if no matching result
     * exists.
     *
     * @param id the result identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        results.remove(id);
    }
}
