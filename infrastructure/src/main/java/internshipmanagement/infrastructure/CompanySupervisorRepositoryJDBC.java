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
 * JDBC implementation of {@link CompanySupervisorRepository}.
 * Stores company supervisor records permanently in MySQL.
 */
public class CompanySupervisorRepositoryJDBC
        implements CompanySupervisorRepository {

    @Override
    public CompanySupervisor save(CompanySupervisor supervisor) {
        if (supervisor == null) {
            throw new IllegalArgumentException(
                    "supervisor must not be null");
        }

        String updateSql = """
                UPDATE company_supervisors
                SET user_id = ?, company_id = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO company_supervisors (user_id, company_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (supervisor.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setSupervisorFields(statement, supervisor);
                    statement.setLong(3, supervisor.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, supervisor.getId())) {
                        return supervisor;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO company_supervisors
                            (id, user_id, company_id)
                        VALUES (?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, supervisor.getId());
                    setSupervisorFields(statement, supervisor, 2);
                    statement.executeUpdate();
                    return supervisor;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setSupervisorFields(statement, supervisor);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Company supervisor ID was not generated.");
                    }
                    supervisor.setId(keys.getLong(1));
                }
            }

            return supervisor;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save company supervisor: " + e.getMessage(), e);
        }
    }

    private void setSupervisorFields(
            PreparedStatement statement,
            CompanySupervisor supervisor) throws SQLException {
        setSupervisorFields(statement, supervisor, 1);
    }

    private void setSupervisorFields(
            PreparedStatement statement,
            CompanySupervisor supervisor,
            int startIndex) throws SQLException {
        if (supervisor.getUserId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, supervisor.getUserId());
        }

        if (supervisor.getCompanyId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, supervisor.getCompanyId());
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM company_supervisors WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private CompanySupervisor mapSupervisor(ResultSet result)
            throws SQLException {
        return new CompanySupervisor(
                result.getLong("id"),
                getNullableLong(result, "user_id"),
                getNullableLong(result, "company_id"));
    }

    private Long getNullableLong(ResultSet result, String column)
            throws SQLException {
        Object value = result.getObject(column);
        return value == null ? null : ((Number) value).longValue();
    }

    @Override
    public Optional<CompanySupervisor> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, user_id, company_id
                FROM company_supervisors
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapSupervisor(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find company supervisor by ID.", e);
        }
    }

    @Override
    public List<CompanySupervisor> findAll() {
        String sql = """
                SELECT id, user_id, company_id
                FROM company_supervisors
                ORDER BY id
                """;
        List<CompanySupervisor> supervisors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                supervisors.add(mapSupervisor(result));
            }
            return supervisors;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve company supervisors.", e);
        }
    }

    @Override
    public Optional<CompanySupervisor> findByUserId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, user_id, company_id
                FROM company_supervisors
                WHERE user_id = ?
                ORDER BY id
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapSupervisor(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find company supervisor by user ID.", e);
        }
    }

    @Override
    public List<CompanySupervisor> findByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, user_id, company_id
                FROM company_supervisors
                WHERE company_id = ?
                ORDER BY id
                """;
        List<CompanySupervisor> supervisors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, companyId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    supervisors.add(mapSupervisor(result));
                }
            }
            return supervisors;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find company supervisors by company ID.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM company_supervisors WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete company supervisor.", e);
        }
    }
}
