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
 * JDBC implementation of {@link CompanyEvaluationRepository}.
 * Stores company evaluation records permanently in MySQL.
 */
public class CompanyEvaluationRepositoryJDBC
        implements CompanyEvaluationRepository {

    @Override
    public CompanyEvaluation save(CompanyEvaluation evaluation) {
        if (evaluation == null) {
            throw new IllegalArgumentException(
                    "evaluation must not be null");
        }

        String updateSql = """
                UPDATE company_evaluations
                SET student_id = ?, supervisor_id = ?, evaluation_date = ?,
                    scores = ?, feedback = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO company_evaluations
                    (student_id, supervisor_id, evaluation_date, scores,
                     feedback)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (evaluation.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setEvaluationFields(statement, evaluation);
                    statement.setLong(6, evaluation.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, evaluation.getId())) {
                        return evaluation;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO company_evaluations
                            (id, student_id, supervisor_id, evaluation_date,
                             scores, feedback)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, evaluation.getId());
                    setEvaluationFields(statement, evaluation, 2);
                    statement.executeUpdate();
                    return evaluation;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setEvaluationFields(statement, evaluation);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Company evaluation ID was not generated.");
                    }
                    evaluation.setId(keys.getLong(1));
                }
            }

            return evaluation;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save company evaluation: "
                            + e.getMessage(),
                    e);
        }
    }

    private void setEvaluationFields(
            PreparedStatement statement,
            CompanyEvaluation evaluation) throws SQLException {
        setEvaluationFields(statement, evaluation, 1);
    }

    private void setEvaluationFields(
            PreparedStatement statement,
            CompanyEvaluation evaluation,
            int startIndex) throws SQLException {
        if (evaluation.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, evaluation.getStudentId());
        }

        if (evaluation.getSupervisorId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, evaluation.getSupervisorId());
        }

        if (evaluation.getEvaluationDate() == null) {
            statement.setNull(startIndex + 2, Types.DATE);
        } else {
            statement.setDate(
                    startIndex + 2,
                    Date.valueOf(evaluation.getEvaluationDate()));
        }

        if (evaluation.getScores() == null) {
            statement.setNull(startIndex + 3, Types.LONGVARCHAR);
        } else {
            statement.setString(startIndex + 3, evaluation.getScores());
        }

        if (evaluation.getFeedback() == null) {
            statement.setNull(startIndex + 4, Types.LONGVARCHAR);
        } else {
            statement.setString(startIndex + 4, evaluation.getFeedback());
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM company_evaluations WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private CompanyEvaluation mapEvaluation(ResultSet result)
            throws SQLException {
        Date evaluationDate = result.getDate("evaluation_date");

        return new CompanyEvaluation(
                result.getLong("id"),
                getNullableLong(result, "student_id"),
                getNullableLong(result, "supervisor_id"),
                evaluationDate == null ? null : evaluationDate.toLocalDate(),
                result.getString("scores"),
                result.getString("feedback"));
    }

    private Long getNullableLong(ResultSet result, String column)
            throws SQLException {
        Object value = result.getObject(column);
        return value == null ? null : ((Number) value).longValue();
    }

    @Override
    public Optional<CompanyEvaluation> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, evaluation_date,
                       scores, feedback
                FROM company_evaluations
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapEvaluation(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find company evaluation by ID.", e);
        }
    }

    @Override
    public List<CompanyEvaluation> findAll() {
        String sql = """
                SELECT id, student_id, supervisor_id, evaluation_date,
                       scores, feedback
                FROM company_evaluations
                ORDER BY id
                """;
        List<CompanyEvaluation> evaluations = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                evaluations.add(mapEvaluation(result));
            }
            return evaluations;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve company evaluations.", e);
        }
    }

    @Override
    public List<CompanyEvaluation> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, evaluation_date,
                       scores, feedback
                FROM company_evaluations
                WHERE student_id = ?
                ORDER BY id
                """;
        List<CompanyEvaluation> evaluations = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    evaluations.add(mapEvaluation(result));
                }
            }
            return evaluations;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find company evaluations by student ID.", e);
        }
    }

    @Override
    public List<CompanyEvaluation> findBySupervisorId(Long supervisorId) {
        if (supervisorId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, evaluation_date,
                       scores, feedback
                FROM company_evaluations
                WHERE supervisor_id = ?
                ORDER BY id
                """;
        List<CompanyEvaluation> evaluations = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, supervisorId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    evaluations.add(mapEvaluation(result));
                }
            }
            return evaluations;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find company evaluations by supervisor ID.",
                    e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM company_evaluations WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete company evaluation.", e);
        }
    }
}
