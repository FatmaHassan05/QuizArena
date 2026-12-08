package common;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Central theme: colors, fonts, spacing and reusable styling helpers. */
public final class AppTheme {
    private AppTheme() {}

    // ---- Palette ----
    public static final Color BG = new Color(0x0B1220);
    public static final Color SURFACE = new Color(0x121B2E);
    public static final Color CARD = new Color(0x172238);
    public static final Color ROW_ALT = new Color(0x141E33);
    public static final Color INPUT = new Color(0x0E1627);
    public static final Color BORDER = new Color(0x2A3858);
    public static final Color PRIMARY = new Color(0x5B6CFF);
    public static final Color PRIMARY_HOVER = new Color(0x7482FF);
    public static final Color PRIMARY_PRESSED = new Color(0x4856D6);
    public static final Color SECONDARY = new Color(0x8B5CF6);
    public static final Color ACCENT = new Color(0x22D3EE);
    public static final Color TEXT = new Color(0xF1F5FF);
    public static final Color TEXT_MUTED = new Color(0x9FB0D0);
    public static final Color SELECTED_BG = new Color(0x1E2A5E);
    public static final Color SUCCESS = new Color(0x34D399);
    public static final Color WARNING = new Color(0xFBBF24);
    public static final Color ERROR = new Color(0xF87171);
    public static final Color GOLD = new Color(0xFBBF24);
    public static final Color SILVER = new Color(0xCBD5E1);
    public static final Color BRONZE = new Color(0xD08A5B);

    // ---- Spacing / radius ----
    public static final int SP_XS = 4, SP_S = 8, SP_M = 12, SP_L = 16, SP_XL = 24, SP_XXL = 32;
    public static final int ARC = 16;
    public static final int ARC_SMALL = 12;
    public static final int CONTROL_HEIGHT = 40;

    // ---- Fonts ----
    private static String family;

    public static String fontFamily() {
        if (family == null) {
            Set<String> have = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            family = Font.SANS_SERIF;
            for (String f : new String[] {"Inter", "Segoe UI", "SF Pro Text", "Helvetica Neue", "Ubuntu", "Roboto", "Arial"}) {
                if (have.contains(f)) { family = f; break; }
            }
        }
        return family;
    }

    public static Font font(int style, int size) { return new Font(fontFamily(), style, size); }
    public static Font body() { return font(Font.PLAIN, 14); }
    public static Font small() { return font(Font.PLAIN, 12); }
    public static Font bold(int size) { return font(Font.BOLD, size); }
    public static Font h1() { return bold(28); }
    public static Font h2() { return bold(20); }

    // ---- Install global look ----
    public static void install() {
        System.setProperty("swing.boldMetal", "false");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { /* keep default */ }
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", body());
        UIManager.put("OptionPane.buttonFont", bold(13));
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", body());
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.select", PRIMARY_PRESSED);
        UIManager.put("Button.focus", PRIMARY_HOVER);
        UIManager.put("Button.font", bold(13));
        UIManager.put("Button.gradient", null);
        UIManager.put("ToolTip.background", CARD);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", new LineBorder(BORDER));
        UIManager.put("CheckBox.foreground", TEXT_MUTED);
        UIManager.put("CheckBox.background", CARD);
    }

    // ---- Small helpers ----
    public static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    public static Color blend(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static String formatTime(int seconds) {
        seconds = Math.max(0, seconds);
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** A caption above a component (used in forms). */
    public static JPanel labeled(String caption, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(label(caption, small(), TEXT_MUTED), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    public static BufferedImage createLogo(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        aa(g);
        g.setPaint(new GradientPaint(0, 0, PRIMARY, size, size, SECONDARY));
        g.fillRoundRect(0, 0, size, size, (int) (size * 0.3), (int) (size * 0.3));
        g.setColor(Color.WHITE);
        g.setFont(font(Font.BOLD, (int) (size * 0.62)));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("Q", (size - fm.stringWidth("Q")) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
        g.setColor(ACCENT);
        int d = Math.max(4, size / 5);
        g.fillOval(size - d - size / 8, size - d - size / 8, d, d);
        g.dispose();
        return img;
    }

    // ---- Component styling ----
    public static void styleTextArea(JTextArea a) {
        a.setBackground(INPUT);
        a.setForeground(TEXT);
        a.setCaretColor(TEXT);
        a.setSelectionColor(PRIMARY);
        a.setFont(body());
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        styleScroll(sp);
        return sp;
    }

    public static void styleScroll(JScrollPane sp) {
        sp.setBorder(new LineBorder(BORDER, 1));
        sp.getViewport().setBackground(CARD);
        sp.setBackground(CARD);
        sp.getVerticalScrollBar().setUI(new DarkScrollUI());
        sp.getHorizontalScrollBar().setUI(new DarkScrollUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
        sp.getVerticalScrollBar().setUnitIncrement(16);
    }

    private static class DarkScrollUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() { thumbColor = BORDER; trackColor = SURFACE; }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d); b.setMinimumSize(d); b.setMaximumSize(d);
            return b;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(SURFACE); g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(isDragging ? TEXT_MUTED : new Color(0x3A4B70));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    public static void styleProgress(JProgressBar bar, Color fill) {
        bar.setForeground(fill);
        bar.setBorderPainted(false);
        bar.setStringPainted(false);
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(100, 10));
        bar.setUI(new BasicProgressBarUI() {
            @Override protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                int w = c.getWidth(), h = c.getHeight();
                g2.setColor(BORDER);
                g2.fillRoundRect(0, 0, w, h, h, h);
                int fw = (int) Math.round(w * progressBar.getPercentComplete());
                if (fw > 0) {
                    g2.setColor(progressBar.getForeground());
                    g2.fillRoundRect(0, 0, Math.max(fw, h), h, h, h);
                }
                g2.dispose();
            }
        });
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                BasicArrowButton b = new BasicArrowButton(SwingConstants.SOUTH, INPUT, BORDER, TEXT_MUTED, INPUT);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
        combo.setBackground(INPUT);
        combo.setForeground(TEXT);
        combo.setFont(body());
        combo.setBorder(new LineBorder(BORDER, 1, true));
        combo.setPreferredSize(new Dimension(160, CONTROL_HEIGHT));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean sel, boolean focus) {
                super.getListCellRendererComponent(list, value, index, sel, focus);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                setBackground(sel ? PRIMARY : INPUT);
                setForeground(TEXT);
                return this;
            }
        });
    }

    public static void styleTable(JTable t) {
        t.setBackground(CARD);
        t.setForeground(TEXT);
        t.setGridColor(BORDER);
        t.setRowHeight(44);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(SELECTED_BG);
        t.setSelectionForeground(TEXT);
        t.setFont(body());
        t.setFillsViewportHeight(true);
        t.setBorder(null);
        t.setFocusable(false);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 36));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setOpaque(true);
                setBackground(SURFACE);
                setForeground(TEXT_MUTED);
                setFont(bold(12));
                setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
        CellRenderer r = new CellRenderer(SwingConstants.LEFT);
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Number.class, r);
        t.setDefaultRenderer(Integer.class, r);
    }

    /** Default padded, striped table cell renderer. */
    public static class CellRenderer extends DefaultTableCellRenderer {
        private final int align;
        public CellRenderer(int align) { this.align = align; }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            setOpaque(true);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(align);
            setFont(body());
            setForeground(TEXT);
            setBackground(sel ? SELECTED_BG : (row % 2 == 0 ? CARD : ROW_ALT));
            return this;
        }
    }
}
