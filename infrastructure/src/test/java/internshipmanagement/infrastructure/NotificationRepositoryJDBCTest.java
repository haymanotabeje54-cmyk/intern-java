package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Runs integration checks for {@link NotificationRepositoryJDBC} against MySQL.
 */
public class NotificationRepositoryJDBCTest {

    public static void main(String[] args) {
        UserRepositoryJDBC userRepository = new UserRepositoryJDBC();
        NotificationRepositoryJDBC notificationRepository =
                new NotificationRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        User user = new User(
                null,
                "JDBC Notification Test User",
                "jdbc-notification-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");
        Long userId = null;
        List<Long> notificationIds = new ArrayList<>();

        try {
            userId = userRepository.save(user).getId();
            require(userId != null, "User ID was not generated.");
            System.out.println("1. Save temporary user: SUCCESS");
            System.out.println("2. Initialize notification repository: SUCCESS");

            LocalDateTime initialDate =
                    LocalDateTime.of(2026, 12, 1, 10, 15, 30);
            Notification firstNotification = new Notification(
                    null,
                    userId,
                    "Initial notification " + uniqueSuffix,
                    initialDate,
                    "TEST_UNREAD");
            notificationRepository.save(firstNotification);
            Long firstNotificationId = firstNotification.getId();
            require(firstNotificationId != null,
                    "Notification ID was not generated.");
            notificationIds.add(firstNotificationId);
            System.out.println("3. Save notification with generated ID: SUCCESS");

            Notification foundById = notificationRepository
                    .findById(firstNotificationId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Notification not found by ID."));
            requireNotificationsEqual(firstNotification, foundById);
            System.out.println("4. Find notification by ID and verify every field: SUCCESS");

            require(containsId(
                            notificationRepository.findAll(),
                            firstNotificationId),
                    "Notification was not included in findAll().");
            System.out.println("5. Find all notifications: SUCCESS");

            require(containsId(
                            notificationRepository.findByUserId(userId),
                            firstNotificationId),
                    "Notification was not found by user ID.");
            System.out.println("6. Find notifications by user ID: SUCCESS");

            require(containsId(
                            notificationRepository.findByStatus("TEST_UNREAD"),
                            firstNotificationId),
                    "Notification was not found by status.");
            System.out.println("7. Find notifications by status: SUCCESS");

            Notification secondNotification = new Notification(
                    null,
                    userId,
                    "Second notification " + uniqueSuffix,
                    LocalDateTime.of(2026, 12, 1, 11, 42, 17),
                    "TEST_UNREAD");
            notificationRepository.save(secondNotification);
            Long secondNotificationId = secondNotification.getId();
            require(secondNotificationId != null,
                    "Second notification ID was not generated.");
            notificationIds.add(secondNotificationId);
            List<Notification> notificationsForUser =
                    notificationRepository.findByUserId(userId);
            require(containsId(notificationsForUser, firstNotificationId)
                            && containsId(
                                    notificationsForUser,
                                    secondNotificationId),
                    "Multiple notifications for the user were not retained.");
            System.out.println("8. Save multiple notifications for one user: SUCCESS");

            LocalDateTime updatedDate =
                    LocalDateTime.of(2026, 12, 2, 18, 47, 23);
            firstNotification.setMessage(
                    "Updated notification " + uniqueSuffix);
            firstNotification.setDate(updatedDate);
            firstNotification.setStatus("TEST_READ");
            notificationRepository.save(firstNotification);

            Notification updatedNotification = notificationRepository
                    .findById(firstNotificationId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Updated notification was not found."));
            requireNotificationsEqual(firstNotification, updatedNotification);
            require(updatedDate.equals(updatedNotification.getDate()),
                    "Updated LocalDateTime date or time did not persist.");
            require(containsId(
                            notificationRepository.findByStatus("TEST_READ"),
                            firstNotificationId),
                    "Updated notification was not found by its new status.");
            System.out.println("9. Update message, date/time, and status: SUCCESS");

            Notification notificationWithoutUser = new Notification(
                    null,
                    null,
                    "Notification without a user " + uniqueSuffix,
                    LocalDateTime.of(2026, 12, 3, 9, 8, 7),
                    "TEST_ORPHAN");
            notificationRepository.save(notificationWithoutUser);
            Long notificationWithoutUserId =
                    notificationWithoutUser.getId();
            require(notificationWithoutUserId != null,
                    "Notification with null user ID was not saved.");
            notificationIds.add(notificationWithoutUserId);
            Notification foundWithoutUser = notificationRepository
                    .findById(notificationWithoutUserId)
                    .orElseThrow(() ->
                            new AssertionError(
                                    "Notification with null user ID was not found."));
            requireNotificationsEqual(notificationWithoutUser, foundWithoutUser);
            System.out.println("10. Save and retrieve notification with null user ID: SUCCESS");

            require(notificationRepository.findByUserId(null).isEmpty(),
                    "findByUserId(null) should return an empty list.");
            System.out.println("11. Search with null user ID: SUCCESS");

            for (Long notificationId : notificationIds) {
                notificationRepository.deleteById(notificationId);
                require(notificationRepository
                                .findById(notificationId)
                                .isEmpty(),
                        "Notification still exists after deletion.");
            }
            require(notificationRepository.findByUserId(userId).isEmpty(),
                    "Temporary user still has notifications after deletion.");
            notificationIds.clear();
            System.out.println("12. Delete test notifications and verify deletion: SUCCESS");
        } finally {
            RuntimeException cleanupFailure = null;
            for (Long notificationId : notificationIds) {
                cleanupFailure = runCleanup(
                        () -> notificationRepository.deleteById(notificationId),
                        cleanupFailure);
            }
            if (userId != null) {
                Long cleanupUserId = userId;
                cleanupFailure = runCleanup(
                        () -> userRepository.deleteById(cleanupUserId),
                        cleanupFailure);
            }
            if (cleanupFailure != null) {
                throw cleanupFailure;
            }
        }

        System.out.println("ALL NOTIFICATION JDBC CHECKS PASSED!");
    }

    private static boolean containsId(
            List<Notification> notifications,
            Long id) {
        return notifications.stream()
                .anyMatch(notification -> id.equals(notification.getId()));
    }

    private static void requireNotificationsEqual(
            Notification expected,
            Notification actual) {
        require(expected.getId().equals(actual.getId())
                        && java.util.Objects.equals(
                                expected.getUserId(), actual.getUserId())
                        && java.util.Objects.equals(
                                expected.getMessage(), actual.getMessage())
                        && java.util.Objects.equals(
                                expected.getDate(), actual.getDate())
                        && java.util.Objects.equals(
                                expected.getStatus(), actual.getStatus()),
                "Notification fields did not match.");
    }

    private static RuntimeException runCleanup(
            Runnable cleanup,
            RuntimeException failure) {
        try {
            cleanup.run();
        } catch (RuntimeException cleanupError) {
            if (failure == null) {
                return cleanupError;
            }
            failure.addSuppressed(cleanupError);
        }
        return failure;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
