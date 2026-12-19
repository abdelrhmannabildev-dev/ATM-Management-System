package atm.service;

import atm.model.*;
import atm.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AtmRepository atmRepository;
    private final ATM atm;
    private final TransactionValidator validator;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository,
                              AtmRepository atmRepository, ATM atm, TransactionValidator validator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.atmRepository = atmRepository;
        this.atm = atm;
        this.validator = validator;
    }

    private static String newId() { return "T" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(); }

    /** Failed attempts are returned (so the GUI can show why) but never stored and never change balances. */
    private Transaction failed(boolean withdrawal, String acc, BigDecimal amount, Account account, String reason) {
        BigDecimal amt = amount == null || amount.signum() < 0 ? BigDecimal.ZERO : amount;
        BigDecimal bal = account == null ? BigDecimal.ZERO : account.getBalance();
        Transaction t = withdrawal
                ? new Withdrawal(newId(), acc, amt, LocalDateTime.now(), bal, "FAILED")
                : new Deposit(newId(), acc, amt, LocalDateTime.now(), bal, "FAILED");
        t.setMessage(reason);
        return t;
    }

    public Transaction withdraw(String accountNumber, BigDecimal amount) {
        Account acc = accountRepository.findById(accountNumber);
        String err = validator.validateWithdrawal(acc, amount, atm);
        if (err != null) return failed(true, accountNumber, amount, acc, err);

        acc.debit(amount);
        atm.dispense(amount);
        Transaction t = new Withdrawal(newId(), accountNumber, amount, LocalDateTime.now(), acc.getBalance(), "SUCCESS");
        t.setMessage("Withdrawal successful");

        if (!(accountRepository.update(acc) && atmRepository.save(atm) && transactionRepository.save(t))) {
            acc.credit(amount);            // roll back in-memory state
            atm.Deposit(amount);
            accountRepository.update(acc);
            atmRepository.save(atm);
            return failed(true, accountNumber, amount, acc, "Storage error - transaction cancelled");
        }
        return t;
    }

    public Transaction deposit(String accountNumber, BigDecimal amount) {
        Account acc = accountRepository.findById(accountNumber);
        String err = validator.validateDeposit(acc, amount);
        if (err != null) return failed(false, accountNumber, amount, acc, err);

        acc.credit(amount);
        atm.Deposit(amount);
        Transaction t = new Deposit(newId(), accountNumber, amount, LocalDateTime.now(), acc.getBalance(), "SUCCESS");
        t.setMessage("Deposit successful");

        if (!(accountRepository.update(acc) && atmRepository.save(atm) && transactionRepository.save(t))) {
            try { acc.debit(amount); } catch (IllegalArgumentException ignored) { }
            accountRepository.update(acc);
            return failed(false, accountNumber, amount, acc, "Storage error - transaction cancelled");
        }
        return t;
    }

    public List<Transaction> getHistory(String accountNumber) { return transactionRepository.findByAccount(accountNumber); }
    public List<Transaction> getAllTransactions() { return transactionRepository.findAll(); }
    public Transaction getTransaction(String transactionId) { return transactionRepository.findById(transactionId); }
}
