package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Company} records.
 */
public interface CompanyRepository {

    /**
     * Saves a new company or updates an existing company.
     *
     * @param company the company to save
     * @return the saved company
     */
    Company save(Company company);

    /**
     * Finds a company by its identifier.
     *
     * @param id the company identifier
     * @return an optional containing the company if found
     */
    Optional<Company> findById(Long id);

    /**
     * Retrieves all companies.
     *
     * @return all companies
     */
    List<Company> findAll();

    /**
     * Finds a company by its name.
     *
     * @param name the company name to search for
     * @return an optional containing the company if found
     */
    Optional<Company> findByName(String name);

    /**
     * Checks whether a company with the given name exists.
     *
     * @param name the company name to check
     * @return {@code true} if a company with the name exists
     */
    boolean existsByName(String name);

    /**
     * Deletes a company by its identifier.
     *
     * @param id the company identifier
     */
    void deleteById(Long id);
}
