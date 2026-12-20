package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import internshipmanagement.infrastructure.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Creates and retains the application's JDBC repositories and services.
 */
public final class ApplicationContext {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final SessionManager sessionManager;

    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;
    private final AccountService accountService;
    private final StudentService studentService;
    private final DepartmentService departmentService;
    private final CompanyService companyService;
    private final CompanySupervisorService companySupervisorService;
    private final MentorService mentorService;
    private final ApplicationService applicationService;
    private final PlacementService placementService;
    private final WorkPlanService workPlanService;
    private final FeedbackService feedbackService;
    private final AttendanceService attendanceService;
    private final ResultService resultService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final CompanyEvaluationService companyEvaluationService;
    private final boolean databaseBacked;

    /**
     * Verifies the configured MySQL connection and initializes application
     * repositories and services once for this context instance.
     *
     * @throws IllegalStateException if the database connection cannot be
     *                               established or validated
     */
    public ApplicationContext() {
        this(
                true,
                new StudentRepositoryJDBC(),
                new DepartmentRepositoryJDBC(),
                new UserRepositoryJDBC(),
                new CompanyRepositoryJDBC(),
                new CompanySupervisorRepositoryJDBC(),
                new MentorRepositoryJDBC(),
                new ApplicationRepositoryJDBC(),
                new PlacementRepositoryJDBC(),
                new WorkPlanRepositoryJDBC(),
                new AttendanceRepositoryJDBC(),
                new FeedbackRepositoryJDBC(),
                new ResultRepositoryJDBC(),
                new PaymentRepositoryJDBC(),
                new NotificationRepositoryJDBC(),
                new CompanyEvaluationRepositoryJDBC()
        );
    }

    private ApplicationContext(
            boolean databaseBacked,
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            CompanyRepository companyRepository,
            CompanySupervisorRepository companySupervisorRepository,
            MentorRepository mentorRepository,
            ApplicationRepository applicationRepository,
            PlacementRepository placementRepository,
            WorkPlanRepository workPlanRepository,
            AttendanceRepository attendanceRepository,
            FeedbackRepository feedbackRepository,
            ResultRepository resultRepository,
            PaymentRepository paymentRepository,
            NotificationRepository notificationRepository,
            CompanyEvaluationRepository companyEvaluationRepository
    ) {
        if (databaseBacked) {
            verifyDatabaseConnection();
        }
        this.databaseBacked = databaseBacked;
        this.userRepository = userRepository;

        passwordHasher = new PasswordHasher();
        sessionManager = new InMemorySessionManager();
        authenticationService = new AuthenticationService(
                userRepository, passwordHasher, sessionManager);
        authorizationService = new AuthorizationService(
                sessionManager, PermissionPolicy.denyAll());
        accountService = new AccountService(
                userRepository, passwordHasher, sessionManager);

        studentService = new StudentService(studentRepository);
        departmentService = new DepartmentService(departmentRepository);
        companyService = new CompanyService(companyRepository);
        companySupervisorService =
                new CompanySupervisorService(companySupervisorRepository);
        mentorService = new MentorService(mentorRepository);
        applicationService = new ApplicationService(applicationRepository);
        placementService = new PlacementService(placementRepository);
        workPlanService = new WorkPlanService(workPlanRepository);
        feedbackService = new FeedbackService(feedbackRepository);
        attendanceService = new AttendanceService(attendanceRepository);
        resultService = new ResultService(resultRepository);
        paymentService = new PaymentService(paymentRepository);
        notificationService = new NotificationService(notificationRepository);
        companyEvaluationService =
                new CompanyEvaluationService(companyEvaluationRepository);
    }

    /**
     * Creates an in-memory application context backed by non-persistent
     * repository implementations for local development or demo mode when MySQL
     * is unavailable.
     *
     * @return in-memory application context
     */
    public static ApplicationContext inMemory() {
        return new ApplicationContext(
                false,
                new StudentRepositoryImpl(),
                new DepartmentRepositoryImpl(),
                new UserRepositoryImpl(),
                new CompanyRepositoryImpl(),
                new CompanySupervisorRepositoryImpl(),
                new MentorRepositoryImpl(),
                new ApplicationRepositoryImpl(),
                new PlacementRepositoryImpl(),
                new WorkPlanRepositoryImpl(),
                new AttendanceRepositoryImpl(),
                new FeedbackRepositoryImpl(),
                new ResultRepositoryImpl(),
                new PaymentRepositoryImpl(),
                new NotificationRepositoryImpl(),
                new CompanyEvaluationRepositoryImpl()
        );
    }

    /**
     * Returns whether this context is backed by a verified MySQL connection.
     *
     * @return {@code true} if MySQL-backed, {@code false} if in-memory
     */
    public boolean isDatabaseBacked() {
        return databaseBacked;
    }

    /**
     * Returns the MySQL-backed user repository shared by account and
     * authentication services.
     *
     * @return the user repository
     */
    public UserRepository getUserRepository() {
        return userRepository;
    }

    /**
     * Returns the password hasher shared by authentication and account
     * services.
     *
     * @return the password hasher
     */
    public PasswordHasher getPasswordHasher() {
        return passwordHasher;
    }

    /**
     * Returns the session manager shared by authentication, authorization,
     * and account services.
     *
     * @return the session manager
     */
    public SessionManager getSessionManager() {
        return sessionManager;
    }

    /**
     * Returns the application's authentication service.
     *
     * @return the authentication service
     */
    public AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public AuthorizationService getAuthorizationService() {
        return authorizationService;
    }

    public AccountService getAccountService() {
        return accountService;
    }

    public StudentService getStudentService() {
        return studentService;
    }

    public DepartmentService getDepartmentService() {
        return departmentService;
    }

    public CompanyService getCompanyService() {
        return companyService;
    }

    public CompanySupervisorService getCompanySupervisorService() {
        return companySupervisorService;
    }

    public MentorService getMentorService() {
        return mentorService;
    }

    public ApplicationService getApplicationService() {
        return applicationService;
    }

    public PlacementService getPlacementService() {
        return placementService;
    }

    public WorkPlanService getWorkPlanService() {
        return workPlanService;
    }

    public FeedbackService getFeedbackService() {
        return feedbackService;
    }

    public AttendanceService getAttendanceService() {
        return attendanceService;
    }

    public ResultService getResultService() {
        return resultService;
    }

    public PaymentService getPaymentService() {
        return paymentService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public CompanyEvaluationService getCompanyEvaluationService() {
        return companyEvaluationService;
    }

    /**
     * Releases infrastructure resources such as the MySQL cleanup thread.
     */
    public void shutdown() {
        com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
    }

    private void verifyDatabaseConnection() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (!connection.isValid(2)) {
                throw new SQLException("The database connection is not valid.");
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Unable to connect to the internship management database. "
                            + "Ensure MySQL is running and DB_URL, DB_USER, "
                            + "and DB_PASSWORD are configured.",
                    exception);
        }
    }
}
