package admin;

import client.LeaderboardPanel;
import components.CardPanel;
import service.QuizService;

/** Screen 10 - Admin Leaderboard (embeds the shared LeaderboardPanel in admin mode). */
public class AdminLeaderboardPanel extends BasePanel {
    public AdminLeaderboardPanel(QuizService service) {
        super(service, "Leaderboard", "Live ranking sorted by score; the top three are highlighted");
        CardPanel card = new CardPanel(new java.awt.BorderLayout());
        card.add(new LeaderboardPanel(service, null, true, 0, true), java.awt.BorderLayout.CENTER);
        setContent(card);
    }

    @Override protected void refresh() { /* the embedded panel refreshes itself */ }
}
