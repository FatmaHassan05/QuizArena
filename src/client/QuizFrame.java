package client;

import common.AppTheme;
import components.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Player;
import model.Question;
import service.QuizService;

/** Screen 3 - Active Quiz. */
public class QuizFrame extends BaseClientFrame {
    private final Player player;
    private final int total;
    private int index = 0;
    private int selected = -1;
    private boolean submitted = false;
    private boolean ended = false;

    private final JLabel qCount = AppTheme.label(" ", AppTheme.bold(15), AppTheme.TEXT);
    private final JProgressBar progress = new JProgressBar(0, 100);
    private final JLabel timerLabel = AppTheme.label("00:00", AppTheme.bold(40), AppTheme.TEXT);
    private final JLabel timerCaption = AppTheme.label("TIME LEFT", AppTheme.small(), AppTheme.TEXT_MUTED);
    private final JLabel questionNo = AppTheme.label(" ", AppTheme.bold(12), AppTheme.ACCENT);
    private final JTextArea questionText = new JTextArea();
    private final OptionRow[] rows = new OptionRow[4];
    private final ButtonGroup group = new ButtonGroup();
    private final StyledButton submit = new StyledButton("Submit Answer");
    private final StyledButton next = new StyledButton("Next Question", StyledButton.Kind.SECONDARY);
    private final StyledButton skip = new StyledButton("Skip", StyledButton.Kind.SECONDARY);
    private final JLabel status = AppTheme.label(" ", AppTheme.bold(13), AppTheme.TEXT_MUTED);
    private final StatusBadge connection = new StatusBadge("Connected", StatusBadge.Kind.SUCCESS);

    public QuizFrame(ClientApplication app, QuizService service, Player player) {
        super("Quiz", app, service);
        this.player = player;
        this.total = service.getQuestionCount();
        buildUi();
        loadQuestion();
    }

    private void buildUi() {
        setLayout(new BorderLayout());
        HeaderPanel header = new HeaderPanel("");
        header.setCenterText(service.getQuizTitle());
        header.getRight().add(AppTheme.label(player.getId() + "  " + player.getName(), AppTheme.bold(13), AppTheme.TEXT_MUTED));
        header.getRight().add(connection);
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(AppTheme.BG);
        content.setBorder(new EmptyBorder(20, 40, 20, 40));

        // --- progress + timer ---
        JPanel top = new JPanel(new BorderLayout(32, 0));
        top.setOpaque(false);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        qCount.setAlignmentX(LEFT_ALIGNMENT);
        AppTheme.styleProgress(progress, AppTheme.PRIMARY);
        progress.setAlignmentX(LEFT_ALIGNMENT);
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        left.add(Box.createVerticalGlue());
        left.add(qCount);
        left.add(Box.createVerticalStrut(8));
        left.add(progress);
        left.add(Box.createVerticalGlue());
        CardPanel timerCard = new CardPanel(new BorderLayout(0, 0));
        timerCard.setBorder(new EmptyBorder(8, 28, 8, 28));
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timerCaption.setHorizontalAlignment(SwingConstants.CENTER);
        timerCard.add(timerLabel, BorderLayout.CENTER);
        timerCard.add(timerCaption, BorderLayout.SOUTH);
        top.add(left, BorderLayout.CENTER);
        top.add(timerCard, BorderLayout.EAST);
        top.setPreferredSize(new Dimension(10, 92));
        content.add(top, BorderLayout.NORTH);

        // --- question + options ---
        JPanel mid = new JPanel(new BorderLayout(0, 16));
        mid.setOpaque(false);
        CardPanel qCard = new CardPanel(new BorderLayout(0, 8));
        qCard.setBorder(new EmptyBorder(18, 24, 18, 24));
        qCard.setPreferredSize(new Dimension(10, 140));
        qCard.add(questionNo, BorderLayout.NORTH);
        questionText.setEditable(false);
        questionText.setOpaque(false);
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        questionText.setFont(AppTheme.bold(22));
        questionText.setForeground(AppTheme.TEXT);
        questionText.setBorder(null);
        JScrollPane qs = new JScrollPane(questionText);
        qs.setBorder(null);
        qs.setOpaque(false);
        qs.getViewport().setOpaque(false);
        qs.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI());
        qCard.add(qs, BorderLayout.CENTER);
        mid.add(qCard, BorderLayout.NORTH);

