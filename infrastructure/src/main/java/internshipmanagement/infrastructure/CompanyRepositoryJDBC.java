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
 * JDBC implementation of {@link CompanyRepository}.
 * Stores company records permanently in MySQL.
 */
public class CompanyRepositoryJDBC implements CompanyRepository {

    @Override
    public Company save(Company company) {
        if (company == null) {
            throw new IllegalArgumentException("company must not be null");
        }

        String updateSql = """
                UPDATE companies
                SET name = ?, address = ?, contact = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO companies (name, address, contact)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (company.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setCompanyFields(statement, company);
                    statement.setLong(4, company.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0 || existsById(connection, company.getId())) {
                        return company;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO companies (id, name, address, contact)
                        VALUES (?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, company.getId());
                    setCompanyFields(statement, company, 2);
                    statement.executeUpdate();
                    return company;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setCompanyFields(statement, company);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Company ID was not generated.");
                    }
                    company.setId(keys.getLong(1));
                }
            }

            return company;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save company: " + e.getMessage(), e);
        }
    }

    private void setCompanyFields(
            PreparedStatement statement,
            Company company) throws SQLException {
        setCompanyFields(statement, company, 1);
    }

    private void setCompanyFields(
            PreparedStatement statement,
            Company company,
            int startIndex) throws SQLException {
        statement.setString(startIndex, company.getName());
        statement.setString(startIndex + 1, company.getAddress());
        statement.setString(startIndex + 2, company.getContact());
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM companies WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Company mapCompany(ResultSet result) throws SQLException {
        return new Company(
                result.getLong("id"),
                result.getString("name"),
                result.getString("address"),
                result.getString("contact"));
    }

    @Override
    public Optional<Company> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT id, name, address, contact FROM companies WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapCompany(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find company by ID.", e);
        }
    }

    @Override
    public List<Company> findAll() {
        String sql = """
                SELECT id, name, address, contact
                FROM companies
                ORDER BY id
                """;
        List<Company> companies = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                companies.add(mapCompany(result));
            }
            return companies;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to retrieve companies.", e);
        }
    }

    @Override
    public Optional<Company> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, name, address, contact
                FROM companies
                WHERE BINARY name = BINARY ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapCompany(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find company by name.", e);
        }
    }

    @Override
    public boolean existsByName(String name) {
        if (name == null) {
            return false;
        }

        String sql = """
                SELECT EXISTS(
                    SELECT 1
                    FROM companies
                    WHERE BINARY name = BINARY ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to check company name.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM companies WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete company.", e);
        }
    }
}
