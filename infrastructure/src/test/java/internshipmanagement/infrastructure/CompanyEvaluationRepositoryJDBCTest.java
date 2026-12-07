package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Runs integration checks for {@link CompanyEvaluationRepositoryJDBC} against MySQL.
 */
public class CompanyEvaluationRepositoryJDBCTest {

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
        CompanyEvaluationRepositoryJDBC evaluationRepository =
                new CompanyEvaluationRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-EVALUATION-DEPT-" + uniqueSuffix);
        User user = new User(
                null,
                "JDBC Evaluation Test Supervisor",
                "jdbc-evaluation-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "SUPERVISOR");
        Company company = new Company(
                null,
                "JDBC-EVALUATION-CO-" + uniqueSuffix,
                "Test address " + uniqueSuffix,
                "test-contact-" + uniqueSuffix);

        Long departmentId = null;
        Long studentId = null;
        Long userId = null;
        Long companyId = null;
        Long supervisorId = null;
        List<Long> evaluationIds = new ArrayList<>();

        try {
            departmentId = departmentRepository.save(department).getId();
            require(departmentId != null,
                    "Department ID was not generated.");
            System.out.println("1. Save temporary department: SUCCESS");

            String studentNumber = "EVALTEST"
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

            userId = userRepository.save(user).getId();
            require(userId != null, "User ID was not generated.");
            System.out.println("3. Save temporary supervisor user: SUCCESS");

            companyId = companyRepository.save(company).getId();
            require(companyId != null, "Company ID was not generated.");
            System.out.println("4. Save temporary company: SUCCESS");

            CompanySupervisor supervisor =
                    new CompanySupervisor(null, userId, companyId);
            supervisorId = supervisorRepository.save(supervisor).getId();
            require(supervisorId != null,
                    "Company supervisor ID was not generated.");
            System.out.println("5. Save temporary company supervisor: SUCCESS");
            System.out.println("6. Initialize evaluation repository: SUCCESS");

            CompanyEvaluation firstEvaluation = new CompanyEvaluation(
                    null,
                    studentId,
                    supervisorId,
                    LocalDate.of(2026, 12, 1),
                    "communication=4,quality=5",
                    "Initial integration test evaluation.");
            evaluationRepository.save(firstEvaluation);
            Long firstEvaluationId = firstEvaluation.getId();
            require(firstEvaluationId != null,
                    "Evaluation ID was not generated.");
            evaluationIds.add(firstEvaluationId);
            System.out.println("7. Save evaluation with generated ID: SUCCESS");

            CompanyEvaluation foundById = evaluationRepository
                    .findById(firstEvaluationId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Evaluation not found by ID."));
            requireEvaluationsEqual(firstEvaluation, foundById);
            System.out.println("8. Find evaluation by ID and verify all fields: SUCCESS");

            require(containsId(
                            evaluationRepository.findAll(),
                            firstEvaluationId),
                    "Evaluation was not included in findAll().");
            System.out.println("9. Find all evaluations: SUCCESS");

            require(containsId(
                            evaluationRepository.findByStudentId(studentId),
                            firstEvaluationId),
                    "Evaluation was not found by student ID.");
            System.out.println("10. Find evaluations by student ID: SUCCESS");

            require(containsId(
                            evaluationRepository.findBySupervisorId(supervisorId),
                            firstEvaluationId),
                    "Evaluation was not found by supervisor ID.");
            System.out.println("11. Find evaluations by supervisor ID: SUCCESS");

            CompanyEvaluation secondEvaluation = new CompanyEvaluation(
                    null,
                    studentId,
                    supervisorId,
                    LocalDate.of(2026, 12, 2),
                    "communication=5,quality=4",
                    "Second integration test evaluation.");
            evaluationRepository.save(secondEvaluation);
            Long secondEvaluationId = secondEvaluation.getId();
            require(secondEvaluationId != null,
                    "Second evaluation ID was not generated.");
            evaluationIds.add(secondEvaluationId);
            require(containsId(
                            evaluationRepository.findByStudentId(studentId),
                            firstEvaluationId)
                            && containsId(
                                    evaluationRepository.findByStudentId(
                                            studentId),
                                    secondEvaluationId)
                            && containsId(
                                    evaluationRepository.findBySupervisorId(
                                            supervisorId),
                                    firstEvaluationId)
                            && containsId(
                                    evaluationRepository.findBySupervisorId(
                                            supervisorId),
                                    secondEvaluationId),
                    "Multiple evaluations for the same student and supervisor were not retained.");
            System.out.println("12. Save multiple evaluations for one student and supervisor: SUCCESS");

            firstEvaluation.setEvaluationDate(
                    LocalDate.of(2026, 12, 3));
            firstEvaluation.setScores("communication=5,quality=5");
            firstEvaluation.setFeedback(
                    "Updated integration test evaluation.");
            evaluationRepository.save(firstEvaluation);
            CompanyEvaluation updatedEvaluation = evaluationRepository
                    .findById(firstEvaluationId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated evaluation was not found."));
            requireEvaluationsEqual(firstEvaluation, updatedEvaluation);
            require(LocalDate.of(2026, 12, 3).equals(
                            updatedEvaluation.getEvaluationDate()),
                    "Updated evaluation date did not persist.");
            System.out.println("13. Update evaluation date, scores, and feedback: SUCCESS");

            CompanyEvaluation evaluationWithoutStudent =
                    new CompanyEvaluation(
                            null,
                            null,
                            supervisorId,
                            LocalDate.of(2026, 12, 4),
                            "communication=3",
                            "Evaluation without a student.");
            evaluationRepository.save(evaluationWithoutStudent);
            Long evaluationWithoutStudentId =
                    evaluationWithoutStudent.getId();
            require(evaluationWithoutStudentId != null,
                    "Evaluation with null student ID was not saved.");
            evaluationIds.add(evaluationWithoutStudentId);
            CompanyEvaluation foundWithoutStudent = evaluationRepository
                    .findById(evaluationWithoutStudentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Evaluation with null student ID was not found."));
            requireEvaluationsEqual(
                    evaluationWithoutStudent, foundWithoutStudent);
            System.out.println("14. Save and retrieve evaluation with null student ID: SUCCESS");

            CompanyEvaluation evaluationWithoutSupervisor =
                    new CompanyEvaluation(
                            null,
                            studentId,
                            null,
                            LocalDate.of(2026, 12, 5),
                            "quality=3",
                            "Evaluation without a supervisor.");
            evaluationRepository.save(evaluationWithoutSupervisor);
            Long evaluationWithoutSupervisorId =
                    evaluationWithoutSupervisor.getId();
            require(evaluationWithoutSupervisorId != null,
                    "Evaluation with null supervisor ID was not saved.");
            evaluationIds.add(evaluationWithoutSupervisorId);
            CompanyEvaluation foundWithoutSupervisor = evaluationRepository
                    .findById(evaluationWithoutSupervisorId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Evaluation with null supervisor ID was not found."));
            requireEvaluationsEqual(
                    evaluationWithoutSupervisor, foundWithoutSupervisor);
            System.out.println("15. Save and retrieve evaluation with null supervisor ID: SUCCESS");

            require(evaluationRepository.findByStudentId(null).isEmpty(),
                    "findByStudentId(null) should return an empty list.");
            require(evaluationRepository.findBySupervisorId(null).isEmpty(),
                    "findBySupervisorId(null) should return an empty list.");
            System.out.println("16. Search with null student and supervisor IDs: SUCCESS");

            for (Long evaluationId : evaluationIds) {
                evaluationRepository.deleteById(evaluationId);
                require(evaluationRepository.findById(evaluationId).isEmpty(),
                        "Evaluation still exists after deletion.");
            }
            require(evaluationRepository.findByStudentId(studentId).isEmpty()
                            && evaluationRepository
                                    .findBySupervisorId(supervisorId).isEmpty(),
                    "Temporary student or supervisor still has evaluations.");
            evaluationIds.clear();
            System.out.println("17. Delete test evaluations and verify deletion: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            for (Long evaluationId : evaluationIds) {
                cleanupFailure = runCleanup(
                        () -> evaluationRepository.deleteById(evaluationId),
                        cleanupFailure);
            }
            if (supervisorId != null) {
                Long cleanupSupervisorId = supervisorId;
                cleanupFailure = runCleanup(
                        () -> supervisorRepository.deleteById(
                                cleanupSupervisorId),
                        cleanupFailure);
            }
            if (companyId != null) {
                Long cleanupCompanyId = companyId;
                cleanupFailure = runCleanup(
                        () -> companyRepository.deleteById(cleanupCompanyId),
                        cleanupFailure);
            }
            if (userId != null) {
                Long cleanupUserId = userId;
                cleanupFailure = runCleanup(
                        () -> userRepository.deleteById(cleanupUserId),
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

        System.out.println("ALL COMPANY EVALUATION JDBC CHECKS PASSED!");
    }

    private static boolean containsId(
            List<CompanyEvaluation> evaluations,
            Long id) {
        return evaluations.stream()
                .anyMatch(evaluation -> id.equals(evaluation.getId()));
    }

    private static void requireEvaluationsEqual(
            CompanyEvaluation expected,
            CompanyEvaluation actual) {
        require(Objects.equals(expected.getId(), actual.getId())
                        && Objects.equals(
                                expected.getStudentId(),
                                actual.getStudentId())
                        && Objects.equals(
                                expected.getSupervisorId(),
                                actual.getSupervisorId())
                        && Objects.equals(
                                expected.getEvaluationDate(),
                                actual.getEvaluationDate())
                        && Objects.equals(
                                expected.getScores(), actual.getScores())
                        && Objects.equals(
                                expected.getFeedback(), actual.getFeedback()),
                "Company evaluation fields did not match.");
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
