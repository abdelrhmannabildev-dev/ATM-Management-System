package atm.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Account {
    private final String accountNumber;
    private final String customerId;
    private String customerName; 
    private BigDecimal balance;
    private boolean active;
    private String pinHash;

    public Account(String accountNumber, String customerId, String customerName,
                   BigDecimal balance, boolean active, String pinHash) {
        if (balance == null || balance.signum() < 0)
            throw new IllegalArgumentException("Opening balance cannot be negative");
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
        this.active = active;
        this.pinHash = pinHash;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String n) { this.customerName = n; }
    public BigDecimal getBalance() { return balance; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getPinHash() { return pinHash; }
    public void updatePinHash(String newHash) { this.pinHash = newHash; }

    public void credit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance = balance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public void debit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (amount.compareTo(balance) > 0) throw new IllegalArgumentException("Insufficient funds");
        balance = balance.subtract(amount).setScale(2, RoundingMode.HALF_UP);
    }
}
