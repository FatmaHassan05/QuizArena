package model;

/** A multiple-choice question with exactly four options. */
public class Question {
    private final int id;
    private final String text;
    private final String[] options;
    private final int correctIndex;

    public Question(int id, String text, String[] options, int correctIndex) {
        this.id = id;
        this.text = text;
        this.options = options.clone();
        this.correctIndex = correctIndex;
    }

    public int getId() { return id; }
    public String getText() { return text; }
    public String getOption(int i) { return options[i]; }
    public String[] getOptions() { return options.clone(); }
    public int getOptionCount() { return options.length; }
    /** Index 0-3 of the correct option, or -1 when the answer is hidden from a participant. */
    public int getCorrectIndex() { return correctIndex; }

    /** Copy that is safe to send to a participant (correct answer removed). */
    public Question withoutAnswer() { return new Question(id, text, options, -1); }

    public String getPreview(int max) {
        String t = text.replace('\n', ' ').trim();
        return t.length() > max ? t.substring(0, Math.max(1, max - 3)) + "..." : t;
    }

    public static String letter(int i) { return String.valueOf((char) ('A' + i)); }
}
