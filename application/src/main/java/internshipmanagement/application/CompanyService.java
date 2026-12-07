package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides company-related application operations.
 */
public class CompanyService {
    private final CompanyRepository companyRepository;

    /**
     * Creates a company service using the supplied repository.
     *
     * @param companyRepository the company repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public CompanyService(CompanyRepository companyRepository) {
        if (companyRepository == null) {
            throw new IllegalArgumentException("companyRepository must not be null");
        }
        this.companyRepository = companyRepository;
    }

    /**
     * Creates a company.
     *
     * @param company the company to create
     * @return the saved company
     */
    public Company createCompany(Company company) {
        validateCompany(company);
        return companyRepository.save(company);
    }

    public Company create(Company company) {
        return createCompany(company);
    }

    /**
     * Finds a company by its identifier.
     *
     * @param id the company identifier
     * @return the matching company, if found
     */
    public Optional<Company> findById(Long id) {
        validateId(id);
        return companyRepository.findById(id);
    }

    public Optional<Company> findCompanyById(Long id) {
        return findById(id);
    }

    /**
     * Retrieves all companies.
     *
     * @return all companies
     */
    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    public List<Company> findAllCompanies() {
        return findAll();
    }

    /**
     * Finds a company by its exact name.
     *
     * @param name the company name
     * @return the matching company, if found
     */
    public Optional<Company> findByName(String name) {
        validateName(name);
        return companyRepository.findByName(name);
    }

    public Optional<Company> findCompanyByName(String name) {
        return findByName(name);
    }

    /**
     * Updates an existing company.
     *
     * @param company the company to update
     * @return the saved company
     */
    public Company updateCompany(Company company) {
        validateCompany(company);
        if (company.getId() == null) {
            throw new IllegalArgumentException("company id must not be null");
        }

        Optional<Company> existingCompany =
                companyRepository.findById(company.getId());
        if (existingCompany.isEmpty()) {
            throw new IllegalArgumentException("company not found");
        }

        Company storedCompany = existingCompany.get();
        storedCompany.setName(company.getName());
        storedCompany.setAddress(company.getAddress());
        storedCompany.setContact(company.getContact());
        return companyRepository.save(storedCompany);
    }

    public Company updateCompany(Long id, Company company) {
        validateId(id);
        validateCompany(company);

        Optional<Company> existingCompany =
                companyRepository.findById(id);
        if (existingCompany.isEmpty()) {
            throw new IllegalArgumentException("company not found");
        }

        if (company.getId() != null && !company.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "company id must match the supplied id");
        }

        Company storedCompany = existingCompany.get();
        storedCompany.setName(company.getName());
        storedCompany.setAddress(company.getAddress());
        storedCompany.setContact(company.getContact());
        return companyRepository.save(storedCompany);
    }

    public Company update(Company company) {
        return updateCompany(company);
    }

    /**
     * Deletes a company by its identifier.
     *
     * @param id the company identifier
     */
    public void deleteCompany(Long id) {
        validateId(id);
        companyRepository.deleteById(id);
    }

    public void deleteById(Long id) {
        deleteCompany(id);
    }

    private void validateCompany(Company company) {
        if (company == null) {
            throw new IllegalArgumentException("company must not be null");
        }
        company.setName(company.getName());
        company.setAddress(company.getAddress());
        company.setContact(company.getContact());
        if (company.getId() != null) {
            company.setId(company.getId());
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
    }
}
