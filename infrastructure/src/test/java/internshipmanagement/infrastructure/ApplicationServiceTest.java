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

class ApplicationServiceTest {
    private ApplicationRepositoryImpl repository;
    private ApplicationService applicationService;

    @BeforeEach
    void setUp() {
        repository = new ApplicationRepositoryImpl();
        applicationService = new ApplicationService(repository);
    }

    @Test
    void savingValidApplicationAssignsIdAndReturnsApplication() {
        Application saved = applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(10L, saved.getStudentId());
        assertEquals(20L, saved.getCompanyId());
        assertEquals("PENDING", saved.getStatus());
    }

    @Test
    void findingApplicationByIdReturnsSavedApplication() {
        Application saved = applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));

        Optional<Application> found =
                applicationService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(10L, found.get().getStudentId());
    }

    @Test
    void findingAllApplicationsReturnsSavedApplications() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));
        applicationService.createApplication(
                validApplication(11L, 21L, "APPROVED"));

        List<Application> applications = applicationService.findAll();

        assertEquals(2, applications.size());
    }

    @Test
    void findingApplicationsByStudentIdReturnsMatchingApplications() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));
        applicationService.createApplication(
                validApplication(10L, 21L, "APPROVED"));
        applicationService.createApplication(
                validApplication(11L, 20L, "PENDING"));

        List<Application> applications =
                applicationService.findByStudentId(10L);

        assertEquals(2, applications.size());
    }

    @Test
    void findingApplicationsByStudentIdReturnsEmptyForUnknownId() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));

        assertTrue(
                applicationService.findByStudentId(99L).isEmpty());
    }

    @Test
    void findingApplicationsByNullStudentIdDelegatesToRepository() {
        assertTrue(
                applicationService.findByStudentId(null).isEmpty());
    }

    @Test
    void findingApplicationsByCompanyIdReturnsMatchingApplications() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));
        applicationService.createApplication(
                validApplication(11L, 20L, "APPROVED"));
        applicationService.createApplication(
                validApplication(12L, 21L, "PENDING"));

        List<Application> applications =
                applicationService.findByCompanyId(20L);

        assertEquals(2, applications.size());
    }

    @Test
    void findingApplicationsByCompanyIdReturnsEmptyForUnknownId() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));

        assertTrue(
                applicationService.findByCompanyId(99L).isEmpty());
    }

    @Test
    void findingApplicationsByStatusReturnsMatchingApplications() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));
        applicationService.createApplication(
                validApplication(11L, 21L, "PENDING"));
        applicationService.createApplication(
                validApplication(12L, 22L, "APPROVED"));

        List<Application> applications =
                applicationService.findByStatus("PENDING");

        assertEquals(2, applications.size());
    }

    @Test
    void findingApplicationsByStatusReturnsEmptyForUnknownStatus() {
        applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));

        assertTrue(
                applicationService.findByStatus("REJECTED").isEmpty());
    }

    @Test
    void updatingApplicationUpdatesFieldsAndPreservesId() {
        Application saved = applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));
        Application update = new Application(
                saved.getId(),
                11L,
                21L,
                "APPROVED",
                LocalDate.of(2026, 3, 15));

        Application updated =
                applicationService.updateApplication(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(11L, updated.getStudentId());
        assertEquals(21L, updated.getCompanyId());
        assertEquals("APPROVED", updated.getStatus());
        assertEquals(
                LocalDate.of(2026, 3, 15),
                updated.getApplicationDate());
    }

    @Test
    void updatingMissingApplicationThrowsException() {
        Application update = new Application(
                99L,
                10L,
                20L,
                "APPROVED",
                LocalDate.of(2026, 3, 15));

        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.updateApplication(update));
    }

    @Test
    void updatingApplicationRejectsNullId() {
        Application update =
                validApplication(10L, 20L, "PENDING");

        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.updateApplication(update));
    }

    @Test
    void deletingApplicationByIdRemovesApplication() {
        Application saved = applicationService.createApplication(
                validApplication(10L, 20L, "PENDING"));

        applicationService.deleteApplication(saved.getId());

        assertFalse(
                applicationService.findById(saved.getId()).isPresent());
    }

    @Test
    void createRejectsNullApplication() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.createApplication(null));
    }

    @Test
    void createRejectsNegativeApplicationId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.createApplication(
                        new Application(
                                -1L,
                                10L,
                                20L,
                                "PENDING",
                                LocalDate.of(2026, 3, 15))));
    }

    @Test
    void createRejectsNegativeStudentId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.createApplication(
                        new Application(
                                null,
                                -1L,
                                20L,
                                "PENDING",
                                LocalDate.of(2026, 3, 15))));
    }

    @Test
    void createRejectsNegativeCompanyId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.createApplication(
                        new Application(
                                null,
                                10L,
                                -1L,
                                "PENDING",
                                LocalDate.of(2026, 3, 15))));
    }

    @Test
    void createRejectsBlankStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.createApplication(
                        new Application(
                                null,
                                10L,
                                20L,
                                " ",
                                LocalDate.of(2026, 3, 15))));
    }

    @Test
    void createRejectsMissingApplicationDate() {
        Application application = new Application();
        application.setStatus("PENDING");

        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.createApplication(application));
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.findById(-1L));
    }

    @Test
    void findByStudentIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.findByStudentId(-1L));
    }

    @Test
    void findByCompanyIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.findByCompanyId(-1L));
    }

    @Test
    void findByStatusRejectsNullStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.findByStatus(null));
    }

    @Test
    void findByStatusRejectsBlankStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.findByStatus(" "));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.deleteApplication(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> applicationService.deleteApplication(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ApplicationService(null));
    }

    private Application validApplication(
            Long studentId,
            Long companyId,
            String status) {
        return new Application(
                null,
                studentId,
                companyId,
                status,
                LocalDate.of(2026, 3, 15));
    }
}
