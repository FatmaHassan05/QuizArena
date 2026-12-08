package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.BoxLayout;
import javax.swing.JLabel;

/** Card showing a caption, a large value and an optional subtitle. */
public class StatCard extends CardPanel {
    private final JLabel value = new JLabel("-");
    private final JLabel sub = new JLabel(" ");

    public StatCard(String title) {
        super(null);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel t = AppTheme.label(title, AppTheme.small(), AppTheme.TEXT_MUTED);
        value.setFont(AppTheme.bold(28));
        value.setForeground(AppTheme.TEXT);
        sub.setFont(AppTheme.small());
        sub.setForeground(AppTheme.TEXT_MUTED);
        t.setAlignmentX(LEFT_ALIGNMENT);
        value.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        add(t);
        add(javax.swing.Box.createVerticalStrut(4));
        add(value);
        add(javax.swing.Box.createVerticalStrut(2));
        add(sub);
    }

    public void setValue(String v) { value.setText(v); }
    public void setValueColor(Color c) { value.setForeground(c); }
    public void setSubtitle(String s) { sub.setText(s == null || s.isEmpty() ? " " : s); }
}
