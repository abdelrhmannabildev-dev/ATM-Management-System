package atm.service;

import atm.model.ATM;
import atm.model.Account;
import java.math.BigDecimal;

public class TransactionValidator {

    public String validateDeposit(Account account, BigDecimal amount) {
        if (account == null) return "Account not found";
        if (!account.isActive()) return "Account is inactive";
        if (amount == null || amount.signum() <= 0) return "Amount must be greater than zero";
        return null;
    }

    public String validateWithdrawal(Account account, BigDecimal amount, ATM atm) {
        if (account == null) return "Account not found";
        if (!account.isActive()) return "Account is inactive";
        if (amount == null || amount.signum() <= 0) return "Amount must be greater than zero";
        if (amount.compareTo(account.getBalance()) > 0) return "Insufficient account balance";
        if (amount.compareTo(atm.getMaxWithdrawalPerTransaction()) > 0)
            return "Amount exceeds the per-transaction limit (" + atm.getMaxWithdrawalPerTransaction() + ")";
        if (amount.compareTo(atm.getAvailableCash()) > 0) return "ATM does not have enough cash";
        return null;
    }
}
