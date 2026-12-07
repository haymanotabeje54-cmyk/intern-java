package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import internshipmanagement.infrastructure.database.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link PaymentRepository}.
 * Stores payment records permanently in MySQL.
 */
public class PaymentRepositoryJDBC implements PaymentRepository {

    @Override
    public Payment save(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("payment must not be null");
        }

        String updateSql = """
                UPDATE payments
                SET student_id = ?, amount = ?, payment_date = ?,
                    status = ?, reference = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO payments
                    (student_id, amount, payment_date, status, reference)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (hasDuplicateReference(
                    connection, payment.getReference(), payment.getId())) {
                throw new IllegalArgumentException(
                        "payment reference already exists");
            }

            if (payment.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setPaymentFields(statement, payment);
                    statement.setLong(6, payment.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, payment.getId())) {
                        return payment;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO payments
                            (id, student_id, amount, payment_date, status,
                             reference)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, payment.getId());
                    setPaymentFields(statement, payment, 2);
                    statement.executeUpdate();
                    return payment;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setPaymentFields(statement, payment);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Payment ID was not generated.");
                    }
                    payment.setId(keys.getLong(1));
                }
            }

            return payment;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save payment: " + e.getMessage(), e);
        }
    }

    private void setPaymentFields(
            PreparedStatement statement,
            Payment payment) throws SQLException {
        setPaymentFields(statement, payment, 1);
    }

    private void setPaymentFields(
            PreparedStatement statement,
            Payment payment,
            int startIndex) throws SQLException {
        if (payment.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, payment.getStudentId());
        }

        BigDecimal amount = payment.getAmount();
        if (amount == null) {
            statement.setNull(startIndex + 1, Types.DECIMAL);
        } else {
            statement.setBigDecimal(startIndex + 1, amount);
        }

        if (payment.getDate() == null) {
            statement.setNull(startIndex + 2, Types.DATE);
        } else {
            statement.setDate(
                    startIndex + 2,
                    Date.valueOf(payment.getDate()));
        }

        if (payment.getStatus() == null) {
            statement.setNull(startIndex + 3, Types.VARCHAR);
        } else {
            statement.setString(startIndex + 3, payment.getStatus());
        }

        if (payment.getReference() == null) {
            statement.setNull(startIndex + 4, Types.VARCHAR);
        } else {
            statement.setString(startIndex + 4, payment.getReference());
        }
    }

    private boolean hasDuplicateReference(
            Connection connection,
            String reference,
            Long paymentId) throws SQLException {
        if (reference == null) {
            return false;
        }

        String sql = paymentId == null
                ? "SELECT 1 FROM payments WHERE reference = ?"
                : "SELECT 1 FROM payments WHERE reference = ? AND id <> ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reference);
            if (paymentId != null) {
                statement.setLong(2, paymentId);
            }
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM payments WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Payment mapPayment(ResultSet result) throws SQLException {
        Object studentIdValue = result.getObject("student_id");
        Long studentId = studentIdValue == null
                ? null
                : ((Number) studentIdValue).longValue();
        Date paymentDate = result.getDate("payment_date");

        return new Payment(
                result.getLong("id"),
                studentId,
                result.getBigDecimal("amount"),
                paymentDate == null ? null : paymentDate.toLocalDate(),
                result.getString("status"),
                result.getString("reference"));
    }

    @Override
    public Optional<Payment> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, amount, payment_date, status, reference
                FROM payments
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapPayment(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find payment by ID.", e);
        }
    }

    @Override
    public List<Payment> findAll() {
        String sql = """
                SELECT id, student_id, amount, payment_date, status, reference
                FROM payments
                ORDER BY id
                """;
        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                payments.add(mapPayment(result));
            }
            return payments;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve payments.", e);
        }
    }

    @Override
    public List<Payment> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, amount, payment_date, status, reference
                FROM payments
                WHERE student_id = ?
                ORDER BY id
                """;
        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    payments.add(mapPayment(result));
                }
            }
            return payments;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find payments by student ID.", e);
        }
    }

    @Override
    public List<Payment> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, amount, payment_date, status, reference
                FROM payments
                WHERE status = ?
                ORDER BY id
                """;
        List<Payment> payments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    payments.add(mapPayment(result));
                }
            }
            return payments;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find payments by status.", e);
        }
    }

    @Override
    public Optional<Payment> findByReference(String reference) {
        if (reference == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, amount, payment_date, status, reference
                FROM payments
                WHERE reference = ?
                ORDER BY id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reference);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapPayment(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find payment by reference.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM payments WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete payment.", e);
        }
    }
}
