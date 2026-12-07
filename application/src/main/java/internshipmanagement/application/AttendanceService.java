package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides attendance-related application operations.
 */
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;

    /**
     * Creates an attendance service using the supplied repository.
     *
     * @param attendanceRepository the attendance repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public AttendanceService(AttendanceRepository attendanceRepository) {
        if (attendanceRepository == null) {
            throw new IllegalArgumentException("attendanceRepository must not be null");
        }
        this.attendanceRepository = attendanceRepository;
    }

    /**
     * Records an attendance record.
     *
     * @param attendance the attendance record to save
     * @return the saved attendance record
     */
    public Attendance recordAttendance(Attendance attendance) {
        validateAttendance(attendance);
        return attendanceRepository.save(attendance);
    }

    /**
     * Finds an attendance record by its identifier.
     *
     * @param id the attendance identifier
     * @return the matching attendance record, if found
     */
    public Optional<Attendance> findById(Long id) {
        validateId(id);
        return attendanceRepository.findById(id);
    }

    /**
     * Retrieves all attendance records.
     *
     * @return all attendance records
     */
    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    /**
     * Retrieves attendance records associated with a student.
     *
     * @param studentId the student identifier
     * @return the matching attendance records
     */
    public List<Attendance> findByStudentId(Long studentId) {
        validateOptionalId(studentId, "studentId");
        return attendanceRepository.findByStudentId(studentId);
    }

    /**
     * Retrieves attendance records created by a supervisor.
     *
     * @param supervisorId the supervisor identifier
     * @return the matching attendance records
     */
    public List<Attendance> findBySupervisorId(Long supervisorId) {
        validateOptionalId(supervisorId, "supervisorId");
        return attendanceRepository.findBySupervisorId(supervisorId);
    }

    /**
     * Retrieves attendance records with the specified status.
     *
     * @param status the attendance status
     * @return the matching attendance records
     */
    public List<Attendance> findByStatus(String status) {
        validateStatus(status);
        return attendanceRepository.findByStatus(status);
    }

    /**
     * Updates an existing attendance record.
     *
     * @param attendance the attendance record to update
     * @return the saved attendance record
     */
    public Attendance updateAttendance(Attendance attendance) {
        validateAttendance(attendance);
        if (attendance.getId() == null) {
            throw new IllegalArgumentException("attendance id must not be null");
        }

        Optional<Attendance> existingAttendance =
                attendanceRepository.findById(attendance.getId());
        if (existingAttendance.isEmpty()) {
            throw new IllegalArgumentException("attendance not found");
        }

        Attendance storedAttendance = existingAttendance.get();
        storedAttendance.setStudentId(attendance.getStudentId());
        storedAttendance.setSupervisorId(attendance.getSupervisorId());
        storedAttendance.setDate(attendance.getDate());
        storedAttendance.setStatus(attendance.getStatus());
        return attendanceRepository.save(storedAttendance);
    }

    /**
     * Deletes an attendance record by its identifier.
     *
     * @param id the attendance identifier
     */
    public void deleteAttendance(Long id) {
        validateId(id);
        attendanceRepository.deleteById(id);
    }

    private void validateAttendance(Attendance attendance) {
        if (attendance == null) {
            throw new IllegalArgumentException("attendance must not be null");
        }
        if (attendance.getId() != null) {
            attendance.setId(attendance.getId());
        }
        if (attendance.getStudentId() != null) {
            attendance.setStudentId(attendance.getStudentId());
        }
        if (attendance.getSupervisorId() != null) {
            attendance.setSupervisorId(attendance.getSupervisorId());
        }
        attendance.setDate(attendance.getDate());
        attendance.setStatus(attendance.getStatus());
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
