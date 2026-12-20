package internshipmanagement.presentation;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import internshipmanagement.application.AuthenticatedUser;
import internshipmanagement.application.AuthenticationSession;
import internshipmanagement.domain.Application;
import internshipmanagement.domain.Attendance;
import internshipmanagement.domain.AuthenticationException;
import internshipmanagement.domain.CompanyEvaluation;
import internshipmanagement.domain.Feedback;
import internshipmanagement.domain.Notification;
import internshipmanagement.domain.Payment;
import internshipmanagement.domain.Placement;
import internshipmanagement.domain.Result;
import internshipmanagement.domain.WorkPlan;
import internshipmanagement.infrastructure.ApplicationContext;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP/REST API server replacing the legacy JavaFX presentation layer.
 * Serves JSON endpoints under {@code /api/*} and static React build assets from
 * {@code presentation/frontend/dist} when present.
 */
public final class RestApiServer {
    private static final int DEFAULT_PORT = 8080;

    private final ApplicationContext context;
    private final String startupError;
    private final Path staticRoot;

    public RestApiServer(ApplicationContext context, String startupError, Path staticRoot) {
        this.context = context;
        this.startupError = startupError;
        this.staticRoot = staticRoot;
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", String.valueOf(DEFAULT_PORT)));
        ApplicationContext ctx;
        String initError = null;
        try {
            ctx = new ApplicationContext();
        } catch (IllegalStateException ex) {
            initError = ex.getMessage();
            System.err.println("Database unavailable (" + initError + "); starting with in-memory repositories.");
            ctx = ApplicationContext.inMemory();
        }
        DefaultAccountsSeeder.seed(ctx);

        Path distDir = resolveStaticRoot();
        RestApiServer api = new RestApiServer(ctx, initError, distDir);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", api::handleApi);
        server.createContext("/", api::handleStatic);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        System.out.println("Internship Management API server listening on http://localhost:" + port);
    }

    private static Path resolveStaticRoot() {
        Path direct = Path.of("presentation/frontend/dist");
        if (Files.isDirectory(direct)) {
            return direct;
        }
        Path relative = Path.of("frontend/dist");
        if (Files.isDirectory(relative)) {
            return relative;
        }
        return direct;
    }

    private void handleApi(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange.getResponseHeaders());
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod().toUpperCase();
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());

        try {
            if ("/api/health".equals(path) && "GET".equals(method)) {
                Map<String, Object> health = new LinkedHashMap<>();
                boolean dbConnected = context != null && context.isDatabaseBacked();
                health.put("status", context != null ? "ok" : "degraded");
                health.put("databaseConnected", dbConnected);
                health.put("mode", dbConnected ? "mysql" : "in-memory");
                if (startupError != null) {
                    health.put("message", startupError);
                }
                sendJson(exchange, 200, health);
                return;
            }

            if (context == null) {
                sendError(exchange, 503,
                        startupError != null ? startupError : "Database connection is not configured.");
                return;
            }

            if ("/api/auth/demo-accounts".equals(path) && "GET".equals(method)) {
                sendJson(exchange, 200, DefaultAccountsSeeder.toAccountDtos());
                return;
            }

            if ("/api/auth/login".equals(path) && "POST".equals(method)) {
                handleLogin(exchange);
                return;
            }

            AuthenticationSession session = requireSession(exchange);

            if ("/api/auth/logout".equals(path) && "POST".equals(method)) {
                boolean invalidated = context.getAuthenticationService().logout(session.sessionId());
                sendJson(exchange, 200, Map.of("loggedOut", invalidated));
                return;
            }
            if ("/api/auth/me".equals(path) && "GET".equals(method)) {
                sendJson(exchange, 200, ApiDtos.fromSession(session));
                return;
            }

            if ("/api/account/profile".equals(path) && "PUT".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                AuthenticatedUser updated = context.getAccountService().updateProfile(
                        session.sessionId(),
                        JsonUtil.asString(body, "name"),
                        JsonUtil.asString(body, "email"));
                sendJson(exchange, 200, ApiDtos.fromUser(updated));
                return;
            }
            if ("/api/account/password".equals(path) && "POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                String current = JsonUtil.asString(body, "currentPassword");
                String next = JsonUtil.asString(body, "newPassword");
                if (current == null || next == null) {
                    throw new IllegalArgumentException("currentPassword and newPassword are required.");
                }
                context.getAccountService().changePassword(
                        session.sessionId(),
                        current.toCharArray(),
                        next.toCharArray());
                sendJson(exchange, 200, Map.of("changed", true));
                return;
            }

            if ("/api/dashboard".equals(path) && "GET".equals(method)) {
                handleDashboard(exchange, session.user());
                return;
            }

            if (routeApplications(exchange, path, method, query)) return;
            if (routePlacements(exchange, path, method)) return;
            if (routeWorkPlans(exchange, path, method)) return;
            if (routeFeedback(exchange, path, method, query)) return;
            if (routeAttendance(exchange, path, method, query)) return;
            if (routeEvaluations(exchange, path, method)) return;
            if (routeResults(exchange, path, method)) return;
            if (routeNotifications(exchange, path, method, query, session.user())) return;
            if (routePayments(exchange, path, method)) return;
            if (routeDirectory(exchange, path, method)) return;

            sendError(exchange, 404, "Endpoint not found: " + method + " " + path);
        } catch (AuthenticationException ex) {
            sendError(exchange, 401, ex.getMessage());
        } catch (NoSuchElementException ex) {
            sendError(exchange, 404, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            sendError(exchange, 400, ex.getMessage());
        } catch (IllegalStateException ex) {
            sendError(exchange, 409, ex.getMessage());
        } catch (RuntimeException ex) {
            sendError(exchange, 500, ex.getMessage() != null ? ex.getMessage() : "Internal server error.");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        Map<String, Object> body = readJsonBody(exchange);
        String email = JsonUtil.asString(body, "email");
        String password = JsonUtil.asString(body, "password");
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Email and password are required.");
        }
        AuthenticationSession session = context.getAuthenticationService()
                .login(email, password.toCharArray());
        sendJson(exchange, 200, ApiDtos.fromSession(session));
    }

    private void handleDashboard(HttpExchange exchange, AuthenticatedUser user) throws IOException {
        var applications = context.getApplicationService().findAll();
        long pendingApps = applications.stream().filter(a -> "PENDING".equalsIgnoreCase(a.getStatus())).count();
        long approvedApps = applications.stream().filter(a -> "APPROVED".equalsIgnoreCase(a.getStatus())).count();

        var placements = context.getPlacementService().findAll();
        var companies = context.getCompanyService().findAll();
        var students = context.getStudentService().findAll();

        var workPlans = context.getWorkPlanService().findAll();
        long approvedPlans = workPlans.stream().filter(w -> "APPROVED".equalsIgnoreCase(w.getStatus())).count();

        var attendance = context.getAttendanceService().findAll();
        long presentCount = attendance.stream().filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus())).count();

        var evaluations = context.getCompanyEvaluationService().findAll();
        var results = context.getResultService().findAll();
        var payments = context.getPaymentService().findAll();

        var notifications = user.id() != null
                ? context.getNotificationService().findByUserId(user.id())
                : context.getNotificationService().findAll();
        long unreadNotifications = notifications.stream()
                .filter(n -> "UNREAD".equalsIgnoreCase(n.getStatus()))
                .count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("applicationsTotal", applications.size());
        stats.put("applicationsPending", pendingApps);
        stats.put("applicationsApproved", approvedApps);
        stats.put("placementsTotal", placements.size());
        stats.put("companiesTotal", companies.size());
        stats.put("studentsTotal", students.size());
        stats.put("workPlansTotal", workPlans.size());
        stats.put("workPlansApproved", approvedPlans);
        stats.put("attendanceTotal", attendance.size());
        stats.put("attendancePresent", presentCount);
        stats.put("evaluationsTotal", evaluations.size());
        stats.put("resultsTotal", results.size());
        stats.put("paymentsTotal", payments.size());
        stats.put("notificationsTotal", notifications.size());
        stats.put("notificationsUnread", unreadNotifications);

        sendJson(exchange, 200, stats);
    }

    private boolean routeApplications(HttpExchange exchange, String path, String method, Map<String, String> query)
            throws IOException {
        if ("/api/applications".equals(path)) {
            if ("GET".equals(method)) {
                String status = query.get("status");
                List<Application> list = (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status))
                        ? context.getApplicationService().findAll()
                        : context.getApplicationService().findByStatus(status);
                sendJson(exchange, 200, list.stream().map(ApiDtos::fromApplication).toList());
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                Long companyId = JsonUtil.asLong(body, "companyId");
                String status = Optional.ofNullable(JsonUtil.asString(body, "status")).orElse("PENDING");
                LocalDate date = Optional.ofNullable(JsonUtil.asLocalDate(body, "applicationDate"))
                        .orElse(LocalDate.now());
                Application created = context.getApplicationService().createApplication(
                        new Application(null, studentId, companyId, status, date));
                sendJson(exchange, 201, ApiDtos.fromApplication(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/applications/");
        if (id != null) {
            if ("PUT".equals(method) || "PATCH".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Application existing = context.getApplicationService().findById(id)
                        .orElseThrow(() -> new NoSuchElementException("Application not found: " + id));
                if (body.containsKey("status")) {
                    existing.setStatus(JsonUtil.asString(body, "status"));
                }
                if (body.containsKey("studentId")) {
                    existing.setStudentId(JsonUtil.asLong(body, "studentId"));
                }
                if (body.containsKey("companyId")) {
                    existing.setCompanyId(JsonUtil.asLong(body, "companyId"));
                }
                if (body.containsKey("applicationDate")) {
                    existing.setApplicationDate(JsonUtil.asLocalDate(body, "applicationDate"));
                }
                Application updated = context.getApplicationService().updateApplication(existing);
                sendJson(exchange, 200, ApiDtos.fromApplication(updated));
                return true;
            }
            if ("DELETE".equals(method)) {
                context.getApplicationService().deleteApplication(id);
                sendJson(exchange, 200, Map.of("deleted", true));
                return true;
            }
        }
        return false;
    }

    private boolean routePlacements(HttpExchange exchange, String path, String method) throws IOException {
        if ("/api/placements".equals(path)) {
            if ("GET".equals(method)) {
                var list = context.getPlacementService().findAll().stream()
                        .map(ApiDtos::fromPlacement).toList();
                sendJson(exchange, 200, list);
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                Long companyId = JsonUtil.asLong(body, "companyId");
                LocalDate date = Optional.ofNullable(JsonUtil.asLocalDate(body, "assignmentDate"))
                        .orElse(LocalDate.now());
                Placement created = context.getPlacementService().createPlacement(
                        new Placement(null, studentId, companyId, date));
                sendJson(exchange, 201, ApiDtos.fromPlacement(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/placements/");
        if (id != null && "DELETE".equals(method)) {
            context.getPlacementService().deletePlacement(id);
            sendJson(exchange, 200, Map.of("deleted", true));
            return true;
        }
        return false;
    }

    private boolean routeWorkPlans(HttpExchange exchange, String path, String method) throws IOException {
        if ("/api/work-plans".equals(path)) {
            if ("GET".equals(method)) {
                var list = context.getWorkPlanService().findAll().stream()
                        .map(ApiDtos::fromWorkPlan).toList();
                sendJson(exchange, 200, list);
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                Long mentorId = JsonUtil.asLong(body, "mentorId");
                Integer week = JsonUtil.asInteger(body, "week");
                String file = JsonUtil.asString(body, "file");
                String status = Optional.ofNullable(JsonUtil.asString(body, "status")).orElse("SUBMITTED");
                WorkPlan created = context.getWorkPlanService().createWorkPlan(
                        new WorkPlan(null, studentId, mentorId, week, file, status));
                sendJson(exchange, 201, ApiDtos.fromWorkPlan(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/work-plans/");
        if (id != null) {
            if ("PUT".equals(method) || "PATCH".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                WorkPlan existing = context.getWorkPlanService().findById(id)
                        .orElseThrow(() -> new NoSuchElementException("Work plan not found: " + id));
                if (body.containsKey("status")) {
                    existing.setStatus(JsonUtil.asString(body, "status"));
                }
                if (body.containsKey("file")) {
                    existing.setFile(JsonUtil.asString(body, "file"));
                }
                if (body.containsKey("week")) {
                    existing.setWeek(JsonUtil.asInteger(body, "week"));
                }
                WorkPlan updated = context.getWorkPlanService().updateWorkPlan(existing);
                sendJson(exchange, 200, ApiDtos.fromWorkPlan(updated));
                return true;
            }
            if ("DELETE".equals(method)) {
                context.getWorkPlanService().deleteWorkPlan(id);
                sendJson(exchange, 200, Map.of("deleted", true));
                return true;
            }
        }
        return false;
    }

    private boolean routeFeedback(HttpExchange exchange, String path, String method, Map<String, String> query)
            throws IOException {
        if ("/api/feedback".equals(path)) {
            if ("GET".equals(method)) {
                String planIdStr = query.get("planId");
                List<Feedback> list = (planIdStr != null && !planIdStr.isBlank())
                        ? context.getFeedbackService().findByWorkPlanId(Long.parseLong(planIdStr))
                        : context.getFeedbackService().findAll();
                sendJson(exchange, 200, list.stream().map(ApiDtos::fromFeedback).toList());
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long planId = JsonUtil.asLong(body, "planId");
                Long mentorId = JsonUtil.asLong(body, "mentorId");
                String comments = JsonUtil.asString(body, "comments");
                Feedback created = context.getFeedbackService().createFeedback(
                        new Feedback(null, planId, mentorId, comments));
                sendJson(exchange, 201, ApiDtos.fromFeedback(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/feedback/");
        if (id != null && "DELETE".equals(method)) {
            context.getFeedbackService().deleteFeedback(id);
            sendJson(exchange, 200, Map.of("deleted", true));
            return true;
        }
        return false;
    }

    private boolean routeAttendance(HttpExchange exchange, String path, String method, Map<String, String> query)
            throws IOException {
        if ("/api/attendance".equals(path)) {
            if ("GET".equals(method)) {
                String status = query.get("status");
                List<Attendance> list = (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status))
                        ? context.getAttendanceService().findAll()
                        : context.getAttendanceService().findByStatus(status);
                sendJson(exchange, 200, list.stream().map(ApiDtos::fromAttendance).toList());
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                Long supervisorId = JsonUtil.asLong(body, "supervisorId");
                LocalDate date = Optional.ofNullable(JsonUtil.asLocalDate(body, "date"))
                        .orElse(LocalDate.now());
                String status = Optional.ofNullable(JsonUtil.asString(body, "status")).orElse("PRESENT");
                Attendance created = context.getAttendanceService().recordAttendance(
                        new Attendance(null, studentId, supervisorId, date, status));
                sendJson(exchange, 201, ApiDtos.fromAttendance(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/attendance/");
        if (id != null) {
            if ("PUT".equals(method) || "PATCH".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Attendance existing = context.getAttendanceService().findById(id)
                        .orElseThrow(() -> new NoSuchElementException("Attendance record not found: " + id));
                if (body.containsKey("status")) {
                    existing.setStatus(JsonUtil.asString(body, "status"));
                }
                if (body.containsKey("date")) {
                    existing.setDate(JsonUtil.asLocalDate(body, "date"));
                }
                Attendance updated = context.getAttendanceService().updateAttendance(existing);
                sendJson(exchange, 200, ApiDtos.fromAttendance(updated));
                return true;
            }
            if ("DELETE".equals(method)) {
                context.getAttendanceService().deleteAttendance(id);
                sendJson(exchange, 200, Map.of("deleted", true));
                return true;
            }
        }
        return false;
    }

    private boolean routeEvaluations(HttpExchange exchange, String path, String method) throws IOException {
        if ("/api/evaluations".equals(path)) {
            if ("GET".equals(method)) {
                var list = context.getCompanyEvaluationService().findAll().stream()
                        .map(ApiDtos::fromEvaluation).toList();
                sendJson(exchange, 200, list);
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                Long supervisorId = JsonUtil.asLong(body, "supervisorId");
                LocalDate date = Optional.ofNullable(JsonUtil.asLocalDate(body, "evaluationDate"))
                        .orElse(LocalDate.now());
                String scores = JsonUtil.asString(body, "scores");
                String feedback = JsonUtil.asString(body, "feedback");
                CompanyEvaluation created = context.getCompanyEvaluationService().saveEvaluation(
                        new CompanyEvaluation(null, studentId, supervisorId, date, scores, feedback));
                sendJson(exchange, 201, ApiDtos.fromEvaluation(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/evaluations/");
        if (id != null && "DELETE".equals(method)) {
            context.getCompanyEvaluationService().deleteEvaluation(id);
            sendJson(exchange, 200, Map.of("deleted", true));
            return true;
        }
        return false;
    }

    private boolean routeResults(HttpExchange exchange, String path, String method) throws IOException {
        if ("/api/results".equals(path)) {
            if ("GET".equals(method)) {
                var list = context.getResultService().findAll().stream()
                        .map(ApiDtos::fromResult).toList();
                sendJson(exchange, 200, list);
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                String details = JsonUtil.asString(body, "resultDetails");
                LocalDate date = Optional.ofNullable(JsonUtil.asLocalDate(body, "submissionDate"))
                        .orElse(LocalDate.now());
                Result created = context.getResultService().createResult(
                        new Result(null, studentId, details, date));
                sendJson(exchange, 201, ApiDtos.fromResult(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/results/");
        if (id != null && "DELETE".equals(method)) {
            context.getResultService().deleteResult(id);
            sendJson(exchange, 200, Map.of("deleted", true));
            return true;
        }
        return false;
    }

    private boolean routeNotifications(
            HttpExchange exchange, String path, String method, Map<String, String> query, AuthenticatedUser user)
            throws IOException {
        if ("/api/notifications".equals(path)) {
            if ("GET".equals(method)) {
                String scope = query.get("scope");
                List<Notification> list = ("mine".equalsIgnoreCase(scope) && user.id() != null)
                        ? context.getNotificationService().findByUserId(user.id())
                        : context.getNotificationService().findAll();
                sendJson(exchange, 200, list.stream().map(ApiDtos::fromNotification).toList());
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long userId = Optional.ofNullable(JsonUtil.asLong(body, "userId")).orElse(user.id());
                String message = JsonUtil.asString(body, "message");
                LocalDateTime date = Optional.ofNullable(JsonUtil.asLocalDateTime(body, "date"))
                        .orElse(LocalDateTime.now());
                String status = Optional.ofNullable(JsonUtil.asString(body, "status")).orElse("UNREAD");
                Notification created = context.getNotificationService().createNotification(
                        new Notification(null, userId, message, date, status));
                sendJson(exchange, 201, ApiDtos.fromNotification(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/notifications/");
        if (id != null) {
            if ("PUT".equals(method) || "PATCH".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Notification existing = context.getNotificationService().findById(id)
                        .orElseThrow(() -> new NoSuchElementException("Notification not found: " + id));
                if (body.containsKey("status")) {
                    existing.setStatus(JsonUtil.asString(body, "status"));
                }
                Notification updated = context.getNotificationService().updateNotification(existing);
                sendJson(exchange, 200, ApiDtos.fromNotification(updated));
                return true;
            }
            if ("DELETE".equals(method)) {
                context.getNotificationService().deleteNotification(id);
                sendJson(exchange, 200, Map.of("deleted", true));
                return true;
            }
        }
        return false;
    }

    private boolean routePayments(HttpExchange exchange, String path, String method) throws IOException {
        if ("/api/payments".equals(path)) {
            if ("GET".equals(method)) {
                var list = context.getPaymentService().findAll().stream()
                        .map(ApiDtos::fromPayment).toList();
                sendJson(exchange, 200, list);
                return true;
            }
            if ("POST".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Long studentId = JsonUtil.asLong(body, "studentId");
                BigDecimal amount = JsonUtil.asBigDecimal(body, "amount");
                LocalDate date = Optional.ofNullable(JsonUtil.asLocalDate(body, "date"))
                        .orElse(LocalDate.now());
                String status = Optional.ofNullable(JsonUtil.asString(body, "status")).orElse("PENDING");
                String reference = JsonUtil.asString(body, "reference");
                Payment created = context.getPaymentService().recordPayment(
                        new Payment(null, studentId, amount, date, status, reference));
                sendJson(exchange, 201, ApiDtos.fromPayment(created));
                return true;
            }
        }
        Long id = extractId(path, "/api/payments/");
        if (id != null) {
            if ("PUT".equals(method) || "PATCH".equals(method)) {
                Map<String, Object> body = readJsonBody(exchange);
                Payment existing = context.getPaymentService().findById(id)
                        .orElseThrow(() -> new NoSuchElementException("Payment not found: " + id));
                if (body.containsKey("status")) {
                    existing.setStatus(JsonUtil.asString(body, "status"));
                }
                Payment updated = context.getPaymentService().updatePayment(existing);
                sendJson(exchange, 200, ApiDtos.fromPayment(updated));
                return true;
            }
            if ("DELETE".equals(method)) {
                context.getPaymentService().deletePayment(id);
                sendJson(exchange, 200, Map.of("deleted", true));
                return true;
            }
        }
        return false;
    }

    private boolean routeDirectory(HttpExchange exchange, String path, String method) throws IOException {
        if (!"GET".equals(method)) {
            return false;
        }
        switch (path) {
            case "/api/students" -> {
                sendJson(exchange, 200, context.getStudentService().findAll().stream()
                        .map(ApiDtos::fromStudent).toList());
                return true;
            }
            case "/api/companies" -> {
                sendJson(exchange, 200, context.getCompanyService().findAll().stream()
                        .map(ApiDtos::fromCompany).toList());
                return true;
            }
            case "/api/mentors" -> {
                sendJson(exchange, 200, context.getMentorService().findAll().stream()
                        .map(ApiDtos::fromMentor).toList());
                return true;
            }
            case "/api/supervisors" -> {
                sendJson(exchange, 200, context.getCompanySupervisorService().findAll().stream()
                        .map(ApiDtos::fromSupervisor).toList());
                return true;
            }
            case "/api/departments" -> {
                sendJson(exchange, 200, context.getDepartmentService().findAll().stream()
                        .map(ApiDtos::fromDepartment).toList());
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private AuthenticationSession requireSession(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AuthenticationException("Authentication required.");
        }
        String token = authHeader.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new AuthenticationException("Authentication required.");
        }
        return context.getSessionManager().findSession(token)
                .orElseThrow(() -> new AuthenticationException("Session is invalid or expired."));
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        if (!Files.isDirectory(staticRoot)) {
            sendJson(exchange, 200, Map.of(
                    "service", "Student Internship Management API",
                    "frontend", "Run Vite dev server in presentation/frontend or build dist/"));
            return;
        }
        String reqPath = exchange.getRequestURI().getPath();
        if ("/".equals(reqPath)) {
            reqPath = "/index.html";
        }
        Path candidate = staticRoot.resolve(reqPath.substring(1)).normalize();
        if (!candidate.startsWith(staticRoot) || !Files.isRegularFile(candidate)) {
            candidate = staticRoot.resolve("index.html");
        }
        if (!Files.isRegularFile(candidate)) {
            sendError(exchange, 404, "Static asset not found.");
            return;
        }
        byte[] bytes = Files.readAllBytes(candidate);
        exchange.getResponseHeaders().set("Content-Type", contentType(candidate.getFileName().toString()));
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String contentType(String filename) {
        if (filename.endsWith(".html")) return "text/html; charset=utf-8";
        if (filename.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (filename.endsWith(".css")) return "text/css; charset=utf-8";
        if (filename.endsWith(".svg")) return "image/svg+xml";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".json")) return "application/json; charset=utf-8";
        return "application/octet-stream";
    }

    private static void addCorsHeaders(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static Map<String, Object> readJsonBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            String raw = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return JsonUtil.parseObject(raw);
        }
    }

    private static void sendJson(HttpExchange exchange, int status, Object payload) throws IOException {
        byte[] bytes = JsonUtil.toJson(payload).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("error", message != null ? message : "Request failed."));
    }

    private static Long extractId(String path, String prefix) {
        if (!path.startsWith(prefix)) {
            return null;
        }
        String tail = path.substring(prefix.length());
        if (tail.isEmpty() || tail.contains("/")) {
            return null;
        }
        try {
            return Long.parseLong(tail);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid numeric ID: " + tail);
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return params;
        }
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                params.put(k, v);
            }
        }
        return params;
    }
}

