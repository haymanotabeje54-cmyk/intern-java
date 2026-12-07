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
 * In-memory implementation of {@link FeedbackRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class FeedbackRepositoryImpl implements FeedbackRepository {
    private final Map<Long, Feedback> feedbackRecords = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves new feedback or updates existing feedback.
     *
     * @param feedback the feedback to save
     * @return the saved feedback
     * @throws IllegalArgumentException if feedback is {@code null}
     * @throws IllegalStateException if no feedback identifiers remain
     */
    @Override
    public synchronized Feedback save(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("feedback must not be null");
        }

        Long id = feedback.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No feedback identifiers remain");
            }
            while (feedbackRecords.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No feedback identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            feedback.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        feedbackRecords.put(id, feedback);
        return feedback;
    }

    /**
     * Finds feedback by its identifier.
     *
     * @param id the feedback identifier
     * @return an optional containing the feedback if found
     */
    @Override
    public synchronized Optional<Feedback> findById(Long id) {
        return Optional.ofNullable(feedbackRecords.get(id));
    }

    /**
     * Retrieves all feedback records in insertion order.
     *
     * @return a snapshot list of all feedback records
     */
    @Override
    public synchronized List<Feedback> findAll() {
        return new ArrayList<>(feedbackRecords.values());
    }

    /**
     * Retrieves feedback associated with a work plan.
     *
     * @param workPlanId the work plan identifier
     * @return a list of matching feedback records in insertion order
     */
    @Override
    public synchronized List<Feedback> findByWorkPlanId(Long workPlanId) {
        if (workPlanId == null) {
            return List.of();
        }
        List<Feedback> matchingFeedback = new ArrayList<>();
        for (Feedback feedback : feedbackRecords.values()) {
            if (workPlanId.equals(feedback.getPlanId())) {
                matchingFeedback.add(feedback);
            }
        }
        return matchingFeedback;
    }

    /**
     * Retrieves feedback provided by a mentor.
     *
     * @param mentorId the mentor identifier
     * @return a list of matching feedback records in insertion order
     */
    @Override
    public synchronized List<Feedback> findByMentorId(Long mentorId) {
        if (mentorId == null) {
            return List.of();
        }
        List<Feedback> matchingFeedback = new ArrayList<>();
        for (Feedback feedback : feedbackRecords.values()) {
            if (mentorId.equals(feedback.getMentorId())) {
                matchingFeedback.add(feedback);
            }
        }
        return matchingFeedback;
    }

    /**
     * Deletes feedback by its identifier. Does nothing if no matching feedback
     * exists.
     *
     * @param id the feedback identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        feedbackRecords.remove(id);
    }
}
