package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides company-supervisor-related application operations.
 */
public class CompanySupervisorService {
    private final CompanySupervisorRepository companySupervisorRepository;

    /**
     * Creates a company supervisor service using the supplied repository.
     *
     * @param companySupervisorRepository the company supervisor repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public CompanySupervisorService(CompanySupervisorRepository companySupervisorRepository) {
        if (companySupervisorRepository == null) {
            throw new IllegalArgumentException("companySupervisorRepository must not be null");
        }
        this.companySupervisorRepository = companySupervisorRepository;
    }

    /**
     * Saves a company supervisor.
     *
     * @param supervisor the company supervisor to save
     * @return the saved company supervisor
     */
    public CompanySupervisor saveSupervisor(CompanySupervisor supervisor) {
        validateSupervisor(supervisor);
        return companySupervisorRepository.save(supervisor);
    }

    /**
     * Finds a company supervisor by its identifier.
     *
     * @param id the supervisor identifier
     * @return the matching supervisor, if found
     */
    public Optional<CompanySupervisor> findById(Long id) {
        validateId(id);
        return companySupervisorRepository.findById(id);
    }

    /**
     * Retrieves all company supervisors.
     *
     * @return all company supervisors
     */
    public List<CompanySupervisor> findAll() {
        return companySupervisorRepository.findAll();
    }

    /**
     * Finds a company supervisor by its associated user identifier.
     *
     * @param userId the associated user identifier
     * @return the matching supervisor, if found
     */
    public Optional<CompanySupervisor> findByUserId(Long userId) {
        validateOptionalId(userId, "userId");
        return companySupervisorRepository.findByUserId(userId);
    }

    /**
     * Retrieves supervisors associated with a company.
     *
     * @param companyId the company identifier
     * @return the matching supervisors
     */
    public List<CompanySupervisor> findByCompanyId(Long companyId) {
        validateOptionalId(companyId, "companyId");
        return companySupervisorRepository.findByCompanyId(companyId);
    }

    /**
     * Deletes a company supervisor by its identifier.
     *
     * @param id the supervisor identifier
     */
    public void deleteById(Long id) {
        validateId(id);
        companySupervisorRepository.deleteById(id);
    }

    private void validateSupervisor(CompanySupervisor supervisor) {
        if (supervisor == null) {
            throw new IllegalArgumentException("supervisor must not be null");
        }
        if (supervisor.getId() != null) {
            supervisor.setId(supervisor.getId());
        }
        if (supervisor.getUserId() != null) {
            supervisor.setUserId(supervisor.getUserId());
        }
        if (supervisor.getCompanyId() != null) {
            supervisor.setCompanyId(supervisor.getCompanyId());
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

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }
}
