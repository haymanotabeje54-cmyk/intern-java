package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Placement} records.
 */
public interface PlacementRepository {

    /**
     * Saves a new placement or updates an existing placement.
     *
     * @param placement the placement to save
     * @return the saved placement
     */
    Placement save(Placement placement);

    /**
     * Finds a placement by its identifier.
     *
     * @param id the placement identifier
     * @return an optional containing the placement if found
     */
    Optional<Placement> findById(Long id);

    /**
     * Retrieves all placements.
     *
     * @return all placements
     */
    List<Placement> findAll();

    /**
     * Finds a placement by its associated student identifier.
     *
     * @param studentId the associated student identifier
     * @return an optional containing the placement if found
     */
    Optional<Placement> findByStudentId(Long studentId);

    /**
     * Retrieves placements associated with a company.
     *
     * @param companyId the company identifier
     * @return the placements associated with the company
     */
    List<Placement> findByCompanyId(Long companyId);

    /**
     * Deletes a placement by its identifier.
     *
     * @param id the placement identifier
     */
    void deleteById(Long id);
}
