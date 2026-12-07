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
 * In-memory implementation of {@link StudentRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class StudentRepositoryImpl implements StudentRepository {
    private final Map<Long, Student> students = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new student or updates an existing student.
     *
     * @param student the student to save
     * @return the saved student
     * @throws IllegalArgumentException if student is {@code null}
     * @throws IllegalStateException if no student identifiers remain
     */
    @Override
    public synchronized Student save(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student must not be null");
        }

        Long id = student.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No student identifiers remain");
            }
            while (students.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No student identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            student.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        students.put(id, student);
        return student;
    }

    /**
     * Finds a student by its identifier.
     *
     * @param id the student identifier
     * @return an optional containing the student if found
     */
    @Override
    public synchronized Optional<Student> findById(Long id) {
        return Optional.ofNullable(students.get(id));
    }

    /**
     * Retrieves all students in insertion order.
     *
     * @return a snapshot list of all students
     */
    @Override
    public synchronized List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    /**
     * Finds a student by its exact student number.
     *
     * @param studentNumber the student number to search for
     * @return an optional containing the student if found
     */
    @Override
    public synchronized Optional<Student> findByStudentNumber(String studentNumber) {
        if (studentNumber == null) {
            return Optional.empty();
        }
        return students.values().stream()
                .filter(student -> studentNumber.equals(student.getStudentNumber()))
                .findFirst();
    }

    /**
     * Retrieves students belonging to a department.
     *
     * @param departmentId the department identifier
     * @return a list of matching students in insertion order
     */
    @Override
    public synchronized List<Student> findByDepartmentId(Long departmentId) {
        if (departmentId == null) {
            return List.of();
        }
        List<Student> matchingStudents = new ArrayList<>();
        for (Student student : students.values()) {
            if (departmentId.equals(student.getDepartmentId())) {
                matchingStudents.add(student);
            }
        }
        return matchingStudents;
    }

    /**
     * Checks whether a student number already exists.
     *
     * @param studentNumber the student number to check
     * @return {@code true} if a student with the number exists
     */
    @Override
    public synchronized boolean existsByStudentNumber(String studentNumber) {
        return findByStudentNumber(studentNumber).isPresent();
    }

    /**
     * Deletes a student by its identifier. Does nothing if no matching student
     * exists.
     *
     * @param id the student identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        students.remove(id);
    }
}
