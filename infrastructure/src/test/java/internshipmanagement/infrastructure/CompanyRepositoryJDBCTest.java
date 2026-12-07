package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.Optional;

/**
 * Runs integration checks for {@link CompanyRepositoryJDBC} against MySQL.
 */
public class CompanyRepositoryJDBCTest {

    public static void main(String[] args) {
        CompanyRepositoryJDBC repository = new CompanyRepositoryJDBC();
        String companyName = "JDBC-TEST-" + System.currentTimeMillis();
        Company company = new Company(
                null,
                companyName,
                "123 Integration Test Street",
                "555-0100");
        Long savedId = null;

        try {
            Company savedCompany = repository.save(company);
            savedId = savedCompany.getId();
            if (savedId == null) {
                throw new AssertionError("Company ID was not generated.");
            }
            System.out.println("1. Save company: SUCCESS");

            Optional<Company> foundById = repository.findById(savedId);
            if (foundById.isEmpty()
                    || !savedId.equals(foundById.get().getId())) {
                throw new AssertionError("Company was not found by ID.");
            }
            System.out.println("2. Find by ID: SUCCESS");

            Optional<Company> foundByName =
                    repository.findByName(companyName);
            if (foundByName.isEmpty()
                    || !companyName.equals(foundByName.get().getName())) {
                throw new AssertionError(
                        "Company was not found by its exact name.");
            }
            System.out.println("3. Find by exact name: SUCCESS");

            Long searchId = savedId;
            boolean foundInList = repository.findAll()
                    .stream()
                    .anyMatch(found -> searchId.equals(found.getId()));
            if (!foundInList) {
                throw new AssertionError("Company was not present in findAll().");
            }
            System.out.println("4. Find all companies: SUCCESS");

            if (!repository.existsByName(companyName)) {
                throw new AssertionError(
                        "existsByName() did not find the company.");
            }
            System.out.println("5. Check company name: SUCCESS");

            String updatedName = companyName + "-UPDATED";
            company.setName(updatedName);
            repository.save(company);
            Optional<Company> updatedCompany = repository.findById(savedId);
            if (updatedCompany.isEmpty()
                    || !updatedName.equals(updatedCompany.get().getName())) {
                throw new AssertionError("Company name update failed.");
            }
            System.out.println("6. Update company: SUCCESS");

            repository.deleteById(savedId);
            if (repository.findById(savedId).isPresent()) {
                throw new AssertionError("Company was not deleted.");
            }
            savedId = null;
            System.out.println("7. Delete company: SUCCESS");

            System.out.println("ALL COMPANY JDBC CHECKS PASSED!");
        } finally {
            if (savedId != null) {
                repository.deleteById(savedId);
            }
        }
    }
}
