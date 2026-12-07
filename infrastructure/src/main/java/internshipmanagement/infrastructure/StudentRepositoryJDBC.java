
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
 * JDBC implementation of StudentRepository.
 * Stores student records permanently in MySQL.
 */
public class StudentRepositoryJDBC implements StudentRepository {

    /**
     * Saves a new student or updates an existing student.
     *
     * @param student the student to save
     * @return the saved student
     */
    @Override
    public Student save(Student student) {

        if (student == null) {
            throw new IllegalArgumentException(
                    "student must not be null"
            );
        }

        String updateSQL = """
                UPDATE students
                SET user_id = ?,
                    student_number = ?,
                    department_id = ?,
                    phone_number = ?,
                    academic_status = ?
                WHERE id = ?
                """;

        String insertSQL = """
                INSERT INTO students
                (user_id, student_number, department_id,
                 phone_number, academic_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (student.getId() != null) {

                try (PreparedStatement statement =
                             connection.prepareStatement(updateSQL)) {

                    setStudentParameters(statement, student);
                    statement.setLong(6, student.getId());

                    int rowsUpdated = statement.executeUpdate();

                    if (rowsUpdated > 0) {
                        return student;
                    }
                }

                // If the supplied ID does not exist, insert using that ID.
                String insertWithIdSQL = """
                        INSERT INTO students
                        (id, user_id, student_number, department_id,
                         phone_number, academic_status)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSQL)) {

                    statement.setLong(1, student.getId());
                    setStudentParameters(statement, student);
                    statement.executeUpdate();

                    return student;
                }

            } else {

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    setStudentParameters(statement, student);
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {
                            student.setId(keys.getLong(1));
                        } else {
                            throw new SQLException(
                                    "Student ID was not generated."
                            );
                        }
                    }
                }
            }

            return student;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save student: " + e.getMessage(), e
            );
        }
    }

    /**
     * Sets student fields on an SQL statement.
     */
    private void setStudentParameters(
            PreparedStatement statement,
            Student student
    ) throws SQLException {

        if (student.getUserId() == null) {
            statement.setNull(1, Types.BIGINT);
        } else {
            statement.setLong(1, student.getUserId());
        }

        statement.setString(2, student.getStudentNumber());

        if (student.getDepartmentId() == null) {
            statement.setNull(3, Types.BIGINT);
        } else {
            statement.setLong(3, student.getDepartmentId());
        }

        statement.setString(4, student.getPhoneNumber());
        statement.setString(5, student.getAcademicStatus());
    }

    /**
     * Converts a database row into a Student object.
     */
    private Student mapStudent(ResultSet result) throws SQLException {

        long userIdValue = result.getLong("user_id");
        Long userId = result.wasNull() ? null : userIdValue;

        long departmentIdValue = result.getLong("department_id");
        Long departmentId =
                result.wasNull() ? null : departmentIdValue;

        return new Student(
                result.getLong("id"),
                userId,
                result.getString("student_number"),
                departmentId,
                result.getString("phone_number"),
                result.getString("academic_status")
        );
    }

    /**
     * Finds a student by ID.
     */
    @Override
    public Optional<Student> findById(Long id) {

        if (id == null) {
            return Optional.empty();
        }

        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapStudent(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find student by ID.", e
            );
        }
    }

    /**
     * Retrieves all students.
     */
    @Override
    public List<Student> findAll() {

        String sql = "SELECT * FROM students ORDER BY id";

        List<Student> students = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                students.add(mapStudent(result));
            }

            return students;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve students.", e
            );
        }
    }

    /**
     * Finds a student by student number.
     */
    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {

        if (studentNumber == null) {
            return Optional.empty();
        }

        String sql =
                "SELECT * FROM students WHERE student_number = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentNumber);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapStudent(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find student by student number.", e
            );
        }
    }

    /**
     * Retrieves students belonging to a department.
     */
    @Override
    public List<Student> findByDepartmentId(Long departmentId) {

        if (departmentId == null) {
            return List.of();
        }

        String sql =
                "SELECT * FROM students WHERE department_id = ? ORDER BY id";

        List<Student> students = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, departmentId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    students.add(mapStudent(result));
                }
            }

            return students;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find students by department.", e
            );
        }
    }

    /**
     * Checks whether a student number exists.
     */
    @Override
    public boolean existsByStudentNumber(String studentNumber) {

        if (studentNumber == null) {
            return false;
        }

        String sql = """
                SELECT EXISTS(
                    SELECT 1 FROM students
                    WHERE student_number = ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, studentNumber);

            try (ResultSet result = statement.executeQuery()) {

                return result.next() && result.getBoolean(1);
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to check student number.", e
            );
        }
    }

    /**
     * Deletes a student by ID.
     */
    @Override
    public void deleteById(Long id) {

        if (id == null) {
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete student.", e
            );
        }
    }
}
