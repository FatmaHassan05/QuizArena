package model;

/** Immutable leaderboard row / final result for one player. */
public class PlayerResult {
    private final int rank;
    private final Player player;
    private final int totalQuestions;
    private final int maxScore;

    public PlayerResult(int rank, Player player, int totalQuestions, int maxScore) {
        this.rank = rank; this.player = player; this.totalQuestions = totalQuestions; this.maxScore = maxScore;
    }

    public int getRank() { return rank; }
    public String getPlayerId() { return player.getId(); }
    public String getName() { return player.getName(); }
    public int getScore() { return player.getScore(); }
    public int getCorrect() { return player.getCorrect(); }
    public int getWrong() { return player.getWrong(); }
    public int getSubmitted() { return player.getSubmitted(); }
    public int getUnanswered() { return Math.max(0, totalQuestions - player.getSubmitted()); }
    public int getTotalQuestions() { return totalQuestions; }
    public int getMaxScore() { return maxScore; }
    public double getAccuracyPercent() { return totalQuestions == 0 ? 0 : player.getCorrect() * 100.0 / totalQuestions; }
}
