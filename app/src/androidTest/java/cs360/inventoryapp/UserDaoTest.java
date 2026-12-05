/*
 * FILE: UserDaoTest.java
 *
 * PURPOSE: This file implements the UserDaoTest class, which is responsible
 * for testing the functionality of the UserDao class.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/04/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the UserDao Room database interface.
 * - Ensure that the UserDao queries are working correctly.
 */

package cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import cs360.inventoryapp.config.InventoryConfig;
import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.dao.AuditLogDao;
import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.AuditLogEntity;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.database.models.ManagerDashboardMetrics;
import cs360.inventoryapp.enums.ActionType;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

@RunWith(AndroidJUnit4.class)
public class UserDaoTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private InventoryRoomDatabase db;
    private UserDao userDao;
    private AuditLogDao auditLogDao;

    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        userDao = db.userDao();
        auditLogDao = db.auditLogDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void createUserAndRetrieveByEmployeeIdAndUserId() throws Exception {
        // Create new user entity and insert into database
        UserEntity user = new UserEntity(
                "employee1", UserRole.MANAGER, "Name", "password", UserStatus.ACTIVE
        );
        userDao.createUser(user);

        // Get user by employeeId and verify success of query
        UserEntity byEmployeeId = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByEmployeeId("employee1"));
        assertNotNull(byEmployeeId);
        assertEquals("Name", byEmployeeId.getName());
        assertEquals(UserRole.MANAGER, byEmployeeId.getRole());
        assertEquals(UserStatus.ACTIVE, byEmployeeId.getStatus());
        assertEquals(UserOnlineStatus.OFFLINE, byEmployeeId.isOnline());

        // Get user by userId and verify success of query
        UserEntity byUserId = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByUserId(byEmployeeId.getId()));
        assertNotNull(byUserId);
        assertEquals("employee1", byUserId.getEmployeeId());
    }

    @Test(expected = SQLiteConstraintException.class)
    public void createDuplicateEmployeeIdThrowsConstraintException() {
        // Create two users with the same employeeId
        userDao.createUser(new UserEntity("DUPLICATE123", UserRole.ASSOCIATE, "User 1", "hash1", UserStatus.ACTIVE));
        // Unique index on employeeId should reject duplicate inserts
        userDao.createUser(new UserEntity("DUPLICATE123", UserRole.MANAGER, "User 2", "hash2", UserStatus.ACTIVE));
    }

    // Test the getUserForAuthentication query
    @Test
    public void authenticationLookups() {
        // Create two users with different employee IDs
        userDao.createUser(new UserEntity("123ABC", UserRole.ASSOCIATE, "Bob Smith", "pass123", UserStatus.ACTIVE));

        // Get user
        UserEntity authUser = userDao.getUserForAuthentication("123ABC");
        // Verify correct user was returned
        assertNotNull(authUser);
        assertEquals("Bob Smith", authUser.getName());

        // Get user by user ID
        UserEntity authById = userDao.getUserForAuthenticationByUserId(authUser.getId());
        // Verify correct user was returned
        assertNotNull(authById);
        assertEquals("123ABC", authById.getEmployeeId());

        // Get password hash and verify it matches the expected value
        String hash = userDao.getPasswordHashByEmployeeId("123ABC");
        assertEquals("pass123", hash);
    }

    // Test the activateUser query
    @Test
    public void activateAndUpdateUser() throws Exception {
        // Create a new associate account with status PENDING_HIRE
        userDao.createUser(new UserEntity("789ABC", UserRole.ASSOCIATE, "Pending User", "myPassword", UserStatus.PENDING_HIRE));
        UserEntity created = userDao.getUserForAuthentication("789ABC");

        // Activate account with updated password and status
        created.setPasswordHash("real_user_hash");
        created.setStatus(UserStatus.ACTIVE);
        userDao.activateUser(created);

        // Verify status and password hash were updated
        UserEntity activated = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByEmployeeId("789ABC"));
        assertEquals(UserStatus.ACTIVE, activated.getStatus());
        assertEquals("real_user_hash", activated.getPasswordHash());

        // Update name via updateUser query
        activated.setName("Activated User");
        userDao.updateUser(activated);

        // Verify name was updated
        UserEntity updated = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByEmployeeId("789ABC"));
        assertEquals("Activated User", updated.getName());
    }

    // Test the updateOnlineStatus, updateRole, and removeUser queries
    @Test
    public void updateOnlineStatusRoleAndSoftDelete() {
        // Create a new associate account with status ACTIVE
        userDao.createUser(new UserEntity("employee2", UserRole.ASSOCIATE, "Fired", "password", UserStatus.ACTIVE));
        long userId = userDao.getUserForAuthentication("employee2").getId();

        // Update online status and role
        userDao.updateUserOnlineStatus(userId, UserOnlineStatus.ONLINE);
        assertEquals(UserOnlineStatus.ONLINE, userDao.getUserForAuthenticationByUserId(userId).isOnline());

        userDao.updateUserRole(userId, UserRole.MANAGER);
        assertEquals(UserRole.MANAGER, userDao.getUserForAuthenticationByUserId(userId).getRole());

        // Soft delete the user (repository sets status to DE-ACTIVATED)
        userDao.removeUser(userId, UserStatus.DEACTIVATED);
        assertEquals(UserStatus.DEACTIVATED, userDao.getUserForAuthenticationByUserId(userId).getStatus());
    }

    // Test the lockout tracking queries
    @Test
    public void lockoutTracking() {
        // Create a new associate account with status ACTIVE
        userDao.createUser(new UserEntity("employee5", UserRole.ASSOCIATE, "LockedOut", "password", UserStatus.ACTIVE));
        // Get userId
        long userId = userDao.getUserForAuthentication("employee5").getId();
        // Calculate lockout duration
        Instant lockExpiration = Instant.now().plus(15, ChronoUnit.MINUTES);

        // Set lockout tracking values
        userDao.setLoginAttempts(userId, 3);
        userDao.setLockoutCount(userId, 1);
        userDao.setLockedUntil(userId, lockExpiration);  // Set lockout duration

        // Get user
        UserEntity lockedUser = userDao.getUserForAuthenticationByUserId(userId);
        // Verify values were correctly set
        assertEquals(3, lockedUser.getLoginAttempts());
        assertEquals(1, lockedUser.getLockoutCount());
        assertNotNull(lockedUser.getLockedUntil());
        assertEquals(lockExpiration.toEpochMilli(), lockedUser.getLockedUntil().toEpochMilli());
    }

    // Test the deleteUserByEmployeeId query
    @Test
    public void deleteUserByEmployeeId() throws Exception {
        // Create a new associate account with status ACTIVE
        userDao.createUser(new UserEntity("employee007", UserRole.ASSOCIATE, "Harry", "Potter", UserStatus.ACTIVE));
        // There should be one user in the database
        assertEquals(1, LiveDataTestUtil.getOrAwaitValue(userDao.getUserList()).size());

        // Delete the user by employeeId
        userDao.deleteUserByEmployeeId("employee007");
        // There should now be zero users in the database
        assertTrue(LiveDataTestUtil.getOrAwaitValue(userDao.getUserList()).isEmpty());
    }

    // Test the ManagerDashboardMetrics query
    @Test
    public void getManagerDashboardMetrics() throws Exception {
        Instant now = Instant.now();

        // Create a new manager account with ACTIVE status
        userDao.createUser(new UserEntity("manager1", UserRole.MANAGER, "Manager", "h1", UserStatus.ACTIVE));
        long mgrId = userDao.getUserForAuthentication("manager1").getId();
        userDao.updateUserOnlineStatus(mgrId, UserOnlineStatus.ONLINE);

        // Create a new associate account with status PENDING_HIRE
        userDao.createUser(new UserEntity("NEW1", UserRole.ASSOCIATE, "New Hire", "h2", UserStatus.PENDING_HIRE));

        // Create a new associate account with status PENDING_FIRE
        userDao.createUser(new UserEntity("FIRE1", UserRole.ASSOCIATE, "New Fire", "h3", UserStatus.PENDING_FIRE));

        // Create one recent audit log and an older audit log to test queries
        auditLogDao.createAuditLog(new AuditLogEntity(mgrId, ActionType.USER_ADDED, "User Added", now.minus(1, ChronoUnit.DAYS)));
        auditLogDao.createAuditLog(new AuditLogEntity(mgrId, ActionType.USER_ADDED, "New User Created", now.minus(10, ChronoUnit.DAYS)));

        ManagerDashboardMetrics metrics = LiveDataTestUtil.getOrAwaitValue(
                userDao.getManagerDashboardMetrics(InventoryConfig.getWeekAgo()
        ));

        // There should only be one pending hire
        assertEquals(1, metrics.getPendingHiresCount());
        // There should only be one pending fire
        assertEquals(1, metrics.getPendingFiresCount());
        // There should only be one user currently marked as online
        assertEquals(1, metrics.getOnlineUsersCount());
        // There should only be one recent audit log from the last week
        assertEquals(1, metrics.getRecentAuditsCount());
    }
}
