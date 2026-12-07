package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link FeedbackRepositoryJDBC} against MySQL.
 */
public class FeedbackRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        UserRepositoryJDBC userRepository = new UserRepositoryJDBC();
        MentorRepositoryJDBC mentorRepository = new MentorRepositoryJDBC();
        WorkPlanRepositoryJDBC workPlanRepository =
                new WorkPlanRepositoryJDBC();
        FeedbackRepositoryJDBC feedbackRepository =
                new FeedbackRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-FEEDBACK-DEPT-" + uniqueSuffix);
        Student student = new Student(
                null,
                null,
                "FBTEST" + System.currentTimeMillis(),
                null,
                null,
                "ACTIVE");
        User user = new User(
                null,
                "JDBC Feedback Test Mentor",
                "jdbc-feedback-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");

        Long departmentId = null;
        Long studentId = null;
        Long userId = null;
        Long mentorId = null;
        Long workPlanId = null;
        Long firstFeedbackId = null;
        Long secondFeedbackId = null;
        Long nullableFieldsFeedbackId = null;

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

            WorkPlan workPlan = new WorkPlan(
                    null,
                    studentId,
                    mentorId,
                    1,
                    "work-plan-" + uniqueSuffix + ".pdf",
                    "SUBMITTED");
            workPlanId = workPlanRepository.save(workPlan).getId();
            require(workPlanId != null,
                    "Work plan ID was not generated.");
            System.out.println("5. Save temporary work plan: SUCCESS");
            System.out.println("6. Initialize feedback repository: SUCCESS");

            Feedback firstFeedback = new Feedback(
                    null,
                    workPlanId,
                    mentorId,
                    "Initial integration test feedback.");
            firstFeedbackId = feedbackRepository.save(firstFeedback).getId();
            require(firstFeedbackId != null,
                    "First feedback ID was not generated.");
            Long expectedFirstFeedbackId = firstFeedbackId;
            System.out.println("7. Save feedback with generated ID: SUCCESS");

            Feedback foundById = feedbackRepository
                    .findById(firstFeedbackId)
                    .orElseThrow(() ->
                            new AssertionError("Feedback not found by ID."));
            require(workPlanId.equals(foundById.getPlanId())
                            && mentorId.equals(foundById.getMentorId())
                            && firstFeedback.getComments().equals(
                                    foundById.getComments()),
                    "Feedback fields did not match when found by ID.");
            System.out.println("8. Find feedback by ID: SUCCESS");

            require(feedbackRepository.findAll().stream()
                            .anyMatch(found ->
                                    expectedFirstFeedbackId.equals(
                                            found.getId())),
                    "Feedback was not included in findAll().");
            System.out.println("9. Find all feedback: SUCCESS");

            require(feedbackRepository.findByWorkPlanId(workPlanId).stream()
                            .anyMatch(found ->
                                    expectedFirstFeedbackId.equals(
                                            found.getId())),
                    "Feedback was not found by work plan ID.");
            System.out.println("10. Find feedback by work plan ID: SUCCESS");

            require(feedbackRepository.findByMentorId(mentorId).stream()
                            .anyMatch(found ->
                                    expectedFirstFeedbackId.equals(
                                            found.getId())),
                    "Feedback was not found by mentor ID.");
            System.out.println("11. Find feedback by mentor ID: SUCCESS");

            Feedback secondFeedback = new Feedback(
                    null,
                    workPlanId,
                    mentorId,
                    "Second integration test feedback.");
            secondFeedbackId = feedbackRepository.save(secondFeedback).getId();
            require(secondFeedbackId != null,
                    "Second feedback ID was not generated.");
            Long expectedSecondFeedbackId = secondFeedbackId;
            List<Feedback> workPlanFeedback =
                    feedbackRepository.findByWorkPlanId(workPlanId);
            require(workPlanFeedback.stream()
                            .anyMatch(found ->
                                    expectedFirstFeedbackId.equals(
                                            found.getId()))
                            && workPlanFeedback.stream()
                                    .anyMatch(found ->
                                            expectedSecondFeedbackId.equals(
                                                    found.getId())),
                    "Multiple feedback records for the work plan were not retained.");
            require(feedbackRepository.findByMentorId(mentorId).stream()
                            .anyMatch(found ->
                                    expectedSecondFeedbackId.equals(
                                            found.getId())),
                    "Second feedback was not found for the mentor.");
            System.out.println("12. Save multiple feedback records: SUCCESS");

            firstFeedback.setComments(
                    "Updated integration test feedback.");
            feedbackRepository.save(firstFeedback);
            Feedback updatedFeedback = feedbackRepository
                    .findById(firstFeedbackId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated feedback was not found by ID."));
            require(firstFeedback.getComments().equals(
                            updatedFeedback.getComments()),
                    "Feedback comments update failed.");
            System.out.println("13. Update feedback comments: SUCCESS");

            Feedback nullableFieldsFeedback =
                    new Feedback(null, null, null, null);
            nullableFieldsFeedbackId =
                    feedbackRepository.save(nullableFieldsFeedback).getId();
            require(nullableFieldsFeedbackId != null,
                    "Feedback with nullable fields did not receive an ID.");
            Feedback foundWithNullFields = feedbackRepository
                    .findById(nullableFieldsFeedbackId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Feedback with null fields was not found."));
            require(foundWithNullFields.getPlanId() == null
                            && foundWithNullFields.getMentorId() == null
                            && foundWithNullFields.getComments() == null,
                    "Nullable feedback fields were not mapped correctly.");
            System.out.println("14. Save and retrieve nullable fields: SUCCESS");

            require(feedbackRepository.findByWorkPlanId(null).isEmpty(),
                    "findByWorkPlanId(null) should return an empty list.");
            require(feedbackRepository.findByMentorId(null).isEmpty(),
                    "findByMentorId(null) should return an empty list.");
            System.out.println("15. Null work plan and mentor searches: SUCCESS");

            feedbackRepository.deleteById(firstFeedbackId);
            require(feedbackRepository.findById(firstFeedbackId).isEmpty(),
                    "First feedback still exists after deletion.");
            firstFeedbackId = null;

            feedbackRepository.deleteById(secondFeedbackId);
            require(feedbackRepository.findById(secondFeedbackId).isEmpty(),
                    "Second feedback still exists after deletion.");
            secondFeedbackId = null;

            feedbackRepository.deleteById(nullableFieldsFeedbackId);
            require(feedbackRepository
                            .findById(nullableFieldsFeedbackId)
                            .isEmpty(),
                    "Nullable-fields feedback still exists after deletion.");
            nullableFieldsFeedbackId = null;
            System.out.println("16. Delete all test feedback: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            Long cleanupFirstFeedbackId = firstFeedbackId;
            Long cleanupSecondFeedbackId = secondFeedbackId;
            Long cleanupNullableFieldsFeedbackId =
                    nullableFieldsFeedbackId;
            Long cleanupWorkPlanId = workPlanId;
            Long cleanupMentorId = mentorId;
            Long cleanupUserId = userId;
            Long cleanupStudentId = studentId;
            Long cleanupDepartmentId = departmentId;

            if (cleanupFirstFeedbackId != null) {
                cleanupFailure = runCleanup(
                        () -> feedbackRepository.deleteById(
                                cleanupFirstFeedbackId),
                        cleanupFailure);
            }
            if (cleanupSecondFeedbackId != null) {
                cleanupFailure = runCleanup(
                        () -> feedbackRepository.deleteById(
                                cleanupSecondFeedbackId),
                        cleanupFailure);
            }
            if (cleanupNullableFieldsFeedbackId != null) {
                cleanupFailure = runCleanup(
                        () -> feedbackRepository.deleteById(
                                cleanupNullableFieldsFeedbackId),
                        cleanupFailure);
            }
            if (cleanupWorkPlanId != null) {
                cleanupFailure = runCleanup(
                        () -> workPlanRepository.deleteById(
                                cleanupWorkPlanId),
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

        System.out.println("ALL FEEDBACK JDBC CHECKS PASSED!");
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
