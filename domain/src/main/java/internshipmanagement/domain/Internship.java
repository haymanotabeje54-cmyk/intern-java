package internshipmanagement.domain;

public class Internship {
    private Long id;
    private String studentName;
    private String companyName;
    private String status;

    public Internship(Long id, String studentName, String companyName, String status) {
        this.id = id;
        this.studentName = studentName;
        this.companyName = companyName;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
