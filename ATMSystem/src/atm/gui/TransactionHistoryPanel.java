package atm.gui;

import atm.model.Transaction;
import atm.service.TransactionService;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** accountNumber == null  ->  admin view of ALL transactions. */
public class TransactionHistoryPanel extends JPanel {
    private final TransactionService service;
    private final String accountNumber;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Account", "Type", "Amount", "Date/Time", "Status", "Balance After"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public TransactionHistoryPanel(TransactionService service, String accountNumber) {
        this.service = service;
        this.accountNumber = accountNumber;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(Ui.title(accountNumber == null ? "All transactions" : "Transaction history"), BorderLayout.NORTH);
        JTable table = new JTable(model);
        table.setFont(Ui.BASE);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JButton refresh = Ui.button("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(refresh);
        add(south, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        List<Transaction> list = accountNumber == null ? service.getAllTransactions() : service.getHistory(accountNumber);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (int i = list.size() - 1; i >= 0; i--) { // newest first
            Transaction t = list.get(i);
            model.addRow(new Object[]{t.getTransactionId(), t.getAccountNumber(), t.getType(), t.getAmount(),
                    t.getDateTime().format(f), t.getStatus(), t.getBalanceAfter()});
        }
    }
}
