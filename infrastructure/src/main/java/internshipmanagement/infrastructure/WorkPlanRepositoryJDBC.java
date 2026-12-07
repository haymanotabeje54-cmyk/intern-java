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
 * JDBC implementation of {@link WorkPlanRepository}.
 * Stores work plan records permanently in MySQL.
 */
public class WorkPlanRepositoryJDBC implements WorkPlanRepository {

    @Override
    public WorkPlan save(WorkPlan workPlan) {
        if (workPlan == null) {
            throw new IllegalArgumentException("workPlan must not be null");
        }

        String updateSql = """
                UPDATE work_plans
                SET student_id = ?, mentor_id = ?, week = ?,
                    file_path = ?, status = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO work_plans
                    (student_id, mentor_id, week, file_path, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (workPlan.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setWorkPlanFields(statement, workPlan);
                    statement.setLong(6, workPlan.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, workPlan.getId())) {
                        return workPlan;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO work_plans
                            (id, student_id, mentor_id, week, file_path, status)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, workPlan.getId());
                    setWorkPlanFields(statement, workPlan, 2);
                    statement.executeUpdate();
                    return workPlan;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setWorkPlanFields(statement, workPlan);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Work plan ID was not generated.");
                    }
                    workPlan.setId(keys.getLong(1));
                }
            }

            return workPlan;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save work plan: " + e.getMessage(), e);
        }
    }

    private void setWorkPlanFields(
            PreparedStatement statement,
            WorkPlan workPlan) throws SQLException {
        setWorkPlanFields(statement, workPlan, 1);
    }

    private void setWorkPlanFields(
            PreparedStatement statement,
            WorkPlan workPlan,
            int startIndex) throws SQLException {
        if (workPlan.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, workPlan.getStudentId());
        }

        if (workPlan.getMentorId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, workPlan.getMentorId());
        }

        if (workPlan.getWeek() == null) {
            statement.setNull(startIndex + 2, Types.INTEGER);
        } else {
            statement.setInt(startIndex + 2, workPlan.getWeek());
        }

        statement.setString(startIndex + 3, workPlan.getFile());
        statement.setString(startIndex + 4, workPlan.getStatus());
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM work_plans WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private WorkPlan mapWorkPlan(ResultSet result) throws SQLException {
        Object studentIdValue = result.getObject("student_id");
        Long studentId = studentIdValue == null
                ? null
                : ((Number) studentIdValue).longValue();

        Object mentorIdValue = result.getObject("mentor_id");
        Long mentorId = mentorIdValue == null
                ? null
                : ((Number) mentorIdValue).longValue();

        Object weekValue = result.getObject("week");
        Integer week = weekValue == null
                ? null
                : ((Number) weekValue).intValue();

        return new WorkPlan(
                result.getLong("id"),
                studentId,
                mentorId,
                week,
                result.getString("file_path"),
                result.getString("status"));
    }

    @Override
    public Optional<WorkPlan> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, mentor_id, week, file_path, status
                FROM work_plans
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapWorkPlan(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find work plan by ID.", e);
        }
    }

    @Override
    public List<WorkPlan> findAll() {
        String sql = """
                SELECT id, student_id, mentor_id, week, file_path, status
                FROM work_plans
                ORDER BY id
                """;
        List<WorkPlan> workPlans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                workPlans.add(mapWorkPlan(result));
            }
            return workPlans;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve work plans.", e);
        }
    }

    @Override
    public List<WorkPlan> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, mentor_id, week, file_path, status
                FROM work_plans
                WHERE student_id = ?
                ORDER BY id
                """;
        List<WorkPlan> workPlans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    workPlans.add(mapWorkPlan(result));
                }
            }
            return workPlans;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find work plans by student ID.", e);
        }
    }

    @Override
    public List<WorkPlan> findByMentorId(Long mentorId) {
        if (mentorId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, mentor_id, week, file_path, status
                FROM work_plans
                WHERE mentor_id = ?
                ORDER BY id
                """;
        List<WorkPlan> workPlans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, mentorId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    workPlans.add(mapWorkPlan(result));
                }
            }
            return workPlans;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find work plans by mentor ID.", e);
        }
    }

    @Override
    public List<WorkPlan> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, mentor_id, week, file_path, status
                FROM work_plans
                WHERE BINARY status = BINARY ?
                ORDER BY id
                """;
        List<WorkPlan> workPlans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    workPlans.add(mapWorkPlan(result));
                }
            }
            return workPlans;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find work plans by status.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM work_plans WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete work plan.", e);
        }
    }
}
