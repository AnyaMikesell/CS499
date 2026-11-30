package cs360.inventoryapp.authentication;

import android.content.Context;
import android.util.Log;


import cs360.inventoryapp.BuildConfig;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.permissions.UserRole;

public class AuthManager {
    private final InventoryDatabase db;

    public AuthManager(Context context) {
        db = new InventoryDatabase(context);
    }

    // Method to retrieve user for debugging purposes
    public InventoryDatabase.InventoryUser getUser(String employeeId) {
        return db.getUserByEmployeeId(employeeId);
    }

    // Method to handle logins
    public boolean login(String employeeId, String password) {

        // Allow test account only in debug builds
        // UPDATED: Replaced hardcoded test credentials with environment variables
        if (BuildConfig.DEBUG) {
            String testId = BuildConfig.TEST_ID;
            String testPassword = BuildConfig.TEST_PASSWORD;
            if (employeeId.equals(testId) && password.equals(testPassword)) {
                SessionManager.startSession(-1, UserRole.ADMIN);
                return true;
            }
        }

        // Get user from the InventoryDatabase
        InventoryDatabase.InventoryUser user = getUser(employeeId);

        // Returns false if user doesn't exist
        if (user == null) return false;

        // Check user account status
        if (!user.getStatus().equals(InventoryDatabase.UserStatus.ACTIVE.name())) {
            return false;
        }

        // Verify user password
        // Returns false if password doesn't match
        if (!PasswordUtils.verifyPassword(password, db.getPasswordHashByEmployeeId(employeeId))) return false;

        // Update user's online status
        if (db.updateUserOnlineStatus(user, InventoryDatabase.UserOnlineStatus.ONLINE)) {
            user.setOnline(InventoryDatabase.UserOnlineStatus.ONLINE);
            // Start session
            SessionManager.startSession(user.getId(), user.getRole());
            return true;
        }
        return false;
    }

    // Method to handle account creation
    public boolean createAccountByAdmin(String employeeId, String fullName, UserRole role) {
        long userId;

        // Verify that all required fields are filled in
        if (employeeId == null || employeeId.isEmpty()) return false;
        if (fullName == null || fullName.isEmpty()) return false;
        if (role == null) return false;

        // Check to ensure user does not already exist
        InventoryDatabase.InventoryUser user = db.getUserByEmployeeId(employeeId);
        if (user != null) return false;

        // Call createUserByAdmin database method
        userId = db.createUserByAdmin(employeeId, fullName, role);

        // Returns false if userId doesn't exist/or method fails
        if (userId == -1) return false;

        return true;
    }

    // Method to handle account activation
    public boolean activateUserAccount(String employeeId, String name, String password, String verifyPassword) {
        // Verify that all required fields are filled in
        if (employeeId == null || employeeId.isEmpty())  return false;
        if (name == null || name.isEmpty()) return false;
        if (password == null || password.isEmpty()) return false;
        if (verifyPassword == null || verifyPassword.isEmpty()) return false;

        // Get user from the InventoryDatabase
        InventoryDatabase.InventoryUser user = getUser(employeeId);

        // Returns false if user doesn't exist
        if (user == null) return false;

        // Verify the name fields match
        if (!user.getName().equalsIgnoreCase(name.trim())) return false;

        // Check user account status -- should be PENDING when activating an account
        if (!user.getStatus().equals(InventoryDatabase.UserStatus.PENDING.name())) return false;

        // Verify user password inputs match
        if (!password.equals(verifyPassword)) return false;

        // Encrypt the password before storing
        String hash = PasswordUtils.hashPassword(password);

        // Call the activateUserAccount() method
        boolean isActivated = db.activateUserAccountByUser(employeeId, hash);

        // Returns false if activation fails
        if (!isActivated) return false;

        // Start session with automatic login
        SessionManager.startSession(user.getId(), user.getRole());

        return true;
    }

    // Method to handle logging out
    public void logout() {
        // Allow test account only in debug builds
        // Remove test account from db upon logging out to
        // enables repeated testing of createAccount functionality.
        // UPDATED: Replaced hardcoded test credentials with environment variables
        if (BuildConfig.DEBUG && SessionManager.isLoggedIn()) {
            String testCreateAccount = BuildConfig.TEST_CREATE_ID;
            String testUserName = BuildConfig.TEST_CREATE_NAME;
            long userId = SessionManager.getUserId();
            InventoryDatabase.InventoryUser user = db.getUserByUserId(userId);
            // Ensure the correct test account is being removed from the db
            if (user.getEmployeeId().equals(testCreateAccount) && user.getName().equals(testUserName) &&
                    user.getRole().equals(UserRole.ASSOCIATE)) {
                // Delete test account
                db.resetTestAccount();
                SessionManager.clearSession();
                return;
            }
        }

        // Verify that user is logged in before initiating log out process
        if (SessionManager.isLoggedIn()) {
            // Get user from the InventoryDatabase
            InventoryDatabase.InventoryUser user = db.getUserByUserId(SessionManager.getUserId());
            // Update user's online status to offline
            if (db.updateUserOnlineStatus(user, InventoryDatabase.UserOnlineStatus.OFFLINE)) {
                user.setOnline(InventoryDatabase.UserOnlineStatus.OFFLINE);
                // Clear session and log out user
                SessionManager.clearSession();
            }
        }
    }
}
