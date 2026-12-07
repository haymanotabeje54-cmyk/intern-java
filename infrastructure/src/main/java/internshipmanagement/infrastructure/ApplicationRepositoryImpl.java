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
 * In-memory implementation of {@link ApplicationRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class ApplicationRepositoryImpl implements ApplicationRepository {
    private final Map<Long, Application> applications = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new application or updates an existing application.
     *
     * @param application the application to save
     * @return the saved application
     * @throws IllegalArgumentException if application is {@code null}
     * @throws IllegalStateException if no application identifiers remain
     */
    @Override
    public synchronized Application save(Application application) {
        if (application == null) {
            throw new IllegalArgumentException("application must not be null");
        }

        Long id = application.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No application identifiers remain");
            }
            while (applications.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No application identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            application.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        applications.put(id, application);
        return application;
    }

    /**
     * Finds an application by its identifier.
     *
     * @param id the application identifier
     * @return an optional containing the application if found
     */
    @Override
    public synchronized Optional<Application> findById(Long id) {
        return Optional.ofNullable(applications.get(id));
    }

    /**
     * Retrieves all applications in insertion order.
     *
     * @return a snapshot list of all applications
     */
    @Override
    public synchronized List<Application> findAll() {
        return new ArrayList<>(applications.values());
    }

    /**
     * Retrieves applications submitted by a student.
     *
     * @param studentId the student identifier
     * @return a list of matching applications in insertion order
     */
    @Override
    public synchronized List<Application> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }
        List<Application> matchingApplications = new ArrayList<>();
        for (Application application : applications.values()) {
            if (studentId.equals(application.getStudentId())) {
                matchingApplications.add(application);
            }
        }
        return matchingApplications;
    }

    /**
     * Retrieves applications for a company.
     *
     * @param companyId the company identifier
     * @return a list of matching applications in insertion order
     */
    @Override
    public synchronized List<Application> findByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }
        List<Application> matchingApplications = new ArrayList<>();
        for (Application application : applications.values()) {
            if (companyId.equals(application.getCompanyId())) {
                matchingApplications.add(application);
            }
        }
        return matchingApplications;
    }

    /**
     * Retrieves applications with the specified status.
     *
     * @param status the application status
     * @return a list of matching applications in insertion order
     */
    @Override
    public synchronized List<Application> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }
        List<Application> matchingApplications = new ArrayList<>();
        for (Application application : applications.values()) {
            if (status.equals(application.getStatus())) {
                matchingApplications.add(application);
            }
        }
        return matchingApplications;
    }

    /**
     * Deletes an application by its identifier. Does nothing if no matching
     * application exists.
     *
     * @param id the application identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        applications.remove(id);
    }
}
