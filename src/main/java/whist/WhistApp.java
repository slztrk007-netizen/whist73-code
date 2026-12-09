package whist;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import whist.gui.MainFrame;

/** Program entry point. */
public final class WhistApp {
    private WhistApp() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Using default look and feel: " + e.getMessage());
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            frame.startup();
        });
    }
}
