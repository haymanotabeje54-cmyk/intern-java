package internshipmanagement.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a student's payment transaction and its processing status.
 */
public class Payment {
    private Long id;
    private Long studentId;
    private BigDecimal amount;
    private LocalDate date;
    private String status;
    private String reference;

    /**
     * Creates a payment with no field values.
     */
    public Payment() {
    }

    /**
     * Creates a payment with the supplied field values.
     *
     * @param id the payment identifier, or {@code null} if not assigned
     * @param studentId the student identifier, or {@code null} if not assigned
     * @param amount the payment amount, or {@code null} if not provided
     * @param date the payment date, or {@code null} if not provided
     * @param status the payment status, or {@code null} if not provided
     * @param reference the payment reference, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied ID or amount is negative, or a supplied string is blank
     */
    public Payment(Long id, Long studentId, BigDecimal amount, LocalDate date, String status, String reference) {
        setId(id);
        setStudentId(studentId);
        setAmount(amount);
        setDate(date);
        setStatus(status);
        setReference(reference);
    }

    /**
     * Returns the payment identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the payment identifier.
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
     * Returns the payment amount.
     *
     * @return the amount, or {@code null} if not provided
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount.
     *
     * @param amount the amount, or {@code null} if not provided
     * @throws IllegalArgumentException if the amount is negative
     */
    public void setAmount(BigDecimal amount) {
        if (amount != null && amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative");
        }
        this.amount = amount;
    }

    /**
     * Returns the payment date.
     *
     * @return the date, or {@code null} if not provided
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Sets the payment date.
     *
     * @param date the date, or {@code null} if not provided
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * Returns the payment status.
     *
     * @return the status, or {@code null} if not provided
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the payment status.
     *
     * @param status the status, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied status is blank
     */
    public void setStatus(String status) {
        if (status != null && status.isBlank()) {
            throw new IllegalArgumentException("status must not be blank when provided");
        }
        this.status = status;
    }

    /**
     * Returns the payment reference.
     *
     * @return the reference, or {@code null} if not provided
     */
    public String getReference() {
        return reference;
    }

    /**
     * Sets the payment reference.
     *
     * @param reference the reference, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied reference is blank
     */
    public void setReference(String reference) {
        if (reference != null && reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank when provided");
        }
        this.reference = reference;
    }

    /**
     * Returns a string representation of this payment.
     *
     * @return the payment ID, student ID, amount, date, status, and reference
     */
    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", amount=" + amount +
                ", date=" + date +
                ", status='" + status + '\'' +
                ", reference='" + reference + '\'' +
                '}';
    }
}
