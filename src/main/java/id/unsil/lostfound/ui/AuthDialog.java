package id.unsil.lostfound.ui;

import id.unsil.lostfound.controller.AuthController;
import id.unsil.lostfound.model.Pengguna;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Login and registration popup, using the same authentication controller as the original app. */
public class AuthDialog extends JDialog {
    private final AuthController authController = new AuthController();
    private final Consumer<Pengguna> onAuthenticated;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private JRootPane blurredOwnerRoot;
    private Component previousGlassPane;
    private boolean previousGlassVisible;

    private final JTextField loginEmail = UiStyle.textField(26);
    private final JPasswordField loginPassword = UiStyle.passwordField(26);
    private final JTextField registerName = UiStyle.textField(26);
    private final JTextField registerEmail = UiStyle.textField(26);
    private final JTextField registerPhone = UiStyle.textField(26);
    private final JPasswordField registerPassword = UiStyle.passwordField(26);

    public AuthDialog(Frame owner, Consumer<Pengguna> onAuthenticated) {
        super(owner, true);
        this.onAuthenticated = onAuthenticated;
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBackground(Color.WHITE);
        buildInterface();
    }

    private void buildInterface() {
     ((AbstractDocument) registerPhone.getDocument()).setDocumentFilter(new DocumentFilter() {
    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        if (string != null && string.matches("\\d*")) {
            int currentLength = fb.getDocument().getLength();
            if (currentLength + string.length() <= 12) {
                super.insertString(fb, offset, string, attr);
            }
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        if (text != null && text.matches("\\d*")) {
            int currentLength = fb.getDocument().getLength();
            int newLength = currentLength - length + text.length();
            if (newLength <= 12) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }
});
        JPanel root = UiStyle.card();
        root.setLayout(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(24, 28, 26, 28));

        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel(UiStyle.imageIcon("/assets/logo-smart-lost-found.png", 42, 42));
        JLabel brandName = new JLabel("Smart Lost & Found");
        brandName.setFont(UiStyle.font(14, true));
        brandName.setForeground(UiStyle.NAVY);
        brand.add(logo);
        brand.add(brandName);

        JButton close = new JButton("×");
        close.setFont(UiStyle.font(23, false));
        close.setForeground(UiStyle.MUTED);
        close.setBorder(new EmptyBorder(0, 9, 4, 9));
        close.setContentAreaFilled(false);
        close.setFocusPainted(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> dispose());
        heading.add(brand, BorderLayout.CENTER);
        heading.add(close, BorderLayout.EAST);

        cards.setOpaque(false);
        cards.add(buildLoginForm(), "LOGIN");
        cards.add(buildRegisterForm(), "REGISTER");

        root.add(heading, BorderLayout.NORTH);
        root.add(cards, BorderLayout.CENTER);
        setContentPane(root);
        showMode("LOGIN");
    }

    private JPanel buildLoginForm() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Selamat Datang Kembali");
        title.setFont(UiStyle.font(24, true));
        title.setForeground(UiStyle.NAVY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Masuk untuk mengakses akun Anda.", SwingConstants.CENTER);
        subtitle.setFont(UiStyle.font(13, false));
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(6));
        panel.add(title);
        panel.add(Box.createVerticalStrut(7));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(27));
        panel.add(fieldGroup("Email", loginEmail));
        panel.add(Box.createVerticalStrut(17));
        panel.add(fieldGroup("Password", loginPassword));
        panel.add(Box.createVerticalStrut(25));

        JButton submit = UiStyle.primaryButton("Masuk ke Aplikasi");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        submit.setMaximumSize(new Dimension(420, 44));
        submit.addActionListener(e -> doLogin());
        panel.add(submit);
        panel.add(Box.createVerticalStrut(15));

