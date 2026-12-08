package service;

import common.AppConstants;
import common.DemoData;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;
import model.Player;
import model.PlayerResult;
import model.Question;

/**
 * In-memory SIMULATION of the quiz server. No sockets are used.
 * Demo participants answer automatically while the quiz is running.
 */
public class DemoQuizService implements QuizService {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<Question> questions = new ArrayList<>(DemoData.sampleQuestions());
    private final List<Player> players = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private final LinkedList<String> activity = new LinkedList<>();
    private final Random random = new Random();

    private String title = "Network Programming Midterm";
    private int durationMinutes = AppConstants.DEFAULT_DURATION_MINUTES;
    private String accessCode = AppConstants.DEMO_ACCESS_CODE;
    private boolean serverRunning = true;
    private State state = State.NOT_STARTED;
    private EndReason endReason = EndReason.NONE;
    private int remaining = durationMinutes * 60;
    private int nextQuestionId;
    private int nextPlayerNo;
    private String startedAt = "-";
    private String endedAt = "-";

    public DemoQuizService() {
        nextQuestionId = questions.size() + 1;
        seedPlayers();
        log("Server started on port " + AppConstants.DEMO_PORT + " (demo mode)");
        Timer clock = new Timer(1000, e -> tick());
        clock.start();
    }

    // ---------------- helpers ----------------
    private void log(String msg) {
        activity.addFirst(LocalTime.now().format(TIME) + "  " + msg);
        while (activity.size() > 60) activity.removeLast();
    }

    private void fire() {
        for (Runnable r : new ArrayList<>(listeners)) r.run();
    }

    private void seedPlayers() {
        players.clear();
        nextPlayerNo = 0;
        for (int i = 0; i < DemoData.BOT_NAMES.length; i++) {
            players.add(new Player(String.format("P-%03d", ++nextPlayerNo), DemoData.BOT_NAMES[i], true,
                    DemoData.BOT_SKILL[i], DemoData.BOT_DROP_AFTER[i]));
        }
    }

    private void assertEditable() {
        if (state == State.RUNNING) throw new IllegalStateException("The quiz is running.");
    }

    // ---------------- clock / simulation ----------------
    private void tick() {
        if (state != State.RUNNING || !serverRunning) return;
        remaining--;
        int n = questions.size();
        double rate = Math.min(0.9, n / (durationMinutes * 60.0 * 0.6));
        for (Player p : players) {
            if (p.isBot() && p.isConnected() && p.getStatus() == Player.Status.IN_PROGRESS
                    && random.nextDouble() < rate) {
                botAnswer(p, n);
            }
        }
        if (remaining <= 0) {
            remaining = 0;
            finish(EndReason.TIME_EXPIRED);
            return;
        }
        if (!allDone()) fire();
        else finish(EndReason.ALL_DONE);
    }

    private void botAnswer(Player p, int n) {
        int idx = p.getSubmitted();
        boolean ok = random.nextDouble() < p.getSkill();
        p.recordAnswer(idx, ok, AppConstants.POINTS_PER_QUESTION);
        if (p.getSubmitted() >= n) {
            p.setStatus(Player.Status.FINISHED);
            log(p.getName() + " finished all questions");
        } else if (p.getDropAfter() >= 0 && p.getSubmitted() >= p.getDropAfter()) {
            p.setConnected(false);
            log(p.getName() + " disconnected");
        }
    }

    private boolean allDone() {
        boolean any = false;
        for (Player p : players) {
            if (!p.isConnected()) continue;
            any = true;
            if (p.getStatus() != Player.Status.FINISHED) return false;
        }
        return any;
    }

    private void finish(EndReason reason) {
        state = State.FINISHED;
        endReason = reason;
        endedAt = LocalTime.now().format(TIME);
        for (Player p : players) if (p.isConnected()) p.setStatus(Player.Status.FINISHED);
        String why = reason == EndReason.TIME_EXPIRED ? "time expired"
                : reason == EndReason.ADMIN_ENDED ? "finished by Admin" : "all participants finished";
        log("Quiz finished (" + why + ")");
        fire();
    }

    // ---------------- listeners ----------------
    @Override public void addListener(Runnable r) { if (!listeners.contains(r)) listeners.add(r); }
    @Override public void removeListener(Runnable r) { listeners.remove(r); }

