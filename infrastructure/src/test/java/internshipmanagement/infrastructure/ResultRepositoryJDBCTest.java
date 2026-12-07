package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link ResultRepositoryJDBC} against MySQL.
 */
public class ResultRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        ResultRepositoryJDBC resultRepository =
                new ResultRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-RESULT-DEPT-" + uniqueSuffix);
        Long departmentId = null;
        Long studentId = null;
        List<Long> resultIds = new ArrayList<>();

        try {
            departmentId = departmentRepository.save(department).getId();
            require(departmentId != null,
                    "Department ID was not generated.");
            System.out.println("1. Save temporary department: SUCCESS");

            String studentNumber = "RESULTTEST"
                    + System.currentTimeMillis()
                    + uniqueSuffix.substring(0, 8);
            Student student = new Student(
                    null,
                    null,
                    studentNumber,
                    departmentId,
                    null,
                    "ACTIVE");
            studentId = studentRepository.save(student).getId();
            require(studentId != null, "Student ID was not generated.");
            System.out.println("2. Save temporary student: SUCCESS");

            Result firstResult = new Result(
                    null,
                    studentId,
                    "Initial integration test result.",
                    LocalDate.of(2026, 12, 1));
            resultRepository.save(firstResult);
            Long firstResultId = firstResult.getId();
            require(firstResultId != null,
                    "Result ID was not generated.");
            resultIds.add(firstResultId);
            System.out.println("3. Save result with generated ID: SUCCESS");

            Result foundById = resultRepository.findById(firstResultId)
                    .orElseThrow(() ->
                            new AssertionError("Result not found by ID."));
            require(studentId.equals(foundById.getStudentId())
                            && firstResult.getResultDetails().equals(
                                    foundById.getResultDetails())
                            && firstResult.getSubmissionDate().equals(
                                    foundById.getSubmissionDate()),
                    "Result fields did not match when found by ID.");
            System.out.println("4. Find result by ID and verify fields: SUCCESS");

            require(resultRepository.findAll().stream()
                            .anyMatch(found ->
                                    firstResultId.equals(found.getId())),
                    "Result was not included in findAll().");
            System.out.println("5. Find all results: SUCCESS");

            require(resultRepository.findByStudentId(studentId).stream()
                            .anyMatch(found ->
                                    firstResultId.equals(found.getId())),
                    "Result was not found by student ID.");
            System.out.println("6. Find results by student ID: SUCCESS");

            Result secondResult = new Result(
                    null,
                    studentId,
                    "Second integration test result.",
                    LocalDate.of(2026, 12, 2));
            resultRepository.save(secondResult);
            Long secondResultId = secondResult.getId();
            require(secondResultId != null,
                    "Second result ID was not generated.");
            resultIds.add(secondResultId);
            List<Result> studentResults =
                    resultRepository.findByStudentId(studentId);
            require(studentResults.stream()
                            .anyMatch(found ->
                                    firstResultId.equals(found.getId()))
                            && studentResults.stream()
                                    .anyMatch(found ->
                                            secondResultId.equals(
                                                    found.getId())),
                    "Multiple results for the student were not retained.");
            System.out.println("7. Save multiple results for one student: SUCCESS");

            firstResult.setResultDetails(
                    "Updated integration test result.");
            firstResult.setSubmissionDate(LocalDate.of(2026, 12, 3));
            resultRepository.save(firstResult);
            Result updatedResult = resultRepository.findById(firstResultId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated result was not found by ID."));
            require(firstResult.getResultDetails().equals(
                            updatedResult.getResultDetails())
                            && firstResult.getSubmissionDate().equals(
                                    updatedResult.getSubmissionDate()),
                    "Result update did not persist the changed fields.");
            System.out.println("8. Update result details and date: SUCCESS");

            Result resultWithoutStudent = new Result(
                    null,
                    null,
                    "Integration test result without a student.",
                    LocalDate.of(2026, 12, 4));
            resultRepository.save(resultWithoutStudent);
            Long resultWithoutStudentId = resultWithoutStudent.getId();
            require(resultWithoutStudentId != null,
                    "Result with null student ID did not receive an ID.");
            resultIds.add(resultWithoutStudentId);
            Result foundWithoutStudent =
                    resultRepository.findById(resultWithoutStudentId)
                            .orElseThrow(() ->
                                    new AssertionError(
                                            "Result with null student ID was not found."));
            require(foundWithoutStudent.getStudentId() == null
                            && resultWithoutStudent.getResultDetails().equals(
                                    foundWithoutStudent.getResultDetails())
                            && resultWithoutStudent.getSubmissionDate().equals(
                                    foundWithoutStudent.getSubmissionDate()),
                    "Nullable student ID was not handled correctly.");
            System.out.println("9. Save and retrieve a result with null student ID: SUCCESS");

            require(resultRepository.findByStudentId(null).isEmpty(),
                    "findByStudentId(null) should return an empty list.");
            System.out.println("10. Search with null student ID: SUCCESS");

            for (Long resultId : resultIds) {
                resultRepository.deleteById(resultId);
                require(resultRepository.findById(resultId).isEmpty(),
                        "Result still exists after deletion.");
            }
            require(resultRepository.findByStudentId(studentId).isEmpty(),
                    "Temporary student still has results after deletion.");
            resultIds.clear();
            System.out.println("11. Delete test results and verify deletion: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            for (Long resultId : resultIds) {
                cleanupFailure = runCleanup(
                        () -> resultRepository.deleteById(resultId),
                        cleanupFailure);
            }
            if (studentId != null) {
                Long cleanupStudentId = studentId;
                cleanupFailure = runCleanup(
                        () -> studentRepository.deleteById(cleanupStudentId),
                        cleanupFailure);
            }
            if (departmentId != null) {
                Long cleanupDepartmentId = departmentId;
                cleanupFailure = runCleanup(
                        () -> departmentRepository.deleteById(
                                cleanupDepartmentId),
                        cleanupFailure);
            }
            if (cleanupFailure != null) {
                throw cleanupFailure;
            }
        }

        System.out.println("ALL RESULT JDBC CHECKS PASSED!");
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
