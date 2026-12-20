package internshipmanagement.presentation;

import internshipmanagement.application.AuthenticationSession;
import internshipmanagement.infrastructure.ApplicationContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DefaultAccountsSeederTest {

    @Test
    void seedsAndAuthenticatesDefaultAccountForEveryDashboard() {
        ApplicationContext context = ApplicationContext.inMemory();
        DefaultAccountsSeeder.seed(context);
        DefaultAccountsSeeder.seed(context); // idempotent on repeat calls

        assertEquals(4, context.getUserRepository().findAll().size());
        assertFalse(context.getApplicationService().findAll().isEmpty());
        assertFalse(context.getPlacementService().findAll().isEmpty());
        assertFalse(context.getWorkPlanService().findAll().isEmpty());
        assertFalse(context.getAttendanceService().findAll().isEmpty());

        for (var spec : DefaultAccountsSeeder.DEFAULT_ACCOUNTS) {
            AuthenticationSession session = context.getAuthenticationService().login(
                    spec.email(),
                    DefaultAccountsSeeder.DEFAULT_PASSWORD.toCharArray());
            assertNotNull(session.sessionId());
            assertEquals(spec.role(), session.user().role());
            assertEquals(spec.email(), session.user().email());
        }
    }
}

