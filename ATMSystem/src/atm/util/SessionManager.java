package atm.util;

import atm.model.User;

/** Holds the logged-in user so screens don't pass it around. */
public final class SessionManager {
    private static User currentUser;
    private SessionManager() {}

    public static void setCurrentUser(User u) { currentUser = u; }
    public static User getCurrentUser() { return currentUser; }
    public static void clear() { currentUser = null; }
    public static boolean isRole(String role) {
        return currentUser != null && currentUser.getRole().equals(role);
    }
}
