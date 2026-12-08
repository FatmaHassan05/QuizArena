package service;

import java.util.List;
import model.Player;
import model.PlayerResult;
import model.Question;

/**
 * Boundary between the GUI and the quiz logic.
 * The GUI only talks to this interface. DemoQuizService simulates everything locally;
 * a future NetworkQuizService can implement the same interface over TCP sockets.
 * All methods are called on the Swing Event Dispatch Thread.
 */
public interface QuizService {
    enum State { NOT_STARTED, RUNNING, FINISHED }
    enum EndReason { NONE, TIME_EXPIRED, ADMIN_ENDED, ALL_DONE }

    // ---- change notification ----
    void addListener(Runnable r);
    void removeListener(Runnable r);

    // ---- server ----
    boolean isServerRunning();
    void setServerRunning(boolean running);
    int getPort();

    // ---- quiz configuration (Admin) ----
    String getQuizTitle();
    void setQuizTitle(String title);
    int getDurationMinutes();
    void setDurationMinutes(int minutes);
    String getAccessCode();
    void setAccessCode(String code);
    String generateAccessCode();
    boolean isValidAccessCode(String code);

    // ---- question bank (Admin; includes correct answers) ----
    List<Question> getQuestions();
    int getQuestionCount();
    Question addQuestion(String text, String[] options, int correctIndex);
    void updateQuestion(int id, String text, String[] options, int correctIndex);
    void deleteQuestion(int id);

    // ---- quiz lifecycle ----
    State getState();
    EndReason getEndReason();
    int getRemainingSeconds();
    int getCurrentQuestionNumber();
    String getStartedAt();
    String getEndedAt();
    void startQuiz();
    void finishQuiz();
    void resetDemo();

    // ---- participants ----
    Player joinPlayer(String name);
    Player getPlayer(String id);
    List<Player> getPlayers();
    boolean isPlayerConnected(Player p);
    int getConnectedCount();
    /** Question as seen by a participant: the correct answer is NOT included. */
    Question getQuestionForParticipant(int index);
    boolean submitAnswer(String playerId, int questionIndex, int option);
    void finishPlayer(String playerId);

    // ---- scoring ----
    List<PlayerResult> getLeaderboard();
    PlayerResult getResult(String playerId);
    int getMaxScore();

    // ---- activity feed (newest first) ----
    List<String> getActivity();
}
