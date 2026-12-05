package id.unsil.lostfound.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

/** Shared visual language based on the supplied Stitch design system. */
public final class UiStyle {
    public static final Color NAVY = new Color(0x17, 0x32, 0x4D);
    public static final Color NAVY_SECONDARY = new Color(0x24, 0x44, 0x5F);
    public static final Color TEAL = new Color(0x11, 0x99, 0x8E);
    public static final Color TEAL_DARK = new Color(0x08, 0x7F, 0x78);
    public static final Color TEAL_SOFT = new Color(0xE6, 0xF6, 0xF4);
    // Pale mint background: bright enough to keep the interface airy, without reducing contrast.
    public static final Color BG = new Color(0xF0, 0xF8, 0xF3);
    public static final Color BG_SECTION = new Color(0xF7, 0xFB, 0xF8);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_SUBTLE = new Color(0xEC, 0xF4, 0xEF);
    public static final Color TEXT = new Color(0x1F, 0x29, 0x37);
    public static final Color MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDER = new Color(0xDE, 0xE9, 0xE2);
    public static final Color SUCCESS = new Color(0x18, 0x8A, 0x66);
    public static final Color WARNING = new Color(0xE6, 0xA2, 0x3C);
    public static final Color DANGER = new Color(0xD9, 0x5D, 0x5D);
    public static final Color NEUTRAL = new Color(0x64, 0x74, 0x8B);

    private static final String FONT_FAMILY = resolveFont("Inter", "SansSerif");
    private static final String MONO_FAMILY = resolveFont("JetBrains Mono", "Monospaced");

    private UiStyle() { }

    private static String resolveFont(String preferred, String fallback) {
        for (String family : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (family.equalsIgnoreCase(preferred)) return family;
        }
        return fallback;
    }

    public static Font font(float size, boolean bold) {
        return new Font(FONT_FAMILY, bold ? Font.BOLD : Font.PLAIN, Math.round(size));
    }

    public static Font mono(float size) {
        return new Font(MONO_FAMILY, Font.PLAIN, Math.round(size));
    }

    public static JButton button(String text, Color background) {
        return new RoundedButton(text, background, Color.WHITE);
    }

    public static JButton primaryButton(String text) {
        return button(text, TEAL_DARK);
    }

    public static JButton secondaryButton(String text) {
        return button(text, NAVY);
    }

    public static JButton outlineButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(13, true));
        b.setForeground(NAVY);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(9, 14, 9, 14)));
        b.setOpaque(true);
        return b;
    }

    public static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(12, true));
        b.setForeground(TEAL_DARK);
        b.setBorder(new EmptyBorder(4, 4, 4, 4));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(font(12, true));
        b.setForeground(MUTED);
        b.setBackground(Color.WHITE);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(13, 9, 10, 9));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField textField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(font(13, false));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setCaretColor(TEAL_DARK);
        f.setPreferredSize(new Dimension(180, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(9, 11, 9, 11)));
        return f;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        f.setFont(font(13, false));
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setCaretColor(TEAL_DARK);
        f.setPreferredSize(new Dimension(180, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(9, 11, 9, 11)));
        return f;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(12, true));
        l.setForeground(new Color(0x38, 0x48, 0x5D));
        return l;
    }

    public static JPanel card() {
        RoundedPanel p = new RoundedPanel(Color.WHITE, BORDER, 16);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        return p;
    }

    public static JPanel softPanel() {
        RoundedPanel p = new RoundedPanel(SURFACE_SUBTLE, SURFACE_SUBTLE, 14);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        return p;
    }

    /** Shared centered heading for every user/admin workspace page. */
    public static JPanel pageHeader(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(font(25, true));
        t.setForeground(NAVY);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        t.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel s = new JLabel(subtitle, SwingConstants.CENTER);
        s.setFont(font(13, false));
        s.setForeground(MUTED);
        s.setBorder(new EmptyBorder(6, 12, 0, 12));
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        s.setHorizontalAlignment(SwingConstants.CENTER);

        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(s);
        return p;
    }

    public static JLabel badge(String value) {
        JLabel label = new JLabel(value);
        label.setFont(font(11, true));
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(5, 9, 5, 9));
        Color bg = SURFACE_SUBTLE;
        Color fg = NEUTRAL;
        if (value != null) {
            String s = value.toUpperCase();
            if (s.equals("AKTIF") || s.equals("DISETUJUI") || s.equals("DIBACA")) {
                bg = new Color(0xE6, 0xF5, 0xEF); fg = SUCCESS;
            } else if (s.equals("DALAM_PROSES") || s.equals("BUTUH_BUKTI") || s.equals("BELUM_DIBACA")) {
                bg = new Color(0xFE, 0xF5, 0xE6); fg = new Color(0x9A, 0x65, 0x12);
            } else if (s.equals("DIBATALKAN") || s.equals("DITOLAK")) {
                bg = new Color(0xFD, 0xEC, 0xEC); fg = DANGER;
            } else if (s.equals("KEHILANGAN")) {
                bg = new Color(0xFD, 0xEC, 0xEC); fg = DANGER;
            } else if (s.equals("PENEMUAN")) {
                bg = TEAL_SOFT; fg = TEAL_DARK;
            }
        }
        label.setBackground(bg);
        label.setForeground(fg);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setFont(font(12, false));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setRowHeight(42);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xE6, 0xF6, 0xF4));
        table.setSelectionForeground(NAVY);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(font(11, true));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBackground(SURFACE_SUBTLE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);
        table.setBorder(null);
    }

    public static JScrollPane scrollPane(Component component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static ImageIcon imageIcon(String resource, int width, int height) {
        try (var in = UiStyle.class.getResourceAsStream(resource)) {
            if (in == null) return null;
            Image image = javax.imageio.ImageIO.read(in);
            return new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));
        } catch (Exception ex) {
            return null;
        }
    }

    public static JLabel emptyState(String title, String subtitle) {
        JLabel l = new JLabel("<html><div style='text-align:center;'><b>" + escape(title)
                + "</b><br><span style='color:#64748B;'>" + escape(subtitle) + "</span></div></html>",
                SwingConstants.CENTER);
        l.setFont(font(13, false));
        l.setForeground(NAVY);
        l.setBorder(new EmptyBorder(18, 12, 18, 12));
        return l;
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static final class RoundedPanel extends JPanel {
        private final Color fill;
        private final Color outline;
        private final int radius;

        private RoundedPanel(Color fill, Color outline, int radius) {
            this.fill = fill;
            this.outline = outline;
            this.radius = radius;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f,
                    getWidth() - 1f, getHeight() - 1f, radius, radius);
            g.setColor(fill);
            g.fill(shape);
            g.setColor(outline);
            g.setStroke(new BasicStroke(1f));
            g.draw(shape);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class RoundedButton extends JButton {
        private final Color background;
        private final Color foreground;

        private RoundedButton(String text, Color background, Color foreground) {
            super(text);
            this.background = background;
            this.foreground = foreground;
            setFont(font(13, true));
            setForeground(foreground);
            setBorder(new EmptyBorder(10, 17, 10, 17));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentY(Component.CENTER_ALIGNMENT);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = background;
            if (!isEnabled()) fill = new Color(0xC8, 0xD1, 0xDC);
            else if (getModel().isPressed()) fill = background.darker();
            else if (getModel().isRollover()) fill = background.brighter();
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
