package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Application} records.
 */
public interface ApplicationRepository {

    /**
     * Saves a new application or updates an existing application.
     *
     * @param application the application to save
     * @return the saved application
     */
    Application save(Application application);

    /**
     * Finds an application by its identifier.
     *
     * @param id the application identifier
     * @return an optional containing the application if found
     */
    Optional<Application> findById(Long id);

    /**
     * Retrieves all applications.
     *
     * @return all applications
     */
    List<Application> findAll();

    /**
     * Retrieves applications submitted by a student.
     *
     * @param studentId the student identifier
     * @return the applications associated with the student
     */
    List<Application> findByStudentId(Long studentId);

    /**
     * Retrieves applications for a company.
     *
     * @param companyId the company identifier
     * @return the applications associated with the company
     */
    List<Application> findByCompanyId(Long companyId);

    /**
     * Retrieves applications with the specified status.
     *
     * @param status the application status
     * @return the applications with the status
     */
    List<Application> findByStatus(String status);

    /**
     * Deletes an application by its identifier.
     *
     * @param id the application identifier
     */
    void deleteById(Long id);
}
