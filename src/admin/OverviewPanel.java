package admin;

import common.AppTheme;
import components.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import service.QuizService;

/** Screen 6 - Admin Dashboard Overview. */
public class OverviewPanel extends BasePanel {
    private final StatCard total = new StatCard("TOTAL PARTICIPANTS");
    private final StatCard connected = new StatCard("CONNECTED");
    private final StatCard status = new StatCard("QUIZ STATUS");
    private final StatCard remaining = new StatCard("REMAINING TIME");
    private final StatCard current = new StatCard("CURRENT QUESTION");
    private final JLabel quizTitle = AppTheme.label(" ", AppTheme.h2(), AppTheme.TEXT);
    private final JLabel quizMeta = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);
    private final JLabel code = AppTheme.label(" ", AppTheme.bold(14), AppTheme.ACCENT);
    private final StatusBadge serverBadge = new StatusBadge("Running", StatusBadge.Kind.SUCCESS);
    private final JLabel serverInfo = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);
    private final StyledButton serverToggle = new StyledButton("Stop Server", StyledButton.Kind.DANGER);
    private final DefaultListModel<String> activityModel = new DefaultListModel<>();

    public OverviewPanel(QuizService service, Consumer<String> navigate) {
        super(service, "Overview", "Live summary of the quiz server");
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setOpaque(false);
        for (StatCard c : new StatCard[] {total, connected, status, remaining, current}) stats.add(c);

        // quiz card
        CardPanel quizCard = new CardPanel(new BorderLayout(0, 12));
        JPanel qi = new JPanel();
        qi.setOpaque(false);
        qi.setLayout(new BoxLayout(qi, BoxLayout.Y_AXIS));
        qi.add(cardTitle("CURRENT QUIZ"));
        qi.add(Box.createVerticalStrut(8));
        quizTitle.setAlignmentX(LEFT_ALIGNMENT); quizMeta.setAlignmentX(LEFT_ALIGNMENT); code.setAlignmentX(LEFT_ALIGNMENT);
        qi.add(quizTitle);
        qi.add(Box.createVerticalStrut(4));
        qi.add(quizMeta);
        qi.add(Box.createVerticalStrut(4));
        qi.add(code);
        quizCard.add(qi, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        StyledButton manage = new StyledButton("Manage Quiz", StyledButton.Kind.SECONDARY);
        StyledButton control = new StyledButton("Quiz Control");
        StyledButton people = new StyledButton("Participants", StyledButton.Kind.SECONDARY);
        manage.addActionListener(e -> navigate.accept(AdminDashboard.QUIZ));
        control.addActionListener(e -> navigate.accept(AdminDashboard.CONTROL));
        people.addActionListener(e -> navigate.accept(AdminDashboard.PARTICIPANTS));
        actions.add(control); actions.add(manage); actions.add(people);
        quizCard.add(actions, BorderLayout.SOUTH);

        // server card
        CardPanel serverCard = new CardPanel(new BorderLayout(0, 12));
        JPanel si = new JPanel();
        si.setOpaque(false);
        si.setLayout(new BoxLayout(si, BoxLayout.Y_AXIS));
        si.add(cardTitle("SERVER STATUS"));
        si.add(Box.createVerticalStrut(10));
        serverBadge.setAlignmentX(LEFT_ALIGNMENT);
        serverInfo.setAlignmentX(LEFT_ALIGNMENT);
        si.add(serverBadge);
        si.add(Box.createVerticalStrut(10));
        si.add(serverInfo);
        serverCard.add(si, BorderLayout.CENTER);
        JPanel sa = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sa.setOpaque(false);
        sa.add(serverToggle);
        serverCard.add(sa, BorderLayout.SOUTH);
        serverToggle.addActionListener(e -> toggleServer());

        JPanel two = new JPanel(new GridLayout(1, 2, 16, 0));
        two.setOpaque(false);
        two.add(quizCard);
        two.add(serverCard);
        two.setPreferredSize(new Dimension(10, 190));

        JPanel top = new JPanel(new BorderLayout(0, 16));
        top.setOpaque(false);
        top.add(stats, BorderLayout.NORTH);
        top.add(two, BorderLayout.CENTER);

        CardPanel actCard = new CardPanel(new BorderLayout(0, 10));
        actCard.add(cardTitle("RECENT ACTIVITY"), BorderLayout.NORTH);
        JList<String> list = new JList<>(activityModel);
        list.setBackground(AppTheme.CARD);
        list.setForeground(AppTheme.TEXT);
        list.setFont(AppTheme.body());
        list.setFixedCellHeight(28);
        list.setSelectionBackground(AppTheme.SELECTED_BG);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, false, false);
                setBackground(AppTheme.CARD);
                setForeground(i == 0 ? AppTheme.TEXT : AppTheme.TEXT_MUTED);
                setBorder(new EmptyBorder(0, 4, 0, 4));
                return this;
            }
        });
        JScrollPane sp = AppTheme.scroll(list);
        sp.setBorder(null);
        actCard.add(sp, BorderLayout.CENTER);

        body.add(top, BorderLayout.NORTH);
        body.add(actCard, BorderLayout.CENTER);
        setContent(body);
    }

    private void toggleServer() {
        if (service.isServerRunning()) {
            String extra = service.getState() == QuizService.State.RUNNING ? "\nThe quiz is running; the timer will pause." : "";
            int r = JOptionPane.showConfirmDialog(this,
                    "Stop the server? All participants will be disconnected." + extra,
                    "Stop server", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION) service.setServerRunning(false);
        } else {
            service.setServerRunning(true);
        }
    }

    @Override protected void refresh() {
        QuizService.State st = service.getState();
        total.setValue(String.valueOf(service.getPlayers().size()));
        total.setSubtitle("registered");
        connected.setValue(String.valueOf(service.getConnectedCount()));
        connected.setValueColor(service.getConnectedCount() > 0 ? AppTheme.SUCCESS : AppTheme.TEXT);
        connected.setSubtitle("online now");
        status.setValue(stateText(st));
        status.setValueColor(StatusBadge.color(stateKind(st)));
        status.setSubtitle(st == QuizService.State.RUNNING ? "started " + service.getStartedAt() : " ");
        int rem = service.getRemainingSeconds();
        remaining.setValue(AppTheme.formatTime(rem));
        remaining.setValueColor(st == QuizService.State.RUNNING && rem <= 60 ? AppTheme.WARNING : AppTheme.TEXT);
        remaining.setSubtitle("of " + service.getDurationMinutes() + " min");
        int n = service.getQuestionCount();
        current.setValue(st == QuizService.State.NOT_STARTED ? "-" : service.getCurrentQuestionNumber() + " / " + n);
        current.setSubtitle("furthest participant");

        quizTitle.setText(service.getQuizTitle());
        quizMeta.setText(n + " questions  |  " + service.getDurationMinutes() + " min");
        code.setText("Access code: " + service.getAccessCode());

        boolean up = service.isServerRunning();
        serverBadge.set(up ? "Server running" : "Server stopped", up ? StatusBadge.Kind.SUCCESS : StatusBadge.Kind.ERROR);
        serverInfo.setText("Port " + service.getPort() + "  |  " + service.getConnectedCount() + " active connections");
        serverToggle.setText(up ? "Stop Server" : "Start Server");
        serverToggle.setEnabled(true);

        List<String> act = service.getActivity();
        if (!act.equals(java.util.Collections.list(activityModel.elements()))) {
            activityModel.clear();
            for (String a : act) activityModel.addElement(a);
        }
    }
}
