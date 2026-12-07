package internshipmanagement.domain;

/**
 * Represents comments provided by a mentor when reviewing a student's work plan.
 */
public class Feedback {
    private Long id;
    private Long planId;
    private Long mentorId;
    private String comments;

    /**
     * Creates feedback with no field values.
     */
    public Feedback() {
    }

    /**
     * Creates feedback with the supplied field values.
     *
     * @param id the feedback identifier, or {@code null} if not assigned
     * @param planId the work plan identifier, or {@code null} if not assigned
     * @param mentorId the mentor identifier, or {@code null} if not assigned
     * @param comments the feedback comments, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied identifier is negative or comments are blank
     */
    public Feedback(Long id, Long planId, Long mentorId, String comments) {
        setId(id);
        setPlanId(planId);
        setMentorId(mentorId);
        setComments(comments);
    }

    /**
     * Returns the feedback identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the feedback identifier.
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
     * Returns the work plan identifier.
     *
     * @return the work plan identifier, or {@code null} if not assigned
     */
    public Long getPlanId() {
        return planId;
    }

    /**
     * Sets the work plan identifier.
     *
     * @param planId the work plan identifier, or {@code null} if not assigned
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setPlanId(Long planId) {
        if (planId != null && planId < 0) {
            throw new IllegalArgumentException("planId must not be negative");
        }
        this.planId = planId;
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
     * Returns the feedback comments.
     *
     * @return the comments, or {@code null} if not provided
     */
    public String getComments() {
        return comments;
    }

    /**
     * Sets the feedback comments.
     *
     * @param comments the comments, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied comments are blank
     */
    public void setComments(String comments) {
        if (comments != null && comments.isBlank()) {
            throw new IllegalArgumentException("comments must not be blank when provided");
        }
        this.comments = comments;
    }

    /**
     * Returns a string representation of this feedback.
     *
     * @return the feedback ID, work plan ID, mentor ID, and comments
     */
    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", planId=" + planId +
                ", mentorId=" + mentorId +
                ", comments='" + comments + '\'' +
                '}';
    }
}
