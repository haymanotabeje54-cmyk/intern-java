package internshipmanagement.domain;

/**
 * Represents a student's weekly work plan submitted for mentor review.
 */
public class WorkPlan {
    private Long id;
    private Long studentId;
    private Long mentorId;
    private Integer week;
    private String file;
    private String status;

    /**
     * Creates a work plan with no field values.
     */
    public WorkPlan() {
    }

    /**
     * Creates a work plan with the supplied field values.
     *
     * @param id the plan identifier, or {@code null} if not assigned
     * @param studentId the student identifier, or {@code null} if not assigned
     * @param mentorId the mentor identifier, or {@code null} if not assigned
     * @param week the plan week, or {@code null} if not provided
     * @param file the file reference, or {@code null} if not provided
     * @param status the plan status, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied ID is negative, week is not positive, or file/status is blank
     */
    public WorkPlan(Long id, Long studentId, Long mentorId, Integer week, String file, String status) {
        setId(id);
        setStudentId(studentId);
        setMentorId(mentorId);
        setWeek(week);
        setFile(file);
        setStatus(status);
    }

    /**
     * Returns the work plan identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the work plan identifier.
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
     * Returns the mentor identifier.
     *
     * @return the mentor identifier, or {@code null} if not assigned
     */
    public Long getMentorId() {
        return mentorId;
    }

    /**
     * Sets the mentor identifier.
     *
     * @param mentorId the mentor identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setMentorId(Long mentorId) {
        if (mentorId != null && mentorId < 0) {
            throw new IllegalArgumentException("mentorId must not be negative");
        }
        this.mentorId = mentorId;
    }

    /**
     * Returns the work plan week.
     *
     * @return the week, or {@code null} if not provided
     */
    public Integer getWeek() {
        return week;
    }

    /**
     * Sets the work plan week.
     *
     * @param week the week, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied week is not greater than zero
     */
    public void setWeek(Integer week) {
        if (week != null && week <= 0) {
            throw new IllegalArgumentException("week must be greater than zero");
        }
        this.week = week;
    }

    /**
     * Returns the work plan file reference.
     *
     * @return the file reference, or {@code null} if not provided
     */
    public String getFile() {
        return file;
    }

    /**
     * Sets the work plan file reference.
     *
     * @param file the file reference, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied value is blank
     */
    public void setFile(String file) {
        if (file != null && file.isBlank()) {
            throw new IllegalArgumentException("file must not be blank when provided");
        }
        this.file = file;
    }

    /**
     * Returns the work plan status.
     *
     * @return the status, or {@code null} if not provided
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the work plan status.
     *
     * @param status the status, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied value is blank
     */
    public void setStatus(String status) {
        if (status != null && status.isBlank()) {
            throw new IllegalArgumentException("status must not be blank when provided");
        }
        this.status = status;
    }

    /**
     * Returns a string representation of this work plan.
     *
     * @return the plan ID, student ID, mentor ID, week, file, and status
     */
    @Override
    public String toString() {
        return "WorkPlan{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", mentorId=" + mentorId +
                ", week=" + week +
                ", file='" + file + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
