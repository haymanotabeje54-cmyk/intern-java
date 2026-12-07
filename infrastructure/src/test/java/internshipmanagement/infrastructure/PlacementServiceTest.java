package internshipmanagement.infrastructure;

import internshipmanagement.application.*;

import internshipmanagement.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlacementServiceTest {
    private PlacementRepositoryImpl repository;
    private PlacementService placementService;

    @BeforeEach
    void setUp() {
        repository = new PlacementRepositoryImpl();
        placementService = new PlacementService(repository);
    }

    @Test
    void savingValidPlacementAssignsIdAndReturnsPlacement() {
        Placement saved = placementService.createPlacement(
                validPlacement(10L, 20L));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(10L, saved.getStudentId());
        assertEquals(20L, saved.getCompanyId());
    }

    @Test
    void findingPlacementByIdReturnsSavedPlacement() {
        Placement saved = placementService.createPlacement(
                validPlacement(10L, 20L));

        Optional<Placement> found =
                placementService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(10L, found.get().getStudentId());
    }

    @Test
    void findingAllPlacementsReturnsSavedPlacements() {
        placementService.createPlacement(validPlacement(10L, 20L));
        placementService.createPlacement(validPlacement(11L, 21L));

        List<Placement> placements = placementService.findAll();

        assertEquals(2, placements.size());
    }

    @Test
    void findingPlacementByStudentIdReturnsMatchingPlacement() {
        placementService.createPlacement(validPlacement(10L, 20L));

        Optional<Placement> found =
                placementService.findByStudentId(10L);

        assertTrue(found.isPresent());
        assertEquals(10L, found.get().getStudentId());
    }

    @Test
    void findingPlacementByUnknownStudentIdReturnsEmpty() {
        placementService.createPlacement(validPlacement(10L, 20L));

        assertFalse(
                placementService.findByStudentId(99L).isPresent());
    }

    @Test
    void findingPlacementByNullStudentIdDelegatesToRepository() {
        assertFalse(
                placementService.findByStudentId(null).isPresent());
    }

    @Test
    void findingPlacementsByCompanyIdReturnsMatchingPlacements() {
        placementService.createPlacement(validPlacement(10L, 20L));
        placementService.createPlacement(validPlacement(11L, 20L));
        placementService.createPlacement(validPlacement(12L, 21L));

        List<Placement> placements =
                placementService.findByCompanyId(20L);

        assertEquals(2, placements.size());
    }

    @Test
    void findingPlacementsByUnknownCompanyIdReturnsEmpty() {
        placementService.createPlacement(validPlacement(10L, 20L));

        assertTrue(
                placementService.findByCompanyId(99L).isEmpty());
    }

    @Test
    void findingPlacementsByNullCompanyIdDelegatesToRepository() {
        assertTrue(
                placementService.findByCompanyId(null).isEmpty());
    }

    @Test
    void updatingPlacementUpdatesFieldsAndPreservesId() {
        Placement saved = placementService.createPlacement(
                validPlacement(10L, 20L));
        Placement update = new Placement(
                saved.getId(),
                11L,
                21L,
                LocalDate.of(2026, 4, 1));

        Placement updated =
                placementService.updatePlacement(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(11L, updated.getStudentId());
        assertEquals(21L, updated.getCompanyId());
        assertEquals(
                LocalDate.of(2026, 4, 1),
                updated.getAssignmentDate());
    }

    @Test
    void updatingMissingPlacementThrowsException() {
        Placement update = new Placement(
                99L,
                10L,
                20L,
                LocalDate.of(2026, 4, 1));

        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.updatePlacement(update));
    }

    @Test
    void updatingPlacementRejectsNullId() {
        Placement update = validPlacement(10L, 20L);

        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.updatePlacement(update));
    }

    @Test
    void deletingPlacementByIdRemovesPlacement() {
        Placement saved = placementService.createPlacement(
                validPlacement(10L, 20L));

        placementService.deletePlacement(saved.getId());

        assertFalse(
                placementService.findById(saved.getId()).isPresent());
    }

    @Test
    void createRejectsNullPlacement() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.createPlacement(null));
    }

    @Test
    void createRejectsNegativePlacementId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.createPlacement(
                        new Placement(
                                -1L,
                                10L,
                                20L,
                                LocalDate.of(2026, 4, 1))));
    }

    @Test
    void createRejectsNegativeStudentId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.createPlacement(
                        new Placement(
                                null,
                                -1L,
                                20L,
                                LocalDate.of(2026, 4, 1))));
    }

    @Test
    void createRejectsNegativeCompanyId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.createPlacement(
                        new Placement(
                                null,
                                10L,
                                -1L,
                                LocalDate.of(2026, 4, 1))));
    }

    @Test
    void createAllowsNullAssignmentDate() {
        Placement placement =
                new Placement(null, 10L, 20L, null);

        Placement saved =
                placementService.createPlacement(placement);

        assertNotNull(saved.getId());
        assertEquals(null, saved.getAssignmentDate());
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.findById(-1L));
    }

    @Test
    void findByStudentIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.findByStudentId(-1L));
    }

    @Test
    void findByCompanyIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.findByCompanyId(-1L));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.deletePlacement(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> placementService.deletePlacement(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlacementService(null));
    }

    private Placement validPlacement(
            Long studentId,
            Long companyId) {
        return new Placement(
                null,
                studentId,
                companyId,
                LocalDate.of(2026, 4, 1));
    }
}
