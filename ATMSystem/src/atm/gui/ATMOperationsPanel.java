package atm.gui;

import atm.model.Customer;
import atm.model.Transaction;
import atm.service.ATMService;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;

public class ATMOperationsPanel extends JPanel {
    private final ATMService atmService;
    private final Customer customer;
    private final Runnable onChange;
    private final JLabel balanceLabel = new JLabel();
    private final JTextField amountField = new JTextField(12);

    public ATMOperationsPanel(ATMService atmService, Customer customer, Runnable onChange) {
        this.atmService = atmService;
        this.customer = customer;
        this.onChange = onChange;
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        balanceLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        balanceLabel.setForeground(Ui.PRIMARY);
        add(new JLabel("Current balance:"), Ui.gbc(0, 0));
        add(balanceLabel, Ui.gbc(1, 0));
        add(new JLabel("Amount:"), Ui.gbc(0, 1));
        add(amountField, Ui.gbc(1, 1));

        JButton withdraw = Ui.button("Withdraw");
        JButton deposit = Ui.button("Deposit");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.add(withdraw); btns.add(deposit); 
        add(btns, Ui.gbc(1, 2));

        withdraw.addActionListener(e -> withdraw());
        deposit.addActionListener(e -> deposit());
        refreshBalance();
    }

    public void refreshBalance() {
        BigDecimal b = atmService.getBalance(customer.getAccountNumber());
        balanceLabel.setText(b == null ? "-" : b.toPlainString());
    }

    private void withdraw() {
        BigDecimal amount = Ui.parseAmount(this, amountField.getText());
        if (amount == null) return;

        Transaction t = atmService.withdraw(customer.getAccountNumber(), amount);

        if (t.isSuccess()) {
            amountField.setText("");
            refreshBalance();
            onChange.run();
            new ReceiptDialog(SwingUtilities.getWindowAncestor(this), t, customer.getUsername()).setVisible(true);
        } else {
            Ui.error(this, t.getMessage());
        }
    }

    private void deposit() {
        BigDecimal amount = Ui.parseAmount(this, amountField.getText());
        if (amount == null) return;

        Transaction t = atmService.deposit(customer.getAccountNumber(), amount);

        if (t.isSuccess()) {
            amountField.setText("");
            refreshBalance();
            onChange.run();
            new ReceiptDialog(SwingUtilities.getWindowAncestor(this), t, customer.getUsername()).setVisible(true);
        } else {
            Ui.error(this, t.getMessage());
        }
    }
}
