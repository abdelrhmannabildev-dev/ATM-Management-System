package atm.model;

public class Admin extends User {
    public Admin(String userId, String username, String pinHash) { super(userId, username, pinHash); }
    @Override public String getRole() { return "ADMIN"; }
}
