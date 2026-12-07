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
 * JDBC implementation of {@link MentorRepository}.
 * Stores mentor records permanently in MySQL.
 */
public class MentorRepositoryJDBC implements MentorRepository {

    @Override
    public Mentor save(Mentor mentor) {
        if (mentor == null) {
            throw new IllegalArgumentException("mentor must not be null");
        }

        String updateSql = """
                UPDATE mentors
                SET user_id = ?
                WHERE id = ?
                """;
        String insertSql = "INSERT INTO mentors (user_id) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (mentor.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setUserId(statement, mentor.getUserId(), 1);
                    statement.setLong(2, mentor.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0 || existsById(connection, mentor.getId())) {
                        return mentor;
                    }
                }

                String insertWithIdSql =
                        "INSERT INTO mentors (id, user_id) VALUES (?, ?)";
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, mentor.getId());
                    setUserId(statement, mentor.getUserId(), 2);
                    statement.executeUpdate();
                    return mentor;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setUserId(statement, mentor.getUserId(), 1);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Mentor ID was not generated.");
                    }
                    mentor.setId(keys.getLong(1));
                }
            }

            return mentor;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save mentor: " + e.getMessage(), e);
        }
    }

    private void setUserId(
            PreparedStatement statement,
            Long userId,
            int parameterIndex) throws SQLException {
        if (userId == null) {
            statement.setNull(parameterIndex, Types.BIGINT);
        } else {
            statement.setLong(parameterIndex, userId);
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM mentors WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Mentor mapMentor(ResultSet result) throws SQLException {
        Object userIdValue = result.getObject("user_id");
        Long userId = userIdValue == null
                ? null
                : ((Number) userIdValue).longValue();

        return new Mentor(result.getLong("id"), userId);
    }

    @Override
    public Optional<Mentor> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT id, user_id FROM mentors WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapMentor(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find mentor by ID.", e);
        }
    }

    @Override
    public List<Mentor> findAll() {
        String sql = "SELECT id, user_id FROM mentors ORDER BY id";
        List<Mentor> mentors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                mentors.add(mapMentor(result));
            }
            return mentors;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve mentors.", e);
        }
    }

    @Override
    public Optional<Mentor> findByUserId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, user_id
                FROM mentors
                WHERE user_id = ?
                ORDER BY id
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapMentor(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find mentor by user ID.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM mentors WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete mentor.", e);
        }
    }
}
