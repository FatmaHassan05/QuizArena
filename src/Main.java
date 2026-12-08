import admin.AdminDashboard;
import client.ClientApplication;
import common.AppTheme;
import javax.swing.SwingUtilities;
import service.DemoQuizService;
import service.QuizService;

/**
 * Launches QuizArena in demo mode.
 *   (no args)  Admin dashboard + participant client, sharing one simulated quiz
 *   admin      Admin dashboard only
 *   client     Participant client only
 */
public class Main {
    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0].toLowerCase() : "both";
        SwingUtilities.invokeLater(() -> {
            AppTheme.install();
            QuizService service = new DemoQuizService();
            if (!mode.equals("client")) new AdminDashboard(service).setVisible(true);
            if (!mode.equals("admin")) new ClientApplication(service).start();
        });
    }
}
