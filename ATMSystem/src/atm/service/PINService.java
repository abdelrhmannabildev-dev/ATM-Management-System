package atm.service;

import atm.model.Account;
import atm.repository.AccountRepository;
import atm.util.Hasher;

public class PINService {
    private final AccountRepository accountRepository;

    public PINService(AccountRepository repo) { this.accountRepository = repo; }

    public boolean isValidPin(String pin) { return pin != null && pin.matches("\\d{4}"); }

    public boolean verifyPin(Account account, String enteredPin) {
        return account != null && enteredPin != null && Hasher.hash(enteredPin).equals(account.getPinHash());
    }

    public boolean changePin(String accountNumber, String oldPin, String newPin) {
        Account a = accountRepository.findById(accountNumber);
        if (a == null || !a.isActive() || !verifyPin(a, oldPin) || !isValidPin(newPin)) return false;
        a.updatePinHash(Hasher.hash(newPin));
        return accountRepository.update(a);
    }

    public boolean resetPin(String accountNumber, String newPin) {
        Account a = accountRepository.findById(accountNumber);
        if (a == null || !isValidPin(newPin)) return false;
        a.updatePinHash(Hasher.hash(newPin));
        return accountRepository.update(a);
    }
}
