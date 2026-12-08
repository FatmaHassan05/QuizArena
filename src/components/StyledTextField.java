package components;

import common.AppTheme;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

/** Rounded text field with placeholder and error state. */
public class StyledTextField extends JTextField {
    private final String placeholder;
    private boolean error;

    public StyledTextField(String placeholder) {
        this.placeholder = placeholder;
        setup(this);
    }

    public StyledTextField() { this(""); }

    static void setup(JTextComponent c) {
        c.setOpaque(false);
        c.setForeground(AppTheme.TEXT);
        c.setCaretColor(AppTheme.TEXT);
        c.setSelectionColor(AppTheme.PRIMARY);
        c.setSelectedTextColor(Color.WHITE);
        c.setFont(AppTheme.body());
        c.setBorder(new EmptyBorder(8, 12, 8, 12));
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    static void paintBackground(JComponent c, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        AppTheme.aa(g2);
        g2.setColor(c.isEnabled() ? AppTheme.INPUT : AppTheme.SURFACE);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
        g2.dispose();
    }

    static void paintForeground(JTextComponent c, Graphics g, String placeholder, boolean error) {
        Graphics2D g2 = (Graphics2D) g.create();
        AppTheme.aa(g2);
        if (c.getDocument().getLength() == 0 && !placeholder.isEmpty()) {
            g2.setFont(c.getFont());
            g2.setColor(new Color(0x6F82A6));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(placeholder, c.getInsets().left, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.setStroke(new BasicStroke(c.isFocusOwner() || error ? 1.6f : 1f));
        g2.setColor(error ? AppTheme.ERROR : c.isFocusOwner() ? AppTheme.PRIMARY : AppTheme.BORDER);
        g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
        g2.dispose();
    }

    public void setError(boolean e) { error = e; repaint(); }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), AppTheme.CONTROL_HEIGHT);
    }

    @Override protected void paintComponent(Graphics g) {
        paintBackground(this, g);
        super.paintComponent(g);
        paintForeground(this, g, placeholder, error);
    }
}
