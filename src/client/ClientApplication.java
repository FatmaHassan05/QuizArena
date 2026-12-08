package client;

import model.Player;
import service.QuizService;

import javax.swing.JFrame;

/** Navigation controller of the participant application. */
public class ClientApplication {
    private final QuizService service;
    private JFrame current;

    public ClientApplication(QuizService service) { this.service = service; }

    public void start() { showLogin(null); }

    public void showLogin(String message) { swap(new LoginFrame(this, service, message)); }
    public void showWaiting(Player p) { swap(new WaitingRoomFrame(this, service, p)); }
    public void showQuiz(Player p) { swap(new QuizFrame(this, service, p)); }
    public void showResult(Player p) { swap(new ResultFrame(this, service, p)); }

    /** Opens the full leaderboard in its own window. */
    public void showLeaderboard(String playerId) {
        JFrame f = new JFrame("QuizArena - Leaderboard");
        f.setIconImage(common.AppTheme.createLogo(64));
        f.getContentPane().setBackground(common.AppTheme.BG);
        javax.swing.JPanel pad = new javax.swing.JPanel(new java.awt.BorderLayout());
        pad.setOpaque(false);
        pad.setBorder(new javax.swing.border.EmptyBorder(24, 32, 24, 32));
        pad.add(new LeaderboardPanel(service, playerId, false, 0, true), java.awt.BorderLayout.CENTER);
        f.setContentPane(pad);
        pad.setBackground(common.AppTheme.BG);
        pad.setOpaque(true);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setSize(760, 620);
        f.setLocationRelativeTo(current);
        f.setVisible(true);
    }

    private void swap(JFrame next) {
        JFrame prev = current;
        current = next;
        if (prev != null) {
            next.setBounds(prev.getBounds());
            next.setExtendedState(prev.getExtendedState());
        }
        next.setVisible(true);
        if (prev != null) prev.dispose();
    }
}
