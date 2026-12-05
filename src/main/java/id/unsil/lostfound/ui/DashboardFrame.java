package id.unsil.lostfound.ui;

import id.unsil.lostfound.controller.AuthController;
import id.unsil.lostfound.controller.ClaimController;
import id.unsil.lostfound.controller.ReportController;
import id.unsil.lostfound.model.LaporanBarang;
import id.unsil.lostfound.model.Notifikasi;
import id.unsil.lostfound.model.PengajuanKlaim;
import id.unsil.lostfound.model.Pengguna;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Main role-aware workspace. All data and actions remain connected to the existing controllers. */
public class DashboardFrame extends JFrame {
    private final Pengguna currentUser;
    private final ReportController reportController = new ReportController();
    private final ClaimController claimController = new ClaimController();
    private final AuthController authController = new AuthController();
    private final JPanel pageHost = new JPanel(new BorderLayout());
    private final JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
    private final List<JButton> navButtons = new ArrayList<>();
    private final List<String> navKeys = new ArrayList<>();
    private final JLabel notificationCount = new JLabel("0 belum dibaca");
    private String activePage = "home";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
    private static final DateTimeFormatter INPUT_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public DashboardFrame(Pengguna user) {
        if (user == null) throw new IllegalArgumentException("Pengguna yang login tidak boleh kosong.");
        currentUser = user;
        setTitle("Smart Lost & Found Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1420, 900);
        setMinimumSize(new Dimension(1120, 740));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);
        root.add(buildTopNavigation(), BorderLayout.NORTH);
        pageHost.setBackground(UiStyle.BG);
        pageHost.setBorder(new EmptyBorder(28, 42, 32, 42));
        root.add(pageHost, BorderLayout.CENTER);
        setContentPane(root);
        navigate("home");
    }

    private JPanel buildTopNavigation() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.BORDER),
                new EmptyBorder(10, 26, 9, 24)));
        header.setPreferredSize(new Dimension(100, 74));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel(UiStyle.imageIcon("/assets/logo-smart-lost-found.png", 44, 44));
        JLabel name = new JLabel("Smart Lost & Found");
        name.setFont(UiStyle.font(15, true));
        name.setForeground(UiStyle.NAVY);
        brand.add(logo);
        brand.add(name);

        navPanel.setOpaque(false);
        navPanel.removeAll();
        navButtons.clear();
        navKeys.clear();
        addNav("home", "Dashboard");
        if (currentUser.isAdmin()) {
            addNav("reports", "Kelola Laporan");
            addNav("users", "Kelola Pengguna");
            addNav("claims", "Verifikasi Klaim");
        } else {
            addNav("search", "Cari Barang");
            addNav("create", "Buat Laporan");
            addNav("mine", "Riwayat Saya");
            addNav("claims", "Klaim Saya");
        }
        addNav("notifications", "Notifikasi");

        JPanel account = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 2));
        account.setOpaque(false);
        notificationCount.setFont(UiStyle.font(11, true));
        notificationCount.setForeground(UiStyle.TEAL_DARK);
        JButton logout = UiStyle.outlineButton("Keluar");
        logout.addActionListener(e -> logout());
        account.add(notificationCount);
        account.add(logout);

        header.add(brand, BorderLayout.WEST);
        header.add(navPanel, BorderLayout.CENTER);
        header.add(account, BorderLayout.EAST);
        return header;
    }

    private void addNav(String key, String text) {
        JButton button = UiStyle.navButton(text);
        button.putClientProperty("pageKey", key);
        button.addActionListener(e -> navigate(key));
        navButtons.add(button);
        navKeys.add(key);
        navPanel.add(button);
    }

    private void updateNavigation() {
        for (int i = 0; i < navButtons.size(); i++) {
            JButton button = navButtons.get(i);
            boolean active = navKeys.get(i).equals(activePage);
            button.setForeground(active ? UiStyle.TEAL_DARK : UiStyle.MUTED);
            button.setBorder(active
                    ? BorderFactory.createMatteBorder(0, 0, 3, 0, UiStyle.TEAL)
                    : new EmptyBorder(13, 9, 10, 9));
        }
        navPanel.revalidate();
        navPanel.repaint();
    }

    private void navigate(String key) {
        activePage = key;
        updateNavigation();
        pageHost.removeAll();
        try {
            JPanel page = switch (key) {
                case "search" -> buildReportPage(false, false);
                case "create" -> buildCreateReportPage();
                case "mine" -> buildReportPage(true, false);
                case "reports" -> buildReportPage(false, true);
                case "notifications" -> buildNotificationsPage();
                case "claims" -> buildClaimsPage();
                case "users" -> buildUsersPage();
                default -> buildOverviewPage();
            };
            pageHost.add(page, BorderLayout.CENTER);
            refreshNotificationCount();
        } catch (Exception ex) {
            showError(ex);
            pageHost.add(UiStyle.emptyState("Halaman tidak dapat dimuat", safeMessage(ex)), BorderLayout.CENTER);
        }
        pageHost.revalidate();
        pageHost.repaint();
    }

    private JPanel pagePanel() {
        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        return page;
    }

    private JPanel buildOverviewPage() throws Exception {
        JPanel page = pagePanel();
        String heading = currentUser.isAdmin() ? "Dashboard Administrator" : "Selamat Datang, " + currentUser.getNama();
        String subheading = currentUser.isAdmin()
                ? "Ringkasan data laporan barang hilang, penemuan, dan aktivitas pengelolaan."
                : "Ringkasan laporan kehilangan, penemuan barang, dan aktivitas akun Anda.";
        page.add(UiStyle.pageHeader(heading, subheading));
        page.add(Box.createVerticalStrut(24));

        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("TOTAL LAPORAN", String.valueOf(reportController.countAll()), "Seluruh laporan tercatat", UiStyle.NAVY));
        metrics.add(metricCard("BARANG HILANG", String.valueOf(reportController.countLost()), "Laporan kehilangan", UiStyle.DANGER));
        metrics.add(metricCard("BARANG DITEMUKAN", String.valueOf(reportController.countFound()), "Laporan penemuan", UiStyle.TEAL));
        metrics.add(metricCard("LAPORAN AKTIF", String.valueOf(reportController.countActive()), "Status AKTIF", UiStyle.SUCCESS));
        page.add(metrics);
        page.add(Box.createVerticalStrut(22));

        JPanel overview = UiStyle.card();
        overview.setLayout(new BorderLayout(0, 16));
        JLabel sectionTitle = new JLabel(currentUser.isAdmin() ? "Pusat Pengelolaan" : "Mulai dari Sini");
        sectionTitle.setFont(UiStyle.font(18, true));
        sectionTitle.setForeground(UiStyle.NAVY);
        sectionTitle.setHorizontalAlignment(SwingConstants.CENTER);
        JTextPane description = new JTextPane();
        description.setText(currentUser.isAdmin()
                ? "Pantau seluruh laporan yang masuk, perbarui status penanganan, dan periksa klaim kepemilikan. Pastikan keputusan pengembalian barang didasarkan pada hasil verifikasi."
                : "Laporkan barang yang hilang atau ditemukan dengan informasi yang jelas. Sistem membandingkan nama, kategori, ciri-ciri, lokasi, dan waktu kejadian untuk menemukan kemungkinan kecocokan. Hasil pencocokan bukan bukti kepemilikan; klaim tetap harus diverifikasi admin.");
        description.setFont(UiStyle.font(13, false));
        description.setForeground(UiStyle.MUTED);
        description.setEditable(false);
        description.setOpaque(false);
        description.setBorder(null);
        javax.swing.text.SimpleAttributeSet paragraph = new javax.swing.text.SimpleAttributeSet();
        javax.swing.text.StyleConstants.setAlignment(paragraph, javax.swing.text.StyleConstants.ALIGN_CENTER);
        description.getStyledDocument().setParagraphAttributes(0,
                description.getDocument().getLength(), paragraph, false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 9, 0));
        actions.setOpaque(false);
        if (currentUser.isAdmin()) {
            JButton reports = UiStyle.primaryButton("Kelola Laporan");
            reports.addActionListener(e -> navigate("reports"));
            JButton claims = UiStyle.outlineButton("Verifikasi Klaim");
            claims.addActionListener(e -> navigate("claims"));
            actions.add(reports);
            actions.add(claims);
        } else {
            JButton create = UiStyle.primaryButton("Buat Laporan");
            create.addActionListener(e -> navigate("create"));
            JButton search = UiStyle.outlineButton("Cari Barang");
            search.addActionListener(e -> navigate("search"));
            actions.add(create);
            actions.add(search);
        }
        overview.add(sectionTitle, BorderLayout.NORTH);
        overview.add(description, BorderLayout.CENTER);
        overview.add(actions, BorderLayout.SOUTH);
        page.add(overview);
        return page;
    }

    private JPanel metricCard(String title, String value, String caption, Color accent) {
        JPanel card = UiStyle.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiStyle.font(10, true));
        titleLabel.setForeground(UiStyle.MUTED);
        JLabel marker = new JLabel("●");
        marker.setFont(UiStyle.font(11, true));
        marker.setForeground(accent);
        top.add(titleLabel, BorderLayout.WEST);
        top.add(marker, BorderLayout.EAST);
        JLabel number = new JLabel(value);
        number.setFont(UiStyle.font(29, true));
        number.setForeground(UiStyle.NAVY);
        JLabel description = new JLabel(caption);
        description.setFont(UiStyle.font(11, false));
        description.setForeground(UiStyle.MUTED);
        card.add(top);
        card.add(Box.createVerticalStrut(13));
        card.add(number);
        card.add(Box.createVerticalStrut(4));
        card.add(description);
        return card;
    }

    private JPanel buildCreateReportPage() {
        JPanel page = pagePanel();
        page.add(UiStyle.pageHeader("Buat Laporan Barang", "Lengkapi informasi barang agar sistem dapat melakukan pencocokan dengan lebih akurat."));
        page.add(Box.createVerticalStrut(22));

        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout(0, 18));
        JLabel sectionTitle = new JLabel("Informasi Laporan");
        sectionTitle.setFont(UiStyle.font(17, true));
        sectionTitle.setForeground(UiStyle.NAVY);

        JComboBox<String> type = new JComboBox<>(new String[]{"KEHILANGAN", "PENEMUAN"});
        JComboBox<String> category = new JComboBox<>(new String[]{"Elektronik", "Dokumen", "Tas", "Aksesoris", "Pakaian", "Kunci", "Lainnya"});
        JTextField name = UiStyle.textField(25);
        JTextField characteristics = UiStyle.textField(25);
        JTextField location = UiStyle.textField(25);
        JTextField eventTime = UiStyle.textField(25);
        eventTime.setToolTipText("Format: yyyy-MM-dd HH:mm");
        JTextArea description = new JTextArea(4, 25);
        description.setFont(UiStyle.font(13, false));
        description.setForeground(UiStyle.TEXT);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(new EmptyBorder(9, 10, 9, 10));
        JTextField photoPath = UiStyle.textField(22);
        photoPath.setEditable(false);
        JButton browse = UiStyle.outlineButton("Pilih Foto");
        JPanel photoField = new JPanel(new BorderLayout(8, 0));
        photoField.setOpaque(false);
        photoField.add(photoPath, BorderLayout.CENTER);
        photoField.add(browse, BorderLayout.EAST);
        browse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pilih Foto Barang");
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                photoPath.setText(file.getAbsolutePath());
            }
        });

        JPanel fields = new JPanel(new GridLayout(0, 2, 18, 15));
        fields.setOpaque(false);
        fields.add(fieldGroup("Jenis Laporan", type));
        fields.add(fieldGroup("Kategori Barang", category));
        fields.add(fieldGroup("Nama Barang", name));
        fields.add(fieldGroup("Ciri-Ciri Barang", characteristics));
        fields.add(fieldGroup("Lokasi Kejadian", location));
        fields.add(fieldGroup("Waktu Kejadian", eventTime));
        fields.add(fieldGroup("Deskripsi Tambahan", new JScrollPane(description)));
        fields.add(fieldGroup("Foto (Opsional)", photoField));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton clear = UiStyle.outlineButton("Kosongkan Form");
        JButton save = UiStyle.primaryButton("Simpan Laporan");
        clear.addActionListener(e -> {
            type.setSelectedIndex(0);
            category.setSelectedIndex(0);
            name.setText(""); characteristics.setText(""); location.setText("");
            eventTime.setText(""); description.setText(""); photoPath.setText("");
        });
        save.addActionListener(e -> saveReport(type, category, name, characteristics, location, eventTime, description, photoPath));
        footer.add(clear);
        footer.add(save);

        card.add(sectionTitle, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        page.add(card);
        return page;
    }

    private JPanel fieldGroup(String title, JComponent component) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        JLabel label = UiStyle.label(title);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component instanceof JScrollPane ? 112 : 42));
        group.add(label);
        group.add(Box.createVerticalStrut(7));
        group.add(component);
        return group;
    }

    private void saveReport(JComboBox<String> type, JComboBox<String> category, JTextField name,
            JTextField characteristics, JTextField location, JTextField eventTime,
            JTextArea description, JTextField photoPath) {
        try {
            LocalDateTime time = LocalDateTime.parse(eventTime.getText().trim(), INPUT_DATE_FORMAT);
            int id = reportController.createReport(currentUser, (String) type.getSelectedItem(),
                    name.getText(), (String) category.getSelectedItem(), characteristics.getText(),
                    location.getText(), time, description.getText(), photoPath.getText());
            JOptionPane.showMessageDialog(this,
                    "Laporan berhasil disimpan. Sistem telah menjalankan pencocokan otomatis.",
                    "Laporan Berhasil Disimpan", JOptionPane.INFORMATION_MESSAGE);
            navigate("mine");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private JPanel buildReportPage(boolean mine, boolean adminManage) throws Exception {
        JPanel page = pagePanel();
        String title = mine ? "Riwayat Laporan Saya" : adminManage ? "Kelola Seluruh Laporan" : "Cari Barang";
        String subtitle = mine
                ? "Daftar laporan kehilangan dan penemuan yang pernah Anda kirimkan."
                : adminManage
                    ? "Tinjau detail laporan kehilangan maupun penemuan dan perbarui status penanganannya."
                    : "Temukan laporan barang berdasarkan nama, kategori, ciri-ciri, atau lokasi.";
        page.add(UiStyle.pageHeader(title, subtitle));
        page.add(Box.createVerticalStrut(22));

        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout(0, 14));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JTextField keyword = UiStyle.textField(25);
        keyword.setPreferredSize(new Dimension(270, 40));
        keyword.setToolTipText("Cari nama, kategori, ciri-ciri, atau lokasi");
        JComboBox<String> type = new JComboBox<>(new String[]{"SEMUA", "KEHILANGAN", "PENEMUAN"});
        type.setFont(UiStyle.font(12, false));
        type.setPreferredSize(new Dimension(155, 40));
        JButton find = UiStyle.primaryButton("Cari");
        JButton reset = UiStyle.outlineButton("Reset");
        JButton refresh = UiStyle.outlineButton("Muat Ulang");
        if (!mine) {
            filters.add(keyword);
            filters.add(type);
            filters.add(find);
            filters.add(reset);
        }
        filters.add(refresh);

        String[] columns = {"ID", "JENIS", "NAMA BARANG", "KATEGORI", "CIRI-CIRI", "LOKASI", "WAKTU KEJADIAN", "STATUS", "PELAPOR"};
        DefaultTableModel model = readOnlyModel(columns);
        JTable table = new JTable(model);
        UiStyle.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {58, 112, 165, 130, 220, 165, 160, 125, 155};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        applyStatusRenderer(table, 1, 7);
        JScrollPane tableScroll = UiStyle.scrollPane(table);
        JLabel empty = UiStyle.emptyState("Belum ada laporan", "Laporan yang tersedia akan ditampilkan di tabel ini.");
        JPanel tableArea = new JPanel(new BorderLayout(0, 8));
        tableArea.setOpaque(false);
        tableArea.add(tableScroll, BorderLayout.CENTER);
        tableArea.add(empty, BorderLayout.SOUTH);

        JLabel count = new JLabel("0 laporan");
        count.setFont(UiStyle.font(11, false));
        count.setForeground(UiStyle.MUTED);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton detail = UiStyle.outlineButton("Lihat Detail");
        JButton claim = UiStyle.primaryButton("Ajukan Klaim");
        JButton changeStatus = UiStyle.outlineButton("Ubah Status");
        actions.add(detail);
        if (!mine && !adminManage) actions.add(claim);
        if (adminManage) actions.add(changeStatus);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(count, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);

        card.add(filters, BorderLayout.NORTH);
        card.add(tableArea, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        page.add(card);

        List<LaporanBarang> rows = new ArrayList<>();
        Runnable load = () -> {
            try {
                rows.clear();
                if (mine) rows.addAll(reportController.myReports(currentUser.getIdPengguna()));
                else rows.addAll(reportController.search(keyword.getText(), (String) type.getSelectedItem()));
                model.setRowCount(0);
                for (LaporanBarang report : rows) {
                    model.addRow(new Object[]{report.getIdLaporan(), report.getJenisLaporan(), report.getNamaBarang(),
                        report.getKategori(), report.getCiriCiri(), report.getLokasi(),
                        report.getWaktuKejadian().format(DATE_FORMAT), report.getStatus(), report.getNamaPelapor()});
                }
                count.setText(rows.size() + " laporan ditampilkan");
                empty.setVisible(rows.isEmpty());
            } catch (Exception ex) {
                showError(ex);
            }
        };
        load.run();
        find.addActionListener(e -> load.run());
        refresh.addActionListener(e -> load.run());
        reset.addActionListener(e -> { keyword.setText(""); type.setSelectedIndex(0); load.run(); });
        detail.addActionListener(e -> {
            LaporanBarang selected = selectedRow(table, rows);
            if (selected != null) showReportDetail(selected);
        });
        claim.addActionListener(e -> {
            LaporanBarang selected = selectedRow(table, rows);
            if (selected == null) return;
            String evidence = askLongText("Ajukan Klaim", "Jelaskan bukti kepemilikan barang.", "Bukti Kepemilikan");
            if (evidence == null) return;
            try {
                claimController.submitClaim(currentUser, selected.getIdLaporan(), evidence);
                JOptionPane.showMessageDialog(this, "Pengajuan klaim berhasil dikirim kepada admin.",
                        "Klaim Dikirim", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { showError(ex); }
        });
        changeStatus.addActionListener(e -> {
            LaporanBarang selected = selectedRow(table, rows);
            if (selected != null) changeReportStatus(selected, load);
        });
        return page;
    }

    private void showReportDetail(LaporanBarang report) {
        String text = "ID Laporan: #" + report.getIdLaporan()
                + "\nJenis: " + report.getJenisLaporan()
                + "\nNama Barang: " + report.getNamaBarang()
                + "\nKategori: " + report.getKategori()
                + "\nCiri-Ciri: " + report.getCiriCiri()
                + "\nLokasi: " + report.getLokasi()
                + "\nWaktu Kejadian: " + report.getWaktuKejadian().format(DATE_FORMAT)
                + "\nStatus: " + report.getStatus()
                + "\nPelapor: " + report.getNamaPelapor()
                + "\n\nDeskripsi:\n" + safe(report.getDeskripsi())
                + "\n\nFoto: " + (report.getFoto() == null || report.getFoto().isBlank() ? "Tidak dilampirkan" : report.getFoto());
        showTextDialog("Detail Laporan Barang", text, 640, 560);
    }

    private void changeReportStatus(LaporanBarang report, Runnable reload) {
        JDialog dialog = createDialog("Ubah Status Laporan", 430, 270);
        JPanel content = dialogContent("Perbarui status penanganan laporan #" + report.getIdLaporan());
        JComboBox<String> status = new JComboBox<>(new String[]{"AKTIF", "DALAM_PROSES", "SELESAI", "DIBATALKAN"});
        status.setSelectedItem(report.getStatus());
        status.setFont(UiStyle.font(13, false));
        content.add(fieldGroup("Pilih Status Baru", status));
        JPanel buttons = dialogButtons(dialog);
        JButton save = UiStyle.primaryButton("Simpan Status");
        save.addActionListener(e -> {
            try {
                reportController.updateStatus(report.getIdLaporan(), (String) status.getSelectedItem());
                dialog.dispose();
                reload.run();
            } catch (Exception ex) { showError(ex); }
        });
        buttons.add(save);
        content.add(Box.createVerticalStrut(16));
        content.add(buttons);
        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private JPanel buildNotificationsPage() throws Exception {
        JPanel page = pagePanel();
        page.add(UiStyle.pageHeader("Notifikasi Kecocokan", "Pemberitahuan otomatis saat ditemukan kecocokan laporan atau pembaruan klaim."));
        page.add(Box.createVerticalStrut(22));
        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout(0, 14));
        DefaultTableModel model = readOnlyModel(new String[]{"ID", "WAKTU", "PESAN", "STATUS"});
        JTable table = new JTable(model);
        UiStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(165);
        table.getColumnModel().getColumn(2).setPreferredWidth(720);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        applyStatusRenderer(table, 3);
        JLabel empty = UiStyle.emptyState("Belum ada notifikasi", "Notifikasi kecocokan dan pembaruan klaim akan tampil di sini.");
        JPanel tableArea = new JPanel(new BorderLayout());
        tableArea.setOpaque(false);
        tableArea.add(UiStyle.scrollPane(table), BorderLayout.CENTER);
        tableArea.add(empty, BorderLayout.SOUTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton markRead = UiStyle.primaryButton("Tandai Sudah Dibaca");
        JButton refresh = UiStyle.outlineButton("Muat Ulang");
        actions.add(markRead); actions.add(refresh);
        card.add(tableArea, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        page.add(card);

        List<Notifikasi> rows = new ArrayList<>();
        Runnable load = () -> {
            try {
                rows.clear(); rows.addAll(claimController.notifications(currentUser));
                model.setRowCount(0);
                for (Notifikasi n : rows) model.addRow(new Object[]{n.getIdNotifikasi(), n.getTanggalNotifikasi().format(DATE_FORMAT), n.getIsiNotifikasi(), n.getStatus()});
                empty.setVisible(rows.isEmpty());
            } catch (Exception ex) { showError(ex); }
        };
        load.run();
        refresh.addActionListener(e -> { load.run(); refreshNotificationCount(); });
        markRead.addActionListener(e -> {
            int index = selectedModelIndex(table);
            if (index < 0 || index >= rows.size()) { inform("Pilih notifikasi terlebih dahulu."); return; }
            Notifikasi row = rows.get(index);
            try {
                claimController.markRead(currentUser, row.getIdNotifikasi());
                load.run(); refreshNotificationCount();
            } catch (Exception ex) { showError(ex); }
        });
        return page;
    }

    private JPanel buildClaimsPage() throws Exception {
        boolean admin = currentUser.isAdmin();
        JPanel page = pagePanel();
        page.add(UiStyle.pageHeader(admin ? "Verifikasi Klaim Kepemilikan" : "Klaim Saya",
                admin ? "Periksa bukti kepemilikan dan tentukan keputusan verifikasi." : "Pantau status pengajuan klaim dan lengkapi bukti jika diminta."));
        page.add(Box.createVerticalStrut(22));

        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout(0, 14));
        DefaultTableModel model = readOnlyModel(new String[]{"ID", "BARANG", "PENGAJU", "TANGGAL", "STATUS", "BUKTI KEPEMILIKAN"});
        JTable table = new JTable(model);
        UiStyle.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {62, 180, 165, 160, 145, 470};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        applyStatusRenderer(table, 4);
        JLabel empty = UiStyle.emptyState(admin ? "Belum ada klaim untuk diverifikasi" : "Belum ada pengajuan klaim",
                "Data pengajuan klaim akan ditampilkan di tabel ini.");
        JPanel tableArea = new JPanel(new BorderLayout());
        tableArea.setOpaque(false);
        tableArea.add(UiStyle.scrollPane(table), BorderLayout.CENTER);
        tableArea.add(empty, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton detail = UiStyle.outlineButton("Lihat Detail Bukti");
        JButton approve = UiStyle.primaryButton("Setujui");
        JButton reject = UiStyle.button("Tolak", UiStyle.DANGER);
        JButton more = UiStyle.button("Minta Bukti Tambahan", UiStyle.WARNING);
        JButton supplement = UiStyle.primaryButton("Lengkapi Bukti");
        JButton refresh = UiStyle.outlineButton("Muat Ulang");
        actions.add(detail);
        if (admin) { actions.add(approve); actions.add(reject); actions.add(more); }
        else actions.add(supplement);
        actions.add(refresh);
        card.add(tableArea, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        page.add(card);

        List<PengajuanKlaim> rows = new ArrayList<>();
        Runnable load = () -> {
            try {
                rows.clear(); rows.addAll(claimController.claimsFor(currentUser));
                model.setRowCount(0);
                for (PengajuanKlaim c : rows) model.addRow(new Object[]{c.getIdKlaim(), c.getNamaBarang(), c.getNamaPengaju(),
                        c.getTanggalPengajuan().format(DATE_FORMAT), c.getStatus(), c.getBuktiKepemilikan()});
                empty.setVisible(rows.isEmpty());
            } catch (Exception ex) { showError(ex); }
        };
        load.run();
        refresh.addActionListener(e -> load.run());
        detail.addActionListener(e -> {
            PengajuanKlaim claim = selectedClaim(table, rows);
            if (claim != null) showTextDialog("Detail Bukti Klaim", claim.getBuktiKepemilikan(), 620, 420);
        });
        if (admin) {
            approve.addActionListener(e -> processClaim(table, rows, "DISETUJUI", load));
            reject.addActionListener(e -> processClaim(table, rows, "DITOLAK", load));
            more.addActionListener(e -> processClaim(table, rows, "BUTUH_BUKTI", load));
        } else {
            supplement.addActionListener(e -> {
                PengajuanKlaim claim = selectedClaim(table, rows);
                if (claim == null) return;
                if (!"BUTUH_BUKTI".equals(claim.getStatus())) { inform("Klaim ini tidak berstatus BUTUH_BUKTI."); return; }
                String evidence = askLongText("Lengkapi Bukti Kepemilikan", "Masukkan bukti kepemilikan tambahan.", "Bukti Tambahan");
                if (evidence == null) return;
                try {
                    claimController.supplementEvidence(currentUser, claim.getIdKlaim(), evidence);
                    inform("Bukti tambahan berhasil dikirim kembali untuk diperiksa admin.");
                    load.run();
                } catch (Exception ex) { showError(ex); }
            });
        }
        return page;
    }

    private void processClaim(JTable table, List<PengajuanKlaim> rows, String result, Runnable reload) {
        PengajuanKlaim claim = selectedClaim(table, rows);
        if (claim == null) return;
        String heading = switch (result) {
            case "DISETUJUI" -> "Catatan persetujuan klaim";
            case "DITOLAK" -> "Alasan penolakan klaim";
            default -> "Bukti tambahan yang perlu diminta";
        };
        String notes = askLongText("Verifikasi Klaim", heading, "Catatan Verifikasi");
        if (notes == null) return;
        try {
            claimController.processClaim(currentUser, claim.getIdKlaim(), result, notes);
            inform("Hasil verifikasi berhasil disimpan.");
            reload.run();
        } catch (Exception ex) { showError(ex); }
    }

    private JPanel buildUsersPage() throws Exception {
        JPanel page = pagePanel();
        page.add(UiStyle.pageHeader("Kelola Pengguna", "Daftar akun pengguna terdaftar di sistem. Halaman ini bersifat baca-saja."));
        page.add(Box.createVerticalStrut(22));
        JPanel card = UiStyle.card();
        card.setLayout(new BorderLayout(0, 14));
        DefaultTableModel model = readOnlyModel(new String[]{"ID", "NAMA", "EMAIL", "NOMOR TELEPON", "ROLE"});
        JTable table = new JTable(model);
        UiStyle.styleTable(table);
        int[] widths = {65, 220, 280, 180, 120};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JPanel tableArea = new JPanel(new BorderLayout());
        tableArea.setOpaque(false);
        JLabel empty = UiStyle.emptyState("Belum ada data pengguna", "Akun yang terdaftar akan ditampilkan di tabel ini.");
        tableArea.add(UiStyle.scrollPane(table), BorderLayout.CENTER);
        tableArea.add(empty, BorderLayout.SOUTH);
        JButton refresh = UiStyle.outlineButton("Muat Ulang");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(refresh);
        card.add(tableArea, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        page.add(card);
        Runnable load = () -> {
            try {
                List<Pengguna> users = authController.allUsers();
                model.setRowCount(0);
                for (Pengguna user : users) model.addRow(new Object[]{user.getIdPengguna(), user.getNama(), user.getEmail(), user.getNoTelepon(), user.getRole()});
                empty.setVisible(users.isEmpty());
            } catch (Exception ex) { showError(ex); }
        };
        load.run();
        refresh.addActionListener(e -> load.run());
        return page;
    }

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void applyStatusRenderer(JTable table, int... columns) {
        for (int column : columns) {
            table.getColumnModel().getColumn(column).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                        boolean focus, int row, int col) {
                    JLabel label = (JLabel) super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(UiStyle.font(11, true));
                    if (!selected && value != null) {
                        String text = value.toString().toUpperCase();
                        Color bg = UiStyle.SURFACE_SUBTLE;
                        Color fg = UiStyle.NEUTRAL;
                        if (text.equals("AKTIF") || text.equals("DISETUJUI") || text.equals("DIBACA")) {
                            bg = new Color(0xE6, 0xF5, 0xEF); fg = UiStyle.SUCCESS;
                        } else if (text.equals("DALAM_PROSES") || text.equals("BUTUH_BUKTI") || text.equals("BELUM_DIBACA")) {
                            bg = new Color(0xFE, 0xF5, 0xE6); fg = new Color(0x9A, 0x65, 0x12);
                        } else if (text.equals("DIBATALKAN") || text.equals("DITOLAK") || text.equals("KEHILANGAN")) {
                            bg = new Color(0xFD, 0xEC, 0xEC); fg = UiStyle.DANGER;
                        } else if (text.equals("PENEMUAN")) {
                            bg = UiStyle.TEAL_SOFT; fg = UiStyle.TEAL_DARK;
                        }
                        label.setBackground(bg);
                        label.setForeground(fg);
                    }
                    return label;
                }
            });
        }
    }

    private LaporanBarang selectedRow(JTable table, List<LaporanBarang> rows) {
        int index = selectedModelIndex(table);
        if (index < 0 || index >= rows.size()) {
            inform("Pilih laporan terlebih dahulu.");
            return null;
        }
        return rows.get(index);
    }

    private PengajuanKlaim selectedClaim(JTable table, List<PengajuanKlaim> rows) {
        int index = selectedModelIndex(table);
        if (index < 0 || index >= rows.size()) {
            inform("Pilih pengajuan klaim terlebih dahulu.");
            return null;
        }
        return rows.get(index);
    }

    private int selectedModelIndex(JTable table) {
        int selected = table.getSelectedRow();
        return selected < 0 ? -1 : table.convertRowIndexToModel(selected);
    }

    private String askLongText(String title, String subtitle, String fieldTitle) {
        JDialog dialog = createDialog(title, 560, 390);
        JPanel content = dialogContent(subtitle);
        JTextArea input = new JTextArea(6, 38);
        input.setFont(UiStyle.font(13, false));
        input.setLineWrap(true);
        input.setWrapStyleWord(true);
        input.setBorder(new EmptyBorder(9, 10, 9, 10));
        content.add(fieldGroup(fieldTitle, new JScrollPane(input)));
        JPanel buttons = dialogButtons(dialog);
        AtomicReference<String> result = new AtomicReference<>(null);
        JButton save = UiStyle.primaryButton("Kirim");
        save.addActionListener(e -> {
            String text = input.getText().trim();
            if (text.isBlank()) { inform("Bagian ini wajib diisi."); return; }
            result.set(text);
            dialog.dispose();
        });
        buttons.add(save);
        content.add(Box.createVerticalStrut(15));
        content.add(buttons);
        dialog.setContentPane(content);
        dialog.setVisible(true);
        return result.get();
    }

    private void showTextDialog(String title, String text, int width, int height) {
        JDialog dialog = createDialog(title, width, height);
        JPanel content = dialogContent(title);
        JTextArea area = new JTextArea(text == null ? "" : text);
        area.setEditable(false);
        area.setFont(UiStyle.font(13, false));
        area.setForeground(UiStyle.TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.add(new JScrollPane(area));
        JPanel buttons = dialogButtons(dialog);
        JButton close = UiStyle.primaryButton("Tutup");
        close.addActionListener(e -> dialog.dispose());
        buttons.add(close);
        content.add(Box.createVerticalStrut(14));
        content.add(buttons);
        dialog.setContentPane(content);
        dialog.setVisible(true);
    }

    private JDialog createDialog(String title, int width, int height) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(width, height);
        dialog.setMinimumSize(new Dimension(width, height));
        dialog.setLocationRelativeTo(this);
        return dialog;
    }

    private JPanel dialogContent(String subtitle) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));
        JLabel heading = new JLabel(subtitle);
        heading.setFont(UiStyle.font(14, true));
        heading.setForeground(UiStyle.NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(heading);
        panel.add(Box.createVerticalStrut(18));
        return panel;
    }

    private JPanel dialogButtons(JDialog dialog) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panel.setOpaque(false);
        JButton cancel = UiStyle.outlineButton("Batal");
        cancel.addActionListener(e -> dialog.dispose());
        panel.add(cancel);
        return panel;
    }

    private void refreshNotificationCount() {
        try {
            int count = claimController.unreadCount(currentUser);
            notificationCount.setText(count + " belum dibaca");
            for (int i = 0; i < navButtons.size(); i++) {
                if ("notifications".equals(navKeys.get(i))) {
                    navButtons.get(i).setText(count > 0 ? "Notifikasi (" + count + ")" : "Notifikasi");
                }
            }
        } catch (Exception ex) {
            notificationCount.setText("Notifikasi");
        }
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Keluar dari akun saat ini?", "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            currentUser.logout();
            new LandingFrame().setVisible(true);
            dispose();
        }
    }

    private void inform(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, safeMessage(ex), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private String safeMessage(Exception ex) {
        return ex.getMessage() == null ? "Terjadi kesalahan yang tidak diketahui." : ex.getMessage();
    }

    private String safe(String text) {
        return text == null || text.isBlank() ? "Tidak ada deskripsi tambahan." : text;
    }
}
