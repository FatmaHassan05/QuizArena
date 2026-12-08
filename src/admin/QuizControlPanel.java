package admin;

import common.AppTheme;
import components.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import service.QuizService;

/** Screen 9 - Quiz Control: start / finish with state-dependent buttons. */
public class QuizControlPanel extends BasePanel {
    private final JLabel title = AppTheme.label(" ", AppTheme.h2(), AppTheme.TEXT);
    private final StatusBadge statusBadge = new StatusBadge("Waiting", StatusBadge.Kind.WARNING);
    private final JLabel meta = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);
    private final JLabel timer = AppTheme.label("00:00", AppTheme.bold(72), AppTheme.TEXT);
    private final JLabel timerStatus = AppTheme.label(" ", AppTheme.bold(13), AppTheme.TEXT_MUTED);
    private final JProgressBar bar = new JProgressBar(0, 1000);
    private final StatCard participants = new StatCard("PARTICIPANTS");
    private final StatCard progress = new StatCard("QUESTION PROGRESS");
    private final StatCard duration = new StatCard("DURATION");
    private final StyledButton start = new StyledButton("Start Quiz", StyledButton.Kind.SUCCESS);
    private final StyledButton finish = new StyledButton("Finish Quiz", StyledButton.Kind.DANGER);
    private final StyledButton reset = new StyledButton("Reset Demo", StyledButton.Kind.SECONDARY);
    private final JLabel hint = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);
    private final ToastBar toast = new ToastBar();

    public QuizControlPanel(QuizService service) {
        super(service, "Quiz Control", "Start and finish the quiz, and watch the countdown");
        CardPanel card = new CardPanel(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        title.setAlignmentX(LEFT_ALIGNMENT);
        meta.setAlignmentX(LEFT_ALIGNMENT);
        t.add(title);
        t.add(Box.createVerticalStrut(4));
        t.add(meta);
        head.add(t, BorderLayout.CENTER);
        head.add(statusBadge, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel mid = new JPanel();
        mid.setOpaque(false);
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        timer.setAlignmentX(CENTER_ALIGNMENT);
        timerStatus.setAlignmentX(CENTER_ALIGNMENT);
        AppTheme.styleProgress(bar, AppTheme.PRIMARY);
        bar.setMaximumSize(new Dimension(520, 10));
        bar.setPreferredSize(new Dimension(520, 10));
        bar.setAlignmentX(CENTER_ALIGNMENT);
        mid.add(Box.createVerticalGlue());
        mid.add(timer);
        mid.add(timerStatus);
        mid.add(Box.createVerticalStrut(14));
        mid.add(bar);
        mid.add(Box.createVerticalGlue());
        card.add(mid, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout(0, 14));
        foot.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(participants); stats.add(progress); stats.add(duration);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btns.setOpaque(false);
        start.setPreferredSize(new Dimension(160, 46));
        finish.setPreferredSize(new Dimension(160, 46));
        btns.add(start); btns.add(finish); btns.add(reset);
        JPanel hintBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        hintBox.setOpaque(false);
        hintBox.add(hint);
        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setOpaque(false);
        lower.add(btns, BorderLayout.NORTH);
        lower.add(hintBox, BorderLayout.CENTER);
        foot.add(stats, BorderLayout.NORTH);
        foot.add(lower, BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout(0, 8));
        wrap.setOpaque(false);
        wrap.add(toast, BorderLayout.NORTH);
        wrap.add(card, BorderLayout.CENTER);
        setContent(wrap);

        start.addActionListener(e -> {
            try {
                service.startQuiz();
                toast.show("Quiz started. Participants in the waiting room were moved to the first question.", StatusBadge.Kind.SUCCESS);
            } catch (IllegalStateException ex) { toast.show(ex.getMessage(), StatusBadge.Kind.ERROR); }
        });
        finish.addActionListener(e -> {
            int notDone = 0;
            for (model.Player p : service.getPlayers())
                if (service.isPlayerConnected(p) && p.getStatus() != model.Player.Status.FINISHED) notDone++;
            int r = JOptionPane.showConfirmDialog(this,
                    "Finish the quiz now?\n" + notDone + " connected participant(s) have not finished yet.\nAnswers already submitted will be scored.",
                    "Finish quiz early", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                try { service.finishQuiz(); toast.show("Quiz finished. Final results are ready.", StatusBadge.Kind.SUCCESS); }
                catch (IllegalStateException ex) { toast.show(ex.getMessage(), StatusBadge.Kind.ERROR); }
            }
        });
        reset.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Reset the demo? Scores and participants return to their initial state.",
                    "Reset demo", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r == JOptionPane.YES_OPTION) { service.resetDemo(); toast.show("Demo reset. The quiz is ready to start again.", StatusBadge.Kind.INFO); }
        });
    }

    @Override protected void refresh() {
        QuizService.State st = service.getState();
        int total = service.getDurationMinutes() * 60;
        int rem = service.getRemainingSeconds();
        title.setText(service.getQuizTitle());
        meta.setText(service.getQuestionCount() + " questions  |  access code " + service.getAccessCode());
        statusBadge.set(stateText(st), stateKind(st));
        timer.setText(AppTheme.formatTime(rem));
        bar.setValue(total == 0 ? 0 : (int) (1000L * (total - rem) / total));
        participants.setValue(service.getConnectedCount() + " online");
        progress.setValue(st == QuizService.State.NOT_STARTED ? "-" : service.getCurrentQuestionNumber() + " / " + service.getQuestionCount());
        duration.setValue(service.getDurationMinutes() + " min");

        boolean serverUp = service.isServerRunning();
        boolean valid = service.getQuestionCount() > 0 && !service.getQuizTitle().trim().isEmpty();
        start.setEnabled(st == QuizService.State.NOT_STARTED && serverUp && valid);
        finish.setEnabled(st == QuizService.State.RUNNING);
        reset.setEnabled(st != QuizService.State.RUNNING);

        Color c = AppTheme.TEXT;
        String ts, h;
        switch (st) {
            case NOT_STARTED:
                ts = valid ? "Timer ready" : "Quiz not configured";
                h = !serverUp ? "Start is disabled: the server is stopped (Overview > Start Server)."
                        : !valid ? "Start is disabled: add at least one question in Quiz Management."
                        : "Ready. Press Start Quiz when participants have joined.";
                break;
            case RUNNING:
                if (!serverUp) { ts = "Timer paused - server stopped"; c = AppTheme.ERROR; }
                else if (rem <= 60) { ts = "Quiz almost finished"; c = AppTheme.WARNING; }
                else ts = "Timer running";
                h = "Finish Quiz ends the quiz for everyone immediately.";
                break;
            default:
                if (service.getEndReason() == QuizService.EndReason.TIME_EXPIRED) { ts = "Time expired"; c = AppTheme.ERROR; }
                else if (service.getEndReason() == QuizService.EndReason.ADMIN_ENDED) ts = "Finished manually by Admin";
                else ts = "Quiz already finished";
                h = "This quiz is finished. See Results, or Reset Demo to run it again.";
        }
        timer.setForeground(st == QuizService.State.RUNNING && rem <= 60 ? AppTheme.WARNING : st == QuizService.State.FINISHED && rem == 0 ? AppTheme.ERROR : AppTheme.TEXT);
        timerStatus.setText(ts);
        timerStatus.setForeground(c == AppTheme.TEXT ? AppTheme.TEXT_MUTED : c);
        hint.setText(h);
    }
}
