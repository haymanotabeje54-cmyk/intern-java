package internshipmanagement.infrastructure;

import internshipmanagement.application.*;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanySupervisorServiceTest {
    private CompanySupervisorRepositoryImpl repository;
    private CompanySupervisorService supervisorService;

    @BeforeEach
    void setUp() {
        repository = new CompanySupervisorRepositoryImpl();
        supervisorService = new CompanySupervisorService(repository);
    }

    @Test
    void savingValidSupervisorAssignsIdAndReturnsSupervisor() {
        CompanySupervisor saved = supervisorService.saveSupervisor(
                validSupervisor(10L, 20L));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(10L, saved.getUserId());
        assertEquals(20L, saved.getCompanyId());
    }

    @Test
    void savingSupervisorWithNullOptionalIdsIsAllowed() {
        CompanySupervisor saved =
                supervisorService.saveSupervisor(new CompanySupervisor());

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
    }

    @Test
    void findingSupervisorByIdReturnsSavedSupervisor() {
        CompanySupervisor saved = supervisorService.saveSupervisor(
                validSupervisor(10L, 20L));

        Optional<CompanySupervisor> found =
                supervisorService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(10L, found.get().getUserId());
        assertEquals(20L, found.get().getCompanyId());
    }

    @Test
    void findingAllSupervisorsReturnsSavedSupervisors() {
        supervisorService.saveSupervisor(validSupervisor(10L, 20L));
        supervisorService.saveSupervisor(validSupervisor(11L, 21L));

        List<CompanySupervisor> supervisors =
                supervisorService.findAll();

        assertEquals(2, supervisors.size());
    }

    @Test
    void findingSupervisorByUserIdReturnsMatchingSupervisor() {
        supervisorService.saveSupervisor(validSupervisor(10L, 20L));

        Optional<CompanySupervisor> found =
                supervisorService.findByUserId(10L);

        assertTrue(found.isPresent());
        assertEquals(10L, found.get().getUserId());
    }

    @Test
    void findingSupervisorByUserIdReturnsEmptyForUnknownUserId() {
        supervisorService.saveSupervisor(validSupervisor(10L, 20L));

        Optional<CompanySupervisor> found =
                supervisorService.findByUserId(99L);

        assertFalse(found.isPresent());
    }

    @Test
    void findingSupervisorByNullUserIdDelegatesToRepository() {
        assertFalse(
                supervisorService.findByUserId(null).isPresent());
    }

    @Test
    void findingSupervisorsByCompanyIdReturnsMatchingSupervisors() {
        supervisorService.saveSupervisor(validSupervisor(10L, 20L));
        supervisorService.saveSupervisor(validSupervisor(11L, 20L));
        supervisorService.saveSupervisor(validSupervisor(12L, 21L));

        List<CompanySupervisor> supervisors =
                supervisorService.findByCompanyId(20L);

        assertEquals(2, supervisors.size());
    }

    @Test
    void findingSupervisorsByCompanyIdReturnsEmptyForUnknownCompany() {
        supervisorService.saveSupervisor(validSupervisor(10L, 20L));

        assertTrue(
                supervisorService.findByCompanyId(99L).isEmpty());
    }

    @Test
    void findingSupervisorsByNullCompanyIdDelegatesToRepository() {
        assertTrue(
                supervisorService.findByCompanyId(null).isEmpty());
    }

    @Test
    void deletingSupervisorByIdRemovesSupervisor() {
        CompanySupervisor saved = supervisorService.saveSupervisor(
                validSupervisor(10L, 20L));

        supervisorService.deleteById(saved.getId());

        assertFalse(
                supervisorService.findById(saved.getId()).isPresent());
    }

    @Test
    void deletingMissingSupervisorIsARepositoryNoOp() {
        supervisorService.deleteById(99L);

        assertTrue(supervisorService.findAll().isEmpty());
    }

    @Test
    void saveRejectsNullSupervisor() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.saveSupervisor(null));
    }

    @Test
    void saveRejectsNegativeSupervisorId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.saveSupervisor(
                        new CompanySupervisor(-1L, 10L, 20L)));
    }

    @Test
    void saveRejectsNegativeUserId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.saveSupervisor(
                        new CompanySupervisor(null, -1L, 20L)));
    }

    @Test
    void saveRejectsNegativeCompanyId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.saveSupervisor(
                        new CompanySupervisor(null, 10L, -1L)));
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.findById(-1L));
    }

    @Test
    void findByUserIdRejectsNegativeUserId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.findByUserId(-1L));
    }

    @Test
    void findByCompanyIdRejectsNegativeCompanyId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.findByCompanyId(-1L));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.deleteById(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> supervisorService.deleteById(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompanySupervisorService(null));
    }

    private CompanySupervisor validSupervisor(
            Long userId,
            Long companyId) {
        return new CompanySupervisor(null, userId, companyId);
    }
}
