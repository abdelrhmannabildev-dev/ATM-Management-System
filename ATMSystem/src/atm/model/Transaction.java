package atm.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public abstract class Transaction {
    private final String transactionId;
    private final String accountNumber;
    private final BigDecimal amount;
    private final LocalDateTime dateTime;
    private final BigDecimal balanceAfter;
    private final String status;
    private String message = "";

    public Transaction(String transactionId, String accountNumber, BigDecimal amount,
                       LocalDateTime dateTime, BigDecimal balanceAfter, String status) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.dateTime = dateTime;
        this.balanceAfter = balanceAfter.setScale(2, RoundingMode.HALF_UP);
        this.status = status;
    }

    public String getTransactionId() { return transactionId; }
    public String getAccountNumber() { return accountNumber; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getDateTime() { return dateTime; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public String getStatus() { return status; }
    public boolean isSuccess() { return "SUCCESS".equals(status); }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m == null ? "" : m; }
    public abstract String getType();
}