        JPanel switcher = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        switcher.setOpaque(false);
        JLabel text = new JLabel("Belum memiliki akun?");
        text.setFont(UiStyle.font(12, false));
        text.setForeground(UiStyle.MUTED);
        JButton link = UiStyle.linkButton("Daftar Sekarang");
        link.addActionListener(e -> showMode("REGISTER"));
        switcher.add(text);
        switcher.add(link);
        panel.add(switcher);
        return panel;
    }

    private JPanel buildRegisterForm() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Daftar Akun Baru");
        title.setFont(UiStyle.font(24, true));
        title.setForeground(UiStyle.NAVY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Lengkapi data diri untuk membuat akun.", SwingConstants.CENTER);
        subtitle.setFont(UiStyle.font(13, false));
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalStrut(3));
        panel.add(title);
        panel.add(Box.createVerticalStrut(7));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(19));
        panel.add(fieldGroup("Nama Lengkap", registerName));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldGroup("Email", registerEmail));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldGroup("Nomor Telepon (Opsional)", registerPhone));
        panel.add(Box.createVerticalStrut(10));
        panel.add(fieldGroup("Password (Minimal 8 Karakter)", registerPassword));
        panel.add(Box.createVerticalStrut(19));

        JButton submit = UiStyle.primaryButton("Buat Akun");
        submit.setAlignmentX(Component.CENTER_ALIGNMENT);
        submit.setMaximumSize(new Dimension(420, 44));
        submit.addActionListener(e -> doRegister());
        panel.add(submit);
        panel.add(Box.createVerticalStrut(11));

        JPanel switcher = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        switcher.setOpaque(false);
        JLabel text = new JLabel("Sudah memiliki akun?");
        text.setFont(UiStyle.font(12, false));
        text.setForeground(UiStyle.MUTED);
        JButton link = UiStyle.linkButton("Kembali ke Login");
        link.addActionListener(e -> showMode("LOGIN"));
        switcher.add(text);
        switcher.add(link);
        panel.add(switcher);
        return panel;
    }

    private JPanel fieldGroup(String title, JComponent field) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setAlignmentX(Component.CENTER_ALIGNMENT);
        group.setMaximumSize(new Dimension(420, 72));
        JLabel label = UiStyle.label(title);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(420, 42));
        group.add(label);
        group.add(Box.createVerticalStrut(7));
        group.add(field);
        return group;
    }

    public void showMode(String mode) {
        boolean register = "REGISTER".equalsIgnoreCase(mode);
        cardLayout.show(cards, register ? "REGISTER" : "LOGIN");
        setSize(540, register ? 600 : 470);
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
    }

    /** Paints a softened snapshot over the owner while the modal dialog is open. */
    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            setLocationRelativeTo(getOwner());
            installBlurredBackdrop();
        }
        try {
            super.setVisible(visible);
        } finally {
            if (!visible || !isVisible()) {
                restoreOwnerGlassPane();
            }
        }
    }

    private void installBlurredBackdrop() {
        Window owner = getOwner();
        if (!(owner instanceof RootPaneContainer rootContainer)) return;

        JRootPane ownerRoot = rootContainer.getRootPane();
        int width = ownerRoot.getWidth();
        int height = ownerRoot.getHeight();
        if (width < 2 || height < 2) return;

        BufferedImage snapshot = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = snapshot.createGraphics();
        try {
            ownerRoot.printAll(graphics);
        } finally {
            graphics.dispose();
        }
        BufferedImage blurred = blur(snapshot);

        previousGlassPane = ownerRoot.getGlassPane();
        previousGlassVisible = previousGlassPane.isVisible();
        blurredOwnerRoot = ownerRoot;

        JComponent backdrop = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g2.drawImage(blurred, 0, 0, getWidth(), getHeight(), null);
                    // A very light mint veil keeps the foreground dialog visually prominent.
                    g2.setColor(new Color(232, 244, 237, 105));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.setColor(new Color(18, 42, 53, 28));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                } finally {
                    g2.dispose();
                }
            }
        };
        backdrop.setOpaque(false);
        ownerRoot.setGlassPane(backdrop);
        backdrop.setVisible(true);
        ownerRoot.revalidate();
        ownerRoot.repaint();
    }

    private BufferedImage blur(BufferedImage source) {
        final int size = 9;
        final double sigma = 2.1;
        float[] weights = new float[size * size];
        double total = 0.0;
        int radius = size / 2;
        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                double value = Math.exp(-(x * x + y * y) / (2.0 * sigma * sigma));
                int index = (y + radius) * size + (x + radius);
                weights[index] = (float) value;
                total += value;
            }
        }
        for (int i = 0; i < weights.length; i++) weights[i] /= (float) total;

        BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        ConvolveOp operation = new ConvolveOp(new Kernel(size, size, weights),
                ConvolveOp.EDGE_NO_OP, null);
        operation.filter(source, result);
        return result;
    }

    private void restoreOwnerGlassPane() {
        if (blurredOwnerRoot == null || previousGlassPane == null) return;
        blurredOwnerRoot.setGlassPane(previousGlassPane);
        previousGlassPane.setVisible(previousGlassVisible);
        blurredOwnerRoot.revalidate();
        blurredOwnerRoot.repaint();
        blurredOwnerRoot = null;
        previousGlassPane = null;
    }

    private void doLogin() {
        char[] password = loginPassword.getPassword();
        try {
            Pengguna user = authController.login(loginEmail.getText(), password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Email atau password tidak sesuai.",
                        "Login Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            if (onAuthenticated != null) onAuthenticated.accept(user);
        } catch (Exception ex) {
            showError(ex);
        } finally {
            Arrays.fill(password, '\0');
            loginPassword.setText("");
        }
    }

    private void doRegister() {
        char[] password = registerPassword.getPassword();
        try {
            authController.register(registerName.getText(), registerEmail.getText(), password, registerPhone.getText());
            JOptionPane.showMessageDialog(this, "Registrasi berhasil. Silakan masuk menggunakan akun Anda.",
                    "Registrasi Berhasil", JOptionPane.INFORMATION_MESSAGE);
            loginEmail.setText(registerEmail.getText().trim());
            registerPassword.setText("");
            showMode("LOGIN");
        } catch (Exception ex) {
            showError(ex);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void showError(Exception ex) {
        String message = ex.getMessage() == null ? "Terjadi kesalahan yang tidak diketahui." : ex.getMessage();
        JOptionPane.showMessageDialog(this, message, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
