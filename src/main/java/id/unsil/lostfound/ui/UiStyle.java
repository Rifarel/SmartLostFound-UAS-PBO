package id.unsil.lostfound.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class UiStyle {
    public static final Color NAVY = new Color(20, 32, 58);
    public static final Color NAVY_LIGHT = new Color(34, 49, 78);
    public static final Color TEAL = new Color(13, 148, 136);
    public static final Color TEAL_DARK = new Color(15, 118, 110);
    public static final Color BG = new Color(244, 247, 251);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 114, 128);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color ORANGE = new Color(234, 146, 55);
    public static final Color RED = new Color(210, 76, 76);

    private UiStyle() { }
    public static Font font(float size, boolean bold) { return new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, Math.round(size)); }
    public static JButton button(String text, Color background) {
        JButton b=new JButton(text); b.setFont(font(13,true)); b.setForeground(WHITE); b.setBackground(background);
        b.setFocusPainted(false); b.setBorder(new EmptyBorder(11,16,11,16)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true); return b;
    }
    public static JButton navButton(String text) {
        JButton b=new JButton("  "+text); b.setHorizontalAlignment(SwingConstants.LEFT); b.setFont(font(13,true));
        b.setForeground(new Color(211,220,235)); b.setBackground(NAVY); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(13,18,13,12)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setOpaque(true); return b;
    }
    public static JTextField textField(int columns) {
        JTextField f=new JTextField(columns); f.setFont(font(13,false)); f.setForeground(TEXT); f.setBackground(WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),new EmptyBorder(9,11,9,11))); return f;
    }
    public static JPasswordField passwordField(int columns) {
        JPasswordField f=new JPasswordField(columns); f.setFont(font(13,false)); f.setForeground(TEXT); f.setBackground(WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),new EmptyBorder(9,11,9,11))); return f;
    }
    public static JLabel label(String text) { JLabel l=new JLabel(text); l.setFont(font(12,true)); l.setForeground(new Color(71,85,105)); return l; }
    public static JPanel card() {
        JPanel p=new JPanel(); p.setBackground(WHITE); p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),new EmptyBorder(18,18,18,18))); return p;
    }
    public static void styleTable(JTable table) {
        table.setFont(font(12,false)); table.setForeground(TEXT); table.setRowHeight(34); table.setSelectionBackground(new Color(204, 251, 241));
        table.setSelectionForeground(TEXT); table.setGridColor(new Color(238,242,247)); table.setShowVerticalLines(false);
        table.getTableHeader().setFont(font(12,true)); table.getTableHeader().setForeground(new Color(71,85,105));
        table.getTableHeader().setBackground(new Color(241,245,249)); table.getTableHeader().setPreferredSize(new Dimension(0,38));
    }
    public static JPanel pageHeader(String title,String subtitle) {
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BorderLayout(0,5));
        JLabel t=new JLabel(title);t.setFont(font(25,true));t.setForeground(NAVY);
        JLabel s=new JLabel(subtitle);s.setFont(font(13,false));s.setForeground(new Color(107,114,128));
        p.add(t,BorderLayout.NORTH);p.add(s,BorderLayout.CENTER);return p;
    }
}
