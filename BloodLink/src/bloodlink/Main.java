package bloodlink;

import bloodlink.gui.BloodLinkGUI;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BloodLinkGUI gui = new BloodLinkGUI();
            gui.setVisible(true);
        });
    }
}
