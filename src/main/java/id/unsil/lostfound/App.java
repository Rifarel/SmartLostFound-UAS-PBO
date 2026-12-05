package id.unsil.lostfound;

import id.unsil.lostfound.ui.LandingFrame;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. The public landing page can open even before MySQL is configured. */
public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font("SansSerif", Font.BOLD, 12));
        SwingUtilities.invokeLater(() -> new LandingFrame().setVisible(true));
    }
}
