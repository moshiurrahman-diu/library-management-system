package main;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.LibraryManagementGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* Swing's default look and feel remains available. */ }
            new LibraryManagementGUI().setVisible(true);
        });
    }
}
