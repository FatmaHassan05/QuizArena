package admin;

import common.AppConstants;
import common.AppTheme;
import components.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Player;
import service.QuizService;

/** Screen 8 - Participants Management (monitoring only). */
public class ParticipantsPanel extends BasePanel {
    private final StatCard total = new StatCard("TOTAL");
    private final StatCard online = new StatCard("CONNECTED");
    private final StatCard offline = new StatCard("DISCONNECTED");
    private final StatCard finished = new StatCard("FINISHED");
    private final StyledTextField search = new StyledTextField("Search by name or player ID");
    private final JComboBox<String> filter = new JComboBox<>(new String[] {"All", "Connected", "Disconnected", "Waiting", "In Progress", "Finished"});
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Player ID", "Participant", "Connection", "Quiz Status", "Score", "Answer Progress"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JLabel emptyText = AppTheme.label(" ", AppTheme.body(), AppTheme.TEXT_MUTED);

    public ParticipantsPanel(QuizService service) {
        super(service, "Participants", "Monitor who is connected and how far they have progressed");
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        for (StatCard c : new StatCard[] {total, online, offline, finished}) stats.add(c);

        JPanel tools = new JPanel(new BorderLayout(12, 0));
        tools.setOpaque(false);
        AppTheme.styleCombo(filter);
        filter.setPreferredSize(new Dimension(170, 40));
        tools.add(search, BorderLayout.CENTER);
        tools.add(filter, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(stats, BorderLayout.NORTH);
        top.add(tools, BorderLayout.SOUTH);
        content.add(top, BorderLayout.NORTH);

        AppTheme.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new AppTheme.CellRenderer(SwingConstants.LEFT) {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                boolean ok = "Connected".equals(v);
                setText(AppConstants.DOT + "  " + v);
                setForeground(ok ? AppTheme.SUCCESS : AppTheme.ERROR);
                return this;
            }
        });
        table.getColumnModel().getColumn(3).setCellRenderer(new AppTheme.CellRenderer(SwingConstants.LEFT) {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                String x = String.valueOf(v);
                setForeground(x.equals("Finished") ? new Color(0x9AA7FF) : x.equals("In Progress") ? AppTheme.ACCENT : AppTheme.WARNING);
                return this;
            }
        });
        table.getColumnModel().getColumn(4).setCellRenderer(new AppTheme.CellRenderer(SwingConstants.CENTER));
        table.getColumnModel().getColumn(5).setCellRenderer(new ProgressRenderer());
        table.getColumnModel().getColumn(0).setMaxWidth(110);
        table.getColumnModel().getColumn(4).setMaxWidth(100);

        JPanel empty = new JPanel(new GridBagLayout());
        empty.setBackground(AppTheme.CARD);
        empty.add(emptyText);
        body.setOpaque(false);
        body.add(AppTheme.scroll(table), "table");
        body.add(empty, "empty");
        content.add(body, BorderLayout.CENTER);
        setContent(content);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        filter.addActionListener(e -> refresh());
    }

    @Override protected void refresh() {
        java.util.List<Player> all = service.getPlayers();
        int n = service.getQuestionCount();
        int on = 0, off = 0, fin = 0;
        for (Player p : all) {
            if (service.isPlayerConnected(p)) on++; else off++;
            if (p.getStatus() == Player.Status.FINISHED) fin++;
        }
        total.setValue(String.valueOf(all.size()));
        online.setValue(String.valueOf(on));
        online.setValueColor(AppTheme.SUCCESS);
        offline.setValue(String.valueOf(off));
        offline.setValueColor(off > 0 ? AppTheme.ERROR : AppTheme.TEXT);
        finished.setValue(String.valueOf(fin));

        String q = search.getText().trim().toLowerCase();
        String f = (String) filter.getSelectedItem();
        int selRow = table.getSelectedRow();
        Object selId = selRow >= 0 ? model.getValueAt(selRow, 0) : null;
        model.setRowCount(0);
        for (Player p : all) {
            boolean conn = service.isPlayerConnected(p);
            if (!q.isEmpty() && !p.getName().toLowerCase().contains(q) && !p.getId().toLowerCase().contains(q)) continue;
            if ("Connected".equals(f) && !conn) continue;
            if ("Disconnected".equals(f) && conn) continue;
            if ("Waiting".equals(f) && p.getStatus() != Player.Status.WAITING) continue;
            if ("In Progress".equals(f) && p.getStatus() != Player.Status.IN_PROGRESS) continue;
            if ("Finished".equals(f) && p.getStatus() != Player.Status.FINISHED) continue;
            model.addRow(new Object[] {p.getId(), p.getName(), conn ? "Connected" : "Disconnected",
                    p.getStatus().label(), p.getScore(), p.getSubmitted() + "/" + n});
        }
        if (selId != null) {
            for (int r = 0; r < model.getRowCount(); r++) {
                if (model.getValueAt(r, 0).equals(selId)) { table.setRowSelectionInterval(r, r); break; }
            }
        }
        if (model.getRowCount() == 0) {
            emptyText.setText(all.isEmpty() ? "No participants connected yet." : "No participants match the current search or filter.");
            cards.show(body, "empty");
        } else {
            cards.show(body, "table");
        }
    }

    /** Progress cell: small bar with "x/y" text. */
    private static class ProgressRenderer implements javax.swing.table.TableCellRenderer {
        private final JProgressBar bar = new JProgressBar(0, 100);
        private final JPanel wrap = new JPanel(new BorderLayout());
        private final JLabel txt = AppTheme.label(" ", AppTheme.small(), AppTheme.TEXT_MUTED);

        ProgressRenderer() {
            AppTheme.styleProgress(bar, AppTheme.PRIMARY);
            bar.setPreferredSize(new Dimension(80, 8));
            wrap.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
            JPanel barBox = new JPanel(new GridBagLayout());
            barBox.setOpaque(false);
            GridBagConstraints gc = new GridBagConstraints();
            gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;
            barBox.add(bar, gc);
            wrap.add(barBox, BorderLayout.CENTER);
            txt.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
            wrap.add(txt, BorderLayout.EAST);
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            String[] parts = String.valueOf(v).split("/");
            int a = Integer.parseInt(parts[0]), b = Math.max(1, Integer.parseInt(parts[1]));
            bar.setValue(a * 100 / b);
            bar.setForeground(a >= b ? AppTheme.SUCCESS : AppTheme.PRIMARY);
            txt.setText(String.valueOf(v));
            wrap.setBackground(sel ? AppTheme.SELECTED_BG : (row % 2 == 0 ? AppTheme.CARD : AppTheme.ROW_ALT));
            return wrap;
        }
    }
}