        JPanel options = new JPanel(new GridLayout(4, 1, 0, 10));
        options.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            rows[i] = new OptionRow(i);
            options.add(rows[i]);
        }
        mid.add(options, BorderLayout.CENTER);
        content.add(mid, BorderLayout.CENTER);

        // --- actions ---
        JPanel actions = new JPanel(new BorderLayout(16, 0));
        actions.setOpaque(false);
        actions.add(status, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        btns.add(skip);
        btns.add(submit);
        btns.add(next);
        submit.setPreferredSize(new Dimension(170, 44));
        actions.add(btns, BorderLayout.EAST);
        actions.setPreferredSize(new Dimension(10, 48));
        content.add(actions, BorderLayout.SOUTH);
        add(content, BorderLayout.CENTER);

        submit.addActionListener(e -> onSubmit());
        next.addActionListener(e -> advance());
        skip.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Skip this question? You cannot come back to it.",
                    "Skip question", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r == JOptionPane.YES_OPTION) advance();
        });
    }

    private void loadQuestion() {
        Question q = service.getQuestionForParticipant(index);
        if (q == null) { finishAndShowResult(); return; }
        selected = -1;
        submitted = false;
        group.clearSelection();
        questionNo.setText("QUESTION " + (index + 1));
        questionText.setText(q.getText());
        questionText.setCaretPosition(0);
        for (int i = 0; i < 4; i++) rows[i].setOption(q.getOption(i));
        submit.setText("Submit Answer");
        next.setText(index == total - 1 ? "Finish Quiz" : "Next Question");
        setStatus("Select an answer, then press Submit Answer.", AppTheme.TEXT_MUTED);
        updateProgress();
        updateControls();
    }

    private void updateProgress() {
        int done = index + (submitted ? 1 : 0);
        qCount.setText("Question " + (index + 1) + " of " + total);
        progress.setValue(total == 0 ? 0 : done * 100 / total);
    }

    private void setStatus(String s, Color c) { status.setText(s); status.setForeground(c); }

    private void updateControls() {
        boolean online = service.isServerRunning() && !ended;
        submit.setEnabled(online && !submitted && selected >= 0);
        skip.setEnabled(online && !submitted);
        next.setEnabled(online && submitted);
        for (OptionRow r : rows) r.setLocked(!online || submitted);
    }

    private void onSubmit() {
        if (submitted || ended) return;                 // prevents repeated submission
        if (selected < 0) { setStatus("Please select an answer before submitting.", AppTheme.WARNING); return; }
        submit.setEnabled(false);
        boolean ok = service.submitAnswer(player.getId(), index, selected);
        if (ok) {
            submitted = true;
            submit.setText("Submitted");
            setStatus("Answer submitted. Your answer is locked.", AppTheme.SUCCESS);
            updateProgress();
        } else if (!ended) {
            setStatus("Submission rejected by the server. Please try again.", AppTheme.ERROR);
        }
        updateControls();
    }

    private void advance() {
        if (ended) return;
        index++;
        if (index >= total) finishAndShowResult(); else loadQuestion();
    }

    private void finishAndShowResult() {
        if (ended) return;
        ended = true;
        service.finishPlayer(player.getId());
        app.showResult(player);
    }

    @Override protected void onServiceChanged() {
        if (ended) return;
        if (service.getPlayer(player.getId()) == null) {
            ended = true;
            app.showLogin("The session was reset by the Admin.");
            return;
        }
        int rem = service.getRemainingSeconds();
        timerLabel.setText(AppTheme.formatTime(rem));
        if (rem <= 10) { timerLabel.setForeground(AppTheme.ERROR); timerCaption.setText("TIME IS ALMOST UP!"); }
        else if (rem <= 60) { timerLabel.setForeground(AppTheme.WARNING); timerCaption.setText("LESS THAN A MINUTE"); }
        else { timerLabel.setForeground(AppTheme.TEXT); timerCaption.setText("TIME LEFT"); }

        if (service.isServerRunning()) connection.set("Connected", StatusBadge.Kind.SUCCESS);
        else {
            connection.set("Connection lost", StatusBadge.Kind.ERROR);
            setStatus("Connection to the server lost. Waiting to reconnect...", AppTheme.ERROR);
        }

        if (service.getState() == QuizService.State.FINISHED) {
            ended = true;
            updateControls();
            String why;
            switch (service.getEndReason()) {
                case TIME_EXPIRED: why = "Time is up! The quiz has ended."; break;
                case ADMIN_ENDED: why = "The Admin ended the quiz."; break;
                default: why = "The quiz has ended."; break;
            }
            final String msg = why;
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(this, msg + " Your answers were saved.", "Quiz finished", JOptionPane.INFORMATION_MESSAGE);
                app.showResult(player);
            });
            return;
        }
        if (service.isServerRunning() && !submitted && selected < 0 && status.getForeground().equals(AppTheme.ERROR)) {
            setStatus("Connection restored. Select an answer, then press Submit Answer.", AppTheme.TEXT_MUTED);
        }
        updateControls();
    }

    // ------------------------------------------------------------------
    private void onOptionSelected(int i) {
        selected = i;
        for (OptionRow r : rows) r.repaint();
        if (!submitted) {
            setStatus("Option " + Question.letter(i) + " selected. Press Submit Answer to lock it in.", AppTheme.TEXT_MUTED);
            updateControls();
        }
    }

    private static class RadioIcon implements Icon {
        private final Color ring;
        private final boolean dot;
        RadioIcon(Color ring, boolean dot) { this.ring = ring; this.dot = dot; }
        @Override public int getIconWidth() { return 22; }
        @Override public int getIconHeight() { return 22; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            AppTheme.aa(g2);
            g2.setColor(ring);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x + 2, y + 2, 17, 17);
            if (dot) g2.fillOval(x + 6, y + 6, 10, 10);
            g2.dispose();
        }
    }

    /** One large clickable answer row (JRadioButton inside a painted rounded panel). */
    private class OptionRow extends JPanel {
        private final int idx;
        private final JRadioButton radio = new JRadioButton();
        private final JLabel text = new JLabel();
        private boolean hover, locked;

        OptionRow(int idx) {
            super(new BorderLayout(14, 0));
            this.idx = idx;
            setOpaque(false);
            setBorder(new EmptyBorder(8, 18, 8, 18));
            radio.setOpaque(false);
            radio.setFocusPainted(false);
            radio.setIcon(new RadioIcon(AppTheme.TEXT_MUTED, false));
            radio.setSelectedIcon(new RadioIcon(AppTheme.PRIMARY, true));
            radio.setDisabledIcon(new RadioIcon(AppTheme.BORDER, false));
            radio.setDisabledSelectedIcon(new RadioIcon(AppTheme.SUCCESS, true));
            group.add(radio);
            radio.addItemListener(e -> { if (radio.isSelected()) onOptionSelected(idx); });
            text.setFont(AppTheme.font(Font.PLAIN, 17));
            text.setForeground(AppTheme.TEXT);
            add(radio, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { if (!locked) radio.setSelected(true); }
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            };
            addMouseListener(ma);
            text.addMouseListener(ma);
        }

        void setOption(String s) {
            text.setText(Question.letter(idx) + "    " + s);
            text.setToolTipText(s);
        }

        void setLocked(boolean l) {
            locked = l;
            radio.setEnabled(!l);
            setCursor(Cursor.getPredefinedCursor(l ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
            text.setForeground(l && !radio.isSelected() ? AppTheme.TEXT_MUTED : AppTheme.TEXT);
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            AppTheme.aa(g2);
            boolean sel = radio.isSelected();
            Color fill = sel ? AppTheme.SELECTED_BG : hover && !locked ? AppTheme.blend(AppTheme.CARD, AppTheme.PRIMARY, 0.12) : AppTheme.CARD;
            Color border = sel ? (locked ? AppTheme.SUCCESS : AppTheme.PRIMARY) : hover && !locked ? AppTheme.PRIMARY_HOVER : AppTheme.BORDER;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC, AppTheme.ARC);
            g2.setStroke(new BasicStroke(sel ? 2f : 1f));
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC, AppTheme.ARC);
            g2.dispose();
        }
    }
}
