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
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Manage authentication actions.
 * - Handle user logins.
 * - Handle account creation.
 * - Handle account activation.
 * - Handle log out functionality.
 */

package cs360.inventoryapp.authentication;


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
    private int loginAttempts = 0;
    private boolean isLocked = false;

    public AuthManager(UserRepository repository) {
        this.repository = repository;
    }

    // Method to handle user logins
    public AuthResult login(String employeeId, String password) {
        // Check if account is locked and handle it accordingly
        if (isLocked) {
            return AuthResult.failure("Account is temporarily locked. Please try again later.");
        }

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
                return AuthResult.failure(userResult.getErrorMessage());
            }

            // Get user account from query result
            UserEntity user = userResult.getData();

            // Check if account is null
            if (user == null) {
                return AuthResult.failure("User account not found.");
            }

            // Ensure user account is active
            if (user.getStatus() != UserStatus.ACTIVE) {
                return AuthResult.failure("User account is not active.");
            }

            // Retrieve stored password hash from db
            DatabaseResult<String> passwordHashResult = repository
                    .getPasswordHashByEmployeeId(employeeId)
                    .get();

            // Check if password hash query was successful
            if (!passwordHashResult.isSuccess()) {
                return AuthResult.failure(passwordHashResult.getErrorMessage());
            }

            // Verify passwords match
            boolean verified = PasswordUtils.verifyPassword(password, passwordHashResult.getData());

            // Handle invalid login attempt
            if (!verified) {
                loginAttempts++;

                // Check if failed login attempts count exceeds the maximum limit
                if (loginAttempts >= MAX_LOGIN_ATTEMPTS) {
                    isLocked = true;
                    return AuthResult.failure("Login failed too many times. Account is locked.");
                }

                return AuthResult.failure("Incorrect password.");
            }

            // Upon successful login, reset login attempts and lock status
            loginAttempts = 0;
            isLocked = false;

            // Update user's online status upon successful login
            repository.updateUserOnlineStatus(user.getId(), UserOnlineStatus.ONLINE);

            // Start session
            SessionManager.startSession(user.getId(), user.getRole());

            // Return successful authentication result
            return AuthResult.success(user);

        } catch (Exception e) {
            // Handle exceptions during login process
            return AuthResult.failure("Authentication Failure: An error occurred during login.");
        }
    }

    // Method to handle account creation
    public boolean createAccountByAdmin(String employeeId, String fullName, UserRole role) {
        // Verify that all required fields are filled in
        if (employeeId == null || employeeId.isEmpty()) return false;
        if (fullName == null || fullName.isEmpty()) return false;
        if (role == null) return false;

        // Check to ensure user does not already exist
        try {
            DatabaseResult<UserEntity> userResult = repository.getUserForAuthentication(employeeId).get();
            if (!userResult.isSuccess() || userResult.getData() != null) {
                return false;
            }
            else {
                // Create new user account
                // Newly created user account passwords are set to employeeId
                String passwordHash = PasswordUtils.hashPassword(employeeId);
                UserEntity user = new UserEntity(employeeId, role, fullName, passwordHash, UserStatus.PENDING_HIRE);
                repository.createUser(user);
                return true;
            }
        } catch (Exception e) {
            return false;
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
