package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Rounded card container used throughout the application. */
public class CardPanel extends JPanel {
    private Color fill = AppTheme.CARD;
    private Color border = AppTheme.BORDER;

    public CardPanel() { this(new BorderLayout()); }

    public CardPanel(LayoutManager lm) {
        super(lm);
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 16));
    }

    public void setFill(Color c) { fill = c; repaint(); }
    public void setBorderColor(Color c) { border = c; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        AppTheme.aa(g2);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC, AppTheme.ARC);
        g2.setColor(border);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, AppTheme.ARC, AppTheme.ARC);
        g2.dispose();
        super.paintComponent(g);
    }
}
