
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of UserRepository.
 * Stores user records permanently in MySQL.
 */
public class UserRepositoryJDBC implements UserRepository {

    @Override
    public User save(User user) {

        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }

        String updateSQL = """
                UPDATE users
                SET name = ?, email = ?, password_hash = ?, role = ?
                WHERE id = ?
                """;

        String insertSQL = """
                INSERT INTO users (name, email, password_hash, role)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (user.getId() != null) {

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSQL)) {

                    setUserParameters(statement, user, 0);
                    statement.setLong(5, user.getId());

                    statement.executeUpdate();

                    if (existsById(connection, user.getId())) {
                        return user;
                    }
                }

                String insertWithIdSQL = """
                        INSERT INTO users
                        (id, name, email, password_hash, role)
                        VALUES (?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSQL)) {

                    statement.setLong(1, user.getId());
                    setUserParameters(statement, user, 1);
                    statement.executeUpdate();

                    return user;
                }

            } else {

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    setUserParameters(statement, user, 0);
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {
                            user.setId(keys.getLong(1));
                        } else {
                            throw new SQLException(
                                    "User ID was not generated."
                            );
                        }
                    }
                }
            }

            return user;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save user: " + e.getMessage(), e
            );
        }
    }

    private void setUserParameters(
            PreparedStatement statement,
            User user,
            int offset
    ) throws SQLException {

        statement.setString(1 + offset, user.getName());
        statement.setString(2 + offset, user.getEmail());
        statement.setString(3 + offset, user.getPasswordHash());
        statement.setString(4 + offset, user.getRole());
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {

        String sql = "SELECT 1 FROM users WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private User mapUser(ResultSet result) throws SQLException {

        return new User(
                result.getLong("id"),
                result.getString("name"),
                result.getString("email"),
                result.getString("password_hash"),
                result.getString("role")
        );
    }

    @Override
    public Optional<User> findById(Long id) {

        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUser(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find user by ID.", e
            );
        }
    }

    @Override
    public List<User> findAll() {

        String sql = "SELECT * FROM users ORDER BY id";

        List<User> users = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                users.add(mapUser(result));
            }

            return users;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve users.", e
            );
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {

        if (email == null) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUser(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find user by email.", e
            );
        }
    }

    @Override
    public boolean existsByEmail(String email) {

        if (email == null) {
            return false;
        }

        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM users WHERE email = ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getBoolean(1);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to check user email.", e
            );
        }
    }

    @Override
    public boolean updateProfile(Long id, String name, String email) {
        validateUpdate(id, name, email);

        StringBuilder sql = new StringBuilder("UPDATE users SET ");
        if (name != null && email != null) {
            sql.append("name = ?, email = ?");
        } else if (name != null) {
            sql.append("name = ?");
        } else {
            sql.append("email = ?");
        }
        sql.append(" WHERE id = ?");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {
            int parameterIndex = 1;
            if (name != null) {
                statement.setString(parameterIndex++, name);
            }
            if (email != null) {
                statement.setString(parameterIndex++, email);
            }
            statement.setLong(parameterIndex, id);

            int updatedRows = statement.executeUpdate();
            return updatedRows > 0 || existsById(connection, id);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to update user profile.", e);
        }
    }

    @Override
    public boolean updatePasswordHash(
            Long id,
            String expectedPasswordHash,
            String newPasswordHash
    ) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("id must be a valid user ID");
        }
        if (expectedPasswordHash == null || expectedPasswordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "expectedPasswordHash must not be null or blank");
        }
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "newPasswordHash must not be null or blank");
        }

        String sql = """
                UPDATE users
                SET password_hash = ?
                WHERE id = ? AND BINARY password_hash = BINARY ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newPasswordHash);
            statement.setLong(2, id);
            statement.setString(3, expectedPasswordHash);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to update user password.", e);
        }
    }

    private void validateUpdate(Long id, String name, String email) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("id must be a valid user ID");
        }
        if (name == null && email == null) {
            throw new IllegalArgumentException(
                    "At least one profile field must be provided");
        }
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (email != null
                && (email.isBlank()
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) {
            throw new IllegalArgumentException("email must be a valid address");
        }
    }

    @Override
    public void deleteById(Long id) {

        if (id == null) {
            return;
        }

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete user.", e
            );
        }
    }
}
