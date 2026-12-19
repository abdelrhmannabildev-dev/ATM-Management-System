package atm.gui;

import atm.model.Admin;
import atm.model.Customer;
import atm.util.AppContext;
import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final JRadioButton customerRb = new JRadioButton("Customer", true);
    private final JRadioButton adminRb = new JRadioButton("Admin");
    private final JLabel idLabel = new JLabel("Account number:");
    private final JTextField idField = new JTextField(15);
    private final JPasswordField pinField = new JPasswordField(15);
    private final JLabel message = new JLabel(" ");

    public LoginFrame(AppContext ctx) {
        super("ATM Management System - Login");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(Ui.header("ATM Management System", null), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        ButtonGroup g = new ButtonGroup();
        g.add(customerRb); g.add(adminRb);
        JPanel roles = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        roles.add(customerRb); roles.add(adminRb);
        customerRb.addActionListener(e -> idLabel.setText("Account number:"));
        adminRb.addActionListener(e -> idLabel.setText("Username:"));

        form.add(new JLabel("Login as:"), Ui.gbc(0, 0)); form.add(roles, Ui.gbc(1, 0));
        form.add(idLabel, Ui.gbc(0, 1));                 form.add(idField, Ui.gbc(1, 1));
        form.add(new JLabel("PIN:"), Ui.gbc(0, 2));      form.add(pinField, Ui.gbc(1, 2));
        JButton login = Ui.button("Login");
        GridBagConstraints c = Ui.gbc(1, 3);
        form.add(login, c);
        message.setForeground(Color.RED);
        GridBagConstraints m = Ui.gbc(0, 4); m.gridwidth = 2;
        form.add(message, m);
        add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Demo: customer 1001 / 1234  -  admin: admin / 1234", SwingConstants.CENTER);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(hint, BorderLayout.SOUTH);

        login.addActionListener(e -> doLogin());
        pinField.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(login);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String id = idField.getText();
        String pin = new String(pinField.getPassword());
        pinField.setText("");
        if (customerRb.isSelected()) {
            Customer c = ctx.authService.login(id, pin);
            if (c == null) { message.setText("Invalid account number / PIN, or account is inactive."); return; }
            new CustomerDashboard(ctx, c).setVisible(true);
        } else {
            Admin a = ctx.authService.adminLogin(id, pin);
            if (a == null) { message.setText("Invalid admin username or PIN."); return; }
            new AdminDashboard(ctx, a).setVisible(true);
        }
        dispose();
    }
}
