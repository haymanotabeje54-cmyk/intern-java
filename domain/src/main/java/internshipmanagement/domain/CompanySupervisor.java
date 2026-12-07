package internshipmanagement.domain;

/**
 * Represents a company supervisor responsible for assigned students.
 */
public class CompanySupervisor {
    private Long id;
    private Long userId;
    private Long companyId;

    /**
     * Creates a company supervisor with no field values.
     */
    public CompanySupervisor() {
    }

    /**
     * Creates a company supervisor with the specified identifiers.
     *
     * @param id the supervisor identifier, or {@code null} if not assigned
     * @param userId the associated user identifier, or {@code null} if not assigned
     * @param companyId the associated company identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if any supplied identifier is negative
     */
    public CompanySupervisor(Long id, Long userId, Long companyId) {
        setId(id);
        setUserId(userId);
        setCompanyId(companyId);
    }

    /**
     * Returns the supervisor identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the supervisor identifier.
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
     * Returns the associated user identifier.
     *
     * @return the user identifier, or {@code null} if not assigned
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the associated user identifier.
     *
     * @param userId the user identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setUserId(Long userId) {
        if (userId != null && userId < 0) {
            throw new IllegalArgumentException("userId must not be negative");
        }
        this.userId = userId;
    }

    /**
     * Returns the associated company identifier.
     *
     * @return the company identifier, or {@code null} if not assigned
     */
    public Long getCompanyId() {
        return companyId;
    }

    /**
     * Sets the associated company identifier.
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
     * Returns a string representation of this company supervisor.
     *
     * @return the supervisor, user, and company identifiers
     */
    @Override
    public String toString() {
        return "CompanySupervisor{" +
                "id=" + id +
                ", userId=" + userId +
                ", companyId=" + companyId +
                '}';
    }
}
