package atm.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

public class Receipt {
    private final Transaction transaction;
    private String customerName;

    public Receipt(Transaction transaction) { this.transaction = transaction; }
    public void setCustomerName(String n) { this.customerName = n; }

    public String generateText() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("========== ATM RECEIPT ==========\n");
        sb.append("Transaction ID : ").append(transaction.getTransactionId()).append('\n');
        if (customerName != null) sb.append("Customer       : ").append(customerName).append('\n');
        sb.append("Account        : ").append(transaction.getAccountNumber()).append('\n');
        sb.append("Type           : ").append(transaction.getType()).append('\n');
        sb.append("Amount         : ").append(transaction.getAmount()).append('\n');
        sb.append("Date/Time      : ").append(transaction.getDateTime().format(f)).append('\n');
        sb.append("Status         : ").append(transaction.getStatus()).append('\n');
        sb.append("Balance After  : ").append(transaction.getBalanceAfter()).append('\n');
        sb.append("=================================\n");
        return sb.toString();
    }

    public boolean saveToFile(String filePath) {
        try {
            Files.write(Paths.get(filePath), generateText().getBytes("UTF-8"));
            return true;
        } catch (IOException e) {
            System.err.println("Could not save receipt: " + e.getMessage());
            return false;
        }
    }
}
