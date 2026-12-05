package id.unsil.lostfound.ui;

import id.unsil.lostfound.controller.AuthController;
import id.unsil.lostfound.model.Pengguna;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
    private final AuthController authController=new AuthController();
    private final CardLayout formLayout=new CardLayout();
    private final JPanel formCards=new JPanel(formLayout);
    private final JTextField loginEmail=UiStyle.textField(24);
    private final JPasswordField loginPassword=UiStyle.passwordField(24);
    private final JTextField regName=UiStyle.textField(24), regEmail=UiStyle.textField(24), regPhone=UiStyle.textField(24);
    private final JPasswordField regPassword=UiStyle.passwordField(24);

    public LoginFrame(){
        setTitle("Smart Lost & Found | Masuk");setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);setSize(1020,680);setMinimumSize(new Dimension(900,600));setLocationRelativeTo(null);
        JPanel root=new JPanel(new GridLayout(1,2));root.setBackground(UiStyle.BG);
        root.add(buildBrandPanel());root.add(buildFormPanel());setContentPane(root);
    }
    private JPanel buildBrandPanel(){
        JPanel p=new JPanel();p.setBackground(UiStyle.NAVY);p.setBorder(new EmptyBorder(48,48,48,48));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        JLabel mark=new JLabel("LF");mark.setOpaque(true);mark.setBackground(UiStyle.TEAL);mark.setForeground(Color.WHITE);mark.setFont(UiStyle.font(29,true));mark.setHorizontalAlignment(SwingConstants.CENTER);mark.setPreferredSize(new Dimension(70,70));mark.setMaximumSize(new Dimension(70,70));
        mark.setBorder(new EmptyBorder(12,17,12,17));
        JLabel eyebrow=new JLabel("SMART CAMPUS SOLUTION");eyebrow.setFont(UiStyle.font(11,true));eyebrow.setForeground(new Color(94,234,212));
        JLabel title=new JLabel("Lost & Found");title.setFont(UiStyle.font(36,true));title.setForeground(Color.WHITE);
        JLabel line1=new JLabel("Temukan kembali barang yang");line1.setFont(UiStyle.font(17,false));line1.setForeground(new Color(218,226,239));
        JLabel line2=new JLabel("hilang dengan lebih terorganisasi.");line2.setFont(UiStyle.font(17,false));line2.setForeground(new Color(218,226,239));
        JTextArea desc=new JTextArea("Satu tempat untuk melaporkan kehilangan,\nmenemukan barang, menerima kecocokan,\ndan memverifikasi kepemilikan secara aman.");
        desc.setFont(UiStyle.font(13,false));desc.setForeground(new Color(175,190,211));desc.setOpaque(false);desc.setEditable(false);desc.setBorder(null);
        p.add(mark);p.add(Box.createVerticalStrut(52));p.add(eyebrow);p.add(Box.createVerticalStrut(12));p.add(title);p.add(Box.createVerticalStrut(13));p.add(line1);p.add(Box.createVerticalStrut(4));p.add(line2);p.add(Box.createVerticalStrut(24));p.add(desc);p.add(Box.createVerticalGlue());
        JLabel foot=new JLabel("UNIVERSITAS SILIWANGI  •  INFORMATIKA");foot.setFont(UiStyle.font(10,true));foot.setForeground(new Color(132,149,175));p.add(foot);return p;
    }
    private JPanel buildFormPanel(){
        JPanel outer=new JPanel(new GridBagLayout());outer.setBackground(UiStyle.BG);outer.setBorder(new EmptyBorder(28,44,28,44));
        JPanel card=UiStyle.card();card.setLayout(new BorderLayout(0,20));card.setPreferredSize(new Dimension(425,530));
        JPanel header=new JPanel();header.setOpaque(false);header.setLayout(new BoxLayout(header,BoxLayout.Y_AXIS));
        JLabel title=new JLabel("Selamat datang");title.setFont(UiStyle.font(25,true));title.setForeground(UiStyle.NAVY);
        JLabel sub=new JLabel("Masuk atau buat akun untuk melanjutkan.");sub.setFont(UiStyle.font(12,false));sub.setForeground(new Color(107,114,128));
        header.add(title);header.add(Box.createVerticalStrut(6));header.add(sub);
        formCards.setOpaque(false);formCards.add(buildLoginForm(),"LOGIN");formCards.add(buildRegisterForm(),"REGISTER");
        card.add(header,BorderLayout.NORTH);card.add(formCards,BorderLayout.CENTER);
        outer.add(card);return outer;
    }
    private JPanel buildLoginForm(){
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.add(fieldGroup("Email",loginEmail));p.add(Box.createVerticalStrut(15));p.add(fieldGroup("Password",loginPassword));p.add(Box.createVerticalStrut(26));
        JButton login=UiStyle.button("Masuk ke aplikasi",UiStyle.TEAL_DARK);login.setAlignmentX(Component.LEFT_ALIGNMENT);login.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));login.addActionListener(e->doLogin());p.add(login);p.add(Box.createVerticalStrut(18));
        JPanel switcher=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));switcher.setOpaque(false);JLabel l=new JLabel("Belum punya akun? ");l.setFont(UiStyle.font(12,false));JButton b=new JButton("Daftar sekarang");styleLink(b);b.addActionListener(e->formLayout.show(formCards,"REGISTER"));switcher.add(l);switcher.add(b);p.add(switcher);return p;
    }
    private JPanel buildRegisterForm(){
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.add(fieldGroup("Nama lengkap",regName));p.add(Box.createVerticalStrut(8));p.add(fieldGroup("Email",regEmail));p.add(Box.createVerticalStrut(8));p.add(fieldGroup("Nomor telepon (opsional)",regPhone));p.add(Box.createVerticalStrut(8));p.add(fieldGroup("Password (minimal 8 karakter)",regPassword));p.add(Box.createVerticalStrut(16));
        JButton register=UiStyle.button("Buat akun",UiStyle.TEAL_DARK);register.setAlignmentX(Component.LEFT_ALIGNMENT);register.setMaximumSize(new Dimension(Integer.MAX_VALUE,43));register.addActionListener(e->doRegister());p.add(register);p.add(Box.createVerticalStrut(10));
        JPanel switcher=new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));switcher.setOpaque(false);JLabel l=new JLabel("Sudah punya akun? ");l.setFont(UiStyle.font(12,false));JButton b=new JButton("Kembali masuk");styleLink(b);b.addActionListener(e->formLayout.show(formCards,"LOGIN"));switcher.add(l);switcher.add(b);p.add(switcher);return p;
    }
    private JPanel fieldGroup(String title,JComponent field){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel l=UiStyle.label(title);l.setAlignmentX(Component.LEFT_ALIGNMENT);field.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));field.setAlignmentX(Component.LEFT_ALIGNMENT);p.add(l);p.add(Box.createVerticalStrut(7));p.add(field);return p;}
    private void styleLink(JButton b){b.setFont(UiStyle.font(12,true));b.setForeground(UiStyle.TEAL_DARK);b.setBorder(null);b.setContentAreaFilled(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));}
    private void doLogin(){
        try{Pengguna user=authController.login(loginEmail.getText(),loginPassword.getPassword());if(user==null){JOptionPane.showMessageDialog(this,"Email atau password tidak sesuai.","Login gagal",JOptionPane.WARNING_MESSAGE);return;}new DashboardFrame(user).setVisible(true);dispose();}
        catch(Exception ex){showError(ex);}
    }
    private void doRegister(){
        try{authController.register(regName.getText(),regEmail.getText(),regPassword.getPassword(),regPhone.getText());JOptionPane.showMessageDialog(this,"Registrasi berhasil. Silakan masuk menggunakan akun Anda.","Berhasil",JOptionPane.INFORMATION_MESSAGE);formLayout.show(formCards,"LOGIN");loginEmail.setText(regEmail.getText());regPassword.setText("");}
        catch(Exception ex){showError(ex);}
    }
    private void showError(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage()==null?"Terjadi kesalahan.":ex.getMessage(),"Terjadi kesalahan",JOptionPane.ERROR_MESSAGE);}
}
