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
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link NotificationRepository}.
 * Stores notification records permanently in MySQL.
 */
public class NotificationRepositoryJDBC implements NotificationRepository {

    @Override
    public Notification save(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException(
                    "notification must not be null");
        }

        String updateSql = """
                UPDATE notifications
                SET user_id = ?, message = ?, notification_date = ?, status = ?
                WHERE id = ?
                """;
        String insertSql = """
                INSERT INTO notifications
                    (user_id, message, notification_date, status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            if (notification.getId() != null) {
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {
                    setNotificationFields(statement, notification);
                    statement.setLong(5, notification.getId());

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0
                            || existsById(connection, notification.getId())) {
                        return notification;
                    }
                }

                String insertWithIdSql = """
                        INSERT INTO notifications
                            (id, user_id, message, notification_date, status)
                        VALUES (?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement statement =
                             connection.prepareStatement(insertWithIdSql)) {
                    statement.setLong(1, notification.getId());
                    setNotificationFields(statement, notification, 2);
                    statement.executeUpdate();
                    return notification;
                }
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 insertSql,
                                 Statement.RETURN_GENERATED_KEYS)) {
                setNotificationFields(statement, notification);
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Notification ID was not generated.");
                    }
                    notification.setId(keys.getLong(1));
                }
            }

            return notification;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save notification: " + e.getMessage(), e);
        }
    }

    private void setNotificationFields(
            PreparedStatement statement,
            Notification notification) throws SQLException {
        setNotificationFields(statement, notification, 1);
    }

    private void setNotificationFields(
            PreparedStatement statement,
            Notification notification,
            int startIndex) throws SQLException {
        if (notification.getUserId() == null) {
            statement.setNull(startIndex, Types.BIGINT);
        } else {
            statement.setLong(startIndex, notification.getUserId());
        }

        if (notification.getMessage() == null) {
            statement.setNull(startIndex + 1, Types.LONGVARCHAR);
        } else {
            statement.setString(startIndex + 1, notification.getMessage());
        }

        if (notification.getDate() == null) {
            statement.setNull(startIndex + 2, Types.TIMESTAMP);
        } else {
            statement.setTimestamp(
                    startIndex + 2,
                    Timestamp.valueOf(notification.getDate()));
        }

        if (notification.getStatus() == null) {
            statement.setNull(startIndex + 3, Types.VARCHAR);
        } else {
            statement.setString(startIndex + 3, notification.getStatus());
        }
    }

    private boolean existsById(Connection connection, Long id)
            throws SQLException {
        String sql = "SELECT 1 FROM notifications WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private Notification mapNotification(ResultSet result)
            throws SQLException {
        Object userIdValue = result.getObject("user_id");
        Long userId = userIdValue == null
                ? null
                : ((Number) userIdValue).longValue();
        Timestamp notificationDate =
                result.getTimestamp("notification_date");

        return new Notification(
                result.getLong("id"),
                userId,
                result.getString("message"),
                notificationDate == null
                        ? null
                        : notificationDate.toLocalDateTime(),
                result.getString("status"));
    }

    @Override
    public Optional<Notification> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, user_id, message, notification_date, status
                FROM notifications
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(mapNotification(result))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find notification by ID.", e);
        }
    }

    @Override
    public List<Notification> findAll() {
        String sql = """
                SELECT id, user_id, message, notification_date, status
                FROM notifications
                ORDER BY id
                """;
        List<Notification> notifications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                notifications.add(mapNotification(result));
            }
            return notifications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve notifications.", e);
        }
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }

        String sql = """
                SELECT id, user_id, message, notification_date, status
                FROM notifications
                WHERE user_id = ?
                ORDER BY id
                """;
        List<Notification> notifications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }
            return notifications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find notifications by user ID.", e);
        }
    }

    @Override
    public List<Notification> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }

        String sql = """
                SELECT id, user_id, message, notification_date, status
                FROM notifications
                WHERE status = ?
                ORDER BY id
                """;
        List<Notification> notifications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }
            return notifications;
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to find notifications by status.", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            return;
        }

        String sql = "DELETE FROM notifications WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete notification.", e);
        }
    }
}
