package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link PaymentRepositoryJDBC} against MySQL.
 */
public class PaymentRepositoryJDBCTest {

    public static void main(String[] args) {
        DepartmentRepositoryJDBC departmentRepository =
                new DepartmentRepositoryJDBC();
        StudentRepositoryJDBC studentRepository =
                new StudentRepositoryJDBC();
        PaymentRepositoryJDBC paymentRepository =
                new PaymentRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        Department department = new Department(
                null, "JDBC-PAYMENT-DEPT-" + uniqueSuffix);
        Long departmentId = null;
        Long studentId = null;
        List<Long> paymentIds = new ArrayList<>();

        try {
            departmentId = departmentRepository.save(department).getId();
            require(departmentId != null,
                    "Department ID was not generated.");
            System.out.println("1. Save temporary department: SUCCESS");

            String studentNumber = "PAYTEST"
                    + System.currentTimeMillis()
                    + uniqueSuffix.substring(0, 8);
            Student student = new Student(
                    null,
                    null,
                    studentNumber,
                    departmentId,
                    null,
                    "ACTIVE");
            studentId = studentRepository.save(student).getId();
            require(studentId != null, "Student ID was not generated.");
            System.out.println("2. Save temporary student: SUCCESS");
            System.out.println("3. Initialize payment repository: SUCCESS");

            String initialReference = "PAY-" + uniqueSuffix;
            Payment firstPayment = new Payment(
                    null,
                    studentId,
                    new BigDecimal("125.50"),
                    LocalDate.of(2026, 12, 1),
                    "TEST_PENDING",
                    initialReference);
            paymentRepository.save(firstPayment);
            Long firstPaymentId = firstPayment.getId();
            require(firstPaymentId != null,
                    "Payment ID was not generated.");
            paymentIds.add(firstPaymentId);
            System.out.println("4. Save payment with generated ID: SUCCESS");

            Payment foundById = paymentRepository.findById(firstPaymentId)
                    .orElseThrow(() ->
                            new AssertionError("Payment not found by ID."));
            requirePaymentsEqual(firstPayment, foundById);
            System.out.println("5. Find payment by ID and verify every field: SUCCESS");

            require(containsId(
                            paymentRepository.findAll(), firstPaymentId),
                    "Payment was not included in findAll().");
            System.out.println("6. Find all payments: SUCCESS");

            require(containsId(
                            paymentRepository.findByStudentId(studentId),
                            firstPaymentId),
                    "Payment was not found by student ID.");
            System.out.println("7. Find payments by student ID: SUCCESS");

            require(containsId(
                            paymentRepository.findByStatus("TEST_PENDING"),
                            firstPaymentId),
                    "Payment was not found by status.");
            System.out.println("8. Find payments by status: SUCCESS");

            Payment foundByReference = paymentRepository
                    .findByReference(initialReference)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Payment not found by reference."));
            requirePaymentsEqual(firstPayment, foundByReference);
            System.out.println("9. Find payment by reference: SUCCESS");

            Payment secondPayment = new Payment(
                    null,
                    studentId,
                    new BigDecimal("89.25"),
                    LocalDate.of(2026, 12, 2),
                    "TEST_PENDING",
                    "PAY-SECOND-" + uniqueSuffix);
            paymentRepository.save(secondPayment);
            Long secondPaymentId = secondPayment.getId();
            require(secondPaymentId != null,
                    "Second payment ID was not generated.");
            paymentIds.add(secondPaymentId);
            List<Payment> paymentsForStudent =
                    paymentRepository.findByStudentId(studentId);
            require(containsId(paymentsForStudent, firstPaymentId)
                            && containsId(
                                    paymentsForStudent, secondPaymentId),
                    "Multiple payments for the student were not retained.");
            System.out.println("10. Save multiple payments for one student: SUCCESS");

            String updatedReference = "PAY-UPDATED-" + uniqueSuffix;
            firstPayment.setAmount(new BigDecimal("150.75"));
            firstPayment.setDate(LocalDate.of(2026, 12, 3));
            firstPayment.setStatus("TEST_UPDATED");
            firstPayment.setReference(updatedReference);
            paymentRepository.save(firstPayment);

            Payment updatedPayment = paymentRepository
                    .findById(firstPaymentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated payment was not found by ID."));
            requirePaymentsEqual(firstPayment, updatedPayment);
            require(containsId(
                            paymentRepository.findByStatus("TEST_UPDATED"),
                            firstPaymentId),
                    "Updated payment was not found by its new status.");
            require(paymentRepository.findByReference(updatedReference)
                            .map(payment ->
                                    firstPaymentId.equals(payment.getId()))
                            .orElse(false),
                    "Updated payment was not found by its new reference.");
            System.out.println("11. Update amount, date, status, and reference: SUCCESS");

            Payment firstNullReferencePayment = new Payment(
                    null,
                    studentId,
                    new BigDecimal("5.00"),
                    LocalDate.of(2026, 12, 4),
                    "TEST_NULL_REF",
                    null);
            paymentRepository.save(firstNullReferencePayment);
            Long firstNullReferencePaymentId =
                    firstNullReferencePayment.getId();
            require(firstNullReferencePaymentId != null,
                    "First payment with a null reference was not saved.");
            paymentIds.add(firstNullReferencePaymentId);

            Payment secondNullReferencePayment = new Payment(
                    null,
                    null,
                    new BigDecimal("6.00"),
                    LocalDate.of(2026, 12, 5),
                    "TEST_NULL_REF",
                    null);
            paymentRepository.save(secondNullReferencePayment);
            Long secondNullReferencePaymentId =
                    secondNullReferencePayment.getId();
            require(secondNullReferencePaymentId != null,
                    "Second payment with a null reference was not saved.");
            paymentIds.add(secondNullReferencePaymentId);

            Payment foundWithoutStudent = paymentRepository
                    .findById(secondNullReferencePaymentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Payment with null student ID was not found."));
            requirePaymentsEqual(secondNullReferencePayment, foundWithoutStudent);
            System.out.println("12. Save and retrieve payment with null student ID: SUCCESS");

            Payment foundFirstNullReference = paymentRepository
                    .findById(firstNullReferencePaymentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "First null-reference payment was not found."));
            Payment foundSecondNullReference = paymentRepository
                    .findById(secondNullReferencePaymentId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Second null-reference payment was not found."));
            require(foundFirstNullReference.getReference() == null
                            && foundSecondNullReference.getReference() == null,
                    "Multiple null references were not retained.");
            System.out.println("13. Save multiple payments with null references: SUCCESS");

            Payment duplicateReferencePayment = new Payment(
                    null,
                    studentId,
                    new BigDecimal("10.00"),
                    LocalDate.of(2026, 12, 6),
                    "TEST_DUPLICATE",
                    updatedReference);
            boolean duplicateReferenceRejected = false;
            try {
                paymentRepository.save(duplicateReferencePayment);
            } catch (IllegalArgumentException expected) {
                duplicateReferenceRejected = true;
            }
            require(duplicateReferenceRejected,
                    "Duplicate non-null payment reference was not rejected.");
            require(duplicateReferencePayment.getId() == null,
                    "Rejected duplicate payment unexpectedly received an ID.");
            System.out.println("14. Reject duplicate non-null reference: SUCCESS");

            require(paymentRepository.findByStudentId(null).isEmpty(),
                    "findByStudentId(null) should return an empty list.");
            require(paymentRepository.findByReference(null).isEmpty(),
                    "findByReference(null) should return an empty optional.");
            System.out.println("15. Search using null values: SUCCESS");

            for (Long paymentId : paymentIds) {
                paymentRepository.deleteById(paymentId);
                require(paymentRepository.findById(paymentId).isEmpty(),
                        "Payment still exists after deletion.");
            }
            require(paymentRepository.findByStudentId(studentId).isEmpty(),
                    "Temporary student still has payments after deletion.");
            paymentIds.clear();
            System.out.println("16. Delete test payments and verify deletion: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            for (Long paymentId : paymentIds) {
                cleanupFailure = runCleanup(
                        () -> paymentRepository.deleteById(paymentId),
                        cleanupFailure);
            }
            if (studentId != null) {
                Long cleanupStudentId = studentId;
                cleanupFailure = runCleanup(
                        () -> studentRepository.deleteById(cleanupStudentId),
                        cleanupFailure);
            }
            if (departmentId != null) {
                Long cleanupDepartmentId = departmentId;
                cleanupFailure = runCleanup(
                        () -> departmentRepository.deleteById(
                                cleanupDepartmentId),
                        cleanupFailure);
            }
            if (cleanupFailure != null) {
                throw cleanupFailure;
            }
        }

        System.out.println("ALL PAYMENT JDBC CHECKS PASSED!");
    }

    private static boolean containsId(List<Payment> payments, Long id) {
        return payments.stream().anyMatch(payment -> id.equals(payment.getId()));
    }

    private static void requirePaymentsEqual(
            Payment expected,
            Payment actual) {
        boolean amountsMatch = expected.getAmount() == null
                ? actual.getAmount() == null
                : actual.getAmount() != null
                        && expected.getAmount().compareTo(
                                actual.getAmount()) == 0;
        require(expected.getId().equals(actual.getId())
                        && java.util.Objects.equals(
                                expected.getStudentId(),
                                actual.getStudentId())
                        && amountsMatch
                        && java.util.Objects.equals(
                                expected.getDate(), actual.getDate())
                        && java.util.Objects.equals(
                                expected.getStatus(), actual.getStatus())
                        && java.util.Objects.equals(
                                expected.getReference(), actual.getReference()),
                "Payment fields did not match.");
    }

    private static RuntimeException runCleanup(
            Runnable cleanup,
            RuntimeException failure) {
        try {
            cleanup.run();
        } catch (RuntimeException cleanupError) {
            if (failure == null) {
                return cleanupError;
            }
            failure.addSuppressed(cleanupError);
        }
        return failure;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
