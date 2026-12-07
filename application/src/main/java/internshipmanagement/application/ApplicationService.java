package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides application-related application operations.
 */
public class ApplicationService {
    private final ApplicationRepository applicationRepository;

    /**
     * Creates an application service using the supplied repository.
     *
     * @param applicationRepository the application repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public ApplicationService(ApplicationRepository applicationRepository) {
        if (applicationRepository == null) {
            throw new IllegalArgumentException("applicationRepository must not be null");
        }
        this.applicationRepository = applicationRepository;
    }

    /**
     * Creates an application.
     *
     * @param application the application to create
     * @return the saved application
     */
    public Application createApplication(Application application) {
        validateApplication(application);
        return applicationRepository.save(application);
    }

    /**
     * Finds an application by its identifier.
     *
     * @param id the application identifier
     * @return the matching application, if found
     */
    public Optional<Application> findById(Long id) {
        validateId(id);
        return applicationRepository.findById(id);
    }

    /**
     * Retrieves all applications.
     *
     * @return all applications
     */
    public List<Application> findAll() {
        return applicationRepository.findAll();
    }

    /**
     * Retrieves applications submitted by a student.
     *
     * @param studentId the student identifier
     * @return the matching applications
     */
    public List<Application> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return applicationRepository.findByStudentId(studentId);
    }

    /**
     * Retrieves applications for a company.
     *
     * @param companyId the company identifier
     * @return the matching applications
     */
    public List<Application> findByCompanyId(Long companyId) {
        validateOptionalId(companyId, "companyId");
        return applicationRepository.findByCompanyId(companyId);
    }

    /**
     * Retrieves applications with the specified status.
     *
     * @param status the application status
     * @return the matching applications
     */
    public List<Application> findByStatus(String status) {
        validateStatus(status);
        return applicationRepository.findByStatus(status);
    }

    /**
     * Updates an existing application.
     *
     * @param application the application to update
     * @return the saved application
     */
    public Application updateApplication(Application application) {
        validateApplication(application);
        if (application.getId() == null) {
            throw new IllegalArgumentException("application id must not be null");
        }

        Optional<Application> existingApplication =
                applicationRepository.findById(application.getId());
        if (existingApplication.isEmpty()) {
            throw new IllegalArgumentException("application not found");
        }

        Application storedApplication = existingApplication.get();
        storedApplication.setStudentId(application.getStudentId());
        storedApplication.setCompanyId(application.getCompanyId());
        storedApplication.setStatus(application.getStatus());
        storedApplication.setApplicationDate(application.getApplicationDate());
        return applicationRepository.save(storedApplication);
    }

    /**
     * Deletes an application by its identifier.
     *
     * @param id the application identifier
     */
    public void deleteApplication(Long id) {
        validateId(id);
        applicationRepository.deleteById(id);
    }

    private void validateApplication(Application application) {
        if (application == null) {
            throw new IllegalArgumentException("application must not be null");
        }
        if (application.getId() != null) {
            application.setId(application.getId());
        }
        if (application.getStudentId() != null) {
            application.setStudentId(application.getStudentId());
        }
        if (application.getCompanyId() != null) {
            application.setCompanyId(application.getCompanyId());
        }
        application.setStatus(application.getStatus());
        application.setApplicationDate(application.getApplicationDate());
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

    private void validateStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status must not be null or blank");
        }
    }
}
