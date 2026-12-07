package internshipmanagement.domain;

import java.time.LocalDateTime;

/**
 * Represents a system notification sent to a user.
 */
public class Notification {
    private Long id;
    private Long userId;
    private String message;
    private LocalDateTime date;
    private String status;

    /**
     * Creates a notification with no field values.
     */
    public Notification() {
    }

    /**
     * Creates a notification with the supplied field values.
     *
     * @param id the notification identifier, or {@code null} if not assigned
     * @param userId the user identifier, or {@code null} if not assigned
     * @param message the notification message, or {@code null} if not provided
     * @param date the notification date, or {@code null} if not provided
     * @param status the notification status, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied identifier is negative or a supplied string is blank
     */
    public Notification(Long id, Long userId, String message, LocalDateTime date, String status) {
        setId(id);
        setUserId(userId);
        setMessage(message);
        setDate(date);
        setStatus(status);
    }

    /**
     * Returns the notification identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the notification identifier.
     *
     * @param id the identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setId(Long id) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
        this.id = id;
    }

    /**
     * Returns the user identifier.
     *
     * @return the user identifier, or {@code null} if not assigned
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user identifier.
     *
     * @param userId the user identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setUserId(Long userId) {
        if (userId != null && userId < 0) {
            throw new IllegalArgumentException("userId must not be negative");
        }
        this.userId = userId;
    }

    /**
     * Returns the notification message.
     *
     * @return the message, or {@code null} if not provided
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the notification message.
     *
     * @param message the message, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied message is blank
     */
    public void setMessage(String message) {
        if (message != null && message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank when provided");
        }
        this.message = message;
    }

    /**
     * Returns the notification date and time.
     *
     * @return the date and time, or {@code null} if not provided
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Sets the notification date and time.
     *
     * @param date the date and time, or {@code null} if not provided
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /**
     * Returns the notification status.
     *
     * @return the status, or {@code null} if not provided
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the notification status.
     *
     * @param status the status, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied status is blank
     */
    public void setStatus(String status) {
        if (status != null && status.isBlank()) {
            throw new IllegalArgumentException("status must not be blank when provided");
        }
        this.status = status;
    }

    /**
     * Returns a string representation of this notification.
     *
     * @return the notification ID, user ID, message, date, and status
     */
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId=" + userId +
                ", message='" + message + '\'' +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
}
