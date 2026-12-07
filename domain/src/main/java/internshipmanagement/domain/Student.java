package internshipmanagement.domain;

/**
 * Represents a student participating in the attachment and work placement
 * management system.
 */
public class Student {
    private Long id;
    private Long userId;
    private String studentNumber;
    private Long departmentId;
    private String phoneNumber;
    private String academicStatus;

    /**
     * Creates a student with no field values.
     */
    public Student() {
    }

    /**
     * Creates a student with the supplied field values.
     *
     * @param id the student's identifier; may be {@code null}, but not negative
     * @param userId the associated user's identifier; may be {@code null}, but not negative
     * @param studentNumber the student's non-blank student number
     * @param departmentId the department identifier; may be {@code null}, but not negative
     * @param phoneNumber the student's phone number; may be {@code null}, but not blank
     * @param academicStatus the student's academic status; may be {@code null}, but not blank
     * @throws IllegalArgumentException if a supplied value violates its validation rule
     */
    public Student(Long id, Long userId, String studentNumber, Long departmentId,
                   String phoneNumber, String academicStatus) {
        setId(id);
        setUserId(userId);
        setStudentNumber(studentNumber);
        setDepartmentId(departmentId);
        setPhoneNumber(phoneNumber);
        setAcademicStatus(academicStatus);
    }

    /**
     * Returns the student's identifier.
     *
     * @return the identifier, or {@code null} if unset
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the student's identifier.
     *
     * @param id the identifier, or {@code null} if unset
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setId(Long id) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
        this.id = id;
    }

    /**
     * Returns the associated user's identifier.
     *
     * @return the user identifier, or {@code null} if unset
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the associated user's identifier.
     *
     * @param userId the user identifier, or {@code null} if unset
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setUserId(Long userId) {
        if (userId != null && userId < 0) {
            throw new IllegalArgumentException("userId must not be negative");
        }
        this.userId = userId;
    }

    /**
     * Returns the student's number.
     *
     * @return the student number
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Sets the student's number.
     *
     * @param studentNumber a non-null, non-blank student number
     * @throws IllegalArgumentException if the value is null or blank
     */
    public void setStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new IllegalArgumentException("studentNumber must not be null or blank");
        }
        this.studentNumber = studentNumber;
    }

    /**
     * Returns the department identifier.
     *
     * @return the department identifier, or {@code null} if unset
     */
    public Long getDepartmentId() {
        return departmentId;
    }

    /**
     * Sets the department identifier.
     *
     * @param departmentId the department identifier, or {@code null} if unset
     * @throws IllegalArgumentException if the identifier is negative
     */
    public void setDepartmentId(Long departmentId) {
        if (departmentId != null && departmentId < 0) {
            throw new IllegalArgumentException("departmentId must not be negative");
        }
        this.departmentId = departmentId;
    }

    /**
     * Returns the student's phone number.
     *
     * @return the phone number, or {@code null} if unset
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the student's phone number.
     *
     * @param phoneNumber the phone number, or {@code null} if unset
     * @throws IllegalArgumentException if the supplied value is blank
     */
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber != null && phoneNumber.isBlank()) {
            throw new IllegalArgumentException("phoneNumber must not be blank when supplied");
        }
        this.phoneNumber = phoneNumber;
    }

    /**
     * Returns the student's academic status.
     *
     * @return the academic status, or {@code null} if unset
     */
    public String getAcademicStatus() {
        return academicStatus;
    }

    /**
     * Sets the student's academic status.
     *
     * @param academicStatus the academic status, or {@code null} if unset
     * @throws IllegalArgumentException if the supplied value is blank
     */
    public void setAcademicStatus(String academicStatus) {
        if (academicStatus != null && academicStatus.isBlank()) {
            throw new IllegalArgumentException("academicStatus must not be blank when supplied");
        }
        this.academicStatus = academicStatus;
    }

    /**
     * Indicates whether the student's academic status is active.
     *
     * @return {@code true} if the status is {@code ACTIVE}, ignoring case
     */
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(academicStatus);
    }

    /**
     * Returns a string representation without the student's phone number.
     *
     * @return a representation of the non-sensitive student fields
     */
    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", userId=" + userId +
                ", studentNumber='" + studentNumber + '\'' +
                ", departmentId=" + departmentId +
                ", academicStatus='" + academicStatus + '\'' +
                '}';
    }
}
