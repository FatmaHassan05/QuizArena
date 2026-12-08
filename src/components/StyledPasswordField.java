package components;

import common.AppTheme;
import java.awt.*;
import javax.swing.JPasswordField;

/** Rounded password-style field (used for the Quiz Access Code) with a show/hide toggle. */
public class StyledPasswordField extends JPasswordField {
    private final String placeholder;
    private boolean error;
    private final char defaultEcho = '\u2022';

    public StyledPasswordField(String placeholder) {
        this.placeholder = placeholder;
        StyledTextField.setup(this);
        setEchoChar(defaultEcho);
    }

    public void setRevealed(boolean reveal) { setEchoChar(reveal ? (char) 0 : defaultEcho); }
    public void setError(boolean e) { error = e; repaint(); }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, 120), AppTheme.CONTROL_HEIGHT);
    }

    @Override protected void paintComponent(Graphics g) {
        StyledTextField.paintBackground(this, g);
        super.paintComponent(g);
        StyledTextField.paintForeground(this, g, placeholder, error);
    }
}
