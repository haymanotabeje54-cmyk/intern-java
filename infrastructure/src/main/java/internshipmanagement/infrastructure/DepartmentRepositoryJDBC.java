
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
 * JDBC implementation of DepartmentRepository.
 * Stores department records permanently in MySQL.
 */
public class DepartmentRepositoryJDBC implements DepartmentRepository {

    @Override
    public Department save(Department department) {

        if (department == null) {
            throw new IllegalArgumentException(
                    "department must not be null"
            );
        }

        String updateSQL =
                "UPDATE departments SET name = ? WHERE id = ?";

        String insertSQL =
                "INSERT INTO departments (name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (department.getId() != null) {

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSQL)) {

                    statement.setString(1, department.getName());
                    statement.setLong(2, department.getId());

                    int rowsUpdated = statement.executeUpdate();

                    if (rowsUpdated > 0 || existsById(connection, department.getId())) {
                        return department;
                    }
                }

                // Insert with the supplied ID if it does not exist.
                String insertWithIdSQL =
                        "INSERT INTO departments (id, name) VALUES (?, ?)";

                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSQL)) {

                    statement.setLong(1, department.getId());
                    statement.setString(2, department.getName());
                    statement.executeUpdate();

                    return department;
                }

            } else {

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, department.getName());
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {
                            department.setId(keys.getLong(1));
                        } else {
                            throw new SQLException(
                                    "Department ID was not generated."
                            );
                        }
                    }
                }
            }

            return department;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save department: " + e.getMessage(), e
            );
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {

        String sql = "SELECT 1 FROM departments WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Department mapDepartment(ResultSet result)
            throws SQLException {

        return new Department(
                result.getLong("id"),
                result.getString("name")
        );
    }

    @Override
    public Optional<Department> findById(Long id) {

        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM departments WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapDepartment(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find department by ID.", e
            );
        }
    }

    @Override
    public List<Department> findAll() {

        String sql = "SELECT * FROM departments ORDER BY id";

        List<Department> departments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                departments.add(mapDepartment(result));
            }

            return departments;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve departments.", e
            );
        }
    }

    @Override
    public Optional<Department> findByName(String name) {

        if (name == null) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM departments WHERE name = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapDepartment(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find department by name.", e
            );
        }
    }

    @Override
    public boolean existsByName(String name) {

        if (name == null) {
            return false;
        }

        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM departments
                    WHERE name = ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                return result.next() && result.getBoolean(1);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to check department name.", e
            );
        }
    }

    @Override
    public void deleteById(Long id) {

        if (id == null) {
            return;
        }

        String sql = "DELETE FROM departments WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete department.", e
            );
        }
    }
}
