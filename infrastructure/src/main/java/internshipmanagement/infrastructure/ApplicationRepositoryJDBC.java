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
 * JDBC implementation of {@link ApplicationRepository}.
 * Stores application records permanently in MySQL.
 */
public class ApplicationRepositoryJDBC implements ApplicationRepository {

    @Override
    public Application save(Application application) {
        if (application == null) {
            throw new IllegalArgumentException(
                    "application must not be null");
        }

        String updateSql = """
                UPDATE applications
                SET student_id = ?, company_id = ?, status = ?,
                    application_date = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO applications
                    (student_id, company_id, status, application_date)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (application.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setApplicationFields(statement, application);
                    statement.setLong(5, application.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, application.getId())) {
                        return application;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO applications
                            (id, student_id, company_id, status,
                             application_date)
                        VALUES (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, application.getId());
                    setApplicationFields(statement, application, 2);
                    statement.executeUpdate();
                    return application;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setApplicationFields(statement, application);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Application ID was not generated.");
                    }
                    application.setId(keys.getLong(1));
                }
            }

            return application;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save application: " + e.getMessage(), e);
        }
    }

    private void setApplicationFields(
            PreparedStatement statement,
            Application application) throws SQLException {
        setApplicationFields(statement, application, 1);
    }

    private void setApplicationFields(
            PreparedStatement statement,
            Application application,
            int startIndex) throws SQLException {
        if (application.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, application.getStudentId());
        }

        if (application.getCompanyId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, application.getCompanyId());
        }

        statement.setString(startIndex + 2, application.getStatus());
        if (application.getApplicationDate() == null) {
            statement.setNull(startIndex + 3, Types.DATE);
        } else {
            statement.setDate(
                    startIndex + 3,
                    Date.valueOf(application.getApplicationDate()));
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM applications WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Application mapApplication(ResultSet result)
            throws SQLException {
        Object studentIdValue = result.getObject("student_id");
        Long studentId = studentIdValue == null
                ? null
                : ((Number) studentIdValue).longValue();

        Object companyIdValue = result.getObject("company_id");
        Long companyId = companyIdValue == null
                ? null
                : ((Number) companyIdValue).longValue();

        return new Application(
                result.getLong("id"),
                studentId,
                companyId,
                result.getString("status"),
                result.getDate("application_date").toLocalDate());
    }

    @Override
    public Optional<Application> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, company_id, status, application_date
                FROM applications
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapApplication(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find application by ID.", e);
        }
    }

    @Override
    public List<Application> findAll() {
        String sql = """
                SELECT id, student_id, company_id, status, application_date
                FROM applications
                ORDER BY id
                """;
        List<Application> applications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                applications.add(mapApplication(result));
            }
            return applications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve applications.", e);
        }
    }

    @Override
    public List<Application> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, company_id, status, application_date
                FROM applications
                WHERE student_id = ?
                ORDER BY id
                """;
        List<Application> applications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    applications.add(mapApplication(result));
                }
            }
            return applications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find applications by student ID.", e);
        }
    }

    @Override
    public List<Application> findByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, company_id, status, application_date
                FROM applications
                WHERE company_id = ?
                ORDER BY id
                """;
        List<Application> applications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, companyId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    applications.add(mapApplication(result));
                }
            }
            return applications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find applications by company ID.", e);
        }
    }

    @Override
    public List<Application> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, company_id, status, application_date
                FROM applications
                WHERE BINARY status = BINARY ?
                ORDER BY id
                """;
        List<Application> applications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    applications.add(mapApplication(result));
                }
            }
            return applications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find applications by status.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM applications WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete application.", e);
        }
    }
}
