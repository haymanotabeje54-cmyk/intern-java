package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides student-related application operations.
 */
public class StudentService {
    private final StudentRepository studentRepository;

    /**
     * Creates a student service using the supplied repository.
     *
     * @param studentRepository the student repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public StudentService(StudentRepository studentRepository) {
        if (studentRepository == null) {
            throw new IllegalArgumentException("studentRepository must not be null");
        }
        this.studentRepository = studentRepository;
    }

    /**
     * Saves a student.
     *
     * @param student the student to save
     * @return the saved student
     */
    public Student saveStudent(Student student) {
        validateStudent(student);
        return studentRepository.save(student);
    }

    /**
     * Finds a student by its identifier.
     *
     * @param id the student identifier
     * @return the matching student, if found
     */
    public Optional<Student> findById(Long id) {
        validateId(id);
        return studentRepository.findById(id);
    }

    /**
     * Retrieves all students.
     *
     * @return all students
     */
    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    /**
     * Finds a student by its student number.
     *
     * @param studentNumber the student number
     * @return the matching student, if found
     */
    public Optional<Student> findByStudentNumber(String studentNumber) {
        validateStudentNumber(studentNumber);
        return studentRepository.findByStudentNumber(studentNumber);
    }

    /**
     * Retrieves students belonging to a department.
     *
     * @param departmentId the department identifier
     * @return the matching students
     */
    public List<Student> findByDepartmentId(Long departmentId) {
        validateOptionalId(departmentId, "departmentId");
        return studentRepository.findByDepartmentId(departmentId);
    }

    /**
     * Checks whether a student number already exists.
     *
     * @param studentNumber the student number to check
     * @return {@code true} if a student with the number exists
     */
    public boolean existsByStudentNumber(String studentNumber) {
        validateStudentNumber(studentNumber);
        return studentRepository.existsByStudentNumber(studentNumber);
    }

    /**
     * Deletes a student by its identifier.
     *
     * @param id the student identifier
     */
    public void deleteById(Long id) {
        validateId(id);
        studentRepository.deleteById(id);
    }

    private void validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student must not be null");
        }
        if (student.getId() != null) {
            student.setId(student.getId());
        }
        if (student.getUserId() != null) {
            student.setUserId(student.getUserId());
        }
        student.setStudentNumber(student.getStudentNumber());
        if (student.getDepartmentId() != null) {
            student.setDepartmentId(student.getDepartmentId());
        }
        student.setPhoneNumber(student.getPhoneNumber());
        student.setAcademicStatus(student.getAcademicStatus());
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }

    private void validateStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new IllegalArgumentException("studentNumber must not be null or blank");
        }
    }
}
