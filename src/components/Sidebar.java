package components;

import common.AppTheme;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Vertical navigation with an active-item state. */
public class Sidebar extends JPanel {
    private final Map<String, NavButton> items = new LinkedHashMap<>();
    private final Consumer<String> onSelect;
    private String active;

    public Sidebar(Consumer<String> onSelect) {
        this.onSelect = onSelect;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(AppTheme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 0, 1, AppTheme.BORDER), new EmptyBorder(16, 12, 16, 12)));
        setPreferredSize(new Dimension(220, 10));
    }

    public void addItem(String key, String label, NavIcon.Type icon) {
        NavButton b = new NavButton(key, label, new NavIcon(icon));
        items.put(key, b);
        add(b);
        add(Box.createVerticalStrut(4));
    }

    public void addFooter(JComponent c) {
        add(Box.createVerticalGlue());
        c.setAlignmentX(LEFT_ALIGNMENT);
        add(c);
    }

    public void select(String key) {
        active = key;
        for (NavButton b : items.values()) b.repaint();
        if (onSelect != null) onSelect.accept(key);
    }

    private class NavButton extends JButton {
        private final String key;
        private final NavIcon icon;

        NavButton(String key, String label, NavIcon icon) {
            super(label);
            this.key = key;
            this.icon = icon;
            setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false); setOpaque(false);
            setFont(AppTheme.bold(14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(190, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            addActionListener(e -> select(key));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            AppTheme.aa(g2);
            boolean on = key.equals(active);
            boolean hover = getModel().isRollover();
            if (on) g2.setColor(AppTheme.SELECTED_BG);
            else if (hover) g2.setColor(AppTheme.alpha(AppTheme.CARD, 255));
            else g2.setColor(AppTheme.alpha(AppTheme.SURFACE, 0));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
            Color c = on ? new Color(0x9AA7FF) : hover ? AppTheme.TEXT : AppTheme.TEXT_MUTED;
            icon.setColor(c);
            icon.paintIcon(this, g2, 14, (getHeight() - 20) / 2);
            g2.setFont(getFont());
            g2.setColor(c);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 46, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
