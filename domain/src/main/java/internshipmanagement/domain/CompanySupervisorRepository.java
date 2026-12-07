package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link CompanySupervisor} records.
 */
public interface CompanySupervisorRepository {

    /**
     * Saves a new company supervisor or updates an existing one.
     *
     * @param supervisor the company supervisor to save
     * @return the saved company supervisor
     */
    CompanySupervisor save(CompanySupervisor supervisor);

    /**
     * Finds a company supervisor by its identifier.
     *
     * @param id the supervisor identifier
     * @return an optional containing the supervisor if found
     */
    Optional<CompanySupervisor> findById(Long id);

    /**
     * Retrieves all company supervisors.
     *
     * @return all company supervisors
     */
    List<CompanySupervisor> findAll();

    /**
     * Finds a company supervisor by its associated user identifier.
     *
     * @param userId the associated user identifier
     * @return an optional containing the supervisor if found
     */
    Optional<CompanySupervisor> findByUserId(Long userId);

    /**
     * Retrieves company supervisors associated with a company.
     *
     * @param companyId the company identifier
     * @return the supervisors associated with the company
     */
    List<CompanySupervisor> findByCompanyId(Long companyId);

    /**
     * Deletes a company supervisor by its identifier.
     *
     * @param id the supervisor identifier
     */
    void deleteById(Long id);
}