    // ---------------- server ----------------
    @Override public boolean isServerRunning() { return serverRunning; }
    @Override public void setServerRunning(boolean running) {
        if (serverRunning == running) return;
        serverRunning = running;
        log(running ? "Server started on port " + getPort() : "Server stopped - clients disconnected");
        fire();
    }
    @Override public int getPort() { return AppConstants.DEMO_PORT; }

    // ---------------- configuration ----------------
    @Override public String getQuizTitle() { return title; }
    @Override public void setQuizTitle(String t) {
        assertEditable();
        if (t == null || t.trim().isEmpty()) throw new IllegalArgumentException("Title is required");
        title = t.trim(); log("Quiz title updated"); fire();
    }
    @Override public int getDurationMinutes() { return durationMinutes; }
    @Override public void setDurationMinutes(int m) {
        assertEditable();
        if (m < 1 || m > 180) throw new IllegalArgumentException("Duration must be 1-180 minutes");
        durationMinutes = m;
        if (state == State.NOT_STARTED) remaining = m * 60;
        log("Quiz duration set to " + m + " min"); fire();
    }
    @Override public String getAccessCode() { return accessCode; }
    @Override public void setAccessCode(String c) {
        assertEditable();
        if (c == null || !c.trim().matches("[A-Za-z0-9]{4,12}"))
            throw new IllegalArgumentException("Access code must be 4-12 letters/digits");
        accessCode = c.trim().toUpperCase(); log("Access code changed"); fire();
    }
    @Override public String generateAccessCode() {
        assertEditable();
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder("QZ");
        for (int i = 0; i < 5; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        accessCode = sb.toString();
        log("New access code generated"); fire();
        return accessCode;
    }
    @Override public boolean isValidAccessCode(String c) { return c != null && accessCode.equalsIgnoreCase(c.trim()); }

    // ---------------- questions ----------------
    @Override public List<Question> getQuestions() { return new ArrayList<>(questions); }
    @Override public int getQuestionCount() { return questions.size(); }

    private void validate(String text, String[] opts, int correct) {
        if (text == null || text.trim().isEmpty()) throw new IllegalArgumentException("Question text is required");
        if (opts == null || opts.length != 4) throw new IllegalArgumentException("Four options are required");
        for (String o : opts) if (o == null || o.trim().isEmpty()) throw new IllegalArgumentException("All four options are required");
        if (correct < 0 || correct > 3) throw new IllegalArgumentException("Select the correct answer");
    }

    @Override public Question addQuestion(String text, String[] opts, int correct) {
        assertEditable(); validate(text, opts, correct);
        Question q = new Question(nextQuestionId++, text.trim(), trim(opts), correct);
        questions.add(q); log("Question Q" + q.getId() + " added"); fire();
        return q;
    }
    @Override public void updateQuestion(int id, String text, String[] opts, int correct) {
        assertEditable(); validate(text, opts, correct);
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId() == id) {
                questions.set(i, new Question(id, text.trim(), trim(opts), correct));
                log("Question Q" + id + " updated"); fire();
                return;
            }
        }
        throw new IllegalArgumentException("Unknown question " + id);
    }
    @Override public void deleteQuestion(int id) {
        assertEditable();
        if (questions.removeIf(q -> q.getId() == id)) { log("Question Q" + id + " deleted"); fire(); }
    }
    private static String[] trim(String[] o) {
        String[] r = new String[o.length];
        for (int i = 0; i < o.length; i++) r[i] = o[i].trim();
        return r;
    }

    // ---------------- lifecycle ----------------
    @Override public State getState() { return state; }
    @Override public EndReason getEndReason() { return endReason; }
    @Override public int getRemainingSeconds() { return remaining; }
    @Override public String getStartedAt() { return startedAt; }
    @Override public String getEndedAt() { return endedAt; }

    @Override public int getCurrentQuestionNumber() {
        if (state == State.NOT_STARTED) return 0;
        if (state == State.FINISHED) return questions.size();
        int max = 0;
        for (Player p : players) if (p.isConnected()) max = Math.max(max, p.getSubmitted());
        return Math.min(questions.size(), max + 1);
    }

    @Override public void startQuiz() {
        if (state != State.NOT_STARTED) throw new IllegalStateException("Quiz already started");
        if (!serverRunning) throw new IllegalStateException("The server is not running");
        if (questions.isEmpty()) throw new IllegalStateException("Add at least one question first");
        state = State.RUNNING;
        endReason = EndReason.NONE;
        remaining = durationMinutes * 60;
        startedAt = LocalTime.now().format(TIME);
        endedAt = "-";
        for (Player p : players) if (p.isConnected()) p.setStatus(Player.Status.IN_PROGRESS);
        log("Quiz started with " + getConnectedCount() + " participants");
        fire();
    }

    @Override public void finishQuiz() {
        if (state != State.RUNNING) throw new IllegalStateException("Quiz is not running");
        finish(EndReason.ADMIN_ENDED);
    }

    @Override public void resetDemo() {
        state = State.NOT_STARTED;
        endReason = EndReason.NONE;
        remaining = durationMinutes * 60;
        startedAt = "-";
        endedAt = "-";
        seedPlayers();
        log("Demo data reset");
        fire();
    }

    // ---------------- participants ----------------
    @Override public Player joinPlayer(String name) {
        if (!serverRunning) throw new IllegalStateException("Server unavailable");
        Player p = new Player(String.format("P-%03d", ++nextPlayerNo), name.trim(), false, 0, -1);
        players.add(p);
        log(p.getName() + " joined (" + p.getId() + ")");
        fire();
        return p;
    }
    @Override public Player getPlayer(String id) {
        for (Player p : players) if (p.getId().equals(id)) return p;
        return null;
    }
    @Override public List<Player> getPlayers() { return new ArrayList<>(players); }
    @Override public boolean isPlayerConnected(Player p) { return serverRunning && p.isConnected(); }
    @Override public int getConnectedCount() {
        int c = 0;
        for (Player p : players) if (isPlayerConnected(p)) c++;
        return c;
    }
    @Override public Question getQuestionForParticipant(int index) {
        return index >= 0 && index < questions.size() ? questions.get(index).withoutAnswer() : null;
    }

    @Override public boolean submitAnswer(String playerId, int qIndex, int option) {
        Player p = getPlayer(playerId);
        if (p == null || state != State.RUNNING || !serverRunning || !p.isConnected()) return false;
        if (qIndex < 0 || qIndex >= questions.size() || option < 0 || option > 3) return false;
        if (p.hasAnswered(qIndex)) return false;     // no repeated submission
        boolean ok = questions.get(qIndex).getCorrectIndex() == option;
        p.recordAnswer(qIndex, ok, AppConstants.POINTS_PER_QUESTION);
        log(p.getName() + " submitted an answer for Q" + (qIndex + 1));
        fire();
        return true;
    }

    @Override public void finishPlayer(String playerId) {
        Player p = getPlayer(playerId);
        if (p == null || p.getStatus() == Player.Status.FINISHED) return;
        p.setStatus(Player.Status.FINISHED);
        log(p.getName() + " finished all questions");
        if (state == State.RUNNING && allDone()) finish(EndReason.ALL_DONE); else fire();
    }

    // ---------------- scoring ----------------
    @Override public int getMaxScore() { return questions.size() * AppConstants.POINTS_PER_QUESTION; }

    @Override public List<PlayerResult> getLeaderboard() {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort((a, b) -> {
            if (a.getScore() != b.getScore()) return Integer.compare(b.getScore(), a.getScore());
            if (a.getCorrect() != b.getCorrect()) return Integer.compare(b.getCorrect(), a.getCorrect());
            return a.getName().compareToIgnoreCase(b.getName());
        });
        List<PlayerResult> out = new ArrayList<>();
        int pos = 0, rank = 0, last = -1;
        for (Player p : sorted) {
            pos++;
            if (p.getScore() != last) { rank = pos; last = p.getScore(); }   // equal scores share a rank
            out.add(new PlayerResult(rank, p, questions.size(), getMaxScore()));
        }
        return out;
    }

    @Override public PlayerResult getResult(String playerId) {
        for (PlayerResult r : getLeaderboard()) if (r.getPlayerId().equals(playerId)) return r;
        return null;
    }

    @Override public List<String> getActivity() { return new ArrayList<>(activity); }
}
