package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link WorkPlanRepositoryJDBC} against MySQL.
 */
public class WorkPlanRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        UserRepositoryJDBC userRepository = new UserRepositoryJDBC();
        MentorRepositoryJDBC mentorRepository = new MentorRepositoryJDBC();
        WorkPlanRepositoryJDBC workPlanRepository =
                new WorkPlanRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-WORKPLAN-DEPT-" + uniqueSuffix);
        Student student = new Student(
                null,
                null,
                "WPLAN" + System.currentTimeMillis(),
                null,
                null,
                "ACTIVE");
        User user = new User(
                null,
                "JDBC Work Plan Test Mentor",
                "jdbc-workplan-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");

        Long departmentId = null;
        Long studentId = null;
        Long userId = null;
        Long mentorId = null;
        Long firstWorkPlanId = null;
        Long secondWorkPlanId = null;
        Long nullableFieldsWorkPlanId = null;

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
            System.out.println("3. Save temporary mentor user: SUCCESS");

            Mentor mentor = new Mentor(null, userId);
            mentorId = mentorRepository.save(mentor).getId();
            require(mentorId != null,
                    "Mentor ID was not generated.");
            System.out.println("4. Save temporary mentor: SUCCESS");

            WorkPlan firstWorkPlan = new WorkPlan(
                    null,
                    studentId,
                    mentorId,
                    1,
                    "work-plan-" + uniqueSuffix + ".pdf",
                    "SUBMITTED");
            WorkPlan savedFirstWorkPlan =
                    workPlanRepository.save(firstWorkPlan);
            firstWorkPlanId = savedFirstWorkPlan.getId();
            require(firstWorkPlanId != null,
                    "First work plan ID was not generated.");
            Long expectedFirstWorkPlanId = firstWorkPlanId;
            System.out.println("5. Save work plan with generated ID: SUCCESS");

            WorkPlan foundById = workPlanRepository
                    .findById(firstWorkPlanId)
                    .orElseThrow(() ->
                            new AssertionError("Work plan not found by ID."));
            require(studentId.equals(foundById.getStudentId())
                            && mentorId.equals(foundById.getMentorId())
                            && Integer.valueOf(1).equals(foundById.getWeek())
                            && firstWorkPlan.getFile().equals(
                                    foundById.getFile())
                            && "SUBMITTED".equals(foundById.getStatus()),
                    "Work plan fields did not match when found by ID.");
            System.out.println("6. Find work plan by ID: SUCCESS");

            require(workPlanRepository.findAll().stream()
                            .anyMatch(found ->
                                    expectedFirstWorkPlanId.equals(
                                            found.getId())),
                    "Work plan was not included in findAll().");
            System.out.println("7. Find all work plans: SUCCESS");

            require(workPlanRepository.findByStudentId(studentId).stream()
                            .anyMatch(found ->
                                    expectedFirstWorkPlanId.equals(
                                            found.getId())),
                    "Work plan was not found by student ID.");
            System.out.println("8. Find work plans by student ID: SUCCESS");

            require(workPlanRepository.findByMentorId(mentorId).stream()
                            .anyMatch(found ->
                                    expectedFirstWorkPlanId.equals(
                                            found.getId())),
                    "Work plan was not found by mentor ID.");
            System.out.println("9. Find work plans by mentor ID: SUCCESS");

            require(workPlanRepository.findByStatus("SUBMITTED").stream()
                            .anyMatch(found ->
                                    expectedFirstWorkPlanId.equals(
                                            found.getId())),
                    "Work plan was not found by status.");
            System.out.println("10. Find work plans by status: SUCCESS");

            WorkPlan secondWorkPlan = new WorkPlan(
                    null,
                    studentId,
                    mentorId,
                    2,
                    "second-work-plan-" + uniqueSuffix + ".pdf",
                    "SUBMITTED");
            secondWorkPlanId =
                    workPlanRepository.save(secondWorkPlan).getId();
            require(secondWorkPlanId != null,
                    "Second work plan ID was not generated.");
            Long expectedSecondWorkPlanId = secondWorkPlanId;
            require(workPlanRepository.findByStudentId(studentId).stream()
                            .anyMatch(found ->
                                    expectedSecondWorkPlanId.equals(
                                            found.getId())),
                    "Second work plan was not found for the student.");
            System.out.println("11. Save a second work plan: SUCCESS");

            firstWorkPlan.setWeek(3);
            firstWorkPlan.setFile(
                    "updated-work-plan-" + uniqueSuffix + ".pdf");
            firstWorkPlan.setStatus("APPROVED");
            workPlanRepository.save(firstWorkPlan);

            WorkPlan updatedWorkPlan = workPlanRepository
                    .findById(firstWorkPlanId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated work plan not found by ID."));
            require(Integer.valueOf(3).equals(updatedWorkPlan.getWeek())
                            && firstWorkPlan.getFile().equals(
                                    updatedWorkPlan.getFile())
                            && "APPROVED".equals(updatedWorkPlan.getStatus()),
                    "Work plan update did not persist its changed fields.");
            require(workPlanRepository.findByStatus("APPROVED").stream()
                            .anyMatch(found ->
                                    expectedFirstWorkPlanId.equals(
                                            found.getId())),
                    "Updated work plan was not found by its new status.");
            System.out.println("12. Update work plan fields and status lookup: SUCCESS");

            WorkPlan nullableFieldsWorkPlan =
                    new WorkPlan(null, null, null, null, null, null);
            nullableFieldsWorkPlanId =
                    workPlanRepository.save(nullableFieldsWorkPlan).getId();
            require(nullableFieldsWorkPlanId != null,
                    "Work plan with nullable fields did not receive an ID.");
            WorkPlan foundWithNullFields = workPlanRepository
                    .findById(nullableFieldsWorkPlanId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Work plan with null fields was not found."));
            require(foundWithNullFields.getStudentId() == null
                            && foundWithNullFields.getMentorId() == null
                            && foundWithNullFields.getWeek() == null
                            && foundWithNullFields.getFile() == null
                            && foundWithNullFields.getStatus() == null,
                    "Nullable work plan fields were not mapped correctly.");
            System.out.println("13. Save and retrieve nullable fields: SUCCESS");

            require(workPlanRepository.findByStudentId(null).isEmpty(),
                    "findByStudentId(null) should return an empty list.");
            require(workPlanRepository.findByMentorId(null).isEmpty(),
                    "findByMentorId(null) should return an empty list.");
            System.out.println("14. Null student and mentor ID searches: SUCCESS");

            workPlanRepository.deleteById(firstWorkPlanId);
            require(workPlanRepository.findById(firstWorkPlanId).isEmpty(),
                    "First work plan still exists after deletion.");
            firstWorkPlanId = null;

            workPlanRepository.deleteById(secondWorkPlanId);
            require(workPlanRepository.findById(secondWorkPlanId).isEmpty(),
                    "Second work plan still exists after deletion.");
            secondWorkPlanId = null;

            workPlanRepository.deleteById(nullableFieldsWorkPlanId);
            require(workPlanRepository
                            .findById(nullableFieldsWorkPlanId)
                            .isEmpty(),
                    "Nullable-fields work plan still exists after deletion.");
            nullableFieldsWorkPlanId = null;
            System.out.println("15. Delete all test work plans: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            Long cleanupFirstWorkPlanId = firstWorkPlanId;
            Long cleanupSecondWorkPlanId = secondWorkPlanId;
            Long cleanupNullableFieldsWorkPlanId =
                    nullableFieldsWorkPlanId;
            Long cleanupMentorId = mentorId;
            Long cleanupUserId = userId;
            Long cleanupStudentId = studentId;
            Long cleanupDepartmentId = departmentId;

            if (cleanupFirstWorkPlanId != null) {
                cleanupFailure = runCleanup(
                        () -> workPlanRepository.deleteById(
                                cleanupFirstWorkPlanId),
                        cleanupFailure);
            }
            if (cleanupSecondWorkPlanId != null) {
                cleanupFailure = runCleanup(
                        () -> workPlanRepository.deleteById(
                                cleanupSecondWorkPlanId),
                        cleanupFailure);
            }
            if (cleanupNullableFieldsWorkPlanId != null) {
                cleanupFailure = runCleanup(
                        () -> workPlanRepository.deleteById(
                                cleanupNullableFieldsWorkPlanId),
                        cleanupFailure);
            }
            if (cleanupMentorId != null) {
                cleanupFailure = runCleanup(
                        () -> mentorRepository.deleteById(cleanupMentorId),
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

        System.out.println("ALL WORK PLAN JDBC CHECKS PASSED!");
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
