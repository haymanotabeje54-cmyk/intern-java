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

class CompanyServiceTest {
    private CompanyRepositoryImpl repository;
    private CompanyService companyService;

    @BeforeEach
    void setUp() {
        repository = new CompanyRepositoryImpl();
        companyService = new CompanyService(repository);
    }

    @Test
    void savingValidCompanyAssignsIdAndReturnsCompany() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals("Acme Systems", saved.getName());
    }

    @Test
    void findingCompanyByIdReturnsSavedCompany() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        Optional<Company> found = companyService.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals("Acme Systems", found.get().getName());
    }

    @Test
    void findCompanyByIdAliasReturnsSavedCompany() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        Optional<Company> found =
                companyService.findCompanyById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
    }

    @Test
    void findingAllCompaniesReturnsSavedCompanies() {
        companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));
        companyService.createCompany(
                validCompany("Globex", "2 Market Street", "555-0200"));

        List<Company> companies = companyService.findAll();

        assertEquals(2, companies.size());
    }

    @Test
    void findAllCompaniesAliasReturnsSavedCompanies() {
        companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        assertEquals(1, companyService.findAllCompanies().size());
    }

    @Test
    void findingCompanyByNameReturnsMatchingCompany() {
        companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        Optional<Company> found =
                companyService.findByName("Acme Systems");

        assertTrue(found.isPresent());
        assertEquals("Acme Systems", found.get().getName());
    }

    @Test
    void findCompanyByNameAliasReturnsMatchingCompany() {
        companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        Optional<Company> found =
                companyService.findCompanyByName("Acme Systems");

        assertTrue(found.isPresent());
        assertEquals("Acme Systems", found.get().getName());
    }

    @Test
    void updatingCompanyUpdatesFieldsAndPreservesId() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));
        Company update = new Company(
                saved.getId(),
                "Acme International",
                "3 Commerce Road",
                "555-0199");

        Company updated = companyService.updateCompany(update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals("Acme International", updated.getName());
        assertEquals("3 Commerce Road", updated.getAddress());
        assertEquals("555-0199", updated.getContact());
        assertEquals(
                "Acme International",
                companyService.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void updatingCompanyByIdUpdatesExistingCompany() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));
        Company update = new Company(
                saved.getId(),
                "Acme Global",
                "4 Exchange Street",
                "555-0198");

        Company updated =
                companyService.updateCompany(saved.getId(), update);

        assertEquals(saved.getId(), updated.getId());
        assertEquals("Acme Global", updated.getName());
        assertEquals("4 Exchange Street", updated.getAddress());
        assertEquals("555-0198", updated.getContact());
    }

    @Test
    void updatingMissingCompanyThrowsException() {
        Company update = validCompany(
                "Missing Company",
                "Unknown Address",
                "555-0000");
        update.setId(99L);

        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.updateCompany(update));
    }

    @Test
    void updatingCompanyByIdRejectsMismatchedCompanyId() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));
        Company mismatched = new Company(
                99L,
                "Acme Global",
                "4 Exchange Street",
                "555-0198");

        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.updateCompany(saved.getId(), mismatched));
    }

    @Test
    void deletingCompanyByIdRemovesCompany() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        companyService.deleteCompany(saved.getId());

        assertFalse(companyService.findById(saved.getId()).isPresent());
    }

    @Test
    void deleteAliasRemovesCompany() {
        Company saved = companyService.createCompany(
                validCompany("Acme Systems", "1 Main Street", "555-0100"));

        companyService.deleteById(saved.getId());

        assertFalse(companyService.findById(saved.getId()).isPresent());
    }

    @Test
    void createRejectsNullCompany() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.createCompany(null));
    }

    @Test
    void createRejectsBlankCompanyName() {
        Company company = new Company();

        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.createCompany(company));
    }

    @Test
    void createRejectsMissingCompanyAddress() {
        Company company = new Company();
        company.setName("Acme Systems");
        company.setContact("555-0100");

        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.createCompany(company));
    }

    @Test
    void createRejectsMissingCompanyContact() {
        Company company = new Company();
        company.setName("Acme Systems");
        company.setAddress("1 Main Street");

        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.createCompany(company));
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.findById(null));
    }

    @Test
    void findByIdRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.findById(-1L));
    }

    @Test
    void findByNameRejectsNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.findByName(null));
    }

    @Test
    void findByNameRejectsBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.findByName(" "));
    }

    @Test
    void updateRejectsNullId() {
        Company company =
                validCompany("Acme Systems", "1 Main Street", "555-0100");

        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.updateCompany(company));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.deleteCompany(null));
    }

    @Test
    void deleteRejectsNegativeId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> companyService.deleteCompany(-1L));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompanyService(null));
    }

    private Company validCompany(
            String name,
            String address,
            String contact) {
        return new Company(null, name, address, contact);
    }
}
