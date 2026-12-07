package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides department-related application operations.
 */
public class DepartmentService {
    private final DepartmentRepository departmentRepository;

    /**
     * Creates a department service using the supplied repository.
     *
     * @param departmentRepository the department repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public DepartmentService(DepartmentRepository departmentRepository) {
        if (departmentRepository == null) {
            throw new IllegalArgumentException("departmentRepository must not be null");
        }
        this.departmentRepository = departmentRepository;
    }

    /**
     * Creates a department.
     */
    public Department createDepartment(Department department) {
        validateDepartment(department);
        return departmentRepository.save(department);
    }

    public Department create(Department department) {
        return createDepartment(department);
    }

    /**
     * Finds a department by its identifier.
     */
    public Optional<Department> findById(Long id) {
        validateId(id);
        return departmentRepository.findById(id);
    }

    public Optional<Department> findDepartmentById(Long id) {
        return findById(id);
    }

    /**
     * Retrieves all departments.
     */
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public List<Department> findAllDepartments() {
        return findAll();
    }

    /**
     * Finds a department by its exact name.
     */
    public Optional<Department> findByName(String name) {
        validateName(name);
        return departmentRepository.findByName(name);
    }

    public Optional<Department> findDepartmentByName(String name) {
        return findByName(name);
    }

    /**
     * Updates an existing department.
     */
    public Department updateDepartment(Department department) {
        validateDepartment(department);
        if (department.getId() == null) {
            throw new IllegalArgumentException("department id must not be null");
        }

        Optional<Department> existingDepartment =
                departmentRepository.findById(department.getId());
        if (existingDepartment.isEmpty()) {
            throw new IllegalArgumentException("department not found");
        }

        Department storedDepartment = existingDepartment.get();
        storedDepartment.setName(department.getName());
        return departmentRepository.save(storedDepartment);
    }

    public Department updateDepartment(Long id, Department department) {
        validateId(id);
        validateDepartment(department);

        Optional<Department> existingDepartment =
                departmentRepository.findById(id);
        if (existingDepartment.isEmpty()) {
            throw new IllegalArgumentException("department not found");
        }

        if (department.getId() != null && !department.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "department id must match the supplied id");
        }

        Department storedDepartment = existingDepartment.get();
        storedDepartment.setName(department.getName());
        return departmentRepository.save(storedDepartment);
    }

    public Department update(Department department) {
        return updateDepartment(department);
    }

    /**
     * Deletes a department by its identifier.
     */
    public void deleteDepartment(Long id) {
        validateId(id);
        departmentRepository.deleteById(id);
    }

    public void deleteById(Long id) {
        deleteDepartment(id);
    }

    private void validateDepartment(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("department must not be null");
        }
        department.setName(department.getName());
        if (department.getId() != null) {
            department.setId(department.getId());
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
    }
}
