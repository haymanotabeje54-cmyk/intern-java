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
 * In-memory implementation of {@link WorkPlanRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class WorkPlanRepositoryImpl implements WorkPlanRepository {
    private final Map<Long, WorkPlan> workPlans = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new work plan or updates an existing work plan.
     *
     * @param workPlan the work plan to save
     * @return the saved work plan
     * @throws IllegalArgumentException if workPlan is {@code null}
     * @throws IllegalStateException if no work plan identifiers remain
     */
    @Override
    public synchronized WorkPlan save(WorkPlan workPlan) {
        if (workPlan == null) {
            throw new IllegalArgumentException("workPlan must not be null");
        }

        Long id = workPlan.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No work plan identifiers remain");
            }
            while (workPlans.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No work plan identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            workPlan.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        workPlans.put(id, workPlan);
        return workPlan;
    }

    /**
     * Finds a work plan by its identifier.
     *
     * @param id the work plan identifier
     * @return an optional containing the work plan if found
     */
    @Override
    public synchronized Optional<WorkPlan> findById(Long id) {
        return Optional.ofNullable(workPlans.get(id));
    }

    /**
     * Retrieves all work plans in insertion order.
     *
     * @return a snapshot list of all work plans
     */
    @Override
    public synchronized List<WorkPlan> findAll() {
        return new ArrayList<>(workPlans.values());
    }

    /**
     * Retrieves work plans associated with a student.
     *
     * @param studentId the student identifier
     * @return a list of matching work plans in insertion order
     */
    @Override
    public synchronized List<WorkPlan> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }
        List<WorkPlan> matchingWorkPlans = new ArrayList<>();
        for (WorkPlan workPlan : workPlans.values()) {
            if (studentId.equals(workPlan.getStudentId())) {
                matchingWorkPlans.add(workPlan);
            }
        }
        return matchingWorkPlans;
    }

    /**
     * Retrieves work plans associated with a mentor.
     *
     * @param mentorId the mentor identifier
     * @return a list of matching work plans in insertion order
     */
    @Override
    public synchronized List<WorkPlan> findByMentorId(Long mentorId) {
        if (mentorId == null) {
            return List.of();
        }
        List<WorkPlan> matchingWorkPlans = new ArrayList<>();
        for (WorkPlan workPlan : workPlans.values()) {
            if (mentorId.equals(workPlan.getMentorId())) {
                matchingWorkPlans.add(workPlan);
            }
        }
        return matchingWorkPlans;
    }

    /**
     * Retrieves work plans with the specified status.
     *
     * @param status the work plan status
     * @return a list of matching work plans in insertion order
     */
    @Override
    public synchronized List<WorkPlan> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }
        List<WorkPlan> matchingWorkPlans = new ArrayList<>();
        for (WorkPlan workPlan : workPlans.values()) {
            if (status.equals(workPlan.getStatus())) {
                matchingWorkPlans.add(workPlan);
            }
        }
        return matchingWorkPlans;
    }

    /**
     * Deletes a work plan by its identifier. Does nothing if no matching work
     * plan exists.
     *
     * @param id the work plan identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        workPlans.remove(id);
    }
}
