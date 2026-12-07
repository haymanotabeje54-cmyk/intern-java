package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Student} records.
 */
public interface StudentRepository {

    /**
     * Saves a new student or updates an existing student.
     *
     * @param student the student to save
     * @return the saved student
     */
    Student save(Student student);

    /**
     * Finds a student by its identifier.
     *
     * @param id the student identifier
     * @return an optional containing the student if found
     */
    Optional<Student> findById(Long id);

    /**
     * Retrieves all student records.
     *
     * @return all students
     */
    List<Student> findAll();

    /**
     * Finds a student by its student number.
     *
     * @param studentNumber the student number to search for
     * @return an optional containing the student if found
     */
    Optional<Student> findByStudentNumber(String studentNumber);

    /**
     * Retrieves students belonging to a department.
     *
     * @param departmentId the department identifier
     * @return the students in the department
     */
    List<Student> findByDepartmentId(Long departmentId);

    /**
     * Checks whether a student number already exists.
     *
     * @param studentNumber the student number to check
     * @return {@code true} if a student with the number exists
     */
    boolean existsByStudentNumber(String studentNumber);

    /**
     * Deletes a student by its identifier.
     *
     * @param id the student identifier
     */
    void deleteById(Long id);
}
