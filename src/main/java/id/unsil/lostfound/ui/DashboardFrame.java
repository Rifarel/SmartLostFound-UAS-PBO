package id.unsil.lostfound.ui;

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
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends JFrame {
    private final Pengguna currentUser;
    private final ReportController reportController=new ReportController();
    private final ClaimController claimController=new ClaimController();
    private final JPanel pageHost=new JPanel(new BorderLayout());
    private final JLabel pageTitle=new JLabel("Ringkasan");
    private final JLabel notificationCount=new JLabel("0 notifikasi baru");
    private final List<JButton> navButtons=new ArrayList<>();
    private static final DateTimeFormatter DATE_FORMAT=DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public DashboardFrame(Pengguna user){
        currentUser=user;setTitle("Smart Lost & Found Management System");setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320,820);setMinimumSize(new Dimension(1120,700));setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout());root.setBackground(UiStyle.BG);root.add(buildSidebar(),BorderLayout.WEST);root.add(buildWorkspace(),BorderLayout.CENTER);setContentPane(root);
        navigate("home","Ringkasan",0);
    }

    private JPanel buildSidebar(){
        JPanel side=new JPanel();side.setBackground(UiStyle.NAVY);side.setPreferredSize(new Dimension(238,0));side.setBorder(new EmptyBorder(24,14,18,14));side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));
        JPanel brand=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));brand.setBackground(UiStyle.NAVY);brand.setMaximumSize(new Dimension(220,52));
        JLabel logo=new JLabel("LF");logo.setOpaque(true);logo.setBackground(UiStyle.TEAL);logo.setForeground(Color.WHITE);logo.setFont(UiStyle.font(18,true));logo.setBorder(new EmptyBorder(8,10,8,10));
        JPanel brandText=new JPanel();brandText.setBackground(UiStyle.NAVY);brandText.setLayout(new BoxLayout(brandText,BoxLayout.Y_AXIS));
        JLabel name=new JLabel("LOST & FOUND");name.setFont(UiStyle.font(14,true));name.setForeground(Color.WHITE);JLabel sub=new JLabel("MANAGEMENT SYSTEM");sub.setFont(UiStyle.font(9,true));sub.setForeground(new Color(148,163,184));brandText.add(name);brandText.add(Box.createVerticalStrut(3));brandText.add(sub);
        brand.add(logo);brand.add(brandText);side.add(brand);side.add(Box.createVerticalStrut(38));
        JLabel menuLabel=new JLabel("MENU UTAMA");menuLabel.setFont(UiStyle.font(10,true));menuLabel.setForeground(new Color(129,147,174));menuLabel.setBorder(new EmptyBorder(0,12,12,0));menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);side.add(menuLabel);
        addNav(side,"home","Ringkasan");
        if(currentUser.isAdmin()){
            addNav(side,"reports","Kelola Laporan");addNav(side,"users","Kelola Pengguna");addNav(side,"claims","Verifikasi Klaim");
        }else{
            addNav(side,"search","Cari Barang");addNav(side,"create","Buat Laporan");addNav(side,"mine","Riwayat Saya");addNav(side,"claims","Klaim Saya");
        }
        addNav(side,"notifications","Notifikasi");
        side.add(Box.createVerticalGlue());
        JPanel userCard=new JPanel();userCard.setBackground(UiStyle.NAVY_LIGHT);userCard.setBorder(new EmptyBorder(12,12,12,12));userCard.setLayout(new BoxLayout(userCard,BoxLayout.Y_AXIS));
        JLabel userName=new JLabel(currentUser.getNama());userName.setFont(UiStyle.font(12,true));userName.setForeground(Color.WHITE);
        JLabel userRole=new JLabel(currentUser.isAdmin()?"ADMINISTRATOR":"PENGGUNA");userRole.setFont(UiStyle.font(9,true));userRole.setForeground(new Color(94,234,212));userCard.add(userName);userCard.add(Box.createVerticalStrut(4));userCard.add(userRole);userCard.setMaximumSize(new Dimension(220,62));side.add(userCard);
        side.add(Box.createVerticalStrut(12));JButton logout=UiStyle.navButton("Keluar dari akun");logout.setForeground(new Color(252,165,165));logout.addActionListener(e->{currentUser.logout();new LoginFrame().setVisible(true);dispose();});side.add(logout);
        return side;
    }
    private void addNav(JPanel side,String key,String label){
        JButton b=UiStyle.navButton(label);b.setAlignmentX(Component.LEFT_ALIGNMENT);b.setMaximumSize(new Dimension(220,44));b.addActionListener(e->navigate(key,label,navButtons.indexOf(b)));navButtons.add(b);side.add(b);side.add(Box.createVerticalStrut(4));
    }
    private JPanel buildWorkspace(){
        JPanel work=new JPanel(new BorderLayout());work.setBackground(UiStyle.BG);
        JPanel top=new JPanel(new BorderLayout());top.setBackground(Color.WHITE);top.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UiStyle.BORDER));top.setBorder(new EmptyBorder(19,28,17,28));
        pageTitle.setFont(UiStyle.font(19,true));pageTitle.setForeground(UiStyle.NAVY);
        JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT,14,0));right.setOpaque(false);
        notificationCount.setFont(UiStyle.font(11,true));notificationCount.setForeground(UiStyle.TEAL_DARK);
        JLabel user=new JLabel(currentUser.getNama()+"  •  "+(currentUser.isAdmin()?"Admin":"Pengguna"));user.setFont(UiStyle.font(12,true));user.setForeground(new Color(71,85,105));right.add(notificationCount);right.add(user);
        top.add(pageTitle,BorderLayout.WEST);top.add(right,BorderLayout.EAST);
        pageHost.setBackground(UiStyle.BG);pageHost.setBorder(new EmptyBorder(26,28,28,28));
        work.add(top,BorderLayout.NORTH);work.add(pageHost,BorderLayout.CENTER);return work;
    }

    private void navigate(String key,String title,int selectedIndex){
        pageTitle.setText(title);
        for(int i=0;i<navButtons.size();i++){JButton b=navButtons.get(i);boolean active=i==selectedIndex;b.setBackground(active?UiStyle.NAVY_LIGHT:UiStyle.NAVY);b.setForeground(active?Color.WHITE:new Color(211,220,235));}
        pageHost.removeAll();
        try{
            JPanel page=switch(key){
                case "search" -> buildReportPage(false,false);
                case "create" -> buildCreateReportPage();
                case "mine" -> buildReportPage(true,false);
                case "reports" -> buildReportPage(false,true);
                case "notifications" -> buildNotificationsPage();
                case "claims" -> buildClaimsPage();
                case "users" -> buildUsersPage();
                default -> buildOverviewPage();
            };
            pageHost.add(page,BorderLayout.CENTER);refreshNotificationCount();
        }catch(Exception ex){showError(ex);pageHost.add(new JLabel("Tidak dapat memuat halaman."));}
        pageHost.revalidate();pageHost.repaint();
    }

    private JPanel buildOverviewPage() throws Exception {
        JPanel page=new JPanel(new BorderLayout(0,22));page.setOpaque(false);
        JPanel header=UiStyle.pageHeader("Selamat datang, "+currentUser.getNama(),"Pantau laporan kehilangan dan penemuan barang dalam satu tempat.");page.add(header,BorderLayout.NORTH);
        JPanel body=new JPanel(new BorderLayout(0,18));body.setOpaque(false);
        JPanel metrics=new JPanel(new GridLayout(1,4,14,0));metrics.setOpaque(false);
        metrics.add(metricCard("TOTAL LAPORAN",String.valueOf(reportController.countAll()),"Seluruh laporan tercatat",UiStyle.NAVY));
        metrics.add(metricCard("BARANG HILANG",String.valueOf(reportController.countLost()),"Laporan kehilangan",UiStyle.ORANGE));
        metrics.add(metricCard("BARANG DITEMUKAN",String.valueOf(reportController.countFound()),"Laporan penemuan",UiStyle.TEAL));
        metrics.add(metricCard("LAPORAN AKTIF",String.valueOf(reportController.countActive()),"Masih ditangani",new Color(83,112,170)));
        body.add(metrics,BorderLayout.NORTH);
        JPanel info=UiStyle.card();info.setLayout(new BorderLayout(0,12));
        JLabel title=new JLabel(currentUser.isAdmin()?"Pusat pengelolaan":"Mulai dari sini");title.setFont(UiStyle.font(17,true));title.setForeground(UiStyle.NAVY);
        JTextArea desc=new JTextArea(currentUser.isAdmin()
                ?"Pantau seluruh laporan yang masuk, ubah status penanganan, dan periksa klaim kepemilikan. Pastikan barang hanya dinyatakan selesai setelah proses verifikasi disetujui."
                :"Laporkan barang yang hilang atau ditemukan dengan informasi yang jelas. Sistem akan membandingkan nama, kategori, ciri-ciri, lokasi, dan waktu kejadian untuk menemukan kemungkinan kecocokan. Hasil kecocokan bukan bukti kepemilikan; klaim tetap harus diverifikasi admin.");
        desc.setFont(UiStyle.font(13,false));desc.setForeground(new Color(71,85,105));desc.setLineWrap(true);desc.setWrapStyleWord(true);desc.setEditable(false);desc.setOpaque(false);
        info.add(title,BorderLayout.NORTH);info.add(desc,BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));actions.setOpaque(false);
        if(currentUser.isAdmin()){
            JButton reports=UiStyle.button("Kelola laporan",UiStyle.TEAL_DARK);reports.addActionListener(e->navigate("reports","Kelola Laporan",1));
            JButton claims=UiStyle.button("Verifikasi klaim",UiStyle.NAVY_LIGHT);claims.addActionListener(e->navigate("claims","Verifikasi Klaim",3));actions.add(reports);actions.add(claims);
        }else{
            JButton make=UiStyle.button("Buat laporan",UiStyle.TEAL_DARK);make.addActionListener(e->navigate("create","Buat Laporan",2));
            JButton search=UiStyle.button("Cari barang",UiStyle.NAVY_LIGHT);search.addActionListener(e->navigate("search","Cari Barang",1));actions.add(make);actions.add(search);
        }
        info.add(actions,BorderLayout.SOUTH);body.add(info,BorderLayout.CENTER);page.add(body,BorderLayout.CENTER);return page;
    }
    private JPanel metricCard(String caption,String value,String note,Color accent){
        JPanel p=UiStyle.card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel cap=new JLabel(caption);cap.setFont(UiStyle.font(10,true));cap.setForeground(new Color(107,114,128));
        JLabel val=new JLabel(value);val.setFont(UiStyle.font(30,true));val.setForeground(accent);JLabel n=new JLabel(note);n.setFont(UiStyle.font(11,false));n.setForeground(new Color(148,163,184));
        p.add(cap);p.add(Box.createVerticalStrut(10));p.add(val);p.add(Box.createVerticalStrut(4));p.add(n);return p;
    }

    private JPanel buildCreateReportPage(){
        JPanel page=new JPanel(new BorderLayout(0,18));page.setOpaque(false);
        page.add(UiStyle.pageHeader("Buat Laporan Barang","Isi informasi selengkap mungkin agar proses pencocokan lebih akurat."),BorderLayout.NORTH);
        JPanel form=UiStyle.card();form.setLayout(new GridBagLayout());
        GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(8,8,8,8);g.fill=GridBagConstraints.HORIZONTAL;g.weightx=1;
        JComboBox<String> type=new JComboBox<>(new String[]{"KEHILANGAN","PENEMUAN"});
        JTextField name=UiStyle.textField(25),category=UiStyle.textField(25),characteristics=UiStyle.textField(25),location=UiStyle.textField(25);
        JTextField eventTime=UiStyle.textField(25);eventTime.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        JTextField photo=UiStyle.textField(25);JTextArea description=new JTextArea(4,25);description.setFont(UiStyle.font(13,false));description.setLineWrap(true);description.setWrapStyleWord(true);description.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiStyle.BORDER),new EmptyBorder(8,10,8,10)));
        int row=0;addFormField(form,g,row++,"Jenis laporan",type);addFormField(form,g,row++,"Nama barang",name);addFormField(form,g,row++,"Kategori barang",category);addFormField(form,g,row++,"Ciri-ciri barang",characteristics);addFormField(form,g,row++,"Lokasi kejadian",location);addFormField(form,g,row++,"Waktu kejadian (yyyy-MM-dd HH:mm)",eventTime);
        addFormField(form,g,row++,"Deskripsi tambahan",new JScrollPane(description));
        JPanel photoRow=new JPanel(new BorderLayout(8,0));photoRow.setOpaque(false);photoRow.add(photo,BorderLayout.CENTER);JButton browse=UiStyle.button("Pilih foto",UiStyle.NAVY_LIGHT);browse.addActionListener(e->{JFileChooser chooser=new JFileChooser();if(chooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)photo.setText(chooser.getSelectedFile().getAbsolutePath());});photoRow.add(browse,BorderLayout.EAST);addFormField(form,g,row++,"Foto (opsional)",photoRow);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);JButton save=UiStyle.button("Simpan laporan",UiStyle.TEAL_DARK);save.addActionListener(e->{
            try{LocalDateTime time=LocalDateTime.parse(eventTime.getText().trim(),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                int id=reportController.createReport(currentUser,(String)type.getSelectedItem(),name.getText(),category.getText(),characteristics.getText(),location.getText(),time,description.getText(),photo.getText());
                JOptionPane.showMessageDialog(this,"Laporan berhasil disimpan (ID #"+id+"). Sistem sudah menjalankan pencocokan otomatis.","Berhasil",JOptionPane.INFORMATION_MESSAGE);navigate("mine","Riwayat Saya",3);
            }catch(Exception ex){showError(ex);}
        });bottom.add(save);
        JPanel container=new JPanel(new BorderLayout(0,14));container.setOpaque(false);container.add(form,BorderLayout.CENTER);container.add(bottom,BorderLayout.SOUTH);page.add(container,BorderLayout.CENTER);return page;
    }
    private void addFormField(JPanel form,GridBagConstraints g,int row,String caption,JComponent field){
        g.gridx=0;g.gridy=row;g.weightx=0.28;g.gridwidth=1;JLabel label=UiStyle.label(caption);form.add(label,g);
        g.gridx=1;g.weightx=0.72;field.setPreferredSize(new Dimension(400,38));form.add(field,g);
    }

    private JPanel buildReportPage(boolean mine,boolean adminManage) throws Exception {
        JPanel page=new JPanel(new BorderLayout(0,16));page.setOpaque(false);
        String title=mine?"Riwayat Laporan Saya":adminManage?"Kelola Seluruh Laporan":"Temukan Barang";
        String sub=mine?"Daftar laporan kehilangan dan penemuan yang pernah Anda buat.":adminManage?"Pantau laporan yang masuk dan perbarui status penanganannya.":"Cari laporan berdasarkan nama barang, kategori, ciri-ciri, atau lokasi.";
        page.add(UiStyle.pageHeader(title,sub),BorderLayout.NORTH);
        JPanel container=UiStyle.card();container.setLayout(new BorderLayout(0,12));
        JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));search.setOpaque(false);
        JTextField keyword=UiStyle.textField(24);keyword.setPreferredSize(new Dimension(270,38));keyword.setToolTipText("Nama, kategori, ciri-ciri, atau lokasi");
        JComboBox<String> type=new JComboBox<>(new String[]{"SEMUA","KEHILANGAN","PENEMUAN"});JButton find=UiStyle.button("Cari",UiStyle.TEAL_DARK);JButton reset=UiStyle.button("Reset",UiStyle.NAVY_LIGHT);
        search.add(keyword);search.add(type);search.add(find);search.add(reset);container.add(search,BorderLayout.NORTH);
        DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","JENIS","NAMA BARANG","KATEGORI","CIRI-CIRI","LOKASI","WAKTU KEJADIAN","STATUS","PELAPOR"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);UiStyle.styleTable(table);table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths={55,105,150,115,210,150,145,105,140};for(int i=0;i<widths.length;i++)table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane scroll=new JScrollPane(table);scroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));container.add(scroll,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());bottom.setOpaque(false);JLabel count=new JLabel("0 laporan");count.setFont(UiStyle.font(11,false));count.setForeground(new Color(107,114,128));bottom.add(count,BorderLayout.WEST);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.setOpaque(false);
        JButton detail=UiStyle.button("Lihat detail",UiStyle.NAVY_LIGHT);JButton claim=UiStyle.button("Ajukan klaim",UiStyle.TEAL_DARK);JButton changeStatus=UiStyle.button("Ubah status",UiStyle.NAVY_LIGHT);JButton refresh=UiStyle.button("Muat ulang",new Color(100,116,139));
        actions.add(detail);if(!mine&&!adminManage)actions.add(claim);if(adminManage)actions.add(changeStatus);actions.add(refresh);bottom.add(actions,BorderLayout.EAST);container.add(bottom,BorderLayout.SOUTH);page.add(container,BorderLayout.CENTER);
        List<LaporanBarang> rows=new ArrayList<>();
        Runnable load=()->{try{rows.clear();rows.addAll(mine?reportController.myReports(currentUser.getIdPengguna()):reportController.search(keyword.getText(),(String)type.getSelectedItem()));model.setRowCount(0);
            for(LaporanBarang r:rows)model.addRow(new Object[]{r.getIdLaporan(),r.getJenisLaporan(),r.getNamaBarang(),r.getKategori(),r.getCiriCiri(),r.getLokasi(),r.getWaktuKejadian().format(DATE_FORMAT),r.getStatus(),r.getNamaPelapor()});count.setText(rows.size()+" laporan ditampilkan");
        }catch(Exception ex){showError(ex);}};
        load.run();find.addActionListener(e->load.run());refresh.addActionListener(e->load.run());reset.addActionListener(e->{keyword.setText("");type.setSelectedIndex(0);load.run();});
        detail.addActionListener(e->{int index=table.getSelectedRow();if(index<0){JOptionPane.showMessageDialog(this,"Pilih laporan terlebih dahulu.");return;}LaporanBarang r=rows.get(table.convertRowIndexToModel(index));
            String detailText=r.tampilkanInformasi()+"\n\nCiri-ciri: "+r.getCiriCiri()+"\nDeskripsi: "+r.getDeskripsi()+"\nWaktu kejadian: "+r.getWaktuKejadian().format(DATE_FORMAT)+"\nStatus: "+r.getStatus()+"\nPelapor: "+r.getNamaPelapor()+"\nFoto: "+(r.getFoto()==null||r.getFoto().isBlank()?"Tidak dilampirkan":r.getFoto());
            JTextArea area=new JTextArea(detailText,12,48);area.setLineWrap(true);area.setWrapStyleWord(true);area.setEditable(false);area.setFont(UiStyle.font(12,false));JOptionPane.showMessageDialog(this,new JScrollPane(area),"Detail laporan #"+r.getIdLaporan(),JOptionPane.INFORMATION_MESSAGE);});
        claim.addActionListener(e->{int index=table.getSelectedRow();if(index<0){JOptionPane.showMessageDialog(this,"Pilih laporan barang ditemukan terlebih dahulu.");return;}LaporanBarang selected=rows.get(table.convertRowIndexToModel(index));
            String evidence=JOptionPane.showInputDialog(this,"Jelaskan bukti kepemilikan barang:","Pengajuan Klaim",JOptionPane.QUESTION_MESSAGE);
            if(evidence!=null){try{claimController.submitClaim(currentUser,selected.getIdLaporan(),evidence);JOptionPane.showMessageDialog(this,"Pengajuan klaim berhasil dikirim kepada admin.");}catch(Exception ex){showError(ex);}}});
        changeStatus.addActionListener(e->{int index=table.getSelectedRow();if(index<0){JOptionPane.showMessageDialog(this,"Pilih laporan yang akan diperbarui.");return;}LaporanBarang selected=rows.get(table.convertRowIndexToModel(index));
            String[] opts={"AKTIF","DALAM_PROSES","SELESAI","DIBATALKAN"};String value=(String)JOptionPane.showInputDialog(this,"Pilih status baru untuk laporan #"+selected.getIdLaporan(),"Ubah Status",JOptionPane.QUESTION_MESSAGE,null,opts,selected.getStatus());
            if(value!=null){try{reportController.updateStatus(selected.getIdLaporan(),value);load.run();}catch(Exception ex){showError(ex);}}});
        return page;
    }

    private JPanel buildNotificationsPage() throws Exception {
        JPanel page=new JPanel(new BorderLayout(0,16));page.setOpaque(false);page.add(UiStyle.pageHeader("Notifikasi Kecocokan","Pemberitahuan yang dihasilkan ketika sistem menemukan laporan yang berpotensi cocok."),BorderLayout.NORTH);
        JPanel container=UiStyle.card();container.setLayout(new BorderLayout(0,12));
        DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","WAKTU","PESAN","STATUS"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);UiStyle.styleTable(table);table.getColumnModel().getColumn(0).setPreferredWidth(55);table.getColumnModel().getColumn(1).setPreferredWidth(145);table.getColumnModel().getColumn(2).setPreferredWidth(700);table.getColumnModel().getColumn(3).setPreferredWidth(130);
        container.add(new JScrollPane(table),BorderLayout.CENTER);JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);JButton read=UiStyle.button("Tandai sudah dibaca",UiStyle.TEAL_DARK);bottom.add(read);container.add(bottom,BorderLayout.SOUTH);page.add(container,BorderLayout.CENTER);
        List<Notifikasi> rows=new ArrayList<>();Runnable load=()->{try{rows.clear();rows.addAll(claimController.notifications(currentUser));model.setRowCount(0);for(Notifikasi n:rows)model.addRow(new Object[]{n.getIdNotifikasi(),n.getTanggalNotifikasi().format(DATE_FORMAT),n.getIsiNotifikasi(),n.getStatus()});}catch(Exception ex){showError(ex);}};
        load.run();read.addActionListener(e->{int index=table.getSelectedRow();if(index<0){JOptionPane.showMessageDialog(this,"Pilih notifikasi terlebih dahulu.");return;}Notifikasi n=rows.get(table.convertRowIndexToModel(index));try{claimController.markRead(currentUser,n.getIdNotifikasi());load.run();refreshNotificationCount();}catch(Exception ex){showError(ex);}});return page;
    }

    private JPanel buildClaimsPage() throws Exception {
        boolean admin=currentUser.isAdmin();JPanel page=new JPanel(new BorderLayout(0,16));page.setOpaque(false);
        page.add(UiStyle.pageHeader(admin?"Verifikasi Klaim Kepemilikan":"Klaim Saya",admin?"Periksa bukti yang diajukan pengguna sebelum menyetujui pengembalian barang.":"Pantau status pengajuan klaim kepemilikan yang pernah Anda kirim."),BorderLayout.NORTH);
        JPanel container=UiStyle.card();container.setLayout(new BorderLayout(0,12));
        DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","BARANG","PENGAJU","TANGGAL","STATUS","BUKTI KEPEMILIKAN"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);UiStyle.styleTable(table);table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);int[] widths={55,160,150,145,125,420};for(int i=0;i<widths.length;i++)table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        container.add(new JScrollPane(table),BorderLayout.CENTER);JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));actions.setOpaque(false);
        JButton approve=UiStyle.button("Setujui",UiStyle.TEAL_DARK),reject=UiStyle.button("Tolak",UiStyle.RED),more=UiStyle.button("Minta bukti tambahan",UiStyle.ORANGE);
        JButton supplement=UiStyle.button("Lengkapi bukti",UiStyle.TEAL_DARK);
        if(admin){actions.add(approve);actions.add(reject);actions.add(more);}else{actions.add(supplement);}JButton refresh=UiStyle.button("Muat ulang",UiStyle.NAVY_LIGHT);actions.add(refresh);container.add(actions,BorderLayout.SOUTH);page.add(container,BorderLayout.CENTER);
        List<PengajuanKlaim> rows=new ArrayList<>();Runnable load=()->{try{rows.clear();rows.addAll(claimController.claimsFor(currentUser));model.setRowCount(0);for(PengajuanKlaim c:rows)model.addRow(new Object[]{c.getIdKlaim(),c.getNamaBarang(),c.getNamaPengaju(),c.getTanggalPengajuan().format(DATE_FORMAT),c.getStatus(),c.getBuktiKepemilikan()});}catch(Exception ex){showError(ex);}};
        load.run();refresh.addActionListener(e->load.run());
        java.util.function.Consumer<String> process=result->{int index=table.getSelectedRow();if(index<0){JOptionPane.showMessageDialog(this,"Pilih pengajuan klaim terlebih dahulu.");return;}PengajuanKlaim c=rows.get(table.convertRowIndexToModel(index));
            String notes=JOptionPane.showInputDialog(this,"Catatan verifikasi untuk klaim #"+c.getIdKlaim()+":",result.equals("DISETUJUI")?"Klaim diterima":"Masukkan alasan atau bukti yang diperlukan");if(notes==null)return;
            try{claimController.processClaim(currentUser,c.getIdKlaim(),result,notes);JOptionPane.showMessageDialog(this,"Hasil verifikasi berhasil disimpan.");load.run();}catch(Exception ex){showError(ex);}};
        approve.addActionListener(e->process.accept("DISETUJUI"));reject.addActionListener(e->process.accept("DITOLAK"));more.addActionListener(e->process.accept("BUTUH_BUKTI"));
        supplement.addActionListener(e->{int index=table.getSelectedRow();if(index<0){JOptionPane.showMessageDialog(this,"Pilih klaim yang memerlukan bukti tambahan.");return;}PengajuanKlaim c=rows.get(table.convertRowIndexToModel(index));
            if(!"BUTUH_BUKTI".equals(c.getStatus())){JOptionPane.showMessageDialog(this,"Klaim ini tidak berstatus BUTUH_BUKTI.");return;}
            String evidence=JOptionPane.showInputDialog(this,"Masukkan bukti kepemilikan tambahan:","Lengkapi Bukti",JOptionPane.QUESTION_MESSAGE);if(evidence==null)return;
            try{claimController.supplementEvidence(currentUser,c.getIdKlaim(),evidence);JOptionPane.showMessageDialog(this,"Bukti tambahan berhasil dikirim kembali untuk diperiksa admin.");load.run();}catch(Exception ex){showError(ex);}});
        return page;
    }

    private JPanel buildUsersPage() throws Exception {
        JPanel page=new JPanel(new BorderLayout(0,16));page.setOpaque(false);
        page.add(UiStyle.pageHeader("Kelola Pengguna","Lihat akun yang terdaftar pada Smart Lost and Found Management System."),BorderLayout.NORTH);
        JPanel container=UiStyle.card();container.setLayout(new BorderLayout(0,12));
        javax.swing.table.DefaultTableModel model=new javax.swing.table.DefaultTableModel(new Object[]{"ID","NAMA","EMAIL","NO. TELEPON","ROLE"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
        JTable table=new JTable(model);UiStyle.styleTable(table);table.getColumnModel().getColumn(0).setPreferredWidth(60);table.getColumnModel().getColumn(1).setPreferredWidth(220);table.getColumnModel().getColumn(2).setPreferredWidth(260);table.getColumnModel().getColumn(3).setPreferredWidth(160);table.getColumnModel().getColumn(4).setPreferredWidth(110);
        container.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);JButton refresh=UiStyle.button("Muat ulang",UiStyle.TEAL_DARK);bottom.add(refresh);container.add(bottom,BorderLayout.SOUTH);page.add(container,BorderLayout.CENTER);
        Runnable load=()->{try{model.setRowCount(0);for(Pengguna u:new id.unsil.lostfound.controller.AuthController().allUsers())model.addRow(new Object[]{u.getIdPengguna(),u.getNama(),u.getEmail(),u.getNoTelepon(),u.getRole()});}catch(Exception ex){showError(ex);}};
        load.run();refresh.addActionListener(e->load.run());return page;
    }

    private void refreshNotificationCount(){try{int count=claimController.unreadCount(currentUser);notificationCount.setText(count+" notifikasi baru");}catch(Exception ex){notificationCount.setText("Notifikasi");}}
    private void showError(Exception ex){String message=ex.getMessage()==null?"Terjadi kesalahan yang tidak diketahui.":ex.getMessage();JOptionPane.showMessageDialog(this,message,"Terjadi kesalahan",JOptionPane.ERROR_MESSAGE);}
}
