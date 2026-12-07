package internshipmanagement.domain;

/**
 * Represents a system user and their assigned role.
 */
public class User {
    private Long id;
    private String name;
    private String email;
    private String passwordHash;
    private String role;

    /**
     * Creates a user with no field values.
     */
    public User() {
    }

    /**
     * Creates a user with the supplied field values.
     *
     * @param id the user identifier, or {@code null} if not assigned
     * @param name the user's name, or {@code null} if not provided
     * @param email the user's email address, or {@code null} if not provided
     * @param passwordHash the password hash, or {@code null} if not provided
     * @param role the user's role, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied value is invalid
     */
    public User(Long id, String name, String email, String passwordHash, String role) {
        setId(id);
        setName(name);
        setEmail(email);
        setPasswordHash(passwordHash);
        setRole(role);
    }

    /**
     * Returns the user identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user identifier.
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
     * Returns the user's name.
     *
     * @return the name, or {@code null} if not provided
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's name.
     *
     * @param name the name, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied name is blank
     */
    public void setName(String name) {
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank when provided");
        }
        this.name = name;
    }

    /**
     * Returns the user's email address.
     *
     * @return the email address, or {@code null} if not provided
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address.
     *
     * @param email the email address, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied email is blank or malformed
     */
    public void setEmail(String email) {
        if (email != null) {
            if (email.isBlank()) {
                throw new IllegalArgumentException("email must not be blank when provided");
            }
            if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
                throw new IllegalArgumentException("email must have a valid format");
            }
        }
        this.email = email;
    }

    /**
     * Returns the user's password hash.
     *
     * @return the password hash, or {@code null} if not provided
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the user's password hash.
     *
     * @param passwordHash the password hash, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied hash is blank
     */
    public void setPasswordHash(String passwordHash) {
        if (passwordHash != null && passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash must not be blank when provided");
        }
        this.passwordHash = passwordHash;
    }

    /**
     * Returns the user's role.
     *
     * @return the role, or {@code null} if not provided
     */
    public String getRole() {
        return role;
    }

    /**
     * Sets the user's role.
     *
     * @param role the role, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied role is blank
     */
    public void setRole(String role) {
        if (role != null && role.isBlank()) {
            throw new IllegalArgumentException("role must not be blank when provided");
        }
        this.role = role;
    }

    /**
     * Returns a string representation of this user without the password hash.
     *
     * @return the user ID, name, email, and role
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
