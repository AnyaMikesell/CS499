package cs360.inventoryapp.authentication;

import android.content.Context;
import android.content.SharedPreferences;

import cs360.inventoryapp.enums.UserRole;

// Manages current session by identifying the user and managing logins, logouts, and userId and role accessor methods.
public class SessionManager {
    private static final String PREF_NAME = "UserSessionPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "role";

    private static long userId = -1L;
    private static UserRole role = null;
    private static SharedPreferences prefs = null;

    public static void init(Context context) {
        if (prefs == null && context != null) {
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
        if (userId == -1L && prefs != null) {
            userId = prefs.getLong(KEY_USER_ID, -1L);
            String roleName = prefs.getString(KEY_ROLE, null);
            if (roleName != null) {
                role = UserRole.valueOf(roleName);
            }
        }
    }

    // Start session (log in)
    public static void startSession(long id, UserRole userRole) {
        userId = id;
        role = userRole;

        if (prefs != null) {
            prefs.edit()
                    .putLong(KEY_USER_ID, id)
                    .putString(KEY_ROLE, userRole.name())
                    .apply();
        }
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