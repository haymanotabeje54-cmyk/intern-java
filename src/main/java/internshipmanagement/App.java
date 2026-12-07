package internshipmanagement;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class App {
    public String getGreeting() {
        return "Hello World!";
    }

    public static void main(String[] args) {
        try {
            initializeApplication();
        } finally {
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }

    private static void initializeApplication() {
        new ApplicationContext();

        System.out.println(
                "Repository and service initialization completed.");
    }
}
