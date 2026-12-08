package admin;

import client.LeaderboardPanel;
import common.AppTheme;
import components.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import model.Player;
import model.PlayerResult;
import service.QuizService;

/** Screen 11 - Final Results / Quiz Summary. Statistics are derived from the same data as the leaderboard. */
public class ResultsPanel extends BasePanel {
    private final StatCard quiz = new StatCard("QUIZ");
    private final StatCard total = new StatCard("PARTICIPANTS");
    private final StatCard completed = new StatCard("COMPLETED");
    private final StatCard disconnected = new StatCard("DISCONNECTED");
    private final StatCard highest = new StatCard("HIGHEST SCORE");
    private final StatCard average = new StatCard("AVERAGE SCORE");
    private final StatusBadge badge = new StatusBadge("Not finished", StatusBadge.Kind.WARNING);
    private final JLabel timing = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);

    public ResultsPanel(QuizService service) {
        super(service, "Results", "Final quiz summary and ranking");
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel statusRow = new JPanel(new BorderLayout(12, 0));
        statusRow.setOpaque(false);
        statusRow.add(timing, BorderLayout.CENTER);
        statusRow.add(badge, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 6, 12, 0));
        stats.setOpaque(false);
        for (StatCard c : new StatCard[] {quiz, total, completed, disconnected, highest, average}) stats.add(c);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(statusRow, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        CardPanel board = new CardPanel(new BorderLayout());
        board.add(new LeaderboardPanel(service, null, true, 0, true), BorderLayout.CENTER);
        body.add(board, BorderLayout.CENTER);
        setContent(body);
    }

    @Override protected void refresh() {
        QuizService.State st = service.getState();
        List<Player> players = service.getPlayers();
        int done = 0, off = 0;
        for (Player p : players) {
            if (!p.isConnected()) off++;
            else if (p.getStatus() == Player.Status.FINISHED) done++;
        }
        int max = 0, sum = 0;
        for (PlayerResult r : service.getLeaderboard()) { max = Math.max(max, r.getScore()); sum += r.getScore(); }
        double avg = players.isEmpty() ? 0 : (double) sum / players.size();

        quiz.setValue(service.getQuestionCount() + " Q");
        quiz.setSubtitle(service.getQuizTitle());
        total.setValue(String.valueOf(players.size()));
        completed.setValue(String.valueOf(done));
        completed.setValueColor(AppTheme.SUCCESS);
        disconnected.setValue(String.valueOf(off));
        disconnected.setValueColor(off > 0 ? AppTheme.ERROR : AppTheme.TEXT);
        highest.setValue(max + " / " + service.getMaxScore());
        average.setValue(String.format("%.1f", avg));
        average.setSubtitle("over all participants");

        if (st == QuizService.State.FINISHED) {
            badge.set("Final results", StatusBadge.Kind.INFO);
            String why = service.getEndReason() == QuizService.EndReason.TIME_EXPIRED ? "time expired"
                    : service.getEndReason() == QuizService.EndReason.ADMIN_ENDED ? "finished by Admin" : "all participants finished";
            timing.setText("Started " + service.getStartedAt() + "  |  Ended " + service.getEndedAt() + " (" + why + ")");
        } else if (st == QuizService.State.RUNNING) {
            badge.set("Quiz in progress - live preview", StatusBadge.Kind.SUCCESS);
            timing.setText("Started " + service.getStartedAt() + "  |  Statistics below are not final yet.");
        } else {
            badge.set("Quiz not started", StatusBadge.Kind.WARNING);
            timing.setText("Results will be available once the quiz has been run.");
        }
    }
}
