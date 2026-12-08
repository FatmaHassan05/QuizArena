package client;

import common.AppTheme;
import components.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Player;
import service.QuizService;

/** Screen 2 - Waiting Room. Moves to the quiz automatically when the Admin starts it. */
public class WaitingRoomFrame extends BaseClientFrame {
    private final Player player;
    private final Spinner spinner = new Spinner();
    private final JLabel headline = AppTheme.label("Waiting for the Admin to start the quiz.", AppTheme.h1(), AppTheme.TEXT);
    private final JLabel detail = AppTheme.label("You are in the lobby. The quiz begins as soon as the Admin starts it.", AppTheme.body(), AppTheme.TEXT_MUTED);
    private final StatusBadge connection = new StatusBadge("Connected", StatusBadge.Kind.SUCCESS);
    private final StatusBadge stateBadge = new StatusBadge("Waiting", StatusBadge.Kind.WARNING);
    private final JLabel connected = AppTheme.label("-", AppTheme.bold(16), AppTheme.TEXT);
    private final StyledButton demoStart = new StyledButton("Demo: simulate Admin start", StyledButton.Kind.SECONDARY);
    private final StyledButton leave = new StyledButton("Leave Quiz", StyledButton.Kind.SECONDARY);
    private boolean starting;

    public WaitingRoomFrame(ClientApplication app, QuizService service, Player player) {
        super("Waiting Room", app, service);
        this.player = player;
        buildUi();
    }

    private void buildUi() {
        setLayout(new BorderLayout());
        HeaderPanel header = new HeaderPanel("");
        header.setCenterText(service.getQuizTitle());
        header.getRight().add(AppTheme.label(player.getId() + "  " + player.getName(), AppTheme.bold(13), AppTheme.TEXT_MUTED));
        header.getRight().add(connection);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(AppTheme.BG);
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        spinner.setAlignmentX(CENTER_ALIGNMENT);
        headline.setAlignmentX(CENTER_ALIGNMENT);
        detail.setAlignmentX(CENTER_ALIGNMENT);
        stateBadge.setAlignmentX(CENTER_ALIGNMENT);
        col.add(spinner);
        col.add(Box.createVerticalStrut(20));
        col.add(headline);
        col.add(Box.createVerticalStrut(8));
        col.add(detail);
        col.add(Box.createVerticalStrut(14));
        col.add(stateBadge);
        col.add(Box.createVerticalStrut(28));

        CardPanel info = new CardPanel(new GridLayout(1, 4, 24, 0));
        info.setBorder(new EmptyBorder(20, 28, 20, 28));
        info.add(infoCell("PARTICIPANT", player.getName()));
        info.add(infoCell("PLAYER ID", player.getId()));
        info.add(infoCell("QUIZ", service.getQuizTitle()));
        JPanel cc = new JPanel(new BorderLayout(0, 4));
        cc.setOpaque(false);
        cc.add(AppTheme.label("CONNECTED PARTICIPANTS", AppTheme.small(), AppTheme.TEXT_MUTED), BorderLayout.NORTH);
        cc.add(connected, BorderLayout.CENTER);
        info.add(cc);
        info.setMaximumSize(new Dimension(760, 100));
        info.setAlignmentX(CENTER_ALIGNMENT);
        col.add(info);
        col.add(Box.createVerticalStrut(28));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(leave);
        buttons.add(demoStart);
        buttons.setAlignmentX(CENTER_ALIGNMENT);
        col.add(buttons);
        col.add(Box.createVerticalStrut(12));
        JLabel hint = AppTheme.label("Demo mode: use Quiz Control in the Admin window, or the demo button above, to start the quiz.", AppTheme.small(), AppTheme.ACCENT);
        hint.setAlignmentX(CENTER_ALIGNMENT);
        col.add(hint);
        center.add(col);
        add(center, BorderLayout.CENTER);

        leave.addActionListener(e -> { app.showLogin(null); });
        demoStart.addActionListener(e -> {
            try { service.startQuiz(); }
            catch (IllegalStateException ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot start quiz", JOptionPane.WARNING_MESSAGE); }
        });
    }

    private JPanel infoCell(String caption, String value) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(AppTheme.label(caption, AppTheme.small(), AppTheme.TEXT_MUTED), BorderLayout.NORTH);
        JLabel v = AppTheme.label(value, AppTheme.bold(16), AppTheme.TEXT);
        v.setToolTipText(value);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    @Override protected void onServiceChanged() {
        if (service.getPlayer(player.getId()) == null) { app.showLogin("The session was reset by the Admin."); return; }
        connected.setText(service.getConnectedCount() + " online");
        if (!service.isServerRunning()) {
            connection.set("Connection lost", StatusBadge.Kind.ERROR);
            stateBadge.set("Reconnecting...", StatusBadge.Kind.ERROR);
            headline.setText("Connection lost");
            detail.setText("The server is not reachable. This screen updates when it comes back.");
            spinner.setRunning(false);
            return;
        }
        connection.set("Connected", StatusBadge.Kind.SUCCESS);
        switch (service.getState()) {
            case NOT_STARTED:
                headline.setText("Waiting for the Admin to start the quiz.");
                detail.setText("You are in the lobby. The quiz begins as soon as the Admin starts it.");
                stateBadge.set("Waiting", StatusBadge.Kind.WARNING);
                spinner.setRunning(true);
                break;
            case RUNNING:
                if (!starting) {
                    starting = true;
                    headline.setText("The quiz is starting!");
                    detail.setText("The Admin started the quiz. Get ready...");
                    stateBadge.set("Running", StatusBadge.Kind.SUCCESS);
                    demoStart.setEnabled(false);
                    leave.setEnabled(false);
                    Timer t = new Timer(1400, e -> { if (isDisplayable()) app.showQuiz(player); });
                    t.setRepeats(false);
                    t.start();
                }
                break;
            default:
                headline.setText("Quiz unavailable");
                detail.setText("This quiz has already finished. Return to join another quiz.");
                stateBadge.set("Finished", StatusBadge.Kind.INFO);
                spinner.setRunning(false);
                demoStart.setVisible(false);
                leave.setText("Back to Join Screen");
        }
    }

    /** Simple rotating arc, easy to reproduce in plain Swing. */
    private static class Spinner extends JComponent {
        private int angle;
        private boolean running = true;
        private final Timer timer = new Timer(40, e -> { angle = (angle + 12) % 360; repaint(); });

        Spinner() { setPreferredSize(new Dimension(72, 72)); setMaximumSize(new Dimension(72, 72)); timer.start(); }
        void setRunning(boolean r) { running = r; if (r) timer.start(); else timer.stop(); repaint(); }

        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            AppTheme.aa(g2);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(AppTheme.BORDER);
            g2.drawOval(8, 8, 56, 56);
            g2.setColor(running ? AppTheme.PRIMARY : AppTheme.ERROR);
            g2.drawArc(8, 8, 56, 56, running ? -angle : 90, 100);
            g2.dispose();
        }
    }
}
