package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import internshipmanagement.infrastructure.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link FeedbackRepository}.
 * Stores feedback records permanently in MySQL.
 */
public class FeedbackRepositoryJDBC implements FeedbackRepository {

    @Override
    public Feedback save(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("feedback must not be null");
        }

        String updateSql = """
                UPDATE feedback
                SET plan_id = ?, mentor_id = ?, comments = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO feedback (plan_id, mentor_id, comments)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (feedback.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setFeedbackFields(statement, feedback);
                    statement.setLong(4, feedback.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, feedback.getId())) {
                        return feedback;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO feedback (id, plan_id, mentor_id, comments)
                        VALUES (?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, feedback.getId());
                    setFeedbackFields(statement, feedback, 2);
                    statement.executeUpdate();
                    return feedback;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setFeedbackFields(statement, feedback);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Feedback ID was not generated.");
                    }
                    feedback.setId(keys.getLong(1));
                }
            }

            return feedback;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save feedback: " + e.getMessage(), e);
        }
    }

    private void setFeedbackFields(
            PreparedStatement statement,
            Feedback feedback) throws SQLException {
        setFeedbackFields(statement, feedback, 1);
    }

    private void setFeedbackFields(
            PreparedStatement statement,
            Feedback feedback,
            int startIndex) throws SQLException {
        if (feedback.getPlanId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, feedback.getPlanId());
        }

        if (feedback.getMentorId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, feedback.getMentorId());
        }

        if (feedback.getComments() == null) {
            statement.setNull(startIndex + 2, Types.VARCHAR);
        } else {
            statement.setString(startIndex + 2, feedback.getComments());
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM feedback WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Feedback mapFeedback(ResultSet result) throws SQLException {
        Object planIdValue = result.getObject("plan_id");
        Long planId = planIdValue == null
                ? null
                : ((Number) planIdValue).longValue();

        Object mentorIdValue = result.getObject("mentor_id");
        Long mentorId = mentorIdValue == null
                ? null
                : ((Number) mentorIdValue).longValue();

        return new Feedback(
                result.getLong("id"),
                planId,
                mentorId,
                result.getString("comments"));
    }

    @Override
    public Optional<Feedback> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, plan_id, mentor_id, comments
                FROM feedback
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapFeedback(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find feedback by ID.", e);
        }
    }

    @Override
    public List<Feedback> findAll() {
        String sql = """
                SELECT id, plan_id, mentor_id, comments
                FROM feedback
                ORDER BY id
                """;
        List<Feedback> feedbackRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                feedbackRecords.add(mapFeedback(result));
            }
            return feedbackRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve feedback records.", e);
        }
    }

    @Override
    public List<Feedback> findByWorkPlanId(Long workPlanId) {
        if (workPlanId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, plan_id, mentor_id, comments
                FROM feedback
                WHERE plan_id = ?
                ORDER BY id
                """;
        List<Feedback> feedbackRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, workPlanId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    feedbackRecords.add(mapFeedback(result));
                }
            }
            return feedbackRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find feedback by work plan ID.", e);
        }
    }

    @Override
    public List<Feedback> findByMentorId(Long mentorId) {
        if (mentorId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, plan_id, mentor_id, comments
                FROM feedback
                WHERE mentor_id = ?
                ORDER BY id
                """;
        List<Feedback> feedbackRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, mentorId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    feedbackRecords.add(mapFeedback(result));
                }
            }
            return feedbackRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find feedback by mentor ID.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM feedback WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete feedback.", e);
        }
    }
}
