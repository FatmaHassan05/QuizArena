package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.JButton;

/** Rounded custom-painted button with hover / pressed / disabled states. */
public class StyledButton extends JButton {
    public enum Kind { PRIMARY, SECONDARY, DANGER, SUCCESS }

    private final Kind kind;

    public StyledButton(String text) { this(text, Kind.PRIMARY); }

    public StyledButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(AppTheme.bold(14));
    }

    @Override public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(Math.max(96, fm.stringWidth(getText()) + 40), AppTheme.CONTROL_HEIGHT);
    }

    @Override public Dimension getMinimumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        AppTheme.aa(g2);
        boolean en = isEnabled();
        boolean press = en && getModel().isArmed() && getModel().isPressed();
        boolean hover = en && getModel().isRollover();
        Color fill, text, border = null;
        if (!en) {
            fill = new Color(0x1B2640); text = new Color(0x7586A8);
            if (kind == Kind.SECONDARY) { fill = AppTheme.alpha(AppTheme.SURFACE, 0); border = AppTheme.BORDER; }
        } else switch (kind) {
            case SECONDARY:
                fill = press ? new Color(0x26356B) : hover ? AppTheme.SELECTED_BG : AppTheme.alpha(AppTheme.SURFACE, 0);
                text = AppTheme.TEXT; border = hover || press ? AppTheme.PRIMARY : AppTheme.BORDER; break;
            case DANGER:
                fill = press ? new Color(0xD65A5A) : hover ? new Color(0xFA8E8E) : AppTheme.ERROR;
                text = new Color(0x2A0A0A); break;
            case SUCCESS:
                fill = press ? new Color(0x23A877) : hover ? new Color(0x5BE0AE) : AppTheme.SUCCESS;
                text = new Color(0x06281D); break;
            default:
                fill = press ? AppTheme.PRIMARY_PRESSED : hover ? AppTheme.PRIMARY_HOVER : AppTheme.PRIMARY;
                text = Color.WHITE;
        }
        int w = getWidth(), h = getHeight();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, w - 1, h - 1, AppTheme.ARC_SMALL, AppTheme.ARC_SMALL);
        }
        if (isFocusOwner() && en) {
            g2.setColor(AppTheme.alpha(AppTheme.ACCENT, 160));
            g2.drawRoundRect(2, 2, w - 5, h - 5, AppTheme.ARC_SMALL - 2, AppTheme.ARC_SMALL - 2);
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(text);
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
