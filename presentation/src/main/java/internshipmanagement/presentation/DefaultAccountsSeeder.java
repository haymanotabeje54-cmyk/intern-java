package internshipmanagement.presentation;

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
import internshipmanagement.domain.User;
import internshipmanagement.domain.WorkPlan;
import internshipmanagement.infrastructure.ApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Seeds default role accounts and starter internship records so each
 * dashboard (Coordinator, Student, Mentor, Supervisor) is ready out of the box.
 */
final class DefaultAccountsSeeder {
    static final String DEFAULT_PASSWORD =
            System.getenv().getOrDefault("DEFAULT_DEMO_PASSWORD", "Demo@1234");

    record DefaultAccountSpec(
            String role,
            String dashboardTitle,
            String description,
            String name,
            String email
    ) {
    }

    static final List<DefaultAccountSpec> DEFAULT_ACCOUNTS = List.of(
            new DefaultAccountSpec(
                    "ADMIN",
                    "Coordinator Dashboard",
                    "Full oversight of applications, placements, work plans, attendance, evaluations, and payments.",
                    "Dr. Selamawit Tesfaye",
                    "admin@internconnect.edu"
            ),
            new DefaultAccountSpec(
                    "STUDENT",
                    "Student Dashboard",
                    "Submit internship applications, manage weekly work plans, and track attendance & results.",
                    "Abebe Kebede",
                    "student@internconnect.edu"
            ),
            new DefaultAccountSpec(
                    "MENTOR",
                    "Mentor Dashboard",
                    "Review student weekly work plans, post mentor feedback, and track evaluation outcomes.",
                    "Prof. Dawit Mekonnen",
                    "mentor@internconnect.edu"
            ),
            new DefaultAccountSpec(
                    "SUPERVISOR",
                    "Supervisor Dashboard",
                    "Monitor placed interns, record daily attendance, and submit company evaluations.",
                    "Sara Hailu",
                    "supervisor@internconnect.edu"
            )
    );

    private DefaultAccountsSeeder() {
    }

    static List<Map<String, Object>> toAccountDtos() {
        return DEFAULT_ACCOUNTS.stream().map(spec -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("role", spec.role());
            map.put("dashboardTitle", spec.dashboardTitle());
            map.put("description", spec.description());
            map.put("name", spec.name());
            map.put("email", spec.email());
            map.put("defaultPassword", DEFAULT_PASSWORD);
            return map;
        }).toList();
    }

    static void seed(ApplicationContext context) {
        Map<String, User> usersByRole = new LinkedHashMap<>();
        var userRepo = context.getUserRepository();
        var hasher = context.getPasswordHasher();

        for (DefaultAccountSpec spec : DEFAULT_ACCOUNTS) {
            User user = userRepo.findByEmail(spec.email()).orElseGet(() -> {
                String hash = hasher.hashPassword(DEFAULT_PASSWORD.toCharArray());
                return userRepo.save(new User(null, spec.name(), spec.email(), hash, spec.role()));
            });
            usersByRole.put(spec.role(), user);
        }

        Department department = context.getDepartmentService().findAll().stream()
                .findFirst()
                .orElseGet(() -> context.getDepartmentService()
                        .createDepartment(new Department(null, "Software Engineering")));

        List<Company> companies = context.getCompanyService().findAll();
        Company primaryCompany;
        if (companies.isEmpty()) {
            primaryCompany = context.getCompanyService().createCompany(
                    new Company(null, "Addis Tech Solutions", "Bole Sub-City, Addis Ababa", "hr@addistech.et"));
            context.getCompanyService().createCompany(
                    new Company(null, "EthioCloud Systems", "Kazanchis, Addis Ababa", "internships@ethiocloud.et"));
        } else {
            primaryCompany = companies.get(0);
        }

        User studentUser = usersByRole.get("STUDENT");
        Student student = context.getStudentService().findAll().stream()
                .findFirst()
                .orElseGet(() -> context.getStudentService().saveStudent(
                        new Student(null, studentUser.getId(), "DBU/2026/0142",
                                department.getId(), "+251911223344", "ACTIVE")));

        User mentorUser = usersByRole.get("MENTOR");
        Mentor mentor = context.getMentorService().findAll().stream()
                .findFirst()
                .orElseGet(() -> context.getMentorService().createMentor(
                        new Mentor(null, mentorUser.getId())));

        User supervisorUser = usersByRole.get("SUPERVISOR");
        CompanySupervisor supervisor = context.getCompanySupervisorService().findAll().stream()
                .findFirst()
                .orElseGet(() -> context.getCompanySupervisorService().saveSupervisor(
                        new CompanySupervisor(null, supervisorUser.getId(), primaryCompany.getId())));

        if (context.getApplicationService().findAll().isEmpty()) {
            context.getApplicationService().createApplication(
                    new Application(null, student.getId(), primaryCompany.getId(),
                            "APPROVED", LocalDate.now().minusDays(14)));
            context.getApplicationService().createApplication(
                    new Application(null, student.getId(), primaryCompany.getId(),
                            "PENDING", LocalDate.now().minusDays(2)));
        }

        if (context.getPlacementService().findAll().isEmpty()) {
            context.getPlacementService().createPlacement(
                    new Placement(null, student.getId(), primaryCompany.getId(), LocalDate.now().minusDays(10)));
        }

        if (context.getWorkPlanService().findAll().isEmpty()) {
            WorkPlan week1 = context.getWorkPlanService().createWorkPlan(
                    new WorkPlan(null, student.getId(), mentor.getId(), 1,
                            "/plans/week-1-onboarding.pdf", "APPROVED"));
            context.getWorkPlanService().createWorkPlan(
                    new WorkPlan(null, student.getId(), mentor.getId(), 2,
                            "/plans/week-2-api-integration.pdf", "SUBMITTED"));
            context.getFeedbackService().createFeedback(
                    new Feedback(null, week1.getId(), mentor.getId(),
                            "Clear deliverables and realistic timeline for Week 1."));
        }

        if (context.getAttendanceService().findAll().isEmpty()) {
            context.getAttendanceService().recordAttendance(
                    new Attendance(null, student.getId(), supervisor.getId(),
                            LocalDate.now().minusDays(1), "PRESENT"));
            context.getAttendanceService().recordAttendance(
                    new Attendance(null, student.getId(), supervisor.getId(),
                            LocalDate.now(), "PRESENT"));
        }

        if (context.getCompanyEvaluationService().findAll().isEmpty()) {
            context.getCompanyEvaluationService().saveEvaluation(
                    new CompanyEvaluation(null, student.getId(), supervisor.getId(),
                            LocalDate.now().minusDays(1),
                            "Technical: 92, Communication: 95",
                            "Strong initiative and clean API design during onboarding."));
        }

        if (context.getResultService().findAll().isEmpty()) {
            context.getResultService().createResult(
                    new Result(null, student.getId(),
                            "Mid-term Evaluation: Satisfactory (93.5%)",
                            LocalDate.now()));
        }

        if (context.getPaymentService().findAll().isEmpty()) {
            context.getPaymentService().recordPayment(
                    new Payment(null, student.getId(), new BigDecimal("2500.00"),
                            LocalDate.now().minusDays(3), "PAID", "PAY-2026-001"));
        }

        if (context.getNotificationService().findAll().isEmpty()) {
            for (User u : usersByRole.values()) {
                context.getNotificationService().createNotification(
                        new Notification(null, u.getId(),
                                "Welcome to InternConnect! Your dashboard is ready.",
                                LocalDateTime.now(), "UNREAD"));
            }
        }
    }
}

