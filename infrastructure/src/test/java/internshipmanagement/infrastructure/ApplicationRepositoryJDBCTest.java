package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link ApplicationRepositoryJDBC} against MySQL.
 */
public class ApplicationRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        CompanyRepositoryJDBC companyRepository =
                new CompanyRepositoryJDBC();
        ApplicationRepositoryJDBC applicationRepository =
                new ApplicationRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-APP-DEPT-" + uniqueSuffix);
        Student student = new Student(
                null,
                null,
                "APPTEST" + System.currentTimeMillis(),
                null,
                null,
                "ACTIVE");
        Company firstCompany = new Company(
                null,
                "JDBC-APP-COMPANY-A-" + uniqueSuffix,
                "1 Integration Test Street",
                "555-0201");
        Company secondCompany = new Company(
                null,
                "JDBC-APP-COMPANY-B-" + uniqueSuffix,
                "2 Integration Test Street",
                "555-0202");

        Long departmentId = null;
        Long studentId = null;
        Long firstCompanyId = null;
        Long secondCompanyId = null;
        Long applicationId = null;
        Long nullableForeignKeysApplicationId = null;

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

            firstCompanyId = companyRepository.save(firstCompany).getId();
            require(firstCompanyId != null,
                    "First company ID was not generated.");
            secondCompanyId = companyRepository.save(secondCompany).getId();
            require(secondCompanyId != null,
                    "Second company ID was not generated.");
            System.out.println("3. Save two temporary companies: SUCCESS");

            LocalDate applicationDate = LocalDate.now();
            Application application = new Application(
                    null, studentId, firstCompanyId, "PENDING", applicationDate);
            Application savedApplication =
                    applicationRepository.save(application);
            applicationId = savedApplication.getId();
            require(applicationId != null,
                    "Application ID was not generated.");
            Long expectedApplicationId = applicationId;
            System.out.println("4. Save application with generated ID: SUCCESS");

            Application foundById = applicationRepository
                    .findById(applicationId)
                    .orElseThrow(() ->
                            new AssertionError("Application not found by ID."));
            require(studentId.equals(foundById.getStudentId())
                            && firstCompanyId.equals(foundById.getCompanyId())
                            && applicationDate.equals(
                                    foundById.getApplicationDate()),
                    "Application fields did not match when found by ID.");
            System.out.println("5. Find application by ID: SUCCESS");

            boolean includedInAll = applicationRepository.findAll()
                    .stream()
                    .anyMatch(found ->
                            expectedApplicationId.equals(found.getId()));
            require(includedInAll,
                    "Application was not included in findAll().");
            System.out.println("6. Find all applications: SUCCESS");

            List<Application> studentApplications =
                    applicationRepository.findByStudentId(studentId);
            require(studentApplications.stream()
                            .anyMatch(found ->
                                    expectedApplicationId.equals(
                                            found.getId())),
                    "Application was not found by student ID.");
            System.out.println("7. Find applications by student ID: SUCCESS");

            List<Application> firstCompanyApplications =
                    applicationRepository.findByCompanyId(firstCompanyId);
            require(firstCompanyApplications.stream()
                            .anyMatch(found ->
                                    expectedApplicationId.equals(
                                            found.getId())),
                    "Application was not found by first company ID.");
            System.out.println("8. Find applications by first company ID: SUCCESS");

            List<Application> pendingApplications =
                    applicationRepository.findByStatus("PENDING");
            require(pendingApplications.stream()
                            .anyMatch(found ->
                                    expectedApplicationId.equals(
                                            found.getId())),
                    "Application was not found by status.");
            System.out.println("9. Find applications by status: SUCCESS");

            application.setCompanyId(secondCompanyId);
            applicationRepository.save(application);
            Application updatedApplication = applicationRepository
                    .findById(applicationId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated application not found by ID."));
            require(secondCompanyId.equals(
                            updatedApplication.getCompanyId()),
                    "Application company ID update failed.");
            System.out.println("10. Update application company ID: SUCCESS");

            List<Application> secondCompanyApplications =
                    applicationRepository.findByCompanyId(secondCompanyId);
            require(secondCompanyApplications.stream()
                            .anyMatch(found ->
                                    expectedApplicationId.equals(
                                            found.getId())),
                    "Application was not found by second company ID.");
            System.out.println("11. Find applications by second company ID: SUCCESS");

            Application nullableForeignKeysApplication = new Application(
                    null, null, null, "NULL_FK_TEST", applicationDate);
            nullableForeignKeysApplicationId = applicationRepository
                    .save(nullableForeignKeysApplication)
                    .getId();
            require(nullableForeignKeysApplicationId != null,
                    "Application with null foreign keys was not assigned an ID.");
            Application foundWithNullForeignKeys = applicationRepository
                    .findById(nullableForeignKeysApplicationId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Application with null foreign keys was not found."));
            require(foundWithNullForeignKeys.getStudentId() == null
                            && foundWithNullForeignKeys.getCompanyId() == null,
                    "Null foreign keys were not mapped correctly.");
            System.out.println("12. Save and retrieve null foreign keys: SUCCESS");

            applicationRepository.deleteById(applicationId);
            require(applicationRepository.findById(applicationId).isEmpty(),
                    "Primary application still exists after deletion.");
            applicationId = null;

            applicationRepository.deleteById(
                    nullableForeignKeysApplicationId);
            require(applicationRepository
                            .findById(nullableForeignKeysApplicationId)
                            .isEmpty(),
                    "Null-foreign-key application still exists after deletion.");
            nullableForeignKeysApplicationId = null;
            System.out.println("13. Delete applications: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            cleanupFailure = cleanupApplication(
                    applicationRepository, applicationId, cleanupFailure);
            cleanupFailure = cleanupApplication(
                    applicationRepository,
                    nullableForeignKeysApplicationId,
                    cleanupFailure);
            cleanupFailure = cleanupStudent(
                    studentRepository, studentId, cleanupFailure);
            cleanupFailure = cleanupCompany(
                    companyRepository, firstCompanyId, cleanupFailure);
            cleanupFailure = cleanupCompany(
                    companyRepository, secondCompanyId, cleanupFailure);
            cleanupFailure = cleanupDepartment(
                    departmentRepository, departmentId, cleanupFailure);
            if (cleanupFailure != null) {
                throw cleanupFailure;
            }
        }

        System.out.println("ALL APPLICATION JDBC CHECKS PASSED!");
    }

    private static RuntimeException cleanupApplication(
            ApplicationRepositoryJDBC repository,
            Long id,
            RuntimeException failure) {
        if (id == null) {
            return failure;
        }
        return runCleanup(() -> repository.deleteById(id), failure);
    }

    private static RuntimeException cleanupStudent(
            StudentRepositoryJDBC repository,
            Long id,
            RuntimeException failure) {
        if (id == null) {
            return failure;
        }
        return runCleanup(() -> repository.deleteById(id), failure);
    }

    private static RuntimeException cleanupCompany(
            CompanyRepositoryJDBC repository,
            Long id,
            RuntimeException failure) {
        if (id == null) {
            return failure;
        }
        return runCleanup(() -> repository.deleteById(id), failure);
    }

    private static RuntimeException cleanupDepartment(
            DepartmentRepositoryJDBC repository,
            Long id,
            RuntimeException failure) {
        if (id == null) {
            return failure;
        }
        return runCleanup(() -> repository.deleteById(id), failure);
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
