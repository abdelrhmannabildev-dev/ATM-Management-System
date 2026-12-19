package atm.gui;

import atm.model.Customer;
import atm.util.AppContext;
import atm.util.SessionManager;
import javax.swing.*;

public class CustomerDashboard extends JFrame {
    public CustomerDashboard(AppContext ctx, Customer customer) {
        super("ATM - Customer");
        // authorization guard: only a logged-in customer may open this screen
        if (!ctx.authService.hasRole(SessionManager.getCurrentUser(), "CUSTOMER"))
            throw new SecurityException("Customer access required");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);

        JButton logout = Ui.button("Logout");
        logout.addActionListener(e -> { ctx.authService.logout(); dispose(); new LoginFrame(ctx).setVisible(true); });
        add(Ui.header("Welcome, " + customer.getUsername() + "  |  Account " + customer.getAccountNumber(), logout),
                java.awt.BorderLayout.NORTH);

        TransactionHistoryPanel history = new TransactionHistoryPanel(ctx.transactionService, customer.getAccountNumber());
        ATMOperationsPanel ops = new ATMOperationsPanel(ctx.atmService, customer, history::refresh);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("ATM Operations", ops);
        tabs.addTab("History", history);
        tabs.addTab("Change PIN", new ChangePinPanel(ctx.atmService, ctx.pinService, customer));
        tabs.addChangeListener(e -> { ops.refreshBalance(); history.refresh(); });
        add(tabs, java.awt.BorderLayout.CENTER);
    }
}
