
package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.Optional;

/**
 * Tests StudentRepositoryJDBC against the MySQL database.
 */
public class StudentRepositoryJDBCTest {

    public static void main(String[] args) {

        StudentRepositoryJDBC repository =
                new StudentRepositoryJDBC();

        String studentNumber =
                "JDBC-TEST-" + System.currentTimeMillis();

        Student student = new Student(
                null,
                null,
                studentNumber,
                null,
                "0900000000",
                "ACTIVE"
        );

        Long savedId = null;

        try {
            System.out.println("Testing Student JDBC Repository...");

            // 1. Save a student
            Student savedStudent = repository.save(student);
            savedId = savedStudent.getId();

            System.out.println("1. Save student: SUCCESS");
            System.out.println("Generated ID: " + savedId);

            // 2. Find by ID
            Optional<Student> foundById =
                    repository.findById(savedId);

            if (foundById.isEmpty()) {
                throw new RuntimeException("Student not found by ID.");
            }

            System.out.println("2. Find by ID: SUCCESS");

            // 3. Find by student number
            if (repository.findByStudentNumber(studentNumber).isEmpty()) {
                throw new RuntimeException(
                        "Student not found by student number."
                );
            }

            System.out.println("3. Find by student number: SUCCESS");

            // 4. Find all students
		Long searchId = savedId;

		boolean foundInList = repository.findAll()
      			  .stream()
       			 .anyMatch(s -> searchId.equals(s.getId()));

            if (!foundInList) {
                throw new RuntimeException(
                        "Student not found in student list."
                );
            }

            System.out.println("4. Find all students: SUCCESS");

            // 5. Check student number
            if (!repository.existsByStudentNumber(studentNumber)) {
                throw new RuntimeException(
                        "Student number existence check failed."
                );
            }

            System.out.println("5. Check student number: SUCCESS");

            // 6. Department search with null
            if (!repository.findByDepartmentId(null).isEmpty()) {
                throw new RuntimeException(
                        "Null department search should return an empty list."
                );
            }

            System.out.println("6. Find by null department: SUCCESS");

            // 7. Delete student
            repository.deleteById(savedId);

            if (repository.findById(savedId).isPresent()) {
                throw new RuntimeException(
                        "Student was not deleted."
                );
            }

            savedId = null;

            System.out.println("7. Delete student: SUCCESS");
            System.out.println();
            System.out.println("ALL STUDENT JDBC CHECKS PASSED!");

        } catch (Exception e) {

            System.out.println("STUDENT JDBC TEST FAILED!");
            System.out.println("Reason: " + e.getMessage());

        } finally {

            // Clean up if a test fails before deletion.
            if (savedId != null) {
                try {
                    repository.deleteById(savedId);
                    System.out.println("Temporary test record cleaned up.");
                } catch (Exception cleanupError) {
                    System.out.println(
                            "Cleanup failed. Check the temporary test record."
                    );
                }
            }
        }
    }
}
