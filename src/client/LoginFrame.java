package client;

import common.AppConstants;
import common.AppTheme;
import components.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Player;
import service.QuizService;

/** Screen 1 - Login / Join Quiz. */
public class LoginFrame extends BaseClientFrame {
    private final StyledTextField nameField = new StyledTextField("e.g. Amira Hassan");
    private final StyledPasswordField codeField = new StyledPasswordField("Access code from your host");
    private final StyledButton joinButton = new StyledButton("Join Quiz");
    private final JLabel message = AppTheme.label(" ", AppTheme.bold(13), AppTheme.ERROR);
    private final StatusBadge connection = new StatusBadge("Checking server...", StatusBadge.Kind.WARNING);
    private final String initialMessage;
    private boolean loading;

    public LoginFrame(ClientApplication app, QuizService service, String initialMessage) {
        super("Join Quiz", app, service);
        this.initialMessage = initialMessage;
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(AppTheme.BG);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setPreferredSize(new Dimension(440, 560));

        LogoPanel logo = new LogoPanel(56, "");
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoRow.setOpaque(false);
        logoRow.add(logo);
        logoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel welcome = AppTheme.label("Welcome to the arena", AppTheme.h1(), AppTheme.TEXT);
        JLabel sub = AppTheme.label("Enter your name and the access code to join a quiz.", AppTheme.body(), AppTheme.TEXT_MUTED);
        welcome.setAlignmentX(CENTER_ALIGNMENT);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        CardPanel card = new CardPanel(new GridBagLayout());
        card.setBorder(new EmptyBorder(24, 24, 24, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(0, 0, 14, 0);
        gc.gridy = 0; card.add(AppTheme.labeled("Participant name", nameField), gc);
        gc.gridy = 1; card.add(AppTheme.labeled("Quiz access code", codeField), gc);
        JCheckBox show = new JCheckBox("Show code");
        show.setOpaque(false);
        show.setFont(AppTheme.small());
        show.setForeground(AppTheme.TEXT_MUTED);
        show.setFocusPainted(false);
        show.addActionListener(e -> codeField.setRevealed(show.isSelected()));
        gc.gridy = 2; gc.insets = new Insets(-6, 0, 10, 0); card.add(show, gc);
        message.setPreferredSize(new Dimension(10, 20));
        gc.gridy = 3; gc.insets = new Insets(0, 0, 10, 0); card.add(message, gc);
        joinButton.setPreferredSize(new Dimension(100, 46));
        gc.gridy = 4; gc.insets = new Insets(0, 0, 0, 0); card.add(joinButton, gc);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        statusRow.setOpaque(false);
        statusRow.add(connection);
        statusRow.add(AppTheme.label("localhost:" + service.getPort(), AppTheme.small(), AppTheme.TEXT_MUTED));
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel how = AppTheme.label("How to join: enter a display name and the Access Code, then press Join.", AppTheme.small(), AppTheme.TEXT_MUTED);
        JLabel demo = AppTheme.label("Demo mode - simulated data (sample code: " + AppConstants.DEMO_ACCESS_CODE + ")", AppTheme.small(), AppTheme.ACCENT);
        how.setAlignmentX(CENTER_ALIGNMENT);
        demo.setAlignmentX(CENTER_ALIGNMENT);

        column.add(Box.createVerticalGlue());
        column.add(logoRow);
        column.add(Box.createVerticalStrut(18));
        column.add(welcome);
        column.add(Box.createVerticalStrut(6));
        column.add(sub);
        column.add(Box.createVerticalStrut(24));
        column.add(card);
        column.add(Box.createVerticalStrut(16));
        column.add(statusRow);
        column.add(Box.createVerticalStrut(10));
        column.add(how);
        column.add(Box.createVerticalStrut(4));
        column.add(demo);
        column.add(Box.createVerticalGlue());
        root.add(column);
        setContentPane(root);

        joinButton.addActionListener(e -> onJoin());
        getRootPane().setDefaultButton(joinButton);
        if (initialMessage != null) showError(initialMessage);
    }

    private void showError(String text) {
        message.setForeground(AppTheme.ERROR);
        message.setText(text);
    }

    private void setLoading(boolean on) {
        loading = on;
        joinButton.setEnabled(!on);
        joinButton.setText(on ? "Connecting..." : "Join Quiz");
        nameField.setEnabled(!on);
        codeField.setEnabled(!on);
        if (on) connection.set("Connecting...", StatusBadge.Kind.WARNING);
        else onServiceChanged();
    }

    private void onJoin() {
        if (loading) return;
        String name = nameField.getText().trim();
        String code = new String(codeField.getPassword()).trim();
        nameField.setError(false);
        codeField.setError(false);
        message.setText(" ");
        if (name.isEmpty() || code.isEmpty()) {
            nameField.setError(name.isEmpty());
            codeField.setError(code.isEmpty());
            String m = name.isEmpty() && code.isEmpty() ? "Please enter your name and the access code."
                    : name.isEmpty() ? "Please enter your name." : "Please enter the access code.";
            showError(m);
            JOptionPane.showMessageDialog(this, m, "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (name.length() < 2 || name.length() > 24) {
            nameField.setError(true);
            showError("Name must be 2-24 characters.");
            return;
        }
        setLoading(true);
        Timer delay = new Timer(900, e -> finishJoin(name, code));   // simulates network latency
        delay.setRepeats(false);
        delay.start();
    }

    private void finishJoin(String name, String code) {
        setLoading(false);
        if (!service.isServerRunning()) {
            connection.set("Server unavailable", StatusBadge.Kind.ERROR);
            showError("Cannot reach the server. Please try again later.");
            JOptionPane.showMessageDialog(this, "Connection failed: the quiz server is not available.", "Server unavailable", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!service.isValidAccessCode(code)) {
            codeField.setError(true);
            showError("Invalid access code. Check it with the Admin.");
            JOptionPane.showMessageDialog(this, "The access code is not valid.", "Invalid access code", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (service.getState() == QuizService.State.FINISHED) { showError("This quiz has already finished."); return; }
        if (service.getState() == QuizService.State.RUNNING) { showError("The quiz is already in progress."); return; }
        Player p = service.joinPlayer(name);
        connection.set("Connected", StatusBadge.Kind.SUCCESS);
        app.showWaiting(p);
    }

    @Override protected void onServiceChanged() {
        if (loading) return;
        if (service.isServerRunning()) connection.set("Server online", StatusBadge.Kind.SUCCESS);
        else connection.set("Server unavailable", StatusBadge.Kind.ERROR);
    }
}
