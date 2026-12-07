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
 * JDBC implementation of {@link PlacementRepository}.
 * Stores placement records permanently in MySQL.
 */
public class PlacementRepositoryJDBC implements PlacementRepository {

    @Override
    public Placement save(Placement placement) {
        if (placement == null) {
            throw new IllegalArgumentException(
                    "placement must not be null");
        }

        String updateSql = """
                UPDATE placements
                SET student_id = ?, company_id = ?, assignment_date = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO placements (student_id, company_id, assignment_date)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (placement.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setPlacementFields(statement, placement);
                    statement.setLong(4, placement.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, placement.getId())) {
                        return placement;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO placements
                            (id, student_id, company_id, assignment_date)
                        VALUES (?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, placement.getId());
                    setPlacementFields(statement, placement, 2);
                    statement.executeUpdate();
                    return placement;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setPlacementFields(statement, placement);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Placement ID was not generated.");
                    }
                    placement.setId(keys.getLong(1));
                }
            }

            return placement;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save placement: " + e.getMessage(), e);
        }
    }

    private void setPlacementFields(
            PreparedStatement statement,
            Placement placement) throws SQLException {
        setPlacementFields(statement, placement, 1);
    }

    private void setPlacementFields(
            PreparedStatement statement,
            Placement placement,
            int startIndex) throws SQLException {
        if (placement.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, placement.getStudentId());
        }

        if (placement.getCompanyId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, placement.getCompanyId());
        }

        if (placement.getAssignmentDate() == null) {
            statement.setNull(startIndex + 2, Types.DATE);
        } else {
            statement.setDate(
                    startIndex + 2,
                    Date.valueOf(placement.getAssignmentDate()));
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM placements WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Placement mapPlacement(ResultSet result) throws SQLException {
        Object studentIdValue = result.getObject("student_id");
        Long studentId = studentIdValue == null
                ? null
                : ((Number) studentIdValue).longValue();

        Object companyIdValue = result.getObject("company_id");
        Long companyId = companyIdValue == null
                ? null
                : ((Number) companyIdValue).longValue();

        Date assignmentDate = result.getDate("assignment_date");
        return new Placement(
                result.getLong("id"),
                studentId,
                companyId,
                assignmentDate == null
                        ? null
                        : assignmentDate.toLocalDate());
    }

    @Override
    public Optional<Placement> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, company_id, assignment_date
                FROM placements
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapPlacement(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find placement by ID.", e);
        }
    }

    @Override
    public List<Placement> findAll() {
        String sql = """
                SELECT id, student_id, company_id, assignment_date
                FROM placements
                ORDER BY id
                """;
        List<Placement> placements = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                placements.add(mapPlacement(result));
            }
            return placements;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve placements.", e);
        }
    }

    @Override
    public Optional<Placement> findByStudentId(Long studentId) {
        if (studentId == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, company_id, assignment_date
                FROM placements
                WHERE student_id = ?
                ORDER BY id
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapPlacement(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find placement by student ID.", e);
        }
    }

    @Override
    public List<Placement> findByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, company_id, assignment_date
                FROM placements
                WHERE company_id = ?
                ORDER BY id
                """;
        List<Placement> placements = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, companyId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    placements.add(mapPlacement(result));
                }
            }
            return placements;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find placements by company ID.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM placements WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete placement.", e);
        }
    }
}
