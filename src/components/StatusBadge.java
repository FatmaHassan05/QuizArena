package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

/** Pill-shaped status label: dot + text, colour driven by the status kind. */
public class StatusBadge extends JLabel {
    public enum Kind { SUCCESS, WARNING, ERROR, INFO, NEUTRAL }

    private Kind kind;

    public StatusBadge(String text, Kind kind) {
        setOpaque(false);
        setFont(AppTheme.bold(12));
        setBorder(new EmptyBorder(5, 24, 5, 14));
        set(text, kind);
    }

    public void set(String text, Kind k) {
        kind = k;
        setText(text);
        setForeground(color(k));
        repaint();
    }

    public static Color color(Kind k) {
        switch (k) {
            case SUCCESS: return AppTheme.SUCCESS;
            case WARNING: return AppTheme.WARNING;
            case ERROR: return AppTheme.ERROR;
            case INFO: return new Color(0x9AA7FF);
            default: return AppTheme.TEXT_MUTED;
        }
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        AppTheme.aa(g2);
        Color c = color(kind);
        g2.setColor(AppTheme.alpha(c, 40));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g2.setColor(c);
        g2.fillOval(11, (getHeight() - 8) / 2, 8, 8);
        g2.dispose();
        super.paintComponent(g);
    }
}
