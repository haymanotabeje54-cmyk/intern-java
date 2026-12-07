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

class WorkPlanServiceTest {
    private WorkPlanRepositoryImpl repository;
    private WorkPlanService workPlanService;

    @BeforeEach
    void setUp() {
        repository = new WorkPlanRepositoryImpl();
        workPlanService = new WorkPlanService(repository);
    }

    @Test
    void savingValidWorkPlanAssignsIdAndReturnsWorkPlan() {
        WorkPlan saved = workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(10L, saved.getStudentId());
        assertEquals(20L, saved.getMentorId());
        assertEquals(1, saved.getWeek());
    }

    @Test
    void findingWorkPlanByIdReturnsSavedWorkPlan() {
        WorkPlan saved = workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));

        Optional<WorkPlan> found =
                workPlanService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(10L, found.get().getStudentId());
    }

    @Test
    void findingAllWorkPlansReturnsSavedWorkPlans() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));
        workPlanService.createWorkPlan(
                validWorkPlan(11L, 21L, 2, "week-2.pdf", "APPROVED"));

        List<WorkPlan> workPlans = workPlanService.findAll();

        assertEquals(2, workPlans.size());
    }

    @Test
    void findingWorkPlansByStudentIdReturnsMatchingWorkPlans() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 21L, 2, "week-2.pdf", "APPROVED"));
        workPlanService.createWorkPlan(
                validWorkPlan(11L, 20L, 1, "week-3.pdf", "PENDING"));

        List<WorkPlan> workPlans =
                workPlanService.findByStudentId(10L);

        assertEquals(2, workPlans.size());
    }

    @Test
    void findingWorkPlansByUnknownStudentIdReturnsEmpty() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));

        assertTrue(
                workPlanService.findByStudentId(99L).isEmpty());
    }

    @Test
    void findingWorkPlansByNullStudentIdDelegatesToRepository() {
        assertTrue(
                workPlanService.findByStudentId(null).isEmpty());
    }

    @Test
    void findingWorkPlansByMentorIdReturnsMatchingWorkPlans() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));
        workPlanService.createWorkPlan(
                validWorkPlan(11L, 20L, 2, "week-2.pdf", "APPROVED"));
        workPlanService.createWorkPlan(
                validWorkPlan(12L, 21L, 1, "week-3.pdf", "PENDING"));

        List<WorkPlan> workPlans =
                workPlanService.findByMentorId(20L);

        assertEquals(2, workPlans.size());
    }

    @Test
    void findingWorkPlansByUnknownMentorIdReturnsEmpty() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));

        assertTrue(
                workPlanService.findByMentorId(99L).isEmpty());
    }

    @Test
    void findingWorkPlansByNullMentorIdDelegatesToRepository() {
        assertTrue(
                workPlanService.findByMentorId(null).isEmpty());
    }

    @Test
    void findingWorkPlansByStatusReturnsMatchingWorkPlans() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));
        workPlanService.createWorkPlan(
                validWorkPlan(11L, 21L, 2, "week-2.pdf", "PENDING"));
        workPlanService.createWorkPlan(
                validWorkPlan(12L, 22L, 3, "week-3.pdf", "APPROVED"));

        List<WorkPlan> workPlans =
                workPlanService.findByStatus("PENDING");

        assertEquals(2, workPlans.size());
    }

    @Test
    void findingWorkPlansByUnknownStatusReturnsEmpty() {
        workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));

        assertTrue(
                workPlanService.findByStatus("UNKNOWN").isEmpty());
    }

    @Test
    void findingWorkPlansByNullStatusDelegatesToRepository() {
        assertTrue(
                workPlanService.findByStatus(null).isEmpty());
    }

    @Test
    void updatingWorkPlanUpdatesFieldsAndPreservesId() {
        WorkPlan saved = workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));
        WorkPlan update = new WorkPlan(
                saved.getId(),
                11L,
                21L,
                3,
                "week-3.pdf",
                "APPROVED");

        WorkPlan updated =
                workPlanService.updateWorkPlan(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(11L, updated.getStudentId());
        assertEquals(21L, updated.getMentorId());
        assertEquals(3, updated.getWeek());
        assertEquals("week-3.pdf", updated.getFile());
        assertEquals("APPROVED", updated.getStatus());
    }

    @Test
    void updatingMissingWorkPlanThrowsException() {
        WorkPlan update = new WorkPlan(
                99L,
                10L,
                20L,
                2,
                "week-2.pdf",
                "PENDING");

        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.updateWorkPlan(update));
    }

    @Test
    void updatingWorkPlanRejectsNullId() {
        WorkPlan update =
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING");

        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.updateWorkPlan(update));
    }

    @Test
    void deletingWorkPlanByIdRemovesWorkPlan() {
        WorkPlan saved = workPlanService.createWorkPlan(
                validWorkPlan(10L, 20L, 1, "week-1.pdf", "PENDING"));

        workPlanService.deleteWorkPlan(saved.getId());

        assertFalse(
                workPlanService.findById(saved.getId()).isPresent());
    }

    @Test
    void createRejectsNullWorkPlan() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(null));
    }

    @Test
    void createRejectsNegativeWorkPlanId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                -1L,
                                10L,
                                20L,
                                1,
                                "week-1.pdf",
                                "PENDING")));
    }

    @Test
    void createRejectsNegativeStudentId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                null,
                                -1L,
                                20L,
                                1,
                                "week-1.pdf",
                                "PENDING")));
    }

    @Test
    void createRejectsNegativeMentorId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                null,
                                10L,
                                -1L,
                                1,
                                "week-1.pdf",
                                "PENDING")));
    }

    @Test
    void createRejectsZeroWeek() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                null,
                                10L,
                                20L,
                                0,
                                "week-1.pdf",
                                "PENDING")));
    }

    @Test
    void createRejectsNegativeWeek() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                null,
                                10L,
                                20L,
                                -1,
                                "week-1.pdf",
                                "PENDING")));
    }

    @Test
    void createRejectsBlankFile() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                null,
                                10L,
                                20L,
                                1,
                                " ",
                                "PENDING")));
    }

    @Test
    void createRejectsBlankStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.createWorkPlan(
                        new WorkPlan(
                                null,
                                10L,
                                20L,
                                1,
                                "week-1.pdf",
                                " ")));
    }

    @Test
    void createAllowsNullOptionalFields() {
        WorkPlan workPlan =
                new WorkPlan(null, null, null, null, null, null);

        WorkPlan saved = workPlanService.createWorkPlan(workPlan);

        assertNotNull(saved.getId());
        assertEquals(null, saved.getWeek());
        assertEquals(null, saved.getFile());
        assertEquals(null, saved.getStatus());
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.findById(-1L));
    }

    @Test
    void findByStudentIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.findByStudentId(-1L));
    }

    @Test
    void findByMentorIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.findByMentorId(-1L));
    }

    @Test
    void findByStatusRejectsBlankStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.findByStatus(" "));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.deleteWorkPlan(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workPlanService.deleteWorkPlan(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new WorkPlanService(null));
    }

    private WorkPlan validWorkPlan(
            Long studentId,
            Long mentorId,
            Integer week,
            String file,
            String status) {
        return new WorkPlan(
                null,
                studentId,
                mentorId,
                week,
                file,
                status);
    }
}
