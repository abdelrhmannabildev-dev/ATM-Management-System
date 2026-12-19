package atm.gui;

import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;

/** Shared look & feel helpers (Member 6: shared layout). No business logic here. */
final class Ui {
    static final Color PRIMARY = new Color(0x1F4E79);
    static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);

    private Ui() {}

    static JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(BASE);
        b.setFocusPainted(false);
        return b;
    }

    static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(PRIMARY);
        return l;
    }

    static JPanel header(String text, JButton logout) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PRIMARY);
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 16));
        p.add(l, BorderLayout.WEST);
        if (logout != null) p.add(logout, BorderLayout.EAST);
        return p;
    }

    static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x; c.gridy = y;
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        return c;
    }

    /** Returns null (and shows a message) if the text is not a valid positive money amount. */
    static BigDecimal parseAmount(Component parent, String text) {
        try {
            BigDecimal v = new BigDecimal(text.trim());
            if (v.signum() <= 0) throw new NumberFormatException();
            if (v.scale() > 2) { error(parent, "Use at most 2 decimal places"); return null; }
            return v;
        } catch (Exception e) {
            error(parent, "Enter a valid amount greater than zero");
            return null;
        }
    }

    static void error(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    static void info(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Info", JOptionPane.INFORMATION_MESSAGE); }
}
