package atm.gui;

import atm.model.Account;
import atm.service.AccountService;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AccountManagementPanel extends JPanel {
    private final AccountService service;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Account #", "Customer", "Balance", "Active"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField numberF = new JTextField(10), nameF = new JTextField(14),
            balanceF = new JTextField(8), searchF = new JTextField(12);
    private final JPasswordField pinF = new JPasswordField(6);

    public AccountManagementPanel(AccountService service) {
        this.service = service;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // search bar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton search = Ui.button("Search"), all = Ui.button("List all");
        top.add(new JLabel("Search:")); top.add(searchF); top.add(search); top.add(all);
        add(top, BorderLayout.NORTH);

        table.setFont(Ui.BASE); table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // form + actions
        JPanel form = new JPanel(new GridBagLayout());
        form.add(new JLabel("Account #"), Ui.gbc(0, 0)); form.add(numberF, Ui.gbc(1, 0));
        form.add(new JLabel("Name"), Ui.gbc(2, 0));      form.add(nameF, Ui.gbc(3, 0));
        form.add(new JLabel("Opening balance"), Ui.gbc(0, 1)); form.add(balanceF, Ui.gbc(1, 1));
        form.add(new JLabel("PIN (4 digits)"), Ui.gbc(2, 1));  form.add(pinF, Ui.gbc(3, 1));
        JButton add = Ui.button("Add"), update = Ui.button("Update name"),
                deact = Ui.button("Deactivate"), act = Ui.button("Reactivate"), reset = Ui.button("Reset PIN"),del=Ui.button("delete"); 
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(add); btns.add(update); btns.add(deact); btns.add(act); btns.add(reset);btns.add(del);
        GridBagConstraints c = Ui.gbc(0, 2); c.gridwidth = 4;
        form.add(btns, c);
        add(form, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) { numberF.setText(model.getValueAt(r, 0).toString()); nameF.setText(model.getValueAt(r, 1).toString()); }
        });
        search.addActionListener(e -> load(service.searchAccounts(searchF.getText())));
        all.addActionListener(e -> { searchF.setText(""); load(service.getAllAccounts()); });

        add.addActionListener(e -> {
            BigDecimal bal;
            try { bal = new BigDecimal(balanceF.getText().trim()); }
            catch (Exception ex) { Ui.error(this, "Enter a valid opening balance"); return; }
            String err = service.openAccount(numberF.getText().trim(), nameF.getText(), bal, new String(pinF.getPassword()));
            if (err != null) Ui.error(this, err); else { Ui.info(this, "Account added."); clearForm(); reload(); }
        });
        update.addActionListener(e -> {
            Account a = service.findAccount(numberF.getText().trim());
            if (a == null) { Ui.error(this, "Select an existing account"); return; }
            if (nameF.getText().trim().isEmpty()) { Ui.error(this, "Name is required"); return; }
            a.setCustomerName(nameF.getText().trim());
            if (service.updateAccount(a)) reload(); else Ui.error(this, "Update failed");
        });
        deact.addActionListener(e -> status(false));
        act.addActionListener(e -> status(true));
        reset.addActionListener(e -> {
            String n = JOptionPane.showInputDialog(this, "New 4-digit PIN for account " + numberF.getText() + ":");
            if (n == null) return;
            if (service.resetCustomerPin(numberF.getText().trim(), n)) Ui.info(this, "PIN reset.");
            else Ui.error(this, "Could not reset PIN (check account number and that PIN is 4 digits).");
        });
        del.addActionListener(e -> {
            String n = numberF.getText().trim();
            if (service.findAccount(n) == null) { Ui.error(this, "Select an existing account first"); return; }
            int ok = JOptionPane.showConfirmDialog(this,
                "Delete account " + n + "? This cannot be undone.", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (service.deleteAccount(n)) { clearForm(); reload(); }
                else Ui.error(this, "Delete failed");
            }
        });
        reload();
    }

    private void status(boolean active) {
        String n = numberF.getText().trim();
        boolean ok = active ? service.activateAccount(n) : service.deactivateAccount(n);
        if (ok) reload(); else Ui.error(this, "Select an existing account first");
    }

    private void clearForm() { numberF.setText(""); nameF.setText(""); balanceF.setText(""); pinF.setText(""); }
    private void reload() { load(service.getAllAccounts()); }

    private void load(List<Account> list) {
        model.setRowCount(0);
        for (Account a : list) model.addRow(new Object[]{a.getAccountNumber(), a.getCustomerName(), a.getBalance(), a.isActive() ? "Yes" : "No"});
    }
}
