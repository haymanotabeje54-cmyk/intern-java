package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link NotificationRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class NotificationRepositoryImpl implements NotificationRepository {
    private final Map<Long, Notification> notifications = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new notification or updates an existing notification.
     *
     * @param notification the notification to save
     * @return the saved notification
     * @throws IllegalArgumentException if notification is {@code null}
     * @throws IllegalStateException if no notification identifiers remain
     */
    @Override
    public synchronized Notification save(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("notification must not be null");
        }

        Long id = notification.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No notification identifiers remain");
            }
            while (notifications.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No notification identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            notification.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        notifications.put(id, notification);
        return notification;
    }

    /**
     * Finds a notification by its identifier.
     *
     * @param id the notification identifier
     * @return an optional containing the notification if found
     */
    @Override
    public synchronized Optional<Notification> findById(Long id) {
        return Optional.ofNullable(notifications.get(id));
    }

    /**
     * Retrieves all notifications in insertion order.
     *
     * @return a snapshot list of all notifications
     */
    @Override
    public synchronized List<Notification> findAll() {
        return new ArrayList<>(notifications.values());
    }

    /**
     * Retrieves notifications associated with a user.
     *
     * @param userId the user identifier
     * @return a list of matching notifications in insertion order
     */
    @Override
    public synchronized List<Notification> findByUserId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        List<Notification> matchingNotifications = new ArrayList<>();
        for (Notification notification : notifications.values()) {
            if (userId.equals(notification.getUserId())) {
                matchingNotifications.add(notification);
            }
        }
        return matchingNotifications;
    }

    /**
     * Retrieves notifications with the specified status.
     *
     * @param status the notification status
     * @return a list of matching notifications in insertion order
     */
    @Override
    public synchronized List<Notification> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }
        List<Notification> matchingNotifications = new ArrayList<>();
        for (Notification notification : notifications.values()) {
            if (status.equals(notification.getStatus())) {
                matchingNotifications.add(notification);
            }
        }
        return matchingNotifications;
    }

    /**
     * Deletes a notification by its identifier. Does nothing if no matching
     * notification exists.
     *
     * @param id the notification identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        notifications.remove(id);
    }
}
