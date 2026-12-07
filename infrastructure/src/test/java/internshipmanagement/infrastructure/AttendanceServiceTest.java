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

class AttendanceServiceTest {
    private AttendanceRepositoryImpl repository;
    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        repository = new AttendanceRepositoryImpl();
        attendanceService = new AttendanceService(repository);
    }

    @Test
    void savingValidAttendanceAssignsIdAndReturnsRecord() {
        Attendance saved = attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(10L, saved.getStudentId());
        assertEquals(20L, saved.getSupervisorId());
        assertEquals("PRESENT", saved.getStatus());
    }

    @Test
    void findingAttendanceByIdReturnsSavedRecord() {
        Attendance saved = attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));

        Optional<Attendance> found =
                attendanceService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(10L, found.get().getStudentId());
    }

    @Test
    void findingAllAttendanceRecordsReturnsSavedRecords() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));
        attendanceService.recordAttendance(
                validAttendance(11L, 21L, "ABSENT"));

        List<Attendance> records = attendanceService.findAll();

        assertEquals(2, records.size());
    }

    @Test
    void findingAttendanceByStudentIdReturnsMatchingRecords() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));
        attendanceService.recordAttendance(
                validAttendance(10L, 21L, "ABSENT"));
        attendanceService.recordAttendance(
                validAttendance(11L, 20L, "PRESENT"));

        List<Attendance> records =
                attendanceService.findByStudentId(10L);

        assertEquals(2, records.size());
    }

    @Test
    void findingAttendanceByUnknownStudentIdReturnsEmpty() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));

        assertTrue(
                attendanceService.findByStudentId(99L).isEmpty());
    }

    @Test
    void findingAttendanceByNullStudentIdDelegatesToRepository() {
        assertTrue(
                attendanceService.findByStudentId(null).isEmpty());
    }

    @Test
    void findingAttendanceBySupervisorIdReturnsMatchingRecords() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));
        attendanceService.recordAttendance(
                validAttendance(11L, 20L, "ABSENT"));
        attendanceService.recordAttendance(
                validAttendance(12L, 21L, "PRESENT"));

        List<Attendance> records =
                attendanceService.findBySupervisorId(20L);

        assertEquals(2, records.size());
    }

    @Test
    void findingAttendanceByUnknownSupervisorIdReturnsEmpty() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));

        assertTrue(
                attendanceService.findBySupervisorId(99L).isEmpty());
    }

    @Test
    void findingAttendanceByNullSupervisorIdDelegatesToRepository() {
        assertTrue(
                attendanceService.findBySupervisorId(null).isEmpty());
    }

    @Test
    void findingAttendanceByStatusReturnsMatchingRecords() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));
        attendanceService.recordAttendance(
                validAttendance(11L, 21L, "PRESENT"));
        attendanceService.recordAttendance(
                validAttendance(12L, 22L, "ABSENT"));

        List<Attendance> records =
                attendanceService.findByStatus("PRESENT");

        assertEquals(2, records.size());
    }

    @Test
    void findingAttendanceByStatusReturnsEmptyForUnknownStatus() {
        attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));

        assertTrue(
                attendanceService.findByStatus("UNKNOWN").isEmpty());
    }

    @Test
    void findingAttendanceByNullStatusDelegatesToRepository() {
        assertTrue(
                attendanceService.findByStatus(null).isEmpty());
    }

    @Test
    void updatingAttendanceUpdatesFieldsAndPreservesId() {
        Attendance saved = attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));
        Attendance update = new Attendance(
                saved.getId(),
                11L,
                21L,
                LocalDate.of(2026, 4, 10),
                "ABSENT");

        Attendance updated =
                attendanceService.updateAttendance(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals(11L, updated.getStudentId());
        assertEquals(21L, updated.getSupervisorId());
        assertEquals(LocalDate.of(2026, 4, 10), updated.getDate());
        assertEquals("ABSENT", updated.getStatus());
    }

    @Test
    void updatingMissingAttendanceThrowsException() {
        Attendance update = new Attendance(
                99L,
                10L,
                20L,
                LocalDate.of(2026, 4, 10),
                "PRESENT");

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.updateAttendance(update));
    }

    @Test
    void updatingAttendanceRejectsNullId() {
        Attendance update =
                validAttendance(10L, 20L, "PRESENT");

        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.updateAttendance(update));
    }

    @Test
    void deletingAttendanceByIdRemovesRecord() {
        Attendance saved = attendanceService.recordAttendance(
                validAttendance(10L, 20L, "PRESENT"));

        attendanceService.deleteAttendance(saved.getId());

        assertFalse(
                attendanceService.findById(saved.getId()).isPresent());
    }

    @Test
    void recordRejectsNullAttendance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(null));
    }

    @Test
    void recordRejectsNegativeAttendanceId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(
                        new Attendance(
                                -1L,
                                10L,
                                20L,
                                LocalDate.of(2026, 4, 10),
                                "PRESENT")));
    }

    @Test
    void recordRejectsNegativeStudentId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(
                        new Attendance(
                                null,
                                -1L,
                                20L,
                                LocalDate.of(2026, 4, 10),
                                "PRESENT")));
    }

    @Test
    void recordRejectsNegativeSupervisorId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(
                        new Attendance(
                                null,
                                10L,
                                -1L,
                                LocalDate.of(2026, 4, 10),
                                "PRESENT")));
    }

    @Test
    void recordRejectsBlankStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(
                        new Attendance(
                                null,
                                10L,
                                20L,
                                LocalDate.of(2026, 4, 10),
                                " ")));
    }

    @Test
    void recordAllowsNullStatus() {
        Attendance attendance = new Attendance(
                null,
                10L,
                20L,
                LocalDate.of(2026, 4, 10),
                null);

        Attendance saved =
                attendanceService.recordAttendance(attendance);

        assertNotNull(saved.getId());
        assertEquals(null, saved.getStatus());
    }

    @Test
    void recordAllowsNullDate() {
        Attendance attendance = new Attendance(
                null,
                10L,
                20L,
                null,
                "PRESENT");

        Attendance saved =
                attendanceService.recordAttendance(attendance);

        assertNotNull(saved.getId());
        assertEquals(null, saved.getDate());
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.findById(-1L));
    }

    @Test
    void findByStudentIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.findByStudentId(-1L));
    }

    @Test
    void findBySupervisorIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.findBySupervisorId(-1L));
    }

    @Test
    void findByStatusRejectsBlankStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.findByStatus(" "));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.deleteAttendance(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.deleteAttendance(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AttendanceService(null));
    }

    private Attendance validAttendance(
            Long studentId,
            Long supervisorId,
            String status) {
        return new Attendance(
                null,
                studentId,
                supervisorId,
                LocalDate.of(2026, 4, 10),
                status);
    }
}
