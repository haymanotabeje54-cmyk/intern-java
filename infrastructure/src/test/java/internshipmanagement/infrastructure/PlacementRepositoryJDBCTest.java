package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link PlacementRepositoryJDBC} against MySQL.
 */
public class PlacementRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        CompanyRepositoryJDBC companyRepository =
                new CompanyRepositoryJDBC();
        PlacementRepositoryJDBC placementRepository =
                new PlacementRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-PLACEMENT-DEPT-" + uniqueSuffix);
        Student student = new Student(
                null,
                null,
                "PLACETEST" + System.currentTimeMillis(),
                null,
                null,
                "ACTIVE");
        Company firstCompany = new Company(
                null,
                "JDBC-PLACEMENT-A-" + uniqueSuffix,
                "1 Placement Test Street",
                "555-0301");
        Company secondCompany = new Company(
                null,
                "JDBC-PLACEMENT-B-" + uniqueSuffix,
                "2 Placement Test Street",
                "555-0302");

        Long departmentId = null;
        Long studentId = null;
        Long firstCompanyId = null;
        Long secondCompanyId = null;
        Long firstPlacementId = null;
        Long secondPlacementId = null;
        Long nullFieldsPlacementId = null;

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

            LocalDate firstAssignmentDate = LocalDate.now();
            Placement firstPlacement = new Placement(
                    null, studentId, firstCompanyId, firstAssignmentDate);
            Placement savedFirstPlacement =
                    placementRepository.save(firstPlacement);
            firstPlacementId = savedFirstPlacement.getId();
            require(firstPlacementId != null,
                    "First placement ID was not generated.");
            Long expectedFirstPlacementId = firstPlacementId;
            System.out.println("4. Save placement with generated ID: SUCCESS");

            Placement foundById = placementRepository
                    .findById(firstPlacementId)
                    .orElseThrow(() ->
                            new AssertionError("Placement not found by ID."));
            require(studentId.equals(foundById.getStudentId())
                            && firstCompanyId.equals(foundById.getCompanyId())
                            && firstAssignmentDate.equals(
                                    foundById.getAssignmentDate()),
                    "Placement fields did not match when found by ID.");
            System.out.println("5. Find placement by ID: SUCCESS");

            boolean includedInAll = placementRepository.findAll()
                    .stream()
                    .anyMatch(found ->
                            expectedFirstPlacementId.equals(found.getId()));
            require(includedInAll,
                    "Placement was not included in findAll().");
            System.out.println("6. Find all placements: SUCCESS");

            Placement foundByStudentId = placementRepository
                    .findByStudentId(studentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Placement not found by student ID."));
            require(expectedFirstPlacementId.equals(foundByStudentId.getId()),
                    "Unexpected placement returned for student ID.");
            System.out.println("7. Find placement by student ID: SUCCESS");

            List<Placement> firstCompanyPlacements =
                    placementRepository.findByCompanyId(firstCompanyId);
            require(firstCompanyPlacements.stream()
                            .anyMatch(found ->
                                    expectedFirstPlacementId.equals(
                                            found.getId())),
                    "Placement was not found by first company ID.");
            System.out.println("8. Find placements by first company ID: SUCCESS");

            Placement secondPlacement = new Placement(
                    null,
                    studentId,
                    firstCompanyId,
                    firstAssignmentDate.plusDays(1));
            secondPlacementId =
                    placementRepository.save(secondPlacement).getId();
            require(secondPlacementId != null,
                    "Second placement ID was not generated.");
            Placement firstForStudent = placementRepository
                    .findByStudentId(studentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Placements were not found by student ID."));
            require(expectedFirstPlacementId.equals(firstForStudent.getId()),
                    "findByStudentId did not return the first placement by ID.");
            System.out.println("9. Multiple placements and ordered student lookup: SUCCESS");

            LocalDate updatedAssignmentDate = firstAssignmentDate.plusDays(2);
            firstPlacement.setCompanyId(secondCompanyId);
            firstPlacement.setAssignmentDate(updatedAssignmentDate);
            placementRepository.save(firstPlacement);
            Placement updatedPlacement = placementRepository
                    .findById(firstPlacementId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated placement not found by ID."));
            require(secondCompanyId.equals(updatedPlacement.getCompanyId())
                            && updatedAssignmentDate.equals(
                                    updatedPlacement.getAssignmentDate()),
                    "Placement update did not persist company and date.");
            System.out.println("10. Update placement company and date: SUCCESS");

            List<Placement> secondCompanyPlacements =
                    placementRepository.findByCompanyId(secondCompanyId);
            require(secondCompanyPlacements.stream()
                            .anyMatch(found ->
                                    expectedFirstPlacementId.equals(
                                            found.getId())),
                    "Updated placement was not found by second company ID.");
            System.out.println("11. Find updated placement by second company ID: SUCCESS");

            Placement nullFieldsPlacement =
                    new Placement(null, null, null, null);
            nullFieldsPlacementId =
                    placementRepository.save(nullFieldsPlacement).getId();
            require(nullFieldsPlacementId != null,
                    "Placement with null fields did not receive an ID.");
            Placement foundWithNullFields = placementRepository
                    .findById(nullFieldsPlacementId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Placement with null fields was not found."));
            require(foundWithNullFields.getStudentId() == null
                            && foundWithNullFields.getCompanyId() == null
                            && foundWithNullFields.getAssignmentDate() == null,
                    "Nullable placement fields were not mapped correctly.");
            System.out.println("12. Save and retrieve nullable fields: SUCCESS");

            require(placementRepository.findByStudentId(null).isEmpty(),
                    "findByStudentId(null) should return Optional.empty().");
            System.out.println("13. Null student ID handling: SUCCESS");

            placementRepository.deleteById(firstPlacementId);
            require(placementRepository.findById(firstPlacementId).isEmpty(),
                    "First placement still exists after deletion.");
            firstPlacementId = null;

            placementRepository.deleteById(secondPlacementId);
            require(placementRepository.findById(secondPlacementId).isEmpty(),
                    "Second placement still exists after deletion.");
            secondPlacementId = null;

            placementRepository.deleteById(nullFieldsPlacementId);
            require(placementRepository
                            .findById(nullFieldsPlacementId)
                            .isEmpty(),
                    "Null-fields placement still exists after deletion.");
            nullFieldsPlacementId = null;
            System.out.println("14. Delete all test placements: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            Long cleanupFirstPlacementId = firstPlacementId;
            Long cleanupSecondPlacementId = secondPlacementId;
            Long cleanupNullFieldsPlacementId = nullFieldsPlacementId;
            Long cleanupStudentId = studentId;
            Long cleanupFirstCompanyId = firstCompanyId;
            Long cleanupSecondCompanyId = secondCompanyId;
            Long cleanupDepartmentId = departmentId;

            if (cleanupFirstPlacementId != null) {
                cleanupFailure = runCleanup(
                        () -> placementRepository.deleteById(
                                cleanupFirstPlacementId),
                        cleanupFailure);
            }
            if (cleanupSecondPlacementId != null) {
                cleanupFailure = runCleanup(
                        () -> placementRepository.deleteById(
                                cleanupSecondPlacementId),
                        cleanupFailure);
            }
            if (cleanupNullFieldsPlacementId != null) {
                cleanupFailure = runCleanup(
                        () -> placementRepository.deleteById(
                                cleanupNullFieldsPlacementId),
                        cleanupFailure);
            }
            if (cleanupStudentId != null) {
                cleanupFailure = runCleanup(
                        () -> studentRepository.deleteById(cleanupStudentId),
                        cleanupFailure);
            }
            if (cleanupFirstCompanyId != null) {
                cleanupFailure = runCleanup(
                        () -> companyRepository.deleteById(
                                cleanupFirstCompanyId),
                        cleanupFailure);
            }
            if (cleanupSecondCompanyId != null) {
                cleanupFailure = runCleanup(
                        () -> companyRepository.deleteById(
                                cleanupSecondCompanyId),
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

        System.out.println("ALL PLACEMENT JDBC CHECKS PASSED!");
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
