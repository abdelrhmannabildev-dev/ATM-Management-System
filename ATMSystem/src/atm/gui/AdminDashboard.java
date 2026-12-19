package atm.gui;

import atm.model.Admin;
import atm.util.AppContext;
import atm.util.SessionManager;
import javax.swing.*;

public class AdminDashboard extends JFrame {
    public AdminDashboard(AppContext ctx, Admin admin) {
        super("ATM - Admin");
        // authorization guard: only a logged-in admin may open this screen
        if (!ctx.authService.hasRole(SessionManager.getCurrentUser(), "ADMIN"))
            throw new SecurityException("Admin access required");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 580);
        setLocationRelativeTo(null);

        JButton logout = Ui.button("Logout");
        logout.addActionListener(e -> { ctx.authService.logout(); dispose(); new LoginFrame(ctx).setVisible(true); });
        add(Ui.header("Administrator: " + admin.getUsername(), logout), java.awt.BorderLayout.NORTH);

        JLabel cash = new JLabel();
        Runnable updateCash = () -> cash.setText("  ATM " + ctx.atm.getAtmId() + "  |  Cash: " + ctx.atm.getAvailableCash()
                + "  |  Max per withdrawal: " + ctx.atm.getMaxWithdrawalPerTransaction());
        updateCash.run();

        TransactionHistoryPanel all = new TransactionHistoryPanel(ctx.transactionService, null);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Accounts", new AccountManagementPanel(ctx.accountService));
        tabs.addTab("All Transactions", all);
        tabs.addChangeListener(e -> { all.refresh(); updateCash.run(); });
        add(tabs, java.awt.BorderLayout.CENTER);
        add(cash, java.awt.BorderLayout.SOUTH);
    }
}
