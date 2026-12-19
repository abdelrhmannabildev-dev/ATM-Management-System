package atm.gui;

import atm.model.Customer;
import atm.service.ATMService;
import atm.service.PINService;
import javax.swing.*;

public class ChangePinPanel extends JPanel {
    public ChangePinPanel(ATMService atmService, PINService pinService, Customer customer) {
        setLayout(new java.awt.GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPasswordField oldPin = new JPasswordField(10), newPin = new JPasswordField(10), confirm = new JPasswordField(10);
        add(new JLabel("Old PIN:"), Ui.gbc(0, 0));     add(oldPin, Ui.gbc(1, 0));
        add(new JLabel("New PIN:"), Ui.gbc(0, 1));     add(newPin, Ui.gbc(1, 1));
        add(new JLabel("Confirm PIN:"), Ui.gbc(0, 2)); add(confirm, Ui.gbc(1, 2));
        JButton change = Ui.button("Change PIN");
        add(change, Ui.gbc(1, 3));
        change.addActionListener(e -> {
            String o = new String(oldPin.getPassword()), n = new String(newPin.getPassword()), c = new String(confirm.getPassword());
            if (!pinService.isValidPin(n)) { Ui.error(this, "New PIN must be exactly 4 digits"); return; }
            if (!n.equals(c)) { Ui.error(this, "New PIN and confirmation do not match"); return; }
            if (atmService.changePin(customer.getAccountNumber(), o, n)) {
                Ui.info(this, "PIN changed successfully.");
                oldPin.setText(""); newPin.setText(""); confirm.setText("");
            } else Ui.error(this, "Old PIN is incorrect.");
        });
    }
}
