package internshipmanagement.domain;

/**
 * Represents a mentor who guides students and reviews their work plans.
 */
public class Mentor {
    private Long id;
    private Long userId;

    /**
     * Creates a mentor with no field values.
     */
    public Mentor() {
    }

    /**
     * Creates a mentor with the specified identifiers.
     *
     * @param id the mentor identifier, or {@code null} if not assigned
     * @param userId the associated user identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if either supplied identifier is negative
     */
    public Mentor(Long id, Long userId) {
        setId(id);
        setUserId(userId);
    }

    /**
     * Returns the mentor identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the mentor identifier.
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
     * Returns a string representation of this mentor.
     *
     * @return the mentor and associated user identifiers
     */
    @Override
    public String toString() {
        return "Mentor{" +
                "id=" + id +
                ", userId=" + userId +
                '}';
    }
}
