package internshipmanagement.domain;

import java.time.LocalDate;

/**
 * Represents a company supervisor's evaluation of an assigned student.
 */
public class CompanyEvaluation {
    private Long id;
    private Long studentId;
    private Long supervisorId;
    private LocalDate evaluationDate;
    private String scores;
    private String feedback;

    /**
     * Creates a company evaluation with no field values.
     */
    public CompanyEvaluation() {
    }

    /**
     * Creates a company evaluation with the supplied field values.
     *
     * @param id the evaluation identifier, or {@code null} if not assigned
     * @param studentId the student identifier, or {@code null} if not assigned
     * @param supervisorId the supervisor identifier, or {@code null} if not assigned
     * @param evaluationDate the evaluation date, or {@code null} if not provided
     * @param scores the evaluation scores, or {@code null} if not provided
     * @param feedback written feedback, or {@code null} if not provided
     * @throws IllegalArgumentException if a supplied identifier is negative or a supplied string is blank
     */
    public CompanyEvaluation(Long id, Long studentId, Long supervisorId, LocalDate evaluationDate,
                             String scores, String feedback) {
        setId(id);
        setStudentId(studentId);
        setSupervisorId(supervisorId);
        setEvaluationDate(evaluationDate);
        setScores(scores);
        setFeedback(feedback);
    }

    /**
     * Returns the evaluation identifier.
     *
     * @return the identifier, or {@code null} if not assigned
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the evaluation identifier.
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
     * Returns the evaluation date.
     *
     * @return the evaluation date, or {@code null} if not provided
     */
    public LocalDate getEvaluationDate() {
        return evaluationDate;
    }

    /**
     * Sets the evaluation date.
     *
     * @param evaluationDate the evaluation date, or {@code null} if not provided
     */
    public void setEvaluationDate(LocalDate evaluationDate) {
        this.evaluationDate = evaluationDate;
    }

    /**
     * Returns the evaluation scores.
     *
     * @return the scores, or {@code null} if not provided
     */
    public String getScores() {
        return scores;
    }

    /**
     * Sets the evaluation scores.
     *
     * @param scores the scores, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied scores are blank
     */
    public void setScores(String scores) {
        if (scores != null && scores.isBlank()) {
            throw new IllegalArgumentException("scores must not be blank when provided");
        }
        this.scores = scores;
    }

    /**
     * Returns the written feedback.
     *
     * @return the feedback, or {@code null} if not provided
     */
    public String getFeedback() {
        return feedback;
    }

    /**
     * Sets the written feedback.
     *
     * @param feedback the feedback, or {@code null} if not provided
     * @throws IllegalArgumentException if the supplied feedback is blank
     */
    public void setFeedback(String feedback) {
        if (feedback != null && feedback.isBlank()) {
            throw new IllegalArgumentException("feedback must not be blank when provided");
        }
        this.feedback = feedback;
    }

    /**
     * Returns a string representation of this company evaluation.
     *
     * @return the evaluation ID, student ID, supervisor ID, date, scores, and feedback
     */
    @Override
    public String toString() {
        return "CompanyEvaluation{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", supervisorId=" + supervisorId +
                ", evaluationDate=" + evaluationDate +
                ", scores='" + scores + '\'' +
                ", feedback='" + feedback + '\'' +
                '}';
    }
}
