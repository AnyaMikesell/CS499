package cs360.inventoryapp.authentication;

import cs360.inventoryapp.permissions.UserRole;

// Manages current session by identifying the user and managing logins, logouts, and userId and role accessor methods.
public class SessionManager {

    private static long userId;
    private static UserRole role;

    // Start session (log in)
    public static void startSession(long id, UserRole userRole) {
        userId = id;
        role = userRole;
    }

    // Accessor method to get current user ID
    public static long getUserId() {
        return userId;
    }

    // Accessor method to get current user Role
    public static UserRole getRole() {
        return role;
    }

    // Verifies user is logged in before actions are taken
    public static boolean isLoggedIn() {
        return userId != -1;
    }

    // End session (logout)
    public static void clearSession() {
        userId = -1;
        role = null;
    }
}