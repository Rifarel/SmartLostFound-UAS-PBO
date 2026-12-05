package id.unsil.lostfound.ui;

import id.unsil.lostfound.model.Pengguna;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Public entry page. Authentication is intentionally handled through modal dialogs. */
public class LandingFrame extends JFrame {
    private final JPanel content = new JPanel();
    private final JScrollPane scroll = new JScrollPane(content);
    private JPanel howItWorksSection;
    private JButton homeButton;
    private JButton howButton;
    private Timer scrollAnimation;

    public LandingFrame() {
        setTitle("Smart Lost & Found");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 850);
        setMinimumSize(new Dimension(1060, 720));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);
        root.add(buildHeader(), BorderLayout.NORTH);

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UiStyle.BG);
        content.add(buildHero());
        content.add(buildHowItWorks());
        content.add(buildFooter());

        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(UiStyle.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
        scroll.getViewport().addChangeListener(e -> updateLandingNavigation());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.BORDER),
                new EmptyBorder(12, 34, 12, 34)));
        header.setPreferredSize(new Dimension(100, 76));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel(UiStyle.imageIcon("/assets/logo-smart-lost-found.png", 46, 46));
        JLabel name = new JLabel("Smart Lost & Found");
        name.setFont(UiStyle.font(17, true));
        name.setForeground(UiStyle.NAVY);
        brand.add(logo);
        brand.add(name);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        links.setOpaque(false);
        homeButton = UiStyle.navButton("Beranda");
        howButton = UiStyle.navButton("Cara Kerja");
        homeButton.addActionListener(e -> scrollToTop());
        howButton.addActionListener(e -> scrollToHowItWorks());
        links.add(homeButton);
        links.add(howButton);
        updateLandingNavigation();

        JPanel auth = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 2));
        auth.setOpaque(false);
        JButton login = UiStyle.outlineButton("Masuk");
        JButton register = UiStyle.primaryButton("Daftar");
        login.addActionListener(e -> openAuth("LOGIN"));
        register.addActionListener(e -> openAuth("REGISTER"));
        auth.add(login);
        auth.add(register);

        header.add(brand, BorderLayout.WEST);
        header.add(links, BorderLayout.CENTER);
        header.add(auth, BorderLayout.EAST);
        return header;
    }

    private JPanel buildHero() {
        JPanel hero = new JPanel(new GridLayout(1, 2, 38, 0));
        hero.setBackground(UiStyle.BG);
        hero.setBorder(new EmptyBorder(52, 54, 48, 54));
        hero.setMaximumSize(new Dimension(1500, 530));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("LAYANAN BARANG HILANG & DITEMUKAN");
        eyebrow.setFont(UiStyle.font(11, true));
        eyebrow.setForeground(UiStyle.TEAL_DARK);
        JLabel title = new JLabel("Temukan Kembali");
        title.setFont(UiStyle.font(34, true));
        title.setForeground(UiStyle.NAVY);
        JLabel title2 = new JLabel("Barang Berharga Anda");
        title2.setFont(UiStyle.font(34, true));
        title2.setForeground(UiStyle.NAVY);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title2.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextArea description = new JTextArea(
                "Satu tempat untuk melaporkan barang yang hilang atau ditemukan di lingkungan universitas. "
                + "Sistem membantu mengidentifikasi kemungkinan kecocokan dan memfasilitasi verifikasi kepemilikan.");
        description.setFont(UiStyle.font(15, false));
        description.setForeground(UiStyle.MUTED);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setBorder(null);
        description.setFocusable(false);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setMaximumSize(new Dimension(550, 92));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton enter = UiStyle.primaryButton("Masuk ke Aplikasi");
        JButton register = UiStyle.outlineButton("Buat Akun");
        enter.addActionListener(e -> openAuth("LOGIN"));
        register.addActionListener(e -> openAuth("REGISTER"));
        buttons.add(enter);
        buttons.add(register);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

        text.add(Box.createVerticalStrut(20));
        text.add(eyebrow);
        text.add(Box.createVerticalStrut(18));
        text.add(title);
        text.add(Box.createVerticalStrut(3));
        text.add(title2);
        text.add(Box.createVerticalStrut(18));
        text.add(description);
        text.add(Box.createVerticalStrut(24));
        text.add(buttons);

        JPanel visual = new JPanel(new GridBagLayout());
        visual.setOpaque(false);
        JLabel illustration = new JLabel(UiStyle.imageIcon("/assets/hero-lost-found.png", 420, 420));
        illustration.setHorizontalAlignment(SwingConstants.CENTER);
        visual.add(illustration);

        hero.add(text);
        hero.add(visual);
        return hero;
    }

    private JPanel buildHowItWorks() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setBackground(UiStyle.BG_SECTION);
        section.setBorder(new EmptyBorder(40, 52, 44, 52));
        section.setMaximumSize(new Dimension(1500, 320));
        howItWorksSection = section;

        JLabel title = new JLabel("Bagaimana Cara Kerjanya?");
        title.setFont(UiStyle.font(24, true));
        title.setForeground(UiStyle.NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Proses pelaporan dan pengembalian barang dilakukan melalui tahapan berikut.");
        subtitle.setFont(UiStyle.font(13, false));
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel steps = new JPanel(new GridLayout(1, 3, 18, 0));
        steps.setOpaque(false);
        steps.setBorder(new EmptyBorder(28, 0, 0, 0));
        steps.add(stepCard("01", "Laporkan Barang", "Masukkan informasi barang yang hilang atau ditemukan secara jelas."));
        steps.add(stepCard("02", "Pencocokan Otomatis", "Sistem membandingkan nama, kategori, ciri-ciri, lokasi, dan waktu kejadian."));
        steps.add(stepCard("03", "Verifikasi Kepemilikan", "Ajukan bukti kepemilikan dan tunggu pemeriksaan dari administrator."));

        section.add(title);
        section.add(Box.createVerticalStrut(8));
        section.add(subtitle);
        section.add(steps);
        return section;
    }

    private JPanel stepCard(String number, String title, String description) {
        JPanel card = UiStyle.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 18, 22, 18));

        JLabel index = new JLabel(number, SwingConstants.CENTER);
        index.setFont(UiStyle.mono(12));
        index.setForeground(UiStyle.TEAL_DARK);
        index.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(UiStyle.font(16, true));
        heading.setForeground(UiStyle.NAVY);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        String safeDescription = description.replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;");
        JLabel body = new JLabel("<html><div style='width:285px;text-align:center;'>"
                + safeDescription + "</div></html>", SwingConstants.CENTER);
        body.setFont(UiStyle.font(12, false));
        body.setForeground(UiStyle.MUTED);
        body.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(index);
        card.add(Box.createVerticalStrut(12));
        card.add(heading);
        card.add(Box.createVerticalStrut(9));
        card.add(body);
        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiStyle.NAVY);
        footer.setBorder(new EmptyBorder(20, 52, 20, 52));
        JLabel name = new JLabel("Smart Lost & Found Management System");
        name.setFont(UiStyle.font(12, true));
        name.setForeground(Color.WHITE);
        JLabel note = new JLabel("Layanan laporan barang hilang dan ditemukan di lingkungan universitas.");
        note.setFont(UiStyle.font(10, false));
        note.setForeground(new Color(0xC8, 0xD5, 0xE3));
        footer.add(name, BorderLayout.WEST);
        footer.add(note, BorderLayout.EAST);
        return footer;
    }

    private void scrollToTop() {
        animateScrollTo(0);
        setLandingNavigation("home");
    }

    private void scrollToHowItWorks() {
        if (howItWorksSection != null) {
            animateScrollTo(Math.max(0, howItWorksSection.getY()));
            setLandingNavigation("how");
        }
    }

    /** Smoothly scrolls the landing page and updates the active navbar indicator. */
    private void animateScrollTo(int targetY) {
        if (scrollAnimation != null && scrollAnimation.isRunning()) {
            scrollAnimation.stop();
        }
        JViewport viewport = scroll.getViewport();
        int startY = viewport.getViewPosition().y;
        int maxY = Math.max(0, content.getHeight() - viewport.getHeight());
        int endY = Math.min(targetY, maxY);
        if (startY == endY) return;

        final int[] frame = {0};
        final int frames = 18;
        scrollAnimation = new Timer(12, event -> {
            frame[0]++;
            double progress = Math.min(1.0, frame[0] / (double) frames);
            double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
            int y = startY + (int) Math.round((endY - startY) * eased);
            viewport.setViewPosition(new Point(0, y));
            if (frame[0] >= frames) {
                ((Timer) event.getSource()).stop();
                viewport.setViewPosition(new Point(0, endY));
            }
        });
        scrollAnimation.start();
    }

    private void updateLandingNavigation() {
        if (homeButton == null || howButton == null) return;
        JViewport viewport = scroll.getViewport();
        int scrollY = viewport.getViewPosition().y;
        int howY = howItWorksSection == null ? Integer.MAX_VALUE : howItWorksSection.getY();
        // Consider the section active once it reaches the visual center of the viewport.
        int focusY = scrollY + (int) (viewport.getExtentSize().height * 0.55);
        setLandingNavigation(focusY >= howY ? "how" : "home");
    }

    private void setLandingNavigation(String active) {
        styleLandingButton(homeButton, "home".equals(active));
        styleLandingButton(howButton, "how".equals(active));
    }

    private void styleLandingButton(JButton button, boolean active) {
        if (button == null) return;
        button.setForeground(active ? UiStyle.TEAL_DARK : UiStyle.MUTED);
        button.setBorder(active
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, UiStyle.TEAL),
                        new EmptyBorder(11, 9, 10, 9))
                : new EmptyBorder(13, 9, 10, 9));
    }

    private void openAuth(String initialMode) {
        AuthDialog dialog = new AuthDialog(this, user -> {
            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);
            dispose();
        });
        dialog.showMode(initialMode);
        dialog.setVisible(true);
    }
}
