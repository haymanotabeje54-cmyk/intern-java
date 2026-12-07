package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link DepartmentRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class DepartmentRepositoryImpl implements DepartmentRepository {
    private final Map<Long, Department> departments = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new department or updates an existing department.
     *
     * @param department the department to save
     * @return the saved department
     * @throws IllegalArgumentException if department is {@code null}
     * @throws IllegalStateException if no department identifiers remain
     */
    @Override
    public synchronized Department save(Department department) {
        if (department == null) {
            throw new IllegalArgumentException("department must not be null");
        }

        Long id = department.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No department identifiers remain");
            }
            while (departments.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No department identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            department.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        departments.put(id, department);
        return department;
    }

    /**
     * Finds a department by its identifier.
     *
     * @param id the department identifier
     * @return an optional containing the department if found
     */
    @Override
    public synchronized Optional<Department> findById(Long id) {
        return Optional.ofNullable(departments.get(id));
    }

    /**
     * Retrieves all departments in insertion order.
     *
     * @return a snapshot list of all departments
     */
    @Override
    public synchronized List<Department> findAll() {
        return new ArrayList<>(departments.values());
    }

    /**
     * Finds a department by its exact name.
     *
     * @param name the department name to search for
     * @return an optional containing the department if found
     */
    @Override
    public synchronized Optional<Department> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return departments.values().stream()
                .filter(department -> name.equals(department.getName()))
                .findFirst();
    }

    /**
     * Checks whether a department with the given exact name exists.
     *
     * @param name the department name to check
     * @return {@code true} if a department with the name exists
     */
    @Override
    public synchronized boolean existsByName(String name) {
        return findByName(name).isPresent();
    }

    /**
     * Deletes a department by its identifier. Does nothing if no matching
     * department exists.
     *
     * @param id the department identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        departments.remove(id);
    }
}
