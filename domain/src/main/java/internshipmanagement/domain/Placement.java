package internshipmanagement.domain;

import java.time.LocalDate;

/**
 * Represents the department's assignment of a student to a company for an internship.
 */
public class Placement {
    private Long id;
    private Long studentId;
    private Long companyId;
    private LocalDate assignmentDate;

    /**
     * Creates a placement with no field values.
     */
    public Placement() {
    }

    /**
     * Creates a placement with the supplied field values.
     *
     * @param id the placement identifier, or {@code null} if not assigned
     * @param studentId the student identifier, or {@code null} if not assigned
     * @param companyId the company identifier, or {@code null} if not assigned
     * @param assignmentDate the assignment date, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied identifier is negative
     */
    public Placement(Long id, Long studentId, Long companyId, LocalDate assignmentDate) {
        setId(id);
        setStudentId(studentId);
        setCompanyId(companyId);
        setAssignmentDate(assignmentDate);
    }

    /**
     * Returns the placement identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the placement identifier.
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
     * Returns the student identifier.
     *
     * @return the student identifier, or {@code null} if not assigned
     */
    public Long getStudentId() {
        return studentId;
    }

    /**
     * Sets the student identifier.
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
     * Returns the company identifier.
     *
     * @return the company identifier, or {@code null} if not assigned
     */
    public Long getCompanyId() {
        return companyId;
    }

    /**
     * Sets the company identifier.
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
     * Returns the assignment date.
     *
     * @return the assignment date, or {@code null} if not provided
     */
    public LocalDate getAssignmentDate() {
        return assignmentDate;
    }

    /**
     * Sets the assignment date.
     *
     * @param assignmentDate the assignment date, or {@code null} if not provided
     */
    public void setAssignmentDate(LocalDate assignmentDate) {
        this.assignmentDate = assignmentDate;
    }

    /**
     * Returns a string representation of this placement.
     *
     * @return the placement ID, student ID, company ID, and assignment date
     */
    @Override
    public String toString() {
        return "Placement{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", companyId=" + companyId +
                ", assignmentDate=" + assignmentDate +
                '}';
    }
}
