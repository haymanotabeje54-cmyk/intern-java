package internshipmanagement.domain;

import java.util.List;
import java.util.Optional;

/**
 * Defines data-access operations for {@link Attendance} records.
 */
public interface AttendanceRepository {

    /**
     * Saves an attendance record or updates an existing record.
     *
     * @param attendance the attendance record to save
     * @return the saved attendance record
     */
    Attendance save(Attendance attendance);

    /**
     * Finds an attendance record by its identifier.
     *
     * @param id the attendance identifier
     * @return an optional containing the attendance record if found
     */
    Optional<Attendance> findById(Long id);

    /**
     * Retrieves all attendance records.
     *
     * @return all attendance records
     */
    List<Attendance> findAll();

    /**
     * Retrieves attendance records associated with a student.
     *
     * @param studentId the student identifier
     * @return the attendance records associated with the student
     */
    List<Attendance> findByStudentId(Long studentId);

    /**
     * Retrieves attendance records created by a supervisor.
     *
     * @param supervisorId the supervisor identifier
     * @return the attendance records associated with the supervisor
     */
    List<Attendance> findBySupervisorId(Long supervisorId);

    /**
     * Retrieves attendance records with the specified status.
     *
     * @param status the attendance status
     * @return the attendance records with the status
     */
    List<Attendance> findByStatus(String status);

    /**
     * Deletes an attendance record by its identifier.
     *
     * @param id the attendance identifier
     */
    void deleteById(Long id);
}
