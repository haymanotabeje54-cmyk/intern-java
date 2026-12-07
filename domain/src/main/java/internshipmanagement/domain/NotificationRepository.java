package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Notification} records.
 */
public interface NotificationRepository {

    /**
     * Saves a new notification or updates an existing notification.
     *
     * @param notification the notification to save
     * @return the saved notification
     */
    Notification save(Notification notification);

    /**
     * Finds a notification by its identifier.
     *
     * @param id the notification identifier
     * @return an optional containing the notification if found
     */
    Optional<Notification> findById(Long id);

    /**
     * Retrieves all notifications.
     *
     * @return all notifications
     */
    List<Notification> findAll();

    /**
     * Retrieves notifications associated with a user.
     *
     * @param userId the user identifier
     * @return the notifications associated with the user
     */
    List<Notification> findByUserId(Long userId);

    /**
     * Retrieves notifications with the specified status.
     *
     * @param status the notification status
     * @return the notifications with the status
     */
    List<Notification> findByStatus(String status);

    /**
     * Deletes a notification by its identifier.
     *
     * @param id the notification identifier
     */
    void deleteById(Long id);
}
