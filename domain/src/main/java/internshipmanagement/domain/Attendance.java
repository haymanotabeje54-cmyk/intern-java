package internshipmanagement.domain;

import java.time.LocalDate;

/**
 * Represents a student's attendance record recorded by a company supervisor.
 */
public class Attendance {
    private Long id;
    private Long studentId;
    private Long supervisorId;
    private LocalDate date;
    private String status;

    /**
     * Creates an attendance record with no field values.
     */
    public Attendance() {
    }

    /**
     * Creates an attendance record with the supplied field values.
     *
     * @param id the attendance identifier, or {@code null} if not assigned
     * @param studentId the student identifier, or {@code null} if not assigned
     * @param supervisorId the supervisor identifier, or {@code null} if not assigned
     * @param date the attendance date, or {@code null} if not provided
     * @param status the attendance status, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied identifier is negative or status is blank
     */
    public Attendance(Long id, Long studentId, Long supervisorId, LocalDate date, String status) {
        setId(id);
        setStudentId(studentId);
        setSupervisorId(supervisorId);
        setDate(date);
        setStatus(status);
    }

    /**
     * Returns the attendance identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the attendance identifier.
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
     * Returns the student identifier.
     *
     * @return the student identifier, or {@code null} if not assigned
     */
    public Long getStudentId() {
        return studentId;
    }

    /**
     * Sets the student identifier.
     *
     * @param studentId the student identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setStudentId(Long studentId) {
        if (studentId != null && studentId < 0) {
            throw new IllegalArgumentException("studentId must not be negative");
        }
        this.studentId = studentId;
    }

    /**
     * Returns the supervisor identifier.
     *
     * @return the supervisor identifier, or {@code null} if not assigned
     */
    public Long getSupervisorId() {
        return supervisorId;
    }

    /**
     * Sets the supervisor identifier.
     *
     * @param supervisorId the supervisor identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setSupervisorId(Long supervisorId) {
        if (supervisorId != null && supervisorId < 0) {
            throw new IllegalArgumentException("supervisorId must not be negative");
        }
        this.supervisorId = supervisorId;
    }

    /**
     * Returns the attendance date.
     *
     * @return the date, or {@code null} if not provided
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Sets the attendance date.
     *
     * @param date the date, or {@code null} if not provided
     */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /**
     * Returns the attendance status.
     *
     * @return the status, or {@code null} if not provided
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the attendance status.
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
     * Returns a string representation of this attendance record.
     *
     * @return the attendance ID, student ID, supervisor ID, date, and status
     */
    @Override
    public String toString() {
        return "Attendance{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", supervisorId=" + supervisorId +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
}
