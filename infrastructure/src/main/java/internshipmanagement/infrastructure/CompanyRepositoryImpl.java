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
 * In-memory implementation of {@link CompanyRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class CompanyRepositoryImpl implements CompanyRepository {
    private final Map<Long, Company> companies = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new company or updates an existing company.
     *
     * @param company the company to save
     * @return the saved company
     * @throws IllegalArgumentException if company is {@code null}
     * @throws IllegalStateException if no company identifiers remain
     */
    @Override
    public synchronized Company save(Company company) {
        if (company == null) {
            throw new IllegalArgumentException("company must not be null");
        }

        Long id = company.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No company identifiers remain");
            }
            while (companies.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No company identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            company.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        companies.put(id, company);
        return company;
    }

    /**
     * Finds a company by its identifier.
     *
     * @param id the company identifier
     * @return an optional containing the company if found
     */
    @Override
    public synchronized Optional<Company> findById(Long id) {
        return Optional.ofNullable(companies.get(id));
    }

    /**
     * Retrieves all companies in insertion order.
     *
     * @return a snapshot list of all companies
     */
    @Override
    public synchronized List<Company> findAll() {
        return new ArrayList<>(companies.values());
    }

    /**
     * Finds a company by its exact name.
     *
     * @param name the company name to search for
     * @return an optional containing the company if found
     */
    @Override
    public synchronized Optional<Company> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return companies.values().stream()
                .filter(company -> name.equals(company.getName()))
                .findFirst();
    }

    /**
     * Checks whether a company with the given exact name exists.
     *
     * @param name the company name to check
     * @return {@code true} if a company with the name exists
     */
    @Override
    public synchronized boolean existsByName(String name) {
        return findByName(name).isPresent();
    }

    /**
     * Deletes a company by its identifier. Does nothing if no matching company
     * exists.
     *
     * @param id the company identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        companies.remove(id);
    }
}
