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
 * In-memory implementation of {@link AttendanceRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class AttendanceRepositoryImpl implements AttendanceRepository {
    private final Map<Long, Attendance> attendanceRecords = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves an attendance record or updates an existing record.
     *
     * @param attendance the attendance record to save
     * @return the saved attendance record
     * @throws IllegalArgumentException if attendance is {@code null}
     * @throws IllegalStateException if no attendance identifiers remain
     */
    @Override
    public synchronized Attendance save(Attendance attendance) {
        if (attendance == null) {
            throw new IllegalArgumentException("attendance must not be null");
        }

        Long id = attendance.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No attendance identifiers remain");
            }
            while (attendanceRecords.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No attendance identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            attendance.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        attendanceRecords.put(id, attendance);
        return attendance;
    }

    /**
     * Finds an attendance record by its identifier.
     *
     * @param id the attendance identifier
     * @return an optional containing the attendance record if found
     */
    @Override
    public synchronized Optional<Attendance> findById(Long id) {
        return Optional.ofNullable(attendanceRecords.get(id));
    }

    /**
     * Retrieves all attendance records in insertion order.
     *
     * @return a snapshot list of all attendance records
     */
    @Override
    public synchronized List<Attendance> findAll() {
        return new ArrayList<>(attendanceRecords.values());
    }

    /**
     * Retrieves attendance records associated with a student.
     *
     * @param studentId the student identifier
     * @return a list of matching attendance records in insertion order
     */
    @Override
    public synchronized List<Attendance> findByStudentId(Long studentId) {
        if (studentId == null) {
            return List.of();
        }
        List<Attendance> matchingAttendance = new ArrayList<>();
        for (Attendance attendance : attendanceRecords.values()) {
            if (studentId.equals(attendance.getStudentId())) {
                matchingAttendance.add(attendance);
            }
        }
        return matchingAttendance;
    }

    /**
     * Retrieves attendance records created by a supervisor.
     *
     * @param supervisorId the supervisor identifier
     * @return a list of matching attendance records in insertion order
     */
    @Override
    public synchronized List<Attendance> findBySupervisorId(Long supervisorId) {
        if (supervisorId == null) {
            return List.of();
        }
        List<Attendance> matchingAttendance = new ArrayList<>();
        for (Attendance attendance : attendanceRecords.values()) {
            if (supervisorId.equals(attendance.getSupervisorId())) {
                matchingAttendance.add(attendance);
            }
        }
        return matchingAttendance;
    }

    /**
     * Retrieves attendance records with the specified status.
     *
     * @param status the attendance status
     * @return a list of matching attendance records in insertion order
     */
    @Override
    public synchronized List<Attendance> findByStatus(String status) {
        if (status == null) {
            return List.of();
        }
        List<Attendance> matchingAttendance = new ArrayList<>();
        for (Attendance attendance : attendanceRecords.values()) {
            if (status.equals(attendance.getStatus())) {
                matchingAttendance.add(attendance);
            }
        }
        return matchingAttendance;
    }

    /**
     * Deletes an attendance record by its identifier. Does nothing if no
     * matching record exists.
     *
     * @param id the attendance identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        attendanceRecords.remove(id);
    }
}
