package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides notification-related application operations.
 */
public class NotificationService {
    private final NotificationRepository notificationRepository;

    /**
     * Creates a notification service using the supplied repository.
     *
     * @param notificationRepository the notification repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public NotificationService(NotificationRepository notificationRepository) {
        if (notificationRepository == null) {
            throw new IllegalArgumentException("notificationRepository must not be null");
        }
        this.notificationRepository = notificationRepository;
    }

    /**
     * Creates a notification.
     *
     * @param notification the notification to create
     * @return the saved notification
     */
    public Notification createNotification(Notification notification) {
        validateNotification(notification);
        return notificationRepository.save(notification);
    }

    /**
     * Finds a notification by its identifier.
     *
     * @param id the notification identifier
     * @return the matching notification, if found
     */
    public Optional<Notification> findById(Long id) {
        validateId(id);
        return notificationRepository.findById(id);
    }

    /**
     * Retrieves all notifications.
     *
     * @return all notifications
     */
    public List<Notification> findAll() {
        return notificationRepository.findAll();
    }

    /**
     * Retrieves notifications associated with a user.
     *
     * @param userId the user identifier
     * @return the matching notifications
     */
    public List<Notification> findByUserId(Long userId) {
        validateOptionalId(userId, "userId");
        return notificationRepository.findByUserId(userId);
    }

    /**
     * Retrieves notifications with the specified status.
     *
     * @param status the notification status
     * @return the matching notifications
     */
    public List<Notification> findByStatus(String status) {
        validateStatus(status);
        return notificationRepository.findByStatus(status);
    }

    /**
     * Updates an existing notification.
     *
     * @param notification the notification to update
     * @return the saved notification
     */
    public Notification updateNotification(Notification notification) {
        validateNotification(notification);
        if (notification.getId() == null) {
            throw new IllegalArgumentException("notification id must not be null");
        }

        Optional<Notification> existingNotification =
                notificationRepository.findById(notification.getId());
        if (existingNotification.isEmpty()) {
            throw new IllegalArgumentException("notification not found");
        }

        Notification storedNotification = existingNotification.get();
        storedNotification.setUserId(notification.getUserId());
        storedNotification.setMessage(notification.getMessage());
        storedNotification.setDate(notification.getDate());
        storedNotification.setStatus(notification.getStatus());
        return notificationRepository.save(storedNotification);
    }

    /**
     * Deletes a notification by its identifier.
     *
     * @param id the notification identifier
     */
    public void deleteNotification(Long id) {
        validateId(id);
        notificationRepository.deleteById(id);
    }

    private void validateNotification(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("notification must not be null");
        }
        if (notification.getId() != null) {
            notification.setId(notification.getId());
        }
        if (notification.getUserId() != null) {
            notification.setUserId(notification.getUserId());
        }
        notification.setMessage(notification.getMessage());
        notification.setDate(notification.getDate());
        notification.setStatus(notification.getStatus());
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }

    private void validateStatus(String status) {
        if (status != null && status.isBlank()) {
            throw new IllegalArgumentException("status must not be blank when provided");
        }
    }
}
