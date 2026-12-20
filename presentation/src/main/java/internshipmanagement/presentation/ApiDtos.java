package internshipmanagement.presentation;

import internshipmanagement.application.AuthenticatedUser;
import internshipmanagement.application.AuthenticationSession;
import internshipmanagement.domain.Application;
import internshipmanagement.domain.Attendance;
import internshipmanagement.domain.Company;
import internshipmanagement.domain.CompanyEvaluation;
import internshipmanagement.domain.CompanySupervisor;
import internshipmanagement.domain.Department;
import internshipmanagement.domain.Feedback;
import internshipmanagement.domain.Mentor;
import internshipmanagement.domain.Notification;
import internshipmanagement.domain.Payment;
import internshipmanagement.domain.Placement;
import internshipmanagement.domain.Result;
import internshipmanagement.domain.Student;
import internshipmanagement.domain.WorkPlan;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps domain entities and session objects into JSON-serializable maps.
 */
final class ApiDtos {

    private ApiDtos() {
    }

    static Map<String, Object> fromUser(AuthenticatedUser user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.id());
        map.put("name", user.name());
        map.put("email", user.email());
        map.put("role", user.role());
        return map;
    }

    static Map<String, Object> fromSession(AuthenticationSession session) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("sessionId", session.sessionId());
        map.put("createdAt", session.createdAt());
        map.put("expiresAt", session.expiresAt());
        map.put("user", fromUser(session.user()));
        return map;
    }

    static Map<String, Object> fromApplication(Application a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("studentId", a.getStudentId());
        map.put("companyId", a.getCompanyId());
        map.put("status", a.getStatus());
        map.put("applicationDate", a.getApplicationDate());
        return map;
    }

    static Map<String, Object> fromPlacement(Placement p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", p.getId());
        map.put("studentId", p.getStudentId());
        map.put("companyId", p.getCompanyId());
        map.put("assignmentDate", p.getAssignmentDate());
        return map;
    }

    static Map<String, Object> fromWorkPlan(WorkPlan wp) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", wp.getId());
        map.put("studentId", wp.getStudentId());
        map.put("mentorId", wp.getMentorId());
        map.put("week", wp.getWeek());
        map.put("file", wp.getFile());
        map.put("status", wp.getStatus());
        return map;
    }

    static Map<String, Object> fromFeedback(Feedback f) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", f.getId());
        map.put("planId", f.getPlanId());
        map.put("mentorId", f.getMentorId());
        map.put("comments", f.getComments());
        return map;
    }

    static Map<String, Object> fromAttendance(Attendance att) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", att.getId());
        map.put("studentId", att.getStudentId());
        map.put("supervisorId", att.getSupervisorId());
        map.put("date", att.getDate());
        map.put("status", att.getStatus());
        return map;
    }

    static Map<String, Object> fromEvaluation(CompanyEvaluation eval) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", eval.getId());
        map.put("studentId", eval.getStudentId());
        map.put("supervisorId", eval.getSupervisorId());
        map.put("evaluationDate", eval.getEvaluationDate());
        map.put("scores", eval.getScores());
        map.put("feedback", eval.getFeedback());
        return map;
    }

    static Map<String, Object> fromResult(Result r) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getId());
        map.put("studentId", r.getStudentId());
        map.put("resultDetails", r.getResultDetails());
        map.put("submissionDate", r.getSubmissionDate());
        return map;
    }

    static Map<String, Object> fromNotification(Notification n) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", n.getId());
        map.put("userId", n.getUserId());
        map.put("message", n.getMessage());
        map.put("date", n.getDate());
        map.put("status", n.getStatus());
        return map;
    }

    static Map<String, Object> fromPayment(Payment p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", p.getId());
        map.put("studentId", p.getStudentId());
        map.put("amount", p.getAmount());
        map.put("date", p.getDate());
        map.put("status", p.getStatus());
        map.put("reference", p.getReference());
        return map;
    }

    static Map<String, Object> fromStudent(Student s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("userId", s.getUserId());
        map.put("studentNumber", s.getStudentNumber());
        map.put("departmentId", s.getDepartmentId());
        map.put("phoneNumber", s.getPhoneNumber());
        map.put("academicStatus", s.getAcademicStatus());
        return map;
    }

    static Map<String, Object> fromCompany(Company c) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", c.getId());
        map.put("name", c.getName());
        map.put("address", c.getAddress());
        map.put("contact", c.getContact());
        return map;
    }

    static Map<String, Object> fromMentor(Mentor m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", m.getId());
        map.put("userId", m.getUserId());
        return map;
    }

    static Map<String, Object> fromSupervisor(CompanySupervisor s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.getId());
        map.put("userId", s.getUserId());
        map.put("companyId", s.getCompanyId());
        return map;
    }

    static Map<String, Object> fromDepartment(Department d) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", d.getId());
        map.put("name", d.getName());
        return map;
    }
}

