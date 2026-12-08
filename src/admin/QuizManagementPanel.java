package admin;

import common.AppTheme;
import components.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Question;
import service.QuizService;

/** Screen 7 - Quiz Management: configuration, question editor and question table. */
public class QuizManagementPanel extends BasePanel {
    private final StyledTextField titleField = new StyledTextField("Quiz title");
    private final StyledTextField durationField = new StyledTextField("Minutes");
    private final StyledTextField codeField = new StyledTextField("Access code");
    private final JLabel questionCount = AppTheme.label("0", AppTheme.bold(14), AppTheme.TEXT);
    private final StatusBadge configStatus = new StatusBadge("Checking...", StatusBadge.Kind.WARNING);
    private final StyledButton saveConfig = new StyledButton("Save Configuration");
    private final StyledButton generate = new StyledButton("Generate Code", StyledButton.Kind.SECONDARY);
    private final StyledButton copy = new StyledButton("Copy", StyledButton.Kind.SECONDARY);
    private final ToastBar toast = new ToastBar();
    private final JLabel lockNote = AppTheme.label(" ", AppTheme.bold(13), AppTheme.WARNING);

    private final JLabel editorTitle = AppTheme.label("NEW QUESTION", AppTheme.bold(12), AppTheme.TEXT_MUTED);
    private final JTextArea questionArea = new JTextArea(3, 20);
    private final StyledTextField[] optionFields = new StyledTextField[4];
    private final JComboBox<String> correctCombo = new JComboBox<>(new String[] {"Select correct answer...", "A", "B", "C", "D"});
    private final StyledButton addBtn = new StyledButton("Add Question");
    private final StyledButton updateBtn = new StyledButton("Update Question");
    private final StyledButton clearBtn = new StyledButton("Clear Form", StyledButton.Kind.SECONDARY);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Question", "Correct", "", ""}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableBody = new JPanel(tableCards);
    private List<Question> rowQuestions = new ArrayList<>();
    private Integer editingId = null;
    private boolean locked;

