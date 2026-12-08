package model;

import java.util.HashSet;
import java.util.Set;

/** A quiz participant (a real local one or a simulated demo participant). */
public class Player {
    public enum Status {
        WAITING("Waiting"), IN_PROGRESS("In Progress"), FINISHED("Finished");
        private final String label;
        Status(String l) { label = l; }
        public String label() { return label; }
    }

    private final String id;
    private final String name;
    private final boolean bot;
    private final double skill;      // demo participants only: chance of a correct answer
    private final int dropAfter;     // demo participants only: disconnect after N answers (-1 = never)
    private boolean connected = true;
    private Status status = Status.WAITING;
    private int score, correct, wrong;
    private final Set<Integer> answered = new HashSet<>();

    public Player(String id, String name, boolean bot, double skill, int dropAfter) {
        this.id = id; this.name = name; this.bot = bot; this.skill = skill; this.dropAfter = dropAfter;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public boolean isBot() { return bot; }
    public double getSkill() { return skill; }
    public int getDropAfter() { return dropAfter; }
    public boolean isConnected() { return connected; }
    public void setConnected(boolean c) { connected = c; }
    public Status getStatus() { return status; }
    public void setStatus(Status s) { status = s; }
    public int getScore() { return score; }
    public int getCorrect() { return correct; }
    public int getWrong() { return wrong; }
    public int getSubmitted() { return answered.size(); }
    public boolean hasAnswered(int questionIndex) { return answered.contains(questionIndex); }

    public void recordAnswer(int questionIndex, boolean isCorrect, int points) {
        answered.add(questionIndex);
        if (isCorrect) { correct++; score += points; } else { wrong++; }
    }
}
