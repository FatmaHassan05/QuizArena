package admin;

import common.AppTheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import service.QuizService;

/** Common skeleton for admin pages: title block + content, auto-refresh on service changes. */
abstract class BasePanel extends JPanel {
    protected final QuizService service;
    private final Runnable listener = this::refresh;

    BasePanel(QuizService service, String title, String subtitle) {
        super(new BorderLayout(0, 20));
        this.service = service;
        setBackground(AppTheme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = AppTheme.label(title, AppTheme.h1(), AppTheme.TEXT);
        JLabel s = AppTheme.label(subtitle, AppTheme.body(), AppTheme.TEXT_MUTED);
        t.setAlignmentX(LEFT_ALIGNMENT);
        s.setAlignmentX(LEFT_ALIGNMENT);
        head.add(t);
        head.add(Box.createVerticalStrut(4));
        head.add(s);
        add(head, BorderLayout.NORTH);
    }

    protected void setContent(JComponent c) { add(c, BorderLayout.CENTER); }

    protected abstract void refresh();

    @Override public void addNotify() { super.addNotify(); service.addListener(listener); refresh(); }
    @Override public void removeNotify() { service.removeListener(listener); super.removeNotify(); }

    // ---- shared helpers ----
    static components.StatusBadge.Kind stateKind(QuizService.State s) {
        return s == QuizService.State.RUNNING ? components.StatusBadge.Kind.SUCCESS
                : s == QuizService.State.FINISHED ? components.StatusBadge.Kind.INFO : components.StatusBadge.Kind.WARNING;
    }

    static String stateText(QuizService.State s) {
        return s == QuizService.State.RUNNING ? "Running" : s == QuizService.State.FINISHED ? "Finished" : "Waiting to start";
    }

    static JLabel cardTitle(String text) {
        JLabel l = AppTheme.label(text, AppTheme.bold(12), AppTheme.TEXT_MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
