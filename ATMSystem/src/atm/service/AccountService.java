package atm.service;

import atm.model.Account;
import atm.repository.AccountRepository;
import atm.util.Hasher;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountService {
    private final AccountRepository accountRepository;
    private final PINService pinService;

    public AccountService(AccountRepository repo) {
        this.accountRepository = repo;
        this.pinService = new PINService(repo);
    }

    public boolean addAccount(Account account) {
        if (account == null || account.getAccountNumber().trim().isEmpty()) return false;
        if (account.getBalance().signum() < 0) return false;
        return accountRepository.save(account); // false if it already exists
    }

    /** Convenience for the GUI: validates the PIN and hashes it. Returns an error message or null. */
    public String openAccount(String accountNumber, String name, BigDecimal openingBalance, String pin) {
        if (accountNumber == null || !accountNumber.matches("\\d{3,12}")) return "Account number must be 3-12 digits";
        if (name == null || name.trim().isEmpty()) return "Customer name is required";
        if (openingBalance == null || openingBalance.signum() < 0) return "Opening balance cannot be negative";
        if (!pinService.isValidPin(pin)) return "PIN must be exactly 4 digits";
        if (findAccount(accountNumber) != null) return "Account number already exists";
        Account a = new Account(accountNumber, "C" + accountNumber, name.trim(), openingBalance, true, Hasher.hash(pin));
        return addAccount(a) ? null : "Could not save account";
    }

    /** Only editable data (name, status) is updated; balance changes go through transactions. */
    public boolean updateAccount(Account account) {
        if (account == null || findAccount(account.getAccountNumber()) == null) return false;
        return accountRepository.update(account);
    }

    public boolean deactivateAccount(String accountNumber) { return setActive(accountNumber, false); }
    public boolean activateAccount(String accountNumber) { return setActive(accountNumber, true); }

    public boolean deleteAccount(String accountNumber) {
        if (findAccount(accountNumber) == null) return false;
        return accountRepository.delete(accountNumber);
        } 
    private boolean setActive(String accountNumber, boolean active) {
        Account a = findAccount(accountNumber);
        if (a == null) return false;
        a.setActive(active);
        return accountRepository.update(a);
    }

    public Account findAccount(String accountNumber) { return accountRepository.findById(accountNumber); }

    public List<Account> searchAccounts(String keyword) {
        List<Account> result = new ArrayList<>();
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Account a : accountRepository.findAll()) {
            if (a.getAccountNumber().toLowerCase().contains(k) || a.getCustomerName().toLowerCase().contains(k))
                result.add(a);
        }
        return result;
    }

    public List<Account> getAllAccounts() { return accountRepository.findAll(); }

    public boolean resetCustomerPin(String accountNumber, String newPin) {
        return pinService.resetPin(accountNumber, newPin);
    }
}
