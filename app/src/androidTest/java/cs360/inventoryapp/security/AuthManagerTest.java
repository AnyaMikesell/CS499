/*
 * FILE:AuthManagerTest.java
 *
 * PURPOSE: This file implements the AuthManagerTest class, which is responsible
 * for testing the functionality of the AuthManager class.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/11/2026
 * LAST REVISED: 12/12/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the authentication mechanisms.
 */

package cs360.inventoryapp.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.PasswordUtils;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.common.AuthResult;
import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.database.repositories.AuditLogRepository;
import cs360.inventoryapp.database.repositories.UserRepository;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

@RunWith(AndroidJUnit4.class)
public class AuthManagerTest {
    private InventoryRoomDatabase db;
    private UserDao userDao;
    private AuthManager authManager;
    private ExecutorService executorService;


    @Before
    public void createDb() {
        db = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().getTargetContext(), InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        userDao = db.userDao();

        // Insert valid user into DB to prevent audit log foreign key constraint error
        UserEntity user = new UserEntity("user123", UserRole.MANAGER, "Valid User", "pass_hash123", UserStatus.ACTIVE);
        userDao.createUser(user);
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SessionManager.startSession(userDao.getUserIdByEmployeeId("user123"), user.getRole());

        executorService = createSynchronousExecutorService();
        AuditLogRepository auditLogRepository = new AuditLogRepository(db.auditLogDao(), executorService);
        UserRepository userRepository = new UserRepository(userDao, auditLogRepository, executorService);
        authManager = new AuthManager(userRepository);
    }

    @After
    public void closeDb() {
        executorService.shutdownNow();
        SessionManager.clearSession();
        db.close();
    }

    // Create synchronous executor service; this prevents race conditions
    // This is necessary to ensure that users are retrieved for authentication prior to running authentication tests
    // since the db queries run on an asynchronous background thread
    private ExecutorService createSynchronousExecutorService() {
        return new AbstractExecutorService() {
            @Override
            public boolean awaitTermination(long timeout, TimeUnit unit) {
                return false;
            }

            @Override
            public boolean isShutdown() {
                return false;
            }

            @Override
            public boolean isTerminated() {
                return false;
            }

            @Override
            public void shutdown() {

            }

            @Override
            public List<Runnable> shutdownNow() {
                return Collections.emptyList();
            }

            @Override
            public void execute(Runnable command) {
                command.run();
            }
        };
    }

    // AuthManager should reject invalid passwords on log in
    @Test
    public void testAuthenticationRejectsInvalidPassword() {
        // Add user to db and activate account
        authManager.createAccountByAdmin("flash556", "Barry Allen", UserRole.MANAGER);
        authManager.activateUserAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        // Attempt to log in with invalid password
        AuthResult result = authManager.login("flash556", "invalidPassword");

        // Verify that login failed
        assertFalse(result.isSuccess());
        assertEquals("Incorrect password.", result.getMessage());
    }

    // AuthManager should accept valid password
    @Test
    public void testAuthenticationAcceptsValidPassword() {
        // Add user to db
        authManager.createAccountByAdmin("flash556", "Barry Allen", UserRole.MANAGER);
        authManager.activateUserAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        // Attempt to log in with valid password
        AuthResult result = authManager.login("flash556", "123_THE_FLASH");

        // Verify that login was successful
        assertTrue(result.isSuccess());
    }

    // AuthManager should lock account after 5 failed login attempts
    @Test
    public void testAuthenticationLocksAccountAfter5FailedAttempts() {
        // Add user to db
        authManager.createAccountByAdmin("flash556", "Barry Allen", UserRole.MANAGER);
        authManager.activateUserAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        // Attempt to log in with invalid password 5 times
        AuthResult result = null;
        for (int i = 0; i < 5; i++) {
            result = authManager.login("flash556", "invalidPassword");
        }

        // Verify that account is locked
        assertFalse(result.isSuccess());
        assertEquals("Login failed too many times. Account is locked.", result.getMessage());
    }

    // AuthManager should permanently lock account after 25 consecutive failed login attempts
    @Test
    public void testAuthenticationPermanentlyLocksAccountAfter25FailedAttempts() {
        // Add user to db
        authManager.createAccountByAdmin("lockedUser", "Locked User", UserRole.MANAGER);
        authManager.activateUserAccount("lockedUser", "Locked User", "LockedUser", "LockedUser");

        // Set lockout count to 4
        userDao.setLockoutCount(userDao.getUserForAuthentication("lockedUser").getId(), 4);

        // Attempt to log in with invalid password for a 25th time (requires another 5 consecutive failed login attempts)
        AuthResult result = null;

        for (int i = 0; i < 5; i++) {
            result = authManager.login("lockedUser", "invalidPassword");
        }

        // Verify that account is permanently locked
        assertFalse(result.isSuccess());
        // Confirm message of permanent lock
        assertEquals("Too many failed login attempts. Account is permanently locked.", result.getMessage());
        // Confirm that account is permanently locked
        assertEquals(UserStatus.ACCOUNT_PERMANENTLY_LOCKED, userDao.getUserForAuthentication("lockedUser").getStatus());
    }

    // AuthManager should prevent PENDING_HIRE from logging in
    @Test
    public void testAuthenticationRejectsPendingHire() {
        // Add user to db
        authManager.createAccountByAdmin("mrsflash556", "Iris West-Allen", UserRole.ASSOCIATE);

        // Attempt to log in with invalid password
        AuthResult result = authManager.login("mrsflash556", "mrsflash556");

        // Verify that login failed
        assertFalse(result.isSuccess());
        assertEquals("User account is not active.", result.getMessage());
    }

    // AuthManager should block initial account creation activity if users already exist
    @Test
    public void testAuthenticationBlocksInitialAccountCreationIfUsersExist() {
        // Add user to db
        authManager.createAccountByAdmin("flash556", "Barry Allen", UserRole.MANAGER);
        authManager.activateUserAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        // Attempt to create initial account
        boolean result = authManager.createInitialAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        // Verify that account creation failed
        assertFalse(result);
    }

    // AuthManager should allow initial account creation activity if no users exist
    @Test
    public void testAuthenticationAllowsInitialAccountCreationIfNoUsersExist() {
        // Delete active user
        userDao.deleteUserByEmployeeId("user123");

        // Attempt to create initial account
        boolean result = authManager.createInitialAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        // Verify that account creation succeeded
        assertTrue(result);
    }

    // AuthManager should be utilizing hashed passwords via BCrypt; verify this is working
    @Test
    public void testAuthenticationHashesPasswords() {
        // Add user to db
        authManager.createAccountByAdmin("flash556", "Barry Allen", UserRole.MANAGER);
        authManager.activateUserAccount("flash556", "Barry Allen", "123_THE_FLASH", "123_THE_FLASH");

        String passwordHash = userDao.getPasswordHashByEmployeeId("flash556");

        // Verify that password hash is not null
        assertNotNull(passwordHash);
        // Verify that password hash is not the same as raw password
        assertNotEquals("123_THE_FLASH", passwordHash);

        // Verify that password hash is valid
        assertTrue(PasswordUtils.verifyPassword("123_THE_FLASH", passwordHash));
    }

    // Verify logout functionality is working
    @Test
    public void testLogoutFunctionality() {
        assertTrue(SessionManager.isLoggedIn());
        authManager.logout();
        assertFalse(SessionManager.isLoggedIn());
    }

}
