/*
 * FILE: AuthManager.java
 *
 * PURPOSE: This file implements the AuthManager class, which is responsible for
 * managing the authentication logic.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 4/02/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Manage authentication actions.
 * - Handle user logins.
 * - Handle account creation.
 * - Handle account activation.
 * - Handle log out functionality.
 */

package cs360.inventoryapp.authentication;


import android.util.Log;

import java.time.Duration;
import java.time.Instant;

import cs360.inventoryapp.BuildConfig;
import cs360.inventoryapp.common.AuthResult;
import cs360.inventoryapp.common.DatabaseResult;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.database.repositories.UserRepository;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

public class AuthManager {
    private final UserRepository repository;
    private static final int MAX_LOGIN_ATTEMPTS = 5;

    public AuthManager(UserRepository repository) {
        this.repository = repository;
        createTestAccount();
    }

    // Method to handle user logins
    public AuthResult login(String employeeId, String password) {
        // Allow test account only in debug builds
        // UPDATED: Replaced hardcoded test credentials with environment variables
        if (BuildConfig.DEBUG) {
            String testId = BuildConfig.TEST_ID;
            String testPassword = BuildConfig.TEST_PASSWORD;
            if (employeeId.equals(testId) && password.equals(testPassword)) {
                SessionManager.startSession(-1, UserRole.ADMIN);
                return AuthResult.success(null);
            }
        }

        // Attempt to retrieve user and verify password
        try {
            // Ensure user account exists by querying db and verifying success
            DatabaseResult<UserEntity> userResult = repository
                    .getUserForAuthentication(employeeId)
                    .get();

            if (!userResult.isSuccess()) {
                return AuthResult.failure("User account not found.");
            }

            // Get user account from query result
            UserEntity user = userResult.getData();

            // Check if account is null
            if (user == null) {
                return AuthResult.failure("User account not found.");
            }

            // Ensure user account is active
            // Each user can only have one status, so this also verifies that the account
            // is not permanently locked.
            if (user.getStatus() != UserStatus.ACTIVE) {
                return AuthResult.failure("User account is not active.");
            }

            // Check if account is locked and handle it accordingly
            if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
                return AuthResult.failure("Account is temporarily locked. Please try again later.");
            }
            else if (user.getLockedUntil() != null && user.getLockedUntil().isBefore(Instant.now())) {
                // If lockout duration has expired, reset user's lockout status
                user.setLockedUntil(null);
                repository.updateUser(user);
            }

            // Retrieve stored password hash from db
            DatabaseResult<String> passwordHashResult = repository
                    .getPasswordHashByEmployeeId(employeeId)
                    .get();

            // Check if password hash query was successful
            if (!passwordHashResult.isSuccess()) {
                return AuthResult.failure("Failed to retrieve password.");
            }

            // Verify passwords match
            boolean verified = PasswordUtils.verifyPassword(password, passwordHashResult.getData());

            // Handle invalid login attempts
            if (!verified) {
                int loginAttempts = user.getLoginAttempts() + 1;
                // Update in memory user object
                user.setLoginAttempts(loginAttempts);
                // Update db user object
                repository.setLoginAttempts(user.getId(), loginAttempts);

                // Check if failed login attempts count exceeds the maximum limit
                if (loginAttempts >= MAX_LOGIN_ATTEMPTS) {
                    // Lock user account
                    handleAccountLockout(user);

                    if (user.getStatus() == UserStatus.ACCOUNT_PERMANENTLY_LOCKED) {
                        return AuthResult.failure("Too many failed login attempts. Account is permanently locked.");
                    }

                    return AuthResult.failure("Login failed too many times. Account is locked.");
                }

                return AuthResult.failure("Incorrect password.");
            }

            // Upon successful login, reset user's login attempts, lock status, and lockout count
            user.setLoginAttempts(0);
            user.setLockedUntil(null);
            user.setLockoutCount(0);
            // Update user's online status
            user.setIsOnline(UserOnlineStatus.ONLINE);
            // Persist changes to database
            repository.updateUser(user);

            // Start session
            SessionManager.startSession(user.getId(), user.getRole());

            // Return successful authentication result
            return AuthResult.success(user);

        } catch (Exception e) {
            // Handle exceptions during login process
            return AuthResult.failure("Authentication Failure: An error occurred during login.");
        }
    }

    // Helper method to handle account lockout
    private void handleAccountLockout(UserEntity user) {
        // Lock user account and update login attempts
        Duration duration;

        // Get user's current number of consecutive failed login attempts
        int lockoutCount = user.getLockoutCount();

        // Determine duration of account lockout based on user's current
        // number of consecutive failed login lockouts.
        switch (lockoutCount) {
            case 0:
                // The first account lockout duration is 15 minutes
                duration = Duration.ofMinutes(15);
                break;
            case 1:
                // The second account lockout duration is 30 minutes
                duration = Duration.ofMinutes(30);
                break;
            case 2:
                // The third account lockout duration is 1 hour
                duration = Duration.ofHours(1);
                break;
            case 3:
                // The fourth account lockout duration is 24 hours
                duration = Duration.ofHours(24);
                break;
            default:
                // The fifth account lockout is permanent
                duration = null;
                break;
        }

        // Set user's account lockout duration accordingly
        if (duration != null) {
            user.setLockedUntil(Instant.now().plus(duration));
        }

        // If user has accumulated 5 consecutive account lockouts,
        // their account is permanently locked.
        // This is equivalent to 25 consecutive failed login attempts
        else {
            user.setStatus(UserStatus.ACCOUNT_PERMANENTLY_LOCKED);
        }

        // Update user's lockout count
        user.setLockoutCount(lockoutCount + 1);

        // Reset user's login attempts
        user.setLoginAttempts(0);

        // Persist changes to database
        repository.updateUser(user);
    }

    // Debug test account creation
    // Updated: Replaced hardcoded test credentials with environment variables
    public void createTestAccount() {
        if (BuildConfig.DEBUG) {
            // Check if the test user is already there before trying to create it
            try {
                DatabaseResult<UserEntity> userResult = repository.getUserForAuthentication(BuildConfig.TEST_CREATE_ID).get();
                // If query was successful, then test account already exists in db, return
                if (userResult.isSuccess() && userResult.getData() != null) {
                    return;
                }
            } catch (Exception e) {
                return;
            }
        }
        // Add fake user to test account creation
        createAccountByAdmin(BuildConfig.TEST_CREATE_ID, BuildConfig.TEST_CREATE_NAME, UserRole.ASSOCIATE);
    }

    // Method to handle account creation
    public void createAccountByAdmin(String employeeId, String fullName, UserRole role) {
        // Verify that all required fields are filled in
        if (employeeId == null || employeeId.isEmpty()) return;
        if (fullName == null || fullName.isEmpty()) return;
        if (role == null) return;

        // Check to ensure user does not already exist
        try {
            DatabaseResult<UserEntity> userResult = repository.getUserForAuthentication(employeeId).get();
            if (!userResult.isSuccess() || userResult.getData() != null) {
                return;
            }
            else {
                // Create new user account
                // Newly created user account passwords are set to employeeId
                String passwordHash = PasswordUtils.hashPassword(employeeId);
                UserEntity user = new UserEntity(employeeId, role, fullName, passwordHash, UserStatus.PENDING_HIRE);
                repository.createUser(user);
            }
        } catch (Exception e) {
            Log.e("AuthManager", "Error creating test account", e);
        }
    }

    // Method to handle account activation
    public boolean activateUserAccount(String employeeId, String name, String password, String verifyPassword) {
        // Verify that all required fields are filled in
        if (employeeId == null || employeeId.isEmpty())  return false;
        if (name == null || name.isEmpty()) return false;
        if (password == null || password.isEmpty()) return false;
        if (verifyPassword == null || verifyPassword.isEmpty()) return false;

        // Get user from the InventoryDatabase
        try {
            DatabaseResult<UserEntity> userResult = repository.getUserForAuthentication(employeeId).get();

            // Check if query was successful
            if (!userResult.isSuccess()) {
                return false;
            }

            // Get user account from query result
            UserEntity user = userResult.getData();

            // Check if account is null; if it is, user account doesn't exist
            if (user == null) {
                return false;
            }

            // Verify provided data matches stored data
            if (!user.getName().equalsIgnoreCase(name.trim())) return false;

            // Verify account status is PENDING_HIRE (only new hires with existing PENDING_HIRE
            // accounts can activate an account)
            if (user.getStatus() != UserStatus.PENDING_HIRE) return false;

            // Verify password inputs match
            if (!password.equals(verifyPassword)) return false;

            // Hash password before storing
            String hash = PasswordUtils.hashPassword(password);
            user.setPasswordHash(hash);

            // Update user's status to ACTIVE
            user.setStatus(UserStatus.ACTIVE);
            user.setIsOnline(UserOnlineStatus.ONLINE);
            repository.activateUser(user);

            // Start session with automatic login
            SessionManager.startSession(user.getId(), user.getRole());

            return true;
        }
        catch (Exception e) {
            return false;
        }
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

            try {
                // Get current user
                DatabaseResult<UserEntity> userResult = repository.getUserForAuthenticationByUserId(userId).get();
                if (!userResult.isSuccess()) { return; }

                UserEntity user = userResult.getData();

                // Ensure the correct test account is being removed from the db
                if (user != null &&
                        user.getEmployeeId().equals(testCreateAccount) &&
                        user.getName().equals(testUserName) &&
                        user.getRole().equals(UserRole.ASSOCIATE)) {
                    // Delete test account
                    repository.deleteUserByEmployeeId(testCreateAccount);
                    // Clear session and log out user
                    SessionManager.clearSession();
                    return;
                }
            } catch (NullPointerException e) {
                return;
            } catch (Exception e) {
                // Handle any other exceptions during logout process
                return;
            }
        }

        // Verify that user is logged in before initiating log out process
        if (SessionManager.isLoggedIn()) {
            // Get user from the InventoryDatabase
            UserEntity user = repository.getUserByUserId(SessionManager.getUserId()).getValue();
            // Update user's online status to offline
            if (user != null) {
                repository.updateUserOnlineStatus(user.getId(), UserOnlineStatus.OFFLINE);
            }
            // Clear session and log out user
            SessionManager.clearSession();
        }
    }
}
