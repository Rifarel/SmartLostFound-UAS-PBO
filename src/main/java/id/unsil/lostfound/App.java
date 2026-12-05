package id.unsil.lostfound;

import id.unsil.lostfound.config.DatabaseConnection;
import id.unsil.lostfound.ui.LoginFrame;
import java.sql.Connection;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;

public class App {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> {
            try (Connection ignored = DatabaseConnection.getConnection()) {
                new LoginFrame().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Aplikasi belum dapat terhubung ke MySQL.\n\n"
                        + "Pastikan MySQL di XAMPP sudah berjalan, database smart_lost_found sudah dibuat, "
                        + "dan pengaturan DatabaseConnection.java sudah benar.\n\nDetail: " + ex.getMessage(),
                        "Koneksi database gagal", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
