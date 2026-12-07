package internshipmanagement.domain;

import java.time.LocalDate;

/**
 * Represents a student's application to a company.
 */
public class Application {
    private Long id;
    private Long studentId;
    private Long companyId;
    private String status;
    private LocalDate applicationDate;

    /**
     * Creates an application with no field values.
     */
    public Application() {
    }

    /**
     * Creates an application with the specified details.
     *
     * @param id the application identifier, or {@code null} if not assigned
     * @param studentId the associated student identifier, or {@code null} if not assigned
     * @param companyId the selected company identifier, or {@code null} if not assigned
     * @param status the non-blank application status
     * @param applicationDate the application submission date
     * @throws IllegalArgumentException if an identifier is negative, status is blank, or date is null
     */
    public Application(Long id, Long studentId, Long companyId, String status, LocalDate applicationDate) {
        setId(id);
        setStudentId(studentId);
        setCompanyId(companyId);
        setStatus(status);
        setApplicationDate(applicationDate);
    }

    /**
     * Returns the application identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the application identifier.
     *
     * @param id the identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setId(Long id) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
        this.id = id;
    }

    /**
     * Returns the associated student identifier.
     *
     * @return the student identifier, or {@code null} if not assigned
     */
    public Long getStudentId() {
        return studentId;
    }

    /**
     * Sets the associated student identifier.
     *
     * @param studentId the student identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setStudentId(Long studentId) {
        if (studentId != null && studentId < 0) {
            throw new IllegalArgumentException("studentId must not be negative");
        }
        this.studentId = studentId;
    }

    /**
     * Returns the selected company identifier.
     *
     * @return the company identifier, or {@code null} if not assigned
     */
    public Long getCompanyId() {
        return companyId;
    }

    /**
     * Sets the selected company identifier.
     *
     * @param companyId the company identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setCompanyId(Long companyId) {
        if (companyId != null && companyId < 0) {
            throw new IllegalArgumentException("companyId must not be negative");
        }
        this.companyId = companyId;
    }

    /**
     * Returns the application status.
     *
     * @return the application status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the application status.
     *
     * @param status a non-null, non-blank application status
     * @throws IllegalArgumentException if the status is null or blank
     */
    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status must not be null or blank");
        }
        this.status = status;
    }

    /**
     * Returns the date the application was submitted.
     *
     * @return the application date
     */
    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    /**
     * Sets the date the application was submitted.
     *
     * @param applicationDate the non-null application date
     * @throws IllegalArgumentException if the date is null
     */
    public void setApplicationDate(LocalDate applicationDate) {
        if (applicationDate == null) {
            throw new IllegalArgumentException("applicationDate must not be null");
        }
        this.applicationDate = applicationDate;
    }

    /**
     * Returns a string representation of this application.
     *
     * @return all application field values
     */
    @Override
    public String toString() {
        return "Application{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", companyId=" + companyId +
                ", status='" + status + '\'' +
                ", applicationDate=" + applicationDate +
                '}';
    }
}
