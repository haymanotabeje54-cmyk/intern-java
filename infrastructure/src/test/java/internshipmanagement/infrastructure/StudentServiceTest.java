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

class StudentServiceTest {
    private StudentRepositoryImpl repository;
    private StudentService studentService;

    @BeforeEach
    void setUp() {
        repository = new StudentRepositoryImpl();
        studentService = new StudentService(repository);
    }

    @Test
    void savingValidStudentAssignsIdAndReturnsStudent() {
        Student student = new Student(
                null,
                10L,
                "STU-001",
                5L,
                "555-0100",
                "ACTIVE");

        Student saved = studentService.saveStudent(student);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals("STU-001", saved.getStudentNumber());
    }

    @Test
    void findingStudentByIdReturnsSavedStudent() {
        Student saved = studentService.saveStudent(validStudent("STU-002", 5L));

        Optional<Student> found = studentService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals("STU-002", found.get().getStudentNumber());
    }

    @Test
    void findingAllStudentsReturnsSavedStudents() {
        studentService.saveStudent(validStudent("STU-003", 5L));
        studentService.saveStudent(validStudent("STU-004", 6L));

        List<Student> students = studentService.findAll();

        assertEquals(2, students.size());
    }

    @Test
    void findingStudentByStudentNumberReturnsMatchingStudent() {
        studentService.saveStudent(validStudent("STU-005", 5L));

        Optional<Student> found =
                studentService.findByStudentNumber("STU-005");

        assertTrue(found.isPresent());
        assertEquals("STU-005", found.get().getStudentNumber());
    }

    @Test
    void findingStudentsByDepartmentIdReturnsMatchingStudents() {
        studentService.saveStudent(validStudent("STU-006", 5L));
        studentService.saveStudent(validStudent("STU-007", 5L));
        studentService.saveStudent(validStudent("STU-008", 6L));

        List<Student> departmentStudents =
                studentService.findByDepartmentId(5L);

        assertEquals(2, departmentStudents.size());
    }

    @Test
    void checkingStudentNumberExistenceReportsMatchAndNonMatch() {
        studentService.saveStudent(validStudent("STU-009", 5L));

        assertTrue(studentService.existsByStudentNumber("STU-009"));
        assertFalse(studentService.existsByStudentNumber("STU-999"));
    }

    @Test
    void deletingStudentByIdRemovesStudent() {
        Student saved = studentService.saveStudent(
                validStudent("STU-010", 5L));

        studentService.deleteById(saved.getId());

        assertFalse(studentService.findById(saved.getId()).isPresent());
    }

    @Test
    void saveRejectsNullStudent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> studentService.saveStudent(null));
    }

    @Test
    void saveRejectsBlankStudentNumber() {
        Student student = new Student();

        assertThrows(
                IllegalArgumentException.class,
                () -> studentService.saveStudent(student));
    }

    @Test
    void lookupRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> studentService.findById(-1L));
    }

    @Test
    void lookupRejectsBlankStudentNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> studentService.findByStudentNumber(" "));
    }

    @Test
    void departmentLookupRejectsNegativeDepartmentId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> studentService.findByDepartmentId(-1L));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> studentService.deleteById(null));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new StudentService(null));
    }

    private Student validStudent(String studentNumber, Long departmentId) {
        return new Student(
                null,
                10L,
                studentNumber,
                departmentId,
                "555-0100",
                "ACTIVE");
    }
}
