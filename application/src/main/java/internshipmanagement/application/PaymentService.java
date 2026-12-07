package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides payment-related application operations.
 */
public class PaymentService {
    private final PaymentRepository paymentRepository;

    /**
     * Creates a payment service using the supplied repository.
     *
     * @param paymentRepository the payment repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public PaymentService(PaymentRepository paymentRepository) {
        if (paymentRepository == null) {
            throw new IllegalArgumentException("paymentRepository must not be null");
        }
        this.paymentRepository = paymentRepository;
    }

    /**
     * Records a payment.
     *
     * @param payment the payment to save
     * @return the saved payment
     */
    public Payment recordPayment(Payment payment) {
        validatePayment(payment);
        return paymentRepository.save(payment);
    }

    /**
     * Finds a payment by its identifier.
     *
     * @param id the payment identifier
     * @return the matching payment, if found
     */
    public Optional<Payment> findById(Long id) {
        validateId(id);
        return paymentRepository.findById(id);
    }

    /**
     * Retrieves all payments.
     *
     * @return all payments
     */
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    /**
     * Retrieves payments associated with a student.
     *
     * @param studentId the student identifier
     * @return the matching payments
     */
    public List<Payment> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return paymentRepository.findByStudentId(studentId);
    }

    /**
     * Retrieves payments with the specified status.
     *
     * @param status the payment status
     * @return the matching payments
     */
    public List<Payment> findByStatus(String status) {
        validateStatus(status);
        return paymentRepository.findByStatus(status);
    }

    /**
     * Finds a payment by its reference.
     *
     * @param reference the payment reference
     * @return the matching payment, if found
     */
    public Optional<Payment> findByReference(String reference) {
        validateReference(reference);
        return paymentRepository.findByReference(reference);
    }

    /**
     * Updates an existing payment.
     *
     * @param payment the payment to update
     * @return the saved payment
     */
    public Payment updatePayment(Payment payment) {
        validatePayment(payment);
        if (payment.getId() == null) {
            throw new IllegalArgumentException("payment id must not be null");
        }

        Optional<Payment> existingPayment =
                paymentRepository.findById(payment.getId());
        if (existingPayment.isEmpty()) {
            throw new IllegalArgumentException("payment not found");
        }

        Payment storedPayment = existingPayment.get();
        storedPayment.setStudentId(payment.getStudentId());
        storedPayment.setAmount(payment.getAmount());
        storedPayment.setDate(payment.getDate());
        storedPayment.setStatus(payment.getStatus());
        storedPayment.setReference(payment.getReference());
        return paymentRepository.save(storedPayment);
    }

    /**
     * Deletes a payment by its identifier.
     *
     * @param id the payment identifier
     */
    public void deletePayment(Long id) {
        validateId(id);
        paymentRepository.deleteById(id);
    }

    private void validatePayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("payment must not be null");
        }
        if (payment.getId() != null) {
            payment.setId(payment.getId());
        }
        if (payment.getStudentId() != null) {
            payment.setStudentId(payment.getStudentId());
        }
        payment.setAmount(payment.getAmount());
        payment.setDate(payment.getDate());
        payment.setStatus(payment.getStatus());
        payment.setReference(payment.getReference());
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }

    private void validateStatus(String status) {
        if (status != null && status.isBlank()) {
            throw new IllegalArgumentException("status must not be blank when provided");
        }
    }

    private void validateReference(String reference) {
        if (reference != null && reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank when provided");
        }
    }
}
