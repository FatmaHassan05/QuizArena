package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/** Top application bar: logo on the left, centre title, free-form status area on the right. */
public class HeaderPanel extends JPanel {
    private final JLabel center = AppTheme.label(" ", AppTheme.bold(15), AppTheme.TEXT_MUTED);
    private final JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));

    public HeaderPanel(String logoSuffix) {
        super(new BorderLayout(16, 0));
        setBackground(AppTheme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, AppTheme.BORDER), new EmptyBorder(0, 24, 0, 24)));
        setPreferredSize(new Dimension(10, 60));
        add(new LogoPanel(34, logoSuffix), BorderLayout.WEST);
        center.setHorizontalAlignment(SwingConstants.CENTER);
        add(center, BorderLayout.CENTER);
        right.setOpaque(false);
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(right);
        add(wrap, BorderLayout.EAST);
    }

    public void setCenterText(String s) { center.setText(s); }
    public JPanel getRight() { return right; }
}
