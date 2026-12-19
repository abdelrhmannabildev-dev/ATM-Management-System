package atm.service;

import atm.model.Account;
import atm.model.Admin;
import atm.model.Customer;
import atm.model.User;
import atm.repository.AccountRepository;
import atm.util.Hasher;
import atm.util.SessionManager;

/** Failure convention: login methods return null when credentials are wrong or the account is inactive. */
public class AuthService {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PIN = "1234";   // demo credentials (hashed in memory)

    private final AccountRepository accountRepository;
    private final Admin admin = new Admin("A1", ADMIN_USERNAME, Hasher.hash(ADMIN_PIN));

    public AuthService(AccountRepository repo) { this.accountRepository = repo; }

    public Customer login(String accountNumber, String pin) {
        if (accountNumber == null || pin == null) return null;
        Account a = accountRepository.findById(accountNumber.trim());
        if (a == null || !a.isActive()) return null;
        Customer c = new Customer(a.getCustomerId(), a.getCustomerName(), a.getPinHash(), a.getAccountNumber());
        if (!c.verifyPin(pin)) return null;
        SessionManager.setCurrentUser(c);
        return c;
    }

    public Admin adminLogin(String username, String pin) {
        if (username == null || !ADMIN_USERNAME.equals(username.trim()) || !admin.verifyPin(pin)) return null;
        SessionManager.setCurrentUser(admin);
        return admin;
    }

    public void logout() { SessionManager.clear(); }

    public boolean hasRole(User user, String requiredRole) {
        return user != null && user.getRole().equals(requiredRole);
    }
}
