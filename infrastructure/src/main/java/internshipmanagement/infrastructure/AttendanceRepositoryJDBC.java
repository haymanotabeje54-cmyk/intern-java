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
 * JDBC implementation of {@link AttendanceRepository}.
 * Stores attendance records permanently in MySQL.
 */
public class AttendanceRepositoryJDBC implements AttendanceRepository {

    @Override
    public Attendance save(Attendance attendance) {
        if (attendance == null) {
            throw new IllegalArgumentException(
                    "attendance must not be null");
        }

        String updateSql = """
                UPDATE attendance
                SET student_id = ?, supervisor_id = ?, attendance_date = ?,
                    status = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO attendance
                    (student_id, supervisor_id, attendance_date, status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (attendance.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setAttendanceFields(statement, attendance);
                    statement.setLong(5, attendance.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, attendance.getId())) {
                        return attendance;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO attendance
                            (id, student_id, supervisor_id,
                             attendance_date, status)
                        VALUES (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, attendance.getId());
                    setAttendanceFields(statement, attendance, 2);
                    statement.executeUpdate();
                    return attendance;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setAttendanceFields(statement, attendance);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Attendance ID was not generated.");
                    }
                    attendance.setId(keys.getLong(1));
                }
            }

            return attendance;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save attendance: " + e.getMessage(), e);
        }
    }

    private void setAttendanceFields(
            PreparedStatement statement,
            Attendance attendance) throws SQLException {
        setAttendanceFields(statement, attendance, 1);
    }

    private void setAttendanceFields(
            PreparedStatement statement,
            Attendance attendance,
            int startIndex) throws SQLException {
        if (attendance.getStudentId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, attendance.getStudentId());
        }

        if (attendance.getSupervisorId() == null) {
            statement.setNull(startIndex + 1, Types.BIGINT);
        } else {
            statement.setLong(startIndex + 1, attendance.getSupervisorId());
        }

        if (attendance.getDate() == null) {
            statement.setNull(startIndex + 2, Types.DATE);
        } else {
            statement.setDate(
                    startIndex + 2,
                    Date.valueOf(attendance.getDate()));
        }

        if (attendance.getStatus() == null) {
            statement.setNull(startIndex + 3, Types.VARCHAR);
        } else {
            statement.setString(startIndex + 3, attendance.getStatus());
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM attendance WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Attendance mapAttendance(ResultSet result) throws SQLException {
        Object studentIdValue = result.getObject("student_id");
        Long studentId = studentIdValue == null
                ? null
                : ((Number) studentIdValue).longValue();

        Object supervisorIdValue = result.getObject("supervisor_id");
        Long supervisorId = supervisorIdValue == null
                ? null
                : ((Number) supervisorIdValue).longValue();

        Date attendanceDate = result.getDate("attendance_date");
        return new Attendance(
                result.getLong("id"),
                studentId,
                supervisorId,
                attendanceDate == null
                        ? null
                        : attendanceDate.toLocalDate(),
                result.getString("status"));
    }

    @Override
    public Optional<Attendance> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, attendance_date, status
                FROM attendance
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapAttendance(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find attendance by ID.", e);
        }
    }

    @Override
    public List<Attendance> findAll() {
        String sql = """
                SELECT id, student_id, supervisor_id, attendance_date, status
                FROM attendance
                ORDER BY id
                """;
        List<Attendance> attendanceRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                attendanceRecords.add(mapAttendance(result));
            }
            return attendanceRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve attendance records.", e);
        }
    }

    @Override
    public List<Attendance> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, attendance_date, status
                FROM attendance
                WHERE student_id = ?
                ORDER BY id
                """;
        List<Attendance> attendanceRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    attendanceRecords.add(mapAttendance(result));
                }
            }
            return attendanceRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find attendance by student ID.", e);
        }
    }

    @Override
    public List<Attendance> findBySupervisorId(Long supervisorId) {
        if (supervisorId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, attendance_date, status
                FROM attendance
                WHERE supervisor_id = ?
                ORDER BY id
                """;
        List<Attendance> attendanceRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, supervisorId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    attendanceRecords.add(mapAttendance(result));
                }
            }
            return attendanceRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find attendance by supervisor ID.", e);
        }
    }

    @Override
    public List<Attendance> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }

        String sql = """
                SELECT id, student_id, supervisor_id, attendance_date, status
                FROM attendance
                WHERE BINARY status = BINARY ?
                ORDER BY id
                """;
        List<Attendance> attendanceRecords = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    attendanceRecords.add(mapAttendance(result));
                }
            }
            return attendanceRecords;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find attendance by status.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM attendance WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete attendance record.", e);
        }
    }
}
