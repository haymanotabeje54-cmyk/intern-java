package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides work-plan-related application operations.
 */
public class WorkPlanService {
    private final WorkPlanRepository workPlanRepository;

    /**
     * Creates a work plan service using the supplied repository.
     *
     * @param workPlanRepository the work plan repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public WorkPlanService(WorkPlanRepository workPlanRepository) {
        if (workPlanRepository == null) {
            throw new IllegalArgumentException("workPlanRepository must not be null");
        }
        this.workPlanRepository = workPlanRepository;
    }

    /**
     * Creates a work plan.
     *
     * @param workPlan the work plan to create
     * @return the saved work plan
     */
    public WorkPlan createWorkPlan(WorkPlan workPlan) {
        validateWorkPlan(workPlan);
        return workPlanRepository.save(workPlan);
    }

    /**
     * Finds a work plan by its identifier.
     *
     * @param id the work plan identifier
     * @return the matching work plan, if found
     */
    public Optional<WorkPlan> findById(Long id) {
        validateId(id);
        return workPlanRepository.findById(id);
    }

    /**
     * Retrieves all work plans.
     *
     * @return all work plans
     */
    public List<WorkPlan> findAll() {
        return workPlanRepository.findAll();
    }

    /**
     * Retrieves work plans associated with a student.
     *
     * @param studentId the student identifier
     * @return the matching work plans
     */
    public List<WorkPlan> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return workPlanRepository.findByStudentId(studentId);
    }

    /**
     * Retrieves work plans associated with a mentor.
     *
     * @param mentorId the mentor identifier
     * @return the matching work plans
     */
    public List<WorkPlan> findByMentorId(Long mentorId) {
        validateOptionalId(mentorId, "mentorId");
        return workPlanRepository.findByMentorId(mentorId);
    }

    /**
     * Retrieves work plans with the specified status.
     *
     * @param status the work plan status
     * @return the matching work plans
     */
    public List<WorkPlan> findByStatus(String status) {
        validateStatus(status);
        return workPlanRepository.findByStatus(status);
    }

    /**
     * Updates an existing work plan.
     *
     * @param workPlan the work plan to update
     * @return the saved work plan
     */
    public WorkPlan updateWorkPlan(WorkPlan workPlan) {
        validateWorkPlan(workPlan);
        if (workPlan.getId() == null) {
            throw new IllegalArgumentException("workPlan id must not be null");
        }

        Optional<WorkPlan> existingWorkPlan =
                workPlanRepository.findById(workPlan.getId());
        if (existingWorkPlan.isEmpty()) {
            throw new IllegalArgumentException("workPlan not found");
        }

        WorkPlan storedWorkPlan = existingWorkPlan.get();
        storedWorkPlan.setStudentId(workPlan.getStudentId());
        storedWorkPlan.setMentorId(workPlan.getMentorId());
        storedWorkPlan.setWeek(workPlan.getWeek());
        storedWorkPlan.setFile(workPlan.getFile());
        storedWorkPlan.setStatus(workPlan.getStatus());
        return workPlanRepository.save(storedWorkPlan);
    }

    /**
     * Deletes a work plan by its identifier.
     *
     * @param id the work plan identifier
     */
    public void deleteWorkPlan(Long id) {
        validateId(id);
        workPlanRepository.deleteById(id);
    }

    private void validateWorkPlan(WorkPlan workPlan) {
        if (workPlan == null) {
            throw new IllegalArgumentException("workPlan must not be null");
        }
        if (workPlan.getId() != null) {
            workPlan.setId(workPlan.getId());
        }
        if (workPlan.getStudentId() != null) {
            workPlan.setStudentId(workPlan.getStudentId());
        }
        if (workPlan.getMentorId() != null) {
            workPlan.setMentorId(workPlan.getMentorId());
        }
        workPlan.setWeek(workPlan.getWeek());
        workPlan.setFile(workPlan.getFile());
        workPlan.setStatus(workPlan.getStatus());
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
