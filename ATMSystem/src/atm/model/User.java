package atm.model;

import atm.util.Hasher;

public abstract class User {
    private final String userId;
    private final String username;
    private final String pinHash;

    public User(String userId, String username, String pinHash) {
        this.userId = userId;
        this.username = username;
        this.pinHash = pinHash;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public abstract String getRole();

    public boolean verifyPin(String rawPin) {
        return rawPin != null && Hasher.hash(rawPin).equals(pinHash);
    }
}
