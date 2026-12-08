package admin;

import common.AppTheme;
import components.*;
import java.awt.*;
import javax.swing.*;
import service.QuizService;

/** Admin / server application window: header + sidebar + CardLayout pages. */
public class AdminDashboard extends JFrame {
    public static final String OVERVIEW = "overview", QUIZ = "quiz", PARTICIPANTS = "participants",
            CONTROL = "control", LEADERBOARD = "leaderboard", RESULTS = "results";

    private final QuizService service;
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final Sidebar sidebar;
    private final StatusBadge serverBadge = new StatusBadge("Server running", StatusBadge.Kind.SUCCESS);
    private final JLabel port = AppTheme.label(" ", AppTheme.bold(13), AppTheme.TEXT_MUTED);
    private final JLabel connected = AppTheme.label(" ", AppTheme.bold(13), AppTheme.TEXT_MUTED);

    public AdminDashboard(QuizService service) {
        super("QuizArena Admin");
        this.service = service;
        setIconImage(AppTheme.createLogo(64));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocation(30, 30);
        getContentPane().setBackground(AppTheme.BG);
        setLayout(new BorderLayout());

        HeaderPanel header = new HeaderPanel("Admin");
        header.getRight().add(serverBadge);
        header.getRight().add(port);
        header.getRight().add(connected);
        header.getRight().add(new StatusBadge("Administrator", StatusBadge.Kind.INFO));
        add(header, BorderLayout.NORTH);

        pages.setBackground(AppTheme.BG);
        pages.add(new OverviewPanel(service, this::navigate), OVERVIEW);
        pages.add(new QuizManagementPanel(service), QUIZ);
        pages.add(new ParticipantsPanel(service), PARTICIPANTS);
        pages.add(new QuizControlPanel(service), CONTROL);
        pages.add(new AdminLeaderboardPanel(service), LEADERBOARD);
        pages.add(new ResultsPanel(service), RESULTS);
        add(pages, BorderLayout.CENTER);

        sidebar = new Sidebar(key -> cards.show(pages, key));
        sidebar.addItem(OVERVIEW, "Overview", NavIcon.Type.OVERVIEW);
        sidebar.addItem(QUIZ, "Quiz Management", NavIcon.Type.QUIZ);
        sidebar.addItem(PARTICIPANTS, "Participants", NavIcon.Type.PARTICIPANTS);
        sidebar.addItem(CONTROL, "Quiz Control", NavIcon.Type.CONTROL);
        sidebar.addItem(LEADERBOARD, "Leaderboard", NavIcon.Type.LEADERBOARD);
        sidebar.addItem(RESULTS, "Results", NavIcon.Type.RESULTS);
        sidebar.addFooter(AppTheme.label("Demo mode - simulated data", AppTheme.small(), AppTheme.ACCENT));
        add(sidebar, BorderLayout.WEST);
        sidebar.select(OVERVIEW);

        service.addListener(this::refreshHeader);
        refreshHeader();
    }

    public void navigate(String key) { sidebar.select(key); }

    private void refreshHeader() {
        boolean up = service.isServerRunning();
        serverBadge.set(up ? "Server running" : "Server stopped", up ? StatusBadge.Kind.SUCCESS : StatusBadge.Kind.ERROR);
        port.setText("Port " + service.getPort());
        connected.setText(service.getConnectedCount() + " connected");
    }
}
