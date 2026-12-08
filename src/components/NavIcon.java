package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.Icon;

/** Simple vector icons for the sidebar, drawn with Java2D. */
public class NavIcon implements Icon {
    public enum Type { OVERVIEW, QUIZ, PARTICIPANTS, CONTROL, LEADERBOARD, RESULTS }

    private final Type type;
    private Color color = AppTheme.TEXT_MUTED;

    public NavIcon(Type type) { this.type = type; }
    public void setColor(Color c) { color = c; }
    @Override public int getIconWidth() { return 20; }
    @Override public int getIconHeight() { return 20; }

    @Override public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        AppTheme.aa(g2);
        g2.translate(x, y);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case OVERVIEW:
                g2.drawRoundRect(2, 2, 6, 6, 2, 2); g2.drawRoundRect(12, 2, 6, 6, 2, 2);
                g2.drawRoundRect(2, 12, 6, 6, 2, 2); g2.drawRoundRect(12, 12, 6, 6, 2, 2);
                break;
            case QUIZ:
                g2.drawRoundRect(3, 2, 14, 16, 3, 3);
                g2.drawLine(6, 7, 14, 7); g2.drawLine(6, 10, 14, 10); g2.drawLine(6, 13, 11, 13);
                break;
            case PARTICIPANTS:
                g2.drawOval(6, 2, 8, 8);
                g2.drawArc(2, 12, 16, 14, 0, 180);
                break;
            case CONTROL:
                g2.drawOval(2, 2, 16, 16);
                g2.fillPolygon(new int[] {8, 8, 14}, new int[] {6, 14, 10}, 3);
                break;
            case LEADERBOARD:
                g2.drawRoundRect(2, 9, 4, 9, 1, 1); g2.drawRoundRect(8, 3, 4, 15, 1, 1); g2.drawRoundRect(14, 12, 4, 6, 1, 1);
                break;
            default:
                g2.drawOval(2, 2, 16, 16);
                g2.drawPolyline(new int[] {6, 9, 14}, new int[] {10, 13, 7}, 3);
        }
        g2.dispose();
    }
}