    public QuizManagementPanel(QuizService service) {
        super(service, "Quiz Management", "Configure the quiz and manage its question bank");
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(buildConfigCard());
        left.add(Box.createVerticalStrut(16));
        left.add(buildEditorCard());

        CardPanel right = new CardPanel(new BorderLayout(0, 12));
        right.add(cardTitle("QUESTION BANK  (correct answers are visible to the Admin only)"), BorderLayout.NORTH);
        buildTable();
        right.add(tableBody, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        gc.gridx = 0; gc.weightx = 0.34; gc.insets = new Insets(0, 0, 0, 16); grid.add(left, gc);
        gc.gridx = 1; gc.weightx = 0.66; gc.insets = new Insets(0, 0, 0, 0); grid.add(right, gc);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(toast, BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(top);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        AppTheme.styleScroll(sp);
        sp.setBorder(null);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        setContent(sp);

        loadConfig();
        reloadTable();
        wireActions();
    }

    // ------------------------------------------------------------ UI building
    private CardPanel buildConfigCard() {
        CardPanel card = new CardPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridwidth = 2; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(0, 0, 12, 0);
        gc.gridy = 0;
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(cardTitle("QUIZ CONFIGURATION"), BorderLayout.WEST);
        head.add(configStatus, BorderLayout.EAST);
        card.add(head, gc);
        gc.gridy = 1; card.add(AppTheme.labeled("Quiz title", titleField), gc);
        gc.gridy = 2; gc.gridwidth = 1; gc.weightx = 0.5; gc.insets = new Insets(0, 0, 12, 6);
        card.add(AppTheme.labeled("Duration (minutes)", durationField), gc);
        gc.gridx = 1; gc.insets = new Insets(0, 6, 12, 0);
        JPanel qc = new JPanel(new GridBagLayout());
        qc.setOpaque(false);
        qc.add(questionCount);
        questionCount.setBorder(new EmptyBorder(0, 4, 0, 0));
        JPanel qcBox = new JPanel(new BorderLayout());
        qcBox.setOpaque(false);
        qcBox.setPreferredSize(new Dimension(10, 40));
        qcBox.add(questionCount, BorderLayout.WEST);
        card.add(AppTheme.labeled("Number of questions", qcBox), gc);
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2; gc.insets = new Insets(0, 0, 12, 0);
        card.add(AppTheme.labeled("Access code", codeField), gc);
        gc.gridy = 4; gc.insets = new Insets(0, 0, 0, 0);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        btns.add(saveConfig); btns.add(generate); btns.add(copy);
        card.add(btns, gc);
        gc.gridy = 5; gc.insets = new Insets(8, 0, 0, 0); card.add(lockNote, gc);
        return card;
    }

    private CardPanel buildEditorCard() {
        CardPanel card = new CardPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridwidth = 2; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(0, 0, 12, 0);
        gc.gridy = 0; card.add(editorTitle, gc);
        AppTheme.styleTextArea(questionArea);
        JScrollPane qsp = new JScrollPane(questionArea);
        AppTheme.styleScroll(qsp);
        qsp.setPreferredSize(new Dimension(10, 84));
        gc.gridy = 1; card.add(AppTheme.labeled("Question text", qsp), gc);
        gc.gridwidth = 1; gc.weightx = 0.5;
        for (int i = 0; i < 4; i++) {
            optionFields[i] = new StyledTextField("Option " + (char) ('A' + i));
            gc.gridx = i % 2; gc.gridy = 2 + i / 2;
            gc.insets = new Insets(0, i % 2 == 0 ? 0 : 6, 12, i % 2 == 0 ? 6 : 0);
            card.add(AppTheme.labeled("Option " + (char) ('A' + i), optionFields[i]), gc);
        }
        AppTheme.styleCombo(correctCombo);
        correctCombo.setPreferredSize(new Dimension(100, 40));
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2; gc.insets = new Insets(0, 0, 14, 0);
        card.add(AppTheme.labeled("Correct answer (never sent to participants)", correctCombo), gc);
        gc.gridy = 5; gc.insets = new Insets(0, 0, 0, 0);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        btns.add(addBtn); btns.add(updateBtn); btns.add(clearBtn);
        card.add(btns, gc);
        return card;
    }

    private void buildTable() {
        AppTheme.styleTable(table);
        table.setRowHeight(46);
        int[] widths = {48, 220, 72, 56, 68};
        for (int i = 0; i < widths.length; i++) {
            javax.swing.table.TableColumn tc = table.getColumnModel().getColumn(i);
            tc.setMinWidth(i == 1 ? 100 : widths[i]);
            tc.setPreferredWidth(widths[i]);
            if (i != 1) tc.setMaxWidth(widths[i]);
        }
        table.getColumnModel().getColumn(1).setCellRenderer(new AppTheme.CellRenderer(SwingConstants.LEFT) {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, f, r, c);
                if (r < rowQuestions.size()) setToolTipText(rowQuestions.get(r).getText());
                return this;
            }
        });
        table.getColumnModel().getColumn(2).setCellRenderer(new AppTheme.CellRenderer(SwingConstants.CENTER));
        table.getColumnModel().getColumn(3).setCellRenderer(linkRenderer(AppTheme.ACCENT));
        table.getColumnModel().getColumn(4).setCellRenderer(linkRenderer(AppTheme.ERROR));
        table.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint()), c = table.columnAtPoint(e.getPoint());
                if (r < 0 || r >= rowQuestions.size()) return;
                if (c == 3) startEditing(rowQuestions.get(r));
                else if (c == 4) deleteQuestion(rowQuestions.get(r));
            }
        });
        JPanel empty = new JPanel(new GridBagLayout());
        empty.setBackground(AppTheme.CARD);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel a = AppTheme.label("The question bank is empty", AppTheme.bold(16), AppTheme.TEXT);
        JLabel b = AppTheme.label("Add your first question using the form on the left.", AppTheme.body(), AppTheme.TEXT_MUTED);
        a.setAlignmentX(CENTER_ALIGNMENT); b.setAlignmentX(CENTER_ALIGNMENT);
        box.add(a); box.add(Box.createVerticalStrut(6)); box.add(b);
        empty.add(box);
        tableBody.setOpaque(false);
        JScrollPane tsp = AppTheme.scroll(table);
        tsp.setPreferredSize(new Dimension(380, 420));
        tableBody.add(tsp, "table");
        tableBody.add(empty, "empty");
    }

    private static AppTheme.CellRenderer linkRenderer(Color c) {
        return new AppTheme.CellRenderer(SwingConstants.CENTER) {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int col) {
                super.getTableCellRendererComponent(t, v, s, f, r, col);
                setForeground(c);
                setFont(AppTheme.bold(13));
                return this;
            }
        };
    }

    // ------------------------------------------------------------ behaviour
    private void wireActions() {
        saveConfig.addActionListener(e -> saveConfiguration());
        generate.addActionListener(e -> {
            if (locked) return;
            codeField.setText(service.generateAccessCode());
            toast.show("New access code generated: " + service.getAccessCode(), StatusBadge.Kind.SUCCESS);
        });
        copy.addActionListener(e -> {
            String c = codeField.getText().trim();
            if (c.isEmpty()) { toast.show("There is no access code to copy.", StatusBadge.Kind.ERROR); return; }
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(c), null);
                toast.show("Access code copied to clipboard.", StatusBadge.Kind.SUCCESS);
            } catch (Exception ex) { toast.show("Clipboard is not available.", StatusBadge.Kind.ERROR); }
        });
        addBtn.addActionListener(e -> saveQuestion(false));
        updateBtn.addActionListener(e -> saveQuestion(true));
        clearBtn.addActionListener(e -> clearForm());
    }

    private void loadConfig() {
        titleField.setText(service.getQuizTitle());
        durationField.setText(String.valueOf(service.getDurationMinutes()));
        codeField.setText(service.getAccessCode());
    }

    private void saveConfiguration() {
        titleField.setError(false); durationField.setError(false); codeField.setError(false);
        String title = titleField.getText().trim();
        String code = codeField.getText().trim();
        int minutes;
        if (title.isEmpty()) { titleField.setError(true); toast.show("Quiz title is required.", StatusBadge.Kind.ERROR); return; }
        try { minutes = Integer.parseInt(durationField.getText().trim()); if (minutes < 1 || minutes > 180) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { durationField.setError(true); toast.show("Duration must be a whole number from 1 to 180.", StatusBadge.Kind.ERROR); return; }
        if (!code.matches("[A-Za-z0-9]{4,12}")) { codeField.setError(true); toast.show("Access code must be 4-12 letters or digits.", StatusBadge.Kind.ERROR); return; }
        try {
            service.setQuizTitle(title);
            service.setDurationMinutes(minutes);
            service.setAccessCode(code);
            toast.show("Configuration saved.", StatusBadge.Kind.SUCCESS);
        } catch (RuntimeException ex) { toast.show(ex.getMessage(), StatusBadge.Kind.ERROR); }
    }

    private void saveQuestion(boolean update) {
        String text = questionArea.getText().trim();
        String[] opts = new String[4];
        boolean ok = !text.isEmpty();
        for (int i = 0; i < 4; i++) {
            opts[i] = optionFields[i].getText().trim();
            optionFields[i].setError(opts[i].isEmpty());
            if (opts[i].isEmpty()) ok = false;
        }
        if (text.isEmpty()) { toast.show("Question text is required.", StatusBadge.Kind.ERROR); return; }
        if (!ok) { toast.show("All four options must be filled in.", StatusBadge.Kind.ERROR); return; }
        int correct = correctCombo.getSelectedIndex() - 1;
        if (correct < 0) { toast.show("Please select the correct answer.", StatusBadge.Kind.ERROR); return; }
        try {
            if (update && editingId != null) {
                service.updateQuestion(editingId, text, opts, correct);
                toast.show("Question Q" + editingId + " updated.", StatusBadge.Kind.SUCCESS);
            } else {
                Question q = service.addQuestion(text, opts, correct);
                toast.show("Question Q" + q.getId() + " added.", StatusBadge.Kind.SUCCESS);
            }
            clearForm();
            reloadTable();
        } catch (RuntimeException ex) { toast.show(ex.getMessage(), StatusBadge.Kind.ERROR); }
    }

    private void startEditing(Question q) {
        if (locked) { toast.show("Questions cannot be edited while the quiz is running.", StatusBadge.Kind.WARNING); return; }
        editingId = q.getId();
        questionArea.setText(q.getText());
        for (int i = 0; i < 4; i++) { optionFields[i].setText(q.getOption(i)); optionFields[i].setError(false); }
        correctCombo.setSelectedIndex(q.getCorrectIndex() + 1);
        editorTitle.setText("EDITING QUESTION Q" + q.getId());
        editorTitle.setForeground(AppTheme.ACCENT);
        updateEditorButtons();
    }

    private void deleteQuestion(Question q) {
        if (locked) { toast.show("Questions cannot be deleted while the quiz is running.", StatusBadge.Kind.WARNING); return; }
        int r = JOptionPane.showConfirmDialog(this, "Delete question Q" + q.getId() + "?\n\"" + q.getPreview(70) + "\"",
                "Delete question", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        service.deleteQuestion(q.getId());
        if (editingId != null && editingId == q.getId()) clearForm();
        reloadTable();
        toast.show("Question Q" + q.getId() + " deleted.", StatusBadge.Kind.SUCCESS);
    }

    private void clearForm() {
        editingId = null;
        questionArea.setText("");
        for (StyledTextField f : optionFields) { f.setText(""); f.setError(false); }
        correctCombo.setSelectedIndex(0);
        editorTitle.setText("NEW QUESTION");
        editorTitle.setForeground(AppTheme.TEXT_MUTED);
        updateEditorButtons();
    }

    private void reloadTable() {
        rowQuestions = service.getQuestions();
        model.setRowCount(0);
        for (Question q : rowQuestions) {
            model.addRow(new Object[] {"Q" + q.getId(), q.getPreview(60),
                    Question.letter(q.getCorrectIndex()), "Edit", "Delete"});
        }
        tableCards.show(tableBody, rowQuestions.isEmpty() ? "empty" : "table");
        questionCount.setText(String.valueOf(rowQuestions.size()));
        updateConfigStatus();
    }

    private void updateConfigStatus() {
        int n = service.getQuestionCount();
        if (n == 0) configStatus.set("Add questions", StatusBadge.Kind.WARNING);
        else configStatus.set("Quiz ready", StatusBadge.Kind.SUCCESS);
    }

    private void updateEditorButtons() {
        boolean editing = editingId != null;
        addBtn.setEnabled(!locked && !editing);
        updateBtn.setEnabled(!locked && editing);
        clearBtn.setEnabled(!locked || editing);
    }

    @Override protected void refresh() {
        boolean nowLocked = service.getState() == QuizService.State.RUNNING;
        locked = nowLocked;
        lockNote.setText(nowLocked ? "Editing is locked while the quiz is running." : " ");
        for (JComponent c : new JComponent[] {titleField, durationField, codeField, questionArea, correctCombo,
                optionFields[0], optionFields[1], optionFields[2], optionFields[3]}) c.setEnabled(!nowLocked);
        saveConfig.setEnabled(!nowLocked);
        generate.setEnabled(!nowLocked);
        updateEditorButtons();
        if (rowQuestions.size() != service.getQuestionCount()) reloadTable();
        else updateConfigStatus();
        if (!nowLocked && !titleField.isFocusOwner() && !durationField.isFocusOwner() && !codeField.isFocusOwner()) {
            if (!service.getQuizTitle().equals(titleField.getText()) && !titleField.hasFocus()) { /* keep user edits */ }
        }
    }
}
