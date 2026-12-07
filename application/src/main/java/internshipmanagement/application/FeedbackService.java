package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides feedback-related application operations.
 */
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;

    /**
     * Creates a feedback service using the supplied repository.
     *
     * @param feedbackRepository the feedback repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public FeedbackService(FeedbackRepository feedbackRepository) {
        if (feedbackRepository == null) {
            throw new IllegalArgumentException("feedbackRepository must not be null");
        }
        this.feedbackRepository = feedbackRepository;
    }

    /**
     * Creates feedback.
     *
     * @param feedback the feedback to create
     * @return the saved feedback
     */
    public Feedback createFeedback(Feedback feedback) {
        validateFeedback(feedback);
        return feedbackRepository.save(feedback);
    }

    /**
     * Finds feedback by its identifier.
     *
     * @param id the feedback identifier
     * @return the matching feedback, if found
     */
    public Optional<Feedback> findById(Long id) {
        validateId(id);
        return feedbackRepository.findById(id);
    }

    /**
     * Retrieves all feedback records.
     *
     * @return all feedback records
     */
    public List<Feedback> findAll() {
        return feedbackRepository.findAll();
    }

    /**
     * Retrieves feedback associated with a work plan.
     *
     * @param workPlanId the work plan identifier
     * @return the matching feedback records
     */
    public List<Feedback> findByWorkPlanId(Long workPlanId) {
        validateOptionalId(workPlanId, "workPlanId");
        return feedbackRepository.findByWorkPlanId(workPlanId);
    }

    /**
     * Retrieves feedback provided by a mentor.
     *
     * @param mentorId the mentor identifier
     * @return the matching feedback records
     */
    public List<Feedback> findByMentorId(Long mentorId) {
        validateOptionalId(mentorId, "mentorId");
        return feedbackRepository.findByMentorId(mentorId);
    }

    /**
     * Updates existing feedback.
     *
     * @param feedback the feedback to update
     * @return the saved feedback
     */
    public Feedback updateFeedback(Feedback feedback) {
        validateFeedback(feedback);
        if (feedback.getId() == null) {
            throw new IllegalArgumentException("feedback id must not be null");
        }

        Optional<Feedback> existingFeedback =
                feedbackRepository.findById(feedback.getId());
        if (existingFeedback.isEmpty()) {
            throw new IllegalArgumentException("feedback not found");
        }

        Feedback storedFeedback = existingFeedback.get();
        storedFeedback.setPlanId(feedback.getPlanId());
        storedFeedback.setMentorId(feedback.getMentorId());
        storedFeedback.setComments(feedback.getComments());
        return feedbackRepository.save(storedFeedback);
    }

    /**
     * Deletes feedback by its identifier.
     *
     * @param id the feedback identifier
     */
    public void deleteFeedback(Long id) {
        validateId(id);
        feedbackRepository.deleteById(id);
    }

    private void validateFeedback(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("feedback must not be null");
        }
        if (feedback.getId() != null) {
            feedback.setId(feedback.getId());
        }
        if (feedback.getPlanId() != null) {
            feedback.setPlanId(feedback.getPlanId());
        }
        if (feedback.getMentorId() != null) {
            feedback.setMentorId(feedback.getMentorId());
        }
        feedback.setComments(feedback.getComments());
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
}
