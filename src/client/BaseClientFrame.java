package client;

import common.AppConstants;
import common.AppTheme;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import service.QuizService;

/** Common window setup for all participant screens. Subclasses react to service changes. */
abstract class BaseClientFrame extends JFrame {
    protected final QuizService service;
    protected final ClientApplication app;
    private final Runnable listener = this::onServiceChanged;

    BaseClientFrame(String screenTitle, ClientApplication app, QuizService service) {
        super(AppConstants.APP_NAME + " - " + screenTitle);
        this.app = app;
        this.service = service;
        setIconImage(AppTheme.createLogo(64));
        getContentPane().setBackground(AppTheme.BG);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 740);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { BaseClientFrame.this.service.addListener(listener); onServiceChanged(); }
            @Override public void windowClosed(WindowEvent e) { BaseClientFrame.this.service.removeListener(listener); }
        });
    }

    protected abstract void onServiceChanged();
}
