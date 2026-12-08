package components;

import common.AppConstants;
import common.AppTheme;
import java.awt.FlowLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** QuizArena logo mark + wordmark (drawn with Java2D, no image files needed). */
public class LogoPanel extends JPanel {
    public LogoPanel(int size, String suffix) {
        super(new FlowLayout(FlowLayout.LEFT, 10, 0));
        setOpaque(false);
        add(new JLabel(new ImageIcon(AppTheme.createLogo(size))));
        JLabel name = AppTheme.label(AppConstants.APP_NAME, AppTheme.bold(Math.max(16, size * 55 / 100)), AppTheme.TEXT);
        add(name);
        if (suffix != null && !suffix.isEmpty()) {
            add(AppTheme.label(suffix, AppTheme.bold(Math.max(12, size * 40 / 100)), AppTheme.ACCENT));
        }
    }
}
