package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import internshipmanagement.infrastructure.database.DatabaseConnection;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Runs integration checks for {@link CompanySupervisorRepositoryJDBC} against MySQL.
 */
public class CompanySupervisorRepositoryJDBCTest {

    public static void main(String[] args) throws Exception {
        UserRepositoryJDBC userRepository = new UserRepositoryJDBC();
        CompanyRepositoryJDBC companyRepository =
                new CompanyRepositoryJDBC();
        CompanySupervisorRepositoryJDBC supervisorRepository =
                new CompanySupervisorRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        User user = new User(
                null,
                "JDBC Test Supervisor",
                "jdbc-supervisor-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");
        Company firstCompany = new Company(
                null,
                "JDBC-SUPERVISOR-A-" + uniqueSuffix,
                "1 Integration Test Street",
                "555-0101");
        Company secondCompany = new Company(
                null,
                "JDBC-SUPERVISOR-B-" + uniqueSuffix,
                "2 Integration Test Street",
                "555-0102");

        Long userId = null;
        Long firstCompanyId = null;
        Long secondCompanyId = null;
        Long supervisorId = null;
        boolean checksPassed = false;

        try {
            try (Connection connection = DatabaseConnection.getConnection()) {
                if (!connection.isValid(5)) {
                    throw new AssertionError(
                            "Database connection is not valid.");
                }
            }
            System.out.println("Database connection: SUCCESS");

            User savedUser = userRepository.save(user);
            userId = savedUser.getId();
            require(userId != null, "User ID was not generated.");
            System.out.println("1. Save temporary user: SUCCESS");

            Company savedFirstCompany =
                    companyRepository.save(firstCompany);
            firstCompanyId = savedFirstCompany.getId();
            require(firstCompanyId != null,
                    "First company ID was not generated.");

            Company savedSecondCompany =
                    companyRepository.save(secondCompany);
            secondCompanyId = savedSecondCompany.getId();
            require(secondCompanyId != null,
                    "Second company ID was not generated.");
            System.out.println("2. Save two temporary companies: SUCCESS");

            CompanySupervisor supervisor = new CompanySupervisor(
                    null, userId, firstCompanyId);
            CompanySupervisor savedSupervisor =
                    supervisorRepository.save(supervisor);
            supervisorId = savedSupervisor.getId();
            require(supervisorId != null,
                    "Company supervisor ID was not generated.");
            Long expectedSupervisorId = supervisorId;
            System.out.println("3. Save supervisor with generated ID: SUCCESS");

            Optional<CompanySupervisor> foundById =
                    supervisorRepository.findById(supervisorId);
            require(foundById.isPresent()
                            && userId.equals(foundById.get().getUserId())
                            && firstCompanyId.equals(
                                    foundById.get().getCompanyId()),
                    "Supervisor fields did not match when found by ID.");
            System.out.println("4. Find supervisor by ID: SUCCESS");

            boolean includedInAll = supervisorRepository.findAll()
                    .stream()
                    .anyMatch(found ->
                            expectedSupervisorId.equals(found.getId()));
            require(includedInAll,
                    "Supervisor was not included in findAll().");
            System.out.println("5. Find all supervisors: SUCCESS");

            Optional<CompanySupervisor> foundByUserId =
                    supervisorRepository.findByUserId(userId);
            require(foundByUserId.isPresent()
                            && supervisorId.equals(
                                    foundByUserId.get().getId()),
                    "Supervisor was not found by user ID.");
            System.out.println("6. Find supervisor by user ID: SUCCESS");

            List<CompanySupervisor> firstCompanySupervisors =
                    supervisorRepository.findByCompanyId(firstCompanyId);
            require(firstCompanySupervisors.stream()
                            .anyMatch(found ->
                                    expectedSupervisorId.equals(
                                            found.getId())),
                    "Supervisor was not found by the first company ID.");
            System.out.println("7. Find supervisors by first company ID: SUCCESS");

            supervisor.setCompanyId(secondCompanyId);
            supervisorRepository.save(supervisor);
            Optional<CompanySupervisor> updatedSupervisor =
                    supervisorRepository.findById(supervisorId);
            require(updatedSupervisor.isPresent()
                            && secondCompanyId.equals(
                                    updatedSupervisor.get().getCompanyId()),
                    "Supervisor company ID update failed.");
            System.out.println("8. Update supervisor company ID: SUCCESS");

            List<CompanySupervisor> secondCompanySupervisors =
                    supervisorRepository.findByCompanyId(secondCompanyId);
            require(secondCompanySupervisors.stream()
                            .anyMatch(found ->
                                    expectedSupervisorId.equals(
                                            found.getId())),
                    "Supervisor was not found by the second company ID.");
            System.out.println("9. Find supervisors by second company ID: SUCCESS");

            require(supervisorRepository.findByUserId(null).isEmpty(),
                    "findByUserId(null) should return an empty Optional.");
            System.out.println("10. Null user ID handling: SUCCESS");

            require(supervisorRepository.findByCompanyId(null).isEmpty(),
                    "findByCompanyId(null) should return an empty list.");
            System.out.println("11. Null company ID handling: SUCCESS");

            supervisorRepository.deleteById(supervisorId);
            require(supervisorRepository.findById(supervisorId).isEmpty(),
                    "Supervisor still exists after deletion.");
            supervisorId = null;
            System.out.println("12. Delete supervisor: SUCCESS");

            checksPassed = true;
        } finally {
            if (supervisorId != null) {
                supervisorRepository.deleteById(supervisorId);
            }
            if (firstCompanyId != null) {
                companyRepository.deleteById(firstCompanyId);
            }
            if (secondCompanyId != null) {
                companyRepository.deleteById(secondCompanyId);
            }
            if (userId != null) {
                userRepository.deleteById(userId);
            }
        }

        if (checksPassed) {
            System.out.println("ALL COMPANY SUPERVISOR JDBC CHECKS PASSED!");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
