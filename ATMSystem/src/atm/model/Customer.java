package atm.model;

public class Customer extends User {
    private final String accountNumber;

    public Customer(String userId, String username, String pinHash, String accountNumber) {
        super(userId, username, pinHash);
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() { return accountNumber; }
    @Override public String getRole() { return "CUSTOMER"; }
}
