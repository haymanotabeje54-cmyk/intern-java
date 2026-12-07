package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link PaymentRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class PaymentRepositoryImpl implements PaymentRepository {
    private final Map<Long, Payment> payments = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new payment or updates an existing payment.
     *
     * @param payment the payment to save
     * @return the saved payment
     * @throws IllegalArgumentException if payment is {@code null} or its reference is already used
     * @throws IllegalStateException if no payment identifiers remain
     */
    @Override
    public synchronized Payment save(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("payment must not be null");
        }

        Long id = payment.getId();
        if (hasDuplicateReference(payment.getReference(), id)) {
            throw new IllegalArgumentException("payment reference already exists");
        }

        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No payment identifiers remain");
            }
            while (payments.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No payment identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            payment.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        payments.put(id, payment);
        return payment;
    }

    /**
     * Finds a payment by its identifier.
     *
     * @param id the payment identifier
     * @return an optional containing the payment if found
     */
    @Override
    public synchronized Optional<Payment> findById(Long id) {
        return Optional.ofNullable(payments.get(id));
    }

    /**
     * Retrieves all payments in insertion order.
     *
     * @return a snapshot list of all payments
     */
    @Override
    public synchronized List<Payment> findAll() {
        return new ArrayList<>(payments.values());
    }

    /**
     * Retrieves payments associated with a student.
     *
     * @param studentId the student identifier
     * @return a list of matching payments in insertion order
     */
    @Override
    public synchronized List<Payment> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }
        List<Payment> matchingPayments = new ArrayList<>();
        for (Payment payment : payments.values()) {
            if (studentId.equals(payment.getStudentId())) {
                matchingPayments.add(payment);
            }
        }
        return matchingPayments;
    }

    /**
     * Retrieves payments with the specified status.
     *
     * @param status the payment status
     * @return a list of matching payments in insertion order
     */
    @Override
    public synchronized List<Payment> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }
        List<Payment> matchingPayments = new ArrayList<>();
        for (Payment payment : payments.values()) {
            if (status.equals(payment.getStatus())) {
                matchingPayments.add(payment);
            }
        }
        return matchingPayments;
    }

    /**
     * Finds a payment by its reference.
     *
     * @param reference the payment reference
     * @return an optional containing the payment if found
     */
    @Override
    public synchronized Optional<Payment> findByReference(String reference) {
        if (reference == null) {
            return Optional.empty();
        }
        return payments.values().stream()
                .filter(payment -> reference.equals(payment.getReference()))
                .findFirst();
    }

    /**
     * Deletes a payment by its identifier. Does nothing if no matching payment
     * exists.
     *
     * @param id the payment identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        payments.remove(id);
    }

    private boolean hasDuplicateReference(String reference, Long paymentId) {
        if (reference == null) {
            return false;
        }
        for (Map.Entry<Long, Payment> entry : payments.entrySet()) {
            if (!entry.getKey().equals(paymentId)
                    && reference.equals(entry.getValue().getReference())) {
                return true;
            }
        }
        return false;
    }
}
