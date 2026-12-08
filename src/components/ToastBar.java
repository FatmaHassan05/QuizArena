package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.JLabel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Inline notification bar that reserves its height and fades out after a few seconds. */
public class ToastBar extends JLabel {
    private StatusBadge.Kind kind = StatusBadge.Kind.INFO;
    private boolean active;
    private final Timer hide = new Timer(4000, e -> clear());

    public ToastBar() {
        setFont(AppTheme.bold(13));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 14, 8, 14));
        setPreferredSize(new Dimension(10, 38));
        hide.setRepeats(false);
        setText(" ");
    }

    public void show(String msg, StatusBadge.Kind k) {
        kind = k;
        active = true;
        setText(msg);
        setForeground(StatusBadge.color(k));
        repaint();
        hide.restart();
    }

    public void clear() { active = false; setText(" "); repaint(); }

    @Override protected void paintComponent(Graphics g) {
        if (active) {
            Graphics2D g2 = (Graphics2D) g.create();
            AppTheme.aa(g2);
            Color c = StatusBadge.color(kind);
            g2.setColor(AppTheme.alpha(c, 36));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
            g2.setColor(AppTheme.alpha(c, 120));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
