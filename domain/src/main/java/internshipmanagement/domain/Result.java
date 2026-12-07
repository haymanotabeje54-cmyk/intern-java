package internshipmanagement.domain;

import java.time.LocalDate;

/**
 * Represents result details submitted for a student and shared with the relevant department.
 */
public class Result {
    private Long id;
    private Long studentId;
    private String resultDetails;
    private LocalDate submissionDate;

    /**
     * Creates a result with no field values.
     */
    public Result() {
    }

    /**
     * Creates a result with the supplied field values.
     *
     * @param id the result identifier, or {@code null} if not assigned
     * @param studentId the student identifier, or {@code null} if not assigned
     * @param resultDetails the result details, or {@code null} if not provided
     * @param submissionDate the submission date, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied identifier is negative or result details are blank
     */
    public Result(Long id, Long studentId, String resultDetails, LocalDate submissionDate) {
        setId(id);
        setStudentId(studentId);
        setResultDetails(resultDetails);
        setSubmissionDate(submissionDate);
    }

    /**
     * Returns the result identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the result identifier.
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
     * Returns the result details.
     *
     * @return the result details, or {@code null} if not provided
     */
    public String getResultDetails() {
        return resultDetails;
    }

    /**
     * Sets the result details.
     *
     * @param resultDetails the result details, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied details are blank
     */
    public void setResultDetails(String resultDetails) {
        if (resultDetails != null && resultDetails.isBlank()) {
            throw new IllegalArgumentException("resultDetails must not be blank when provided");
        }
        this.resultDetails = resultDetails;
    }

    /**
     * Returns the submission date.
     *
     * @return the submission date, or {@code null} if not provided
     */
    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    /**
     * Sets the submission date.
     *
     * @param submissionDate the submission date, or {@code null} if not provided
     */
    public void setSubmissionDate(LocalDate submissionDate) {
        this.submissionDate = submissionDate;
    }

    /**
     * Returns a string representation of this result.
     *
     * @return the result ID, student ID, result details, and submission date
     */
    @Override
    public String toString() {
        return "Result{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", resultDetails='" + resultDetails + '\'' +
                ", submissionDate=" + submissionDate +
                '}';
    }
}
