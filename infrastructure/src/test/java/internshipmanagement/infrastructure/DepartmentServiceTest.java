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

class DepartmentServiceTest {
    private DepartmentRepositoryImpl repository;
    private DepartmentService departmentService;

    @BeforeEach
    void setUp() {
        repository = new DepartmentRepositoryImpl();
        departmentService = new DepartmentService(repository);
    }

    @Test
    void savingValidDepartmentAssignsIdAndReturnsDepartment() {
        Department saved =
                departmentService.createDepartment(validDepartment("Computer Science"));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals("Computer Science", saved.getName());
    }

    @Test
    void findingDepartmentByIdReturnsSavedDepartment() {
        Department saved =
                departmentService.createDepartment(validDepartment("Engineering"));

        Optional<Department> found =
                departmentService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals("Engineering", found.get().getName());
    }

    @Test
    void findingAllDepartmentsReturnsSavedDepartments() {
        departmentService.createDepartment(validDepartment("Computer Science"));
        departmentService.createDepartment(validDepartment("Engineering"));

        List<Department> departments = departmentService.findAll();

        assertEquals(2, departments.size());
    }

    @Test
    void findingDepartmentByNameReturnsMatchingDepartment() {
        departmentService.createDepartment(validDepartment("Business"));

        Optional<Department> found =
                departmentService.findByName("Business");

        assertTrue(found.isPresent());
        assertEquals("Business", found.get().getName());
    }

    @Test
    void updatingDepartmentUpdatesExistingNameAndPreservesId() {
        Department saved =
                departmentService.createDepartment(validDepartment("Science"));
        Department update =
                new Department(saved.getId(), "Applied Science");

        Department updated =
                departmentService.updateDepartment(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals("Applied Science", updated.getName());
        assertEquals(
                "Applied Science",
                departmentService.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void updatingDepartmentByIdUpdatesExistingDepartment() {
        Department saved =
                departmentService.createDepartment(validDepartment("Arts"));
        Department update =
                new Department(saved.getId(), "Creative Arts");

        Department updated =
                departmentService.updateDepartment(saved.getId(), update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals("Creative Arts", updated.getName());
    }

    @Test
    void updatingMissingDepartmentThrowsException() {
        Department update = validDepartment("Unknown");
        update.setId(99L);

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.updateDepartment(update));
    }

    @Test
    void updatingDepartmentByIdRejectsMismatchedDepartmentId() {
        Department saved =
                departmentService.createDepartment(validDepartment("Science"));
        Department mismatched = new Department(99L, "Applied Science");

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.updateDepartment(saved.getId(), mismatched));
    }

    @Test
    void deletingDepartmentByIdRemovesDepartment() {
        Department saved =
                departmentService.createDepartment(validDepartment("Law"));

        departmentService.deleteDepartment(saved.getId());

        assertFalse(departmentService.findById(saved.getId()).isPresent());
    }

    @Test
    void createRejectsNullDepartment() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.createDepartment(null));
    }

    @Test
    void createRejectsBlankDepartmentName() {
        Department department = new Department();

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.createDepartment(department));
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.findById(-1L));
    }

    @Test
    void findByNameRejectsNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.findByName(null));
    }

    @Test
    void findByNameRejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.findByName(" "));
    }

    @Test
    void updateRejectsNullId() {
        Department department = validDepartment("Science");

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.updateDepartment(department));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.deleteDepartment(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService.deleteDepartment(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DepartmentService(null));
    }

    private Department validDepartment(String name) {
        return new Department(null, name);
    }
}
