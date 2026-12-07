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
 * In-memory implementation of {@link PlacementRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class PlacementRepositoryImpl implements PlacementRepository {
    private final Map<Long, Placement> placements = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new placement or updates an existing placement.
     *
     * @param placement the placement to save
     * @return the saved placement
     * @throws IllegalArgumentException if placement is {@code null}
     * @throws IllegalStateException if no placement identifiers remain
     */
    @Override
    public synchronized Placement save(Placement placement) {
        if (placement == null) {
            throw new IllegalArgumentException("placement must not be null");
        }

        Long id = placement.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No placement identifiers remain");
            }
            while (placements.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No placement identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            placement.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        placements.put(id, placement);
        return placement;
    }

    /**
     * Finds a placement by its identifier.
     *
     * @param id the placement identifier
     * @return an optional containing the placement if found
     */
    @Override
    public synchronized Optional<Placement> findById(Long id) {
        return Optional.ofNullable(placements.get(id));
    }

    /**
     * Retrieves all placements in insertion order.
     *
     * @return a snapshot list of all placements
     */
    @Override
    public synchronized List<Placement> findAll() {
        return new ArrayList<>(placements.values());
    }

    /**
     * Finds a placement by its associated student identifier.
     *
     * @param studentId the associated student identifier
     * @return an optional containing the first matching placement if found
     */
    @Override
    public synchronized Optional<Placement> findByStudentId(Long studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        return placements.values().stream()
                .filter(placement -> studentId.equals(placement.getStudentId()))
                .findFirst();
    }

    /**
     * Retrieves placements associated with a company.
     *
     * @param companyId the company identifier
     * @return a list of matching placements in insertion order
     */
    @Override
    public synchronized List<Placement> findByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }
        List<Placement> matchingPlacements = new ArrayList<>();
        for (Placement placement : placements.values()) {
            if (companyId.equals(placement.getCompanyId())) {
                matchingPlacements.add(placement);
            }
        }
        return matchingPlacements;
    }

    /**
     * Deletes a placement by its identifier. Does nothing if no matching
     * placement exists.
     *
     * @param id the placement identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        placements.remove(id);
    }
}
