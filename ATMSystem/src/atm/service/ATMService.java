package atm.service;

import atm.model.ATM;
import atm.model.Account;
import atm.model.Transaction;
import java.math.BigDecimal;

/** Customer-facing facade. No file access here. */
public class ATMService {
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final ATM atm;
    private final PINService pinService;

    public ATMService(AccountService accountService, TransactionService transactionService,
                      ATM atm, TransactionValidator validator, PINService pinService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.atm = atm;
        this.pinService = pinService;
    }

    public Transaction withdraw(String accountNumber, BigDecimal amount) { return transactionService.withdraw(accountNumber, amount); }
    public Transaction deposit(String accountNumber, BigDecimal amount) { return transactionService.deposit(accountNumber, amount); }

    public BigDecimal getBalance(String accountNumber) {
        Account a = accountService.findAccount(accountNumber);
        return a == null ? null : a.getBalance();
    }

    public boolean changePin(String accountNumber, String oldPin, String newPin) {
        return pinService.changePin(accountNumber, oldPin, newPin);
    }

    public ATM getAtm() { return atm; }
}
