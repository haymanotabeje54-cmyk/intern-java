package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Department} records.
 */
public interface DepartmentRepository {

    /**
     * Saves a new department or updates an existing department.
     *
     * @param department the department to save
     * @return the saved department
     */
    Department save(Department department);

    /**
     * Finds a department by its identifier.
     *
     * @param id the department identifier
     * @return an optional containing the department if found
     */
    Optional<Department> findById(Long id);

    /**
     * Retrieves all departments.
     *
     * @return all departments
     */
    List<Department> findAll();

    /**
     * Finds a department by its name.
     *
     * @param name the department name to search for
     * @return an optional containing the department if found
     */
    Optional<Department> findByName(String name);

    /**
     * Checks whether a department with the given name exists.
     *
     * @param name the department name to check
     * @return {@code true} if a department with the name exists
     */
    boolean existsByName(String name);

    /**
     * Deletes a department by its identifier.
     *
     * @param id the department identifier
     */
    void deleteById(Long id);
}
