package internshipmanagement.domain;

/**
 * Represents a department responsible for student placement assignments and results.
 */
public class Department {
    private Long id;
    private String name;

    /**
     * Creates a department with no field values.
     */
    public Department() {
    }

    /**
     * Creates a department with the specified identifier and name.
     *
     * @param id the department identifier, or {@code null} if not yet assigned
     * @param name the non-blank department name
     * @throws IllegalArgumentException if the identifier is negative or the name is null or blank
     */
    public Department(Long id, String name) {
        setId(id);
        setName(name);
    }

    /**
     * Returns the department identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the department identifier.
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
     * Returns the department name.
     *
     * @return the department name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the department name.
     *
     * @param name a non-null, non-blank department name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
        this.name = name;
    }

    /**
     * Returns a string representation of this department.
     *
     * @return the department identifier and name
     */
    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
