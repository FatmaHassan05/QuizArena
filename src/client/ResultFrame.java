package client;

import common.AppTheme;
import components.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Player;
import model.PlayerResult;
import service.QuizService;

/** Screen 4 - Final Result (with leaderboard preview). All numbers come from the service. */
public class ResultFrame extends BaseClientFrame {
    private final Player player;
    private final JLabel headline = AppTheme.label(" ", AppTheme.h1(), AppTheme.TEXT);
    private final JLabel sub = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);
    private final StatusBadge finality = new StatusBadge("Final", StatusBadge.Kind.INFO);
    private final StatCard score = new StatCard("FINAL SCORE");
    private final StatCard rank = new StatCard("FINAL RANK");
    private final StatCard correct = new StatCard("CORRECT");
    private final StatCard wrong = new StatCard("WRONG");
    private final StatCard unanswered = new StatCard("UNANSWERED");
    private final StatCard accuracy = new StatCard("ACCURACY");

    public ResultFrame(ClientApplication app, QuizService service, Player player) {
        super("Result", app, service);
        this.player = player;
        buildUi();
    }

    private void buildUi() {
        setLayout(new BorderLayout());
        HeaderPanel header = new HeaderPanel("");
        header.setCenterText(service.getQuizTitle());
        header.getRight().add(AppTheme.label(player.getId() + "  " + player.getName(), AppTheme.bold(13), AppTheme.TEXT_MUTED));
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(AppTheme.BG);
        content.setBorder(new EmptyBorder(24, 40, 24, 40));

        JPanel head = new JPanel(new BorderLayout(16, 0));
        head.setOpaque(false);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        headline.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        texts.add(headline);
        texts.add(Box.createVerticalStrut(4));
        texts.add(sub);
        head.add(texts, BorderLayout.CENTER);
        head.add(finality, BorderLayout.EAST);
        content.add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);
        for (StatCard c : new StatCard[] {score, rank, accuracy, correct, wrong, unanswered}) grid.add(c);

        CardPanel board = new CardPanel(new BorderLayout(0, 12));
        board.add(new LeaderboardPanel(service, player.getId(), false, 5, true), BorderLayout.CENTER);
        StyledButton full = new StyledButton("View Full Leaderboard", StyledButton.Kind.SECONDARY);
        full.addActionListener(e -> app.showLeaderboard(player.getId()));
        JPanel fullRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        fullRow.setOpaque(false);
        fullRow.add(full);
        board.add(fullRow, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 20, 0));
        center.setOpaque(false);
        center.add(grid);
        center.add(board);
        content.add(center, BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        foot.setOpaque(false);
        StyledButton close = new StyledButton("Return to Join Screen");
        close.addActionListener(e -> app.showLogin(null));
        foot.add(close);
        content.add(foot, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);
    }

    @Override protected void onServiceChanged() {
        PlayerResult r = service.getResult(player.getId());
        if (r == null) { app.showLogin("The session was reset by the Admin."); return; }
        boolean running = service.getState() == QuizService.State.RUNNING;
        if (running) finality.set("Provisional - quiz still running", StatusBadge.Kind.WARNING);
        else finality.set("Final result", StatusBadge.Kind.SUCCESS);

        if (r.getSubmitted() == 0) {
            headline.setText("Quiz completed");
            sub.setText("You did not submit any answers, " + r.getName() + ".");
        } else {
            headline.setText("Quiz completed, " + r.getName() + "!");
            switch (service.getEndReason()) {
                case TIME_EXPIRED: sub.setText("Time ran out. Your submitted answers were scored."); break;
                case ADMIN_ENDED: sub.setText("The Admin ended the quiz early. Your submitted answers were scored."); break;
                default:
                    sub.setText(running ? "You finished. Ranks may change until every participant is done."
                            : "You finished all questions. Here is how you did.");
            }
        }
        int participants = service.getPlayers().size();
        score.setValue(r.getScore() + " / " + r.getMaxScore());
        score.setSubtitle("points");
        rank.setValue("#" + r.getRank());
        rank.setValueColor(r.getRank() == 1 ? AppTheme.GOLD : r.getRank() == 2 ? AppTheme.SILVER : r.getRank() == 3 ? AppTheme.BRONZE : AppTheme.TEXT);
        rank.setSubtitle("of " + participants + " participants");
        accuracy.setValue(String.format("%.0f%%", r.getAccuracyPercent()));
        accuracy.setSubtitle(r.getCorrect() + " of " + r.getTotalQuestions() + " questions");
        correct.setValue(String.valueOf(r.getCorrect()));
        correct.setValueColor(AppTheme.SUCCESS);
        wrong.setValue(String.valueOf(r.getWrong()));
        wrong.setValueColor(AppTheme.ERROR);
        unanswered.setValue(String.valueOf(r.getUnanswered()));
        unanswered.setValueColor(AppTheme.WARNING);
    }
}
