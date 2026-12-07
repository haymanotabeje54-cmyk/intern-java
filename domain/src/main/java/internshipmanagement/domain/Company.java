package internshipmanagement.domain;

/**
 * Represents a company that can receive student placements.
 */
public class Company {
    private Long id;
    private String name;
    private String address;
    private String contact;

    /**
     * Creates a company with no field values.
     */
    public Company() {
    }

    /**
     * Creates a company with the specified details.
     *
     * @param id the company identifier, or {@code null} if not yet assigned
     * @param name the non-blank company name
     * @param address the non-blank company address
     * @param contact the non-blank company contact information
     * @throws IllegalArgumentException if the identifier is negative or a required string is null or blank
     */
    public Company(Long id, String name, String address, String contact) {
        setId(id);
        setName(name);
        setAddress(address);
        setContact(contact);
    }

    /**
     * Returns the company identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the company identifier.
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
     * Returns the company name.
     *
     * @return the company name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the company name.
     *
     * @param name a non-null, non-blank company name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
        this.name = name;
    }

    /**
     * Returns the company address.
     *
     * @return the company address
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets the company address.
     *
     * @param address a non-null, non-blank company address
     * @throws IllegalArgumentException if the address is null or blank
     */
    public void setAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("address must not be null or blank");
        }
        this.address = address;
    }

    /**
     * Returns the company contact information.
     *
     * @return the contact information
     */
    public String getContact() {
        return contact;
    }

    /**
     * Sets the company contact information.
     *
     * @param contact non-null, non-blank contact information
     * @throws IllegalArgumentException if the contact is null or blank
     */
    public void setContact(String contact) {
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("contact must not be null or blank");
        }
        this.contact = contact;
    }

    /**
     * Returns a string representation of this company.
     *
     * @return the company identifier, name, address, and contact information
     */
    @Override
    public String toString() {
        return "Company{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", contact='" + contact + '\'' +
                '}';
    }
}
