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
 * In-memory implementation of {@link CompanySupervisorRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class CompanySupervisorRepositoryImpl implements CompanySupervisorRepository {
    private final Map<Long, CompanySupervisor> supervisors = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new company supervisor or updates an existing one.
     *
     * @param supervisor the company supervisor to save
     * @return the saved company supervisor
     * @throws IllegalArgumentException if supervisor is {@code null}
     * @throws IllegalStateException if no supervisor identifiers remain
     */
    @Override
    public synchronized CompanySupervisor save(CompanySupervisor supervisor) {
        if (supervisor == null) {
            throw new IllegalArgumentException("supervisor must not be null");
        }

        Long id = supervisor.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No supervisor identifiers remain");
            }
            while (supervisors.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No supervisor identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            supervisor.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        supervisors.put(id, supervisor);
        return supervisor;
    }

    /**
     * Finds a company supervisor by its identifier.
     *
     * @param id the supervisor identifier
     * @return an optional containing the supervisor if found
     */
    @Override
    public synchronized Optional<CompanySupervisor> findById(Long id) {
        return Optional.ofNullable(supervisors.get(id));
    }

    /**
     * Retrieves all company supervisors in insertion order.
     *
     * @return a snapshot list of all company supervisors
     */
    @Override
    public synchronized List<CompanySupervisor> findAll() {
        return new ArrayList<>(supervisors.values());
    }

    /**
     * Finds a company supervisor by its associated user identifier.
     *
     * @param userId the associated user identifier
     * @return an optional containing the first matching supervisor if found
     */
    @Override
    public synchronized Optional<CompanySupervisor> findByUserId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return supervisors.values().stream()
                .filter(supervisor -> userId.equals(supervisor.getUserId()))
                .findFirst();
    }

    /**
     * Retrieves company supervisors associated with a company.
     *
     * @param companyId the company identifier
     * @return a list of matching supervisors in insertion order
     */
    @Override
    public synchronized List<CompanySupervisor> findByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }
        List<CompanySupervisor> matchingSupervisors = new ArrayList<>();
        for (CompanySupervisor supervisor : supervisors.values()) {
            if (companyId.equals(supervisor.getCompanyId())) {
                matchingSupervisors.add(supervisor);
            }
        }
        return matchingSupervisors;
    }

    /**
     * Deletes a company supervisor by its identifier. Does nothing if no
     * matching supervisor exists.
     *
     * @param id the supervisor identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        supervisors.remove(id);
    }
}
