package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link AttendanceRepositoryJDBC} against MySQL.
 */
public class AttendanceRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        UserRepositoryJDBC userRepository = new UserRepositoryJDBC();
        CompanyRepositoryJDBC companyRepository =
                new CompanyRepositoryJDBC();
        CompanySupervisorRepositoryJDBC supervisorRepository =
                new CompanySupervisorRepositoryJDBC();
        AttendanceRepositoryJDBC attendanceRepository =
                new AttendanceRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-ATTENDANCE-DEPT-" + uniqueSuffix);
        Student student = new Student(
                null,
                null,
                "ATTTEST" + System.currentTimeMillis(),
                null,
                null,
                "ACTIVE");
        User user = new User(
                null,
                "JDBC Attendance Test Supervisor",
                "jdbc-attendance-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");
        Company company = new Company(
                null,
                "JDBC-ATTENDANCE-COMPANY-" + uniqueSuffix,
                "1 Attendance Test Street",
                "555-0401");

        Long departmentId = null;
        Long studentId = null;
        Long userId = null;
        Long companyId = null;
        Long supervisorId = null;
        Long firstAttendanceId = null;
        Long secondAttendanceId = null;
        Long nullableFieldsAttendanceId = null;

        try {
            departmentId = departmentRepository.save(department).getId();
            require(departmentId != null,
                    "Department ID was not generated.");
            System.out.println("1. Save temporary department: SUCCESS");

            student.setDepartmentId(departmentId);
            studentId = studentRepository.save(student).getId();
            require(studentId != null,
                    "Student ID was not generated.");
            System.out.println("2. Save temporary student: SUCCESS");

            userId = userRepository.save(user).getId();
            require(userId != null,
                    "User ID was not generated.");
            System.out.println("3. Save temporary supervisor user: SUCCESS");

            companyId = companyRepository.save(company).getId();
            require(companyId != null,
                    "Company ID was not generated.");
            System.out.println("4. Save temporary company: SUCCESS");

            CompanySupervisor supervisor =
                    new CompanySupervisor(null, userId, companyId);
            supervisorId = supervisorRepository.save(supervisor).getId();
            require(supervisorId != null,
                    "Company supervisor ID was not generated.");
            System.out.println("5. Save temporary company supervisor: SUCCESS");

            LocalDate firstDate = LocalDate.now();
            Attendance firstAttendance = new Attendance(
                    null, studentId, supervisorId, firstDate, "PRESENT");
            Attendance savedFirstAttendance =
                    attendanceRepository.save(firstAttendance);
            firstAttendanceId = savedFirstAttendance.getId();
            require(firstAttendanceId != null,
                    "First attendance ID was not generated.");
            Long expectedFirstAttendanceId = firstAttendanceId;
            System.out.println("6. Save attendance with generated ID: SUCCESS");

            Attendance foundById = attendanceRepository
                    .findById(firstAttendanceId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Attendance was not found by ID."));
            require(studentId.equals(foundById.getStudentId())
                            && supervisorId.equals(
                                    foundById.getSupervisorId())
                            && firstDate.equals(foundById.getDate())
                            && "PRESENT".equals(foundById.getStatus()),
                    "Attendance fields did not match when found by ID.");
            System.out.println("7. Find attendance by ID: SUCCESS");

            require(attendanceRepository.findAll().stream()
                            .anyMatch(found ->
                                    expectedFirstAttendanceId.equals(
                                            found.getId())),
                    "Attendance was not included in findAll().");
            System.out.println("8. Find all attendance records: SUCCESS");

            require(attendanceRepository.findByStudentId(studentId).stream()
                            .anyMatch(found ->
                                    expectedFirstAttendanceId.equals(
                                            found.getId())),
                    "Attendance was not found by student ID.");
            System.out.println("9. Find attendance by student ID: SUCCESS");

            require(attendanceRepository
                            .findBySupervisorId(supervisorId)
                            .stream()
                            .anyMatch(found ->
                                    expectedFirstAttendanceId.equals(
                                            found.getId())),
                    "Attendance was not found by supervisor ID.");
            System.out.println("10. Find attendance by supervisor ID: SUCCESS");

            require(attendanceRepository.findByStatus("PRESENT").stream()
                            .anyMatch(found ->
                                    expectedFirstAttendanceId.equals(
                                            found.getId())),
                    "Attendance was not found by status.");
            System.out.println("11. Find attendance by status: SUCCESS");

            Attendance secondAttendance = new Attendance(
                    null,
                    studentId,
                    supervisorId,
                    firstDate.plusDays(1),
                    "ABSENT");
            secondAttendanceId =
                    attendanceRepository.save(secondAttendance).getId();
            require(secondAttendanceId != null,
                    "Second attendance ID was not generated.");
            Long expectedSecondAttendanceId = secondAttendanceId;
            List<Attendance> studentAttendance =
                    attendanceRepository.findByStudentId(studentId);
            require(studentAttendance.stream()
                            .anyMatch(found ->
                                    expectedFirstAttendanceId.equals(
                                            found.getId()))
                            && studentAttendance.stream()
                                    .anyMatch(found ->
                                            expectedSecondAttendanceId.equals(
                                                    found.getId())),
                    "Multiple attendance records for the student were not retained.");
            System.out.println("12. Save multiple records for same student and supervisor: SUCCESS");

            LocalDate updatedDate = firstDate.plusDays(2);
            firstAttendance.setDate(updatedDate);
            firstAttendance.setStatus("LATE");
            attendanceRepository.save(firstAttendance);
            Attendance updatedAttendance = attendanceRepository
                    .findById(firstAttendanceId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated attendance was not found by ID."));
            require(updatedDate.equals(updatedAttendance.getDate())
                            && "LATE".equals(updatedAttendance.getStatus()),
                    "Attendance date or status update failed.");
            require(attendanceRepository.findByStatus("LATE").stream()
                            .anyMatch(found ->
                                    expectedFirstAttendanceId.equals(
                                            found.getId())),
                    "Updated attendance was not found by its new status.");
            System.out.println("13. Update attendance date and status: SUCCESS");

            Attendance nullableFieldsAttendance =
                    new Attendance(null, null, null, null, null);
            nullableFieldsAttendanceId =
                    attendanceRepository.save(nullableFieldsAttendance).getId();
            require(nullableFieldsAttendanceId != null,
                    "Attendance with nullable fields did not receive an ID.");
            Attendance foundWithNullFields = attendanceRepository
                    .findById(nullableFieldsAttendanceId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Attendance with null fields was not found."));
            require(foundWithNullFields.getStudentId() == null
                            && foundWithNullFields.getSupervisorId() == null
                            && foundWithNullFields.getDate() == null
                            && foundWithNullFields.getStatus() == null,
                    "Nullable attendance fields were not mapped correctly.");
            System.out.println("14. Save and retrieve nullable fields: SUCCESS");

            require(attendanceRepository.findByStudentId(null).isEmpty(),
                    "findByStudentId(null) should return an empty list.");
            require(attendanceRepository
                            .findBySupervisorId(null)
                            .isEmpty(),
                    "findBySupervisorId(null) should return an empty list.");
            System.out.println("15. Null student and supervisor searches: SUCCESS");

            attendanceRepository.deleteById(firstAttendanceId);
            require(attendanceRepository.findById(firstAttendanceId).isEmpty(),
                    "First attendance still exists after deletion.");
            firstAttendanceId = null;

            attendanceRepository.deleteById(secondAttendanceId);
            require(attendanceRepository.findById(secondAttendanceId).isEmpty(),
                    "Second attendance still exists after deletion.");
            secondAttendanceId = null;

            attendanceRepository.deleteById(nullableFieldsAttendanceId);
            require(attendanceRepository
                            .findById(nullableFieldsAttendanceId)
                            .isEmpty(),
                    "Nullable-fields attendance still exists after deletion.");
            nullableFieldsAttendanceId = null;
            System.out.println("16. Delete all test attendance records: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            Long cleanupFirstAttendanceId = firstAttendanceId;
            Long cleanupSecondAttendanceId = secondAttendanceId;
            Long cleanupNullableFieldsAttendanceId =
                    nullableFieldsAttendanceId;
            Long cleanupSupervisorId = supervisorId;
            Long cleanupUserId = userId;
            Long cleanupStudentId = studentId;
            Long cleanupCompanyId = companyId;
            Long cleanupDepartmentId = departmentId;

            if (cleanupFirstAttendanceId != null) {
                cleanupFailure = runCleanup(
                        () -> attendanceRepository.deleteById(
                                cleanupFirstAttendanceId),
                        cleanupFailure);
            }
            if (cleanupSecondAttendanceId != null) {
                cleanupFailure = runCleanup(
                        () -> attendanceRepository.deleteById(
                                cleanupSecondAttendanceId),
                        cleanupFailure);
            }
            if (cleanupNullableFieldsAttendanceId != null) {
                cleanupFailure = runCleanup(
                        () -> attendanceRepository.deleteById(
                                cleanupNullableFieldsAttendanceId),
                        cleanupFailure);
            }
            if (cleanupSupervisorId != null) {
                cleanupFailure = runCleanup(
                        () -> supervisorRepository.deleteById(
                                cleanupSupervisorId),
                        cleanupFailure);
            }
            if (cleanupUserId != null) {
                cleanupFailure = runCleanup(
                        () -> userRepository.deleteById(cleanupUserId),
                        cleanupFailure);
            }
            if (cleanupStudentId != null) {
                cleanupFailure = runCleanup(
                        () -> studentRepository.deleteById(cleanupStudentId),
                        cleanupFailure);
            }
            if (cleanupCompanyId != null) {
                cleanupFailure = runCleanup(
                        () -> companyRepository.deleteById(cleanupCompanyId),
                        cleanupFailure);
            }
            if (cleanupDepartmentId != null) {
                cleanupFailure = runCleanup(
                        () -> departmentRepository.deleteById(
                                cleanupDepartmentId),
                        cleanupFailure);
            }
            if (cleanupFailure != null) {
                throw cleanupFailure;
            }
        }

        System.out.println("ALL ATTENDANCE JDBC CHECKS PASSED!");
    }

    private static RuntimeException runCleanup(
            Runnable cleanup,
            RuntimeException failure) {
        try {
            cleanup.run();
        } catch (RuntimeException cleanupError) {
            if (failure == null) {
                return cleanupError;
            }
            failure.addSuppressed(cleanupError);
        }
        return failure;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
