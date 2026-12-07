package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Payment} records.
 */
public interface PaymentRepository {

    /**
     * Saves a new payment or updates an existing payment.
     *
     * @param payment the payment to save
     * @return the saved payment
     */
    Payment save(Payment payment);

    /**
     * Finds a payment by its identifier.
     *
     * @param id the payment identifier
     * @return an optional containing the payment if found
     */
    Optional<Payment> findById(Long id);

    /**
     * Retrieves all payments.
     *
     * @return all payments
     */
    List<Payment> findAll();

    /**
     * Retrieves payments associated with a student.
     *
     * @param studentId the student identifier
     * @return the payments associated with the student
     */
    List<Payment> findByStudentId(Long studentId);

    /**
     * Retrieves payments with the specified status.
     *
     * @param status the payment status
     * @return the payments with the status
     */
    List<Payment> findByStatus(String status);

    /**
     * Finds a payment by its reference.
     *
     * @param reference the payment reference
     * @return an optional containing the payment if found
     */
    Optional<Payment> findByReference(String reference);

    /**
     * Deletes a payment by its identifier.
     *
     * @param id the payment identifier
     */
    void deleteById(Long id);
}
