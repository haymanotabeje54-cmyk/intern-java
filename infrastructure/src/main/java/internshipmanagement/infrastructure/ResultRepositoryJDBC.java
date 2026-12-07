package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import internshipmanagement.infrastructure.database.DatabaseConnection;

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
 * JDBC implementation of {@link ResultRepository}.
 * Stores result records permanently in MySQL.
 */
public class ResultRepositoryJDBC implements ResultRepository {

    @Override
    public Result save(Result result) {
        if (result == null) {
            throw new IllegalArgumentException("result must not be null");
        }

        String updateSql = """
                UPDATE results
                SET student_id = ?, result_details = ?, submission_date = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO results (student_id, result_details, submission_date)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (result.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setResultFields(statement, result);
                    statement.setLong(4, result.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, result.getId())) {
                        return result;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO results
                            (id, student_id, result_details, submission_date)
                        VALUES (?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, result.getId());
                    setResultFields(statement, result, 2);
                    statement.executeUpdate();
                    return result;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setResultFields(statement, result);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Result ID was not generated.");
                    }
                    result.setId(keys.getLong(1));
                }
            }

            return result;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save result: " + e.getMessage(), e);
        }
    }

    private void setResultFields(
            PreparedStatement statement,
            Result result) throws SQLException {
        setResultFields(statement, result, 1);
    }

    private void setResultFields(
            PreparedStatement statement,
            Result result,
            int startIndex) throws SQLException {
        if (result.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, result.getStudentId());
        }

        if (result.getResultDetails() == null) {
            statement.setNull(startIndex + 1, Types.VARCHAR);
        } else {
            statement.setString(startIndex + 1, result.getResultDetails());
        }

        if (result.getSubmissionDate() == null) {
            statement.setNull(startIndex + 2, Types.DATE);
        } else {
            statement.setDate(
                    startIndex + 2,
                    Date.valueOf(result.getSubmissionDate()));
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM results WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Result mapResult(ResultSet result) throws SQLException {
        Object studentIdValue = result.getObject("student_id");
        Long studentId = studentIdValue == null
                ? null
                : ((Number) studentIdValue).longValue();

        Date submissionDateValue = result.getDate("submission_date");

        return new Result(
                result.getLong("id"),
                studentId,
                result.getString("result_details"),
                submissionDateValue == null
                        ? null
                        : submissionDateValue.toLocalDate());
    }

    @Override
    public Optional<Result> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, result_details, submission_date
                FROM results
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapResult(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find result by ID.", e);
        }
    }

    @Override
    public List<Result> findAll() {
        String sql = """
                SELECT id, student_id, result_details, submission_date
                FROM results
                ORDER BY id
                """;
        List<Result> results = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                results.add(mapResult(result));
            }
            return results;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve results.", e);
        }
    }

    @Override
    public List<Result> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, result_details, submission_date
                FROM results
                WHERE student_id = ?
                ORDER BY id
                """;
        List<Result> results = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    results.add(mapResult(result));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find results by student ID.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM results WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete result.", e);
        }
    }
}
