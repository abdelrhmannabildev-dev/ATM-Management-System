package atm;

import atm.gui.LoginFrame;
import atm.util.AppContext;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        AppContext ctx = new AppContext("data");
        SwingUtilities.invokeLater(() -> new LoginFrame(ctx).setVisible(true));
    }
}
