package client;

import common.AppConstants;
import common.AppTheme;
import components.StatusBadge;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.PlayerResult;
import service.QuizService;

/**
 * Reusable leaderboard table. Used by the participant app (full view and result preview)
 * and embedded in the Admin dashboard. Updates itself whenever the service changes.
 */
public class LeaderboardPanel extends JPanel {
    private final QuizService service;
    private final String currentPlayerId;
    private final boolean adminView;
    private final int limit;
    private final DefaultTableModel model;
    private final JTable table;
    private final StatusBadge liveBadge = new StatusBadge("Waiting", StatusBadge.Kind.WARNING);
    private final JLabel updated = AppTheme.label(" ", AppTheme.small(), AppTheme.TEXT_MUTED);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JLabel quizName = AppTheme.label(" ", AppTheme.small(), AppTheme.TEXT_MUTED);
    private final Runnable listener = this::refresh;

    /**
     * @param currentPlayerId id to highlight (null for none)
     * @param adminView       adds Player ID / Submitted columns
     * @param limit           max rows (0 = all); the current player is always kept visible
     */
    public LeaderboardPanel(QuizService service, String currentPlayerId, boolean adminView, int limit, boolean showHeader) {
        super(new BorderLayout(0, 12));
        this.service = service;
        this.currentPlayerId = currentPlayerId;
        this.adminView = adminView;
        this.limit = limit;
        setOpaque(false);

        String[] cols = adminView
                ? new String[] {"Rank", "Player ID", "Participant", "Score", "Correct", "Wrong", "Submitted"}
                : new String[] {"Rank", "Participant", "Score", "Correct", "Wrong"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        AppTheme.styleTable(table);
        table.setRowSelectionAllowed(false);
        int nameCol = adminView ? 2 : 1;
        table.getColumnModel().getColumn(0).setCellRenderer(new RankRenderer(nameCol));
        for (int c = 1; c < cols.length; c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(new RowRenderer(c >= nameCol + 1 ? SwingConstants.CENTER : SwingConstants.LEFT, nameCol));
        }
        table.getColumnModel().getColumn(0).setMaxWidth(80);

        JPanel empty = new JPanel(new GridBagLayout());
        empty.setBackground(AppTheme.CARD);
        JLabel msg = AppTheme.label("The leaderboard appears when the quiz starts.", AppTheme.body(), AppTheme.TEXT_MUTED);
        empty.add(msg);
        body.setOpaque(false);
        body.add(AppTheme.scroll(table), "table");
        body.add(empty, "empty");
        add(body, BorderLayout.CENTER);

        if (showHeader) {
            JPanel head = new JPanel(new BorderLayout(12, 0));
            head.setOpaque(false);
            JPanel titles = new JPanel();
            titles.setOpaque(false);
            titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
            JLabel t = AppTheme.label("Leaderboard", AppTheme.h2(), AppTheme.TEXT);
            t.setAlignmentX(LEFT_ALIGNMENT);
            quizName.setAlignmentX(LEFT_ALIGNMENT);
            titles.add(t);
            titles.add(quizName);
            JPanel live = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            live.setOpaque(false);
            live.add(updated);
            live.add(liveBadge);
            head.add(titles, BorderLayout.WEST);
            head.add(live, BorderLayout.EAST);
            add(head, BorderLayout.NORTH);
        }
        refresh();
    }

    @Override public void addNotify() { super.addNotify(); service.addListener(listener); refresh(); }
    @Override public void removeNotify() { service.removeListener(listener); super.removeNotify(); }

    private void refresh() {
        quizName.setText(service.getQuizTitle());
        QuizService.State st = service.getState();
        if (st == QuizService.State.RUNNING) liveBadge.set("Live", StatusBadge.Kind.SUCCESS);
        else if (st == QuizService.State.FINISHED) liveBadge.set("Final", StatusBadge.Kind.INFO);
        else liveBadge.set("Waiting", StatusBadge.Kind.WARNING);
        updated.setText("Updated " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

        model.setRowCount(0);
        if (st == QuizService.State.NOT_STARTED) { cards.show(body, "empty"); return; }
        List<PlayerResult> all = service.getLeaderboard();
        List<PlayerResult> rows = new ArrayList<>(limit > 0 && all.size() > limit ? all.subList(0, limit) : all);
        if (currentPlayerId != null && limit > 0) {
            for (PlayerResult r : all) {
                if (r.getPlayerId().equals(currentPlayerId) && !rows.contains(r)) rows.add(r);
            }
        }
        for (PlayerResult r : rows) {
            String name = r.getName() + (r.getPlayerId().equals(currentPlayerId) ? " (You)" : "");
            if (adminView) model.addRow(new Object[] {r.getRank(), r.getPlayerId(), name, r.getScore(), r.getCorrect(), r.getWrong(), r.getSubmitted()});
            else model.addRow(new Object[] {r.getRank(), name, r.getScore(), r.getCorrect(), r.getWrong()});
        }
        cards.show(body, rows.isEmpty() ? "empty" : "table");
    }

    private static Color medal(int rank) {
        return rank == 1 ? AppTheme.GOLD : rank == 2 ? AppTheme.SILVER : rank == 3 ? AppTheme.BRONZE : null;
    }

    private static Color rowFill(JTable t, int row, boolean isYou, int rank) {
        Color base = row % 2 == 0 ? AppTheme.CARD : AppTheme.ROW_ALT;
        if (isYou) return AppTheme.blend(AppTheme.CARD, AppTheme.PRIMARY, 0.35);
        Color m = medal(rank);
        return m == null ? base : AppTheme.blend(AppTheme.CARD, m, 0.14);
    }

    private static class RowRenderer extends AppTheme.CellRenderer {
        private final int nameCol;
        RowRenderer(int align, int nameCol) { super(align); this.nameCol = nameCol; }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            boolean you = String.valueOf(t.getValueAt(row, nameCol)).endsWith("(You)");
            int rank = (Integer) t.getValueAt(row, 0);
            setBackground(rowFill(t, row, you, rank));
            if (you) setFont(AppTheme.bold(14));
            return this;
        }
    }

    /** Rank cell: medal circle for ranks 1-3. */
    private static class RankRenderer extends RowRenderer {
        private Color medal;
        RankRenderer(int nameCol) { super(SwingConstants.CENTER, nameCol); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int row, int col) {
            super.getTableCellRendererComponent(t, v, s, f, row, col);
            medal = medal((Integer) v);
            setFont(AppTheme.bold(14));
            setForeground(medal != null ? new Color(0x1A1A2E) : AppTheme.TEXT_MUTED);
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            if (medal != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                AppTheme.aa(g2);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(medal);
                g2.fillOval(getWidth() / 2 - 13, getHeight() / 2 - 13, 26, 26);
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
            } else {
                super.paintComponent(g);
            }
        }
    }

    public static String describe() { return AppConstants.APP_NAME + " leaderboard"; }
}
