package atm.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ATM {
    private final String atmId;
    private BigDecimal availableCash;
    private final BigDecimal maxWithdrawalPerTransaction;

    public ATM(String atmId, BigDecimal availableCash, BigDecimal maxWithdrawalPerTransaction) {
        this.atmId = atmId;
        this.availableCash = availableCash.setScale(2, RoundingMode.HALF_UP);
        this.maxWithdrawalPerTransaction = maxWithdrawalPerTransaction.setScale(2, RoundingMode.HALF_UP);
    }

    public String getAtmId() { return atmId; }
    public BigDecimal getAvailableCash() { return availableCash; }
    public BigDecimal getMaxWithdrawalPerTransaction() { return maxWithdrawalPerTransaction; }

    public boolean canDispense(BigDecimal amount) {
        return amount != null && amount.signum() > 0
                && amount.compareTo(availableCash) <= 0
                && amount.compareTo(maxWithdrawalPerTransaction) <= 0;
    }

    public boolean dispense(BigDecimal amount) {
        if (!canDispense(amount)) return false;
        availableCash = availableCash.subtract(amount).setScale(2, RoundingMode.HALF_UP);
        return true;
    }

    public void Deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        availableCash = availableCash.add(amount).setScale(2, RoundingMode.HALF_UP);
    }
}
