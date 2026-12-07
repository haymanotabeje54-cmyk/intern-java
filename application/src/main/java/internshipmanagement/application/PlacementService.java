package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides placement-related application operations.
 */
public class PlacementService {
    private final PlacementRepository placementRepository;

    /**
     * Creates a placement service using the supplied repository.
     *
     * @param placementRepository the placement repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public PlacementService(PlacementRepository placementRepository) {
        if (placementRepository == null) {
            throw new IllegalArgumentException("placementRepository must not be null");
        }
        this.placementRepository = placementRepository;
    }

    /**
     * Creates a placement.
     *
     * @param placement the placement to create
     * @return the saved placement
     */
    public Placement createPlacement(Placement placement) {
        validatePlacement(placement);
        return placementRepository.save(placement);
    }

    /**
     * Finds a placement by its identifier.
     *
     * @param id the placement identifier
     * @return the matching placement, if found
     */
    public Optional<Placement> findById(Long id) {
        validateId(id);
        return placementRepository.findById(id);
    }

    /**
     * Retrieves all placements.
     *
     * @return all placements
     */
    public List<Placement> findAll() {
        return placementRepository.findAll();
    }

    /**
     * Finds a placement by its associated student identifier.
     *
     * @param studentId the student identifier
     * @return the matching placement, if found
     */
    public Optional<Placement> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return placementRepository.findByStudentId(studentId);
    }

    /**
     * Retrieves placements associated with a company.
     *
     * @param companyId the company identifier
     * @return the matching placements
     */
    public List<Placement> findByCompanyId(Long companyId) {
        validateOptionalId(companyId, "companyId");
        return placementRepository.findByCompanyId(companyId);
    }

    /**
     * Updates an existing placement.
     *
     * @param placement the placement to update
     * @return the saved placement
     */
    public Placement updatePlacement(Placement placement) {
        validatePlacement(placement);
        if (placement.getId() == null) {
            throw new IllegalArgumentException("placement id must not be null");
        }

        Optional<Placement> existingPlacement =
                placementRepository.findById(placement.getId());
        if (existingPlacement.isEmpty()) {
            throw new IllegalArgumentException("placement not found");
        }

        Placement storedPlacement = existingPlacement.get();
        storedPlacement.setStudentId(placement.getStudentId());
        storedPlacement.setCompanyId(placement.getCompanyId());
        storedPlacement.setAssignmentDate(placement.getAssignmentDate());
        return placementRepository.save(storedPlacement);
    }

    /**
     * Deletes a placement by its identifier.
     *
     * @param id the placement identifier
     */
    public void deletePlacement(Long id) {
        validateId(id);
        placementRepository.deleteById(id);
    }

    private void validatePlacement(Placement placement) {
        if (placement == null) {
            throw new IllegalArgumentException("placement must not be null");
        }
        if (placement.getId() != null) {
            placement.setId(placement.getId());
        }
        if (placement.getStudentId() != null) {
            placement.setStudentId(placement.getStudentId());
        }
        if (placement.getCompanyId() != null) {
            placement.setCompanyId(placement.getCompanyId());
        }
        placement.setAssignmentDate(placement.getAssignmentDate());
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
