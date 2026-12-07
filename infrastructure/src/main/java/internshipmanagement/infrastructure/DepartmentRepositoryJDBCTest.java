
package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.Optional;

/**
 * Tests DepartmentRepositoryJDBC against MySQL.
 */
public class DepartmentRepositoryJDBCTest {

    public static void main(String[] args) {

        DepartmentRepositoryJDBC repository =
                new DepartmentRepositoryJDBC();

        String departmentName =
                "JDBC-TEST-" + System.currentTimeMillis();

        Department department = new Department(
                null,
                departmentName
        );

        Long savedId = null;

        try {
            System.out.println("Testing Department JDBC Repository...");

            // 1. Save department
            Department savedDepartment =
                    repository.save(department);

            savedId = savedDepartment.getId();

            System.out.println("1. Save department: SUCCESS");
            System.out.println("Generated ID: " + savedId);

            // 2. Find by ID
            Optional<Department> foundById =
                    repository.findById(savedId);

            if (foundById.isEmpty()) {
                throw new RuntimeException(
                        "Department not found by ID."
                );
            }

            System.out.println("2. Find by ID: SUCCESS");

            // 3. Find by name
            if (repository.findByName(departmentName).isEmpty()) {
                throw new RuntimeException(
                        "Department not found by name."
                );
            }

            System.out.println("3. Find by name: SUCCESS");

            // 4. Find all departments
            Long searchId = savedId;

            boolean foundInList = repository.findAll()
                    .stream()
                    .anyMatch(d -> searchId.equals(d.getId()));

            if (!foundInList) {
                throw new RuntimeException(
                        "Department not found in department list."
                );
            }

            System.out.println("4. Find all departments: SUCCESS");

            // 5. Check department name
            if (!repository.existsByName(departmentName)) {
                throw new RuntimeException(
                        "Department name existence check failed."
                );
            }

            System.out.println("5. Check department name: SUCCESS");

            // 6. Check null name
            if (repository.existsByName(null)) {
                throw new RuntimeException(
                        "Null department name should return false."
                );
            }

            System.out.println("6. Check null department name: SUCCESS");

            // 7. Delete department
            repository.deleteById(savedId);

            if (repository.findById(savedId).isPresent()) {
                throw new RuntimeException(
                        "Department was not deleted."
                );
            }

            savedId = null;

            System.out.println("7. Delete department: SUCCESS");
            System.out.println();
            System.out.println("ALL DEPARTMENT JDBC CHECKS PASSED!");

        } catch (Exception e) {

            System.out.println("DEPARTMENT JDBC TEST FAILED!");
            System.out.println("Reason: " + e.getMessage());

        } finally {

            // Clean up if a test fails before deletion.
            if (savedId != null) {
                try {
                    repository.deleteById(savedId);
                    System.out.println(
                            "Temporary test department cleaned up."
                    );
                } catch (Exception cleanupError) {
                    System.out.println(
                            "Cleanup failed. Check the temporary test department."
                    );
                }
            }
        }
    }
}
