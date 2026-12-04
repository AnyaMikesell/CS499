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
        UserEntity user = new UserEntity(
                "EMP001", UserRole.MANAGER, "Jane Doe", "hashed_pw_1", UserStatus.ACTIVE
        );
        userDao.createUser(user);

        UserEntity byEmpId = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByEmployeeId("EMP001"));
        assertNotNull(byEmpId);
        assertEquals("Jane Doe", byEmpId.getName());
        assertEquals(UserRole.MANAGER, byEmpId.getRole());
        assertEquals(UserStatus.ACTIVE, byEmpId.getStatus());
        assertEquals(UserOnlineStatus.OFFLINE, byEmpId.isOnline());

        UserEntity byUserId = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByUserId(byEmpId.getId()));
        assertNotNull(byUserId);
        assertEquals("EMP001", byUserId.getEmployeeId());
    }

    @Test(expected = SQLiteConstraintException.class)
    public void createDuplicateEmployeeId_throwsConstraintException() {
        userDao.createUser(new UserEntity("EMP-DUP", UserRole.ASSOCIATE, "User A", "hashA", UserStatus.ACTIVE));
        // Unique index on employee_id should reject duplicate inserts
        userDao.createUser(new UserEntity("EMP-DUP", UserRole.MANAGER, "User B", "hashB", UserStatus.ACTIVE));
    }

    @Test
    public void authenticationLookups_returnExpectedUserAndPasswordHash() {
        userDao.createUser(new UserEntity("EMP002", UserRole.ASSOCIATE, "Bob Smith", "secret_hash_xyz", UserStatus.ACTIVE));

        UserEntity authUser = userDao.getUserForAuthentication("EMP002");
        assertNotNull(authUser);
        assertEquals("Bob Smith", authUser.getName());

        UserEntity authById = userDao.getUserForAuthenticationByUserId(authUser.getId());
        assertNotNull(authById);
        assertEquals("EMP002", authById.getEmployeeId());

        String hash = userDao.getPasswordHashByEmployeeId("EMP002");
        assertEquals("secret_hash_xyz", hash);
    }

    @Test
    public void activateAndUpdateUser_modifiesAccountFields() throws Exception {
        userDao.createUser(new UserEntity("EMP003", UserRole.ASSOCIATE, "Pending User", "temp_hash", UserStatus.PENDING_HIRE));
        UserEntity created = userDao.getUserForAuthentication("EMP003");

        // Activate account with updated password and status
        created.setPasswordHash("real_user_hash");
        created.setStatus(UserStatus.ACTIVE);
        userDao.activateUser(created);

        UserEntity activated = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByEmployeeId("EMP003"));
        assertEquals(UserStatus.ACTIVE, activated.getStatus());
        assertEquals("real_user_hash", activated.getPasswordHash());

        // Update name via updateUser
        activated.setName("Activated User");
        userDao.updateUser(activated);

        UserEntity updated = LiveDataTestUtil.getOrAwaitValue(userDao.getUserByEmployeeId("EMP003"));
        assertEquals("Activated User", updated.getName());
    }

    @Test
    public void updateOnlineStatusRoleAndSoftDelete() {
        userDao.createUser(new UserEntity("EMP004", UserRole.ASSOCIATE, "Sam", "hash", UserStatus.ACTIVE));
        long userId = userDao.getUserForAuthentication("EMP004").getId();

        userDao.updateUserOnlineStatus(userId, UserOnlineStatus.ONLINE);
        assertEquals(UserOnlineStatus.ONLINE, userDao.getUserForAuthenticationByUserId(userId).isOnline());

        userDao.updateUserRole(userId, UserRole.MANAGER);
        assertEquals(UserRole.MANAGER, userDao.getUserForAuthenticationByUserId(userId).getRole());

        userDao.removeUser(userId, UserStatus.PENDING_FIRE);
        assertEquals(UserStatus.PENDING_FIRE, userDao.getUserForAuthenticationByUserId(userId).getStatus());
    }

    @Test
    public void lockoutTracking_updatesAttemptsCountAndLockedUntil() {
        userDao.createUser(new UserEntity("EMP005", UserRole.ASSOCIATE, "Locked User", "hash", UserStatus.ACTIVE));
        long userId = userDao.getUserForAuthentication("EMP005").getId();
        Instant lockExpiration = Instant.now().plus(15, ChronoUnit.MINUTES);

        userDao.setLoginAttempts(userId, 3);
        userDao.setLockoutCount(userId, 1);
        userDao.setLockedUntil(userId, lockExpiration);

        UserEntity lockedUser = userDao.getUserForAuthenticationByUserId(userId);
        assertEquals(3, lockedUser.getLoginAttempts());
        assertEquals(1, lockedUser.getLockoutCount());
        assertNotNull(lockedUser.getLockedUntil());
        assertEquals(lockExpiration.toEpochMilli(), lockedUser.getLockedUntil().toEpochMilli());
    }

    @Test
    public void deleteUserByEmployeeId_removesUser() throws Exception {
        userDao.createUser(new UserEntity("EMP006", UserRole.ASSOCIATE, "Temp", "hash", UserStatus.ACTIVE));
        assertEquals(1, LiveDataTestUtil.getOrAwaitValue(userDao.getUserList()).size());

        userDao.deleteUserByEmployeeId("EMP006");
        assertTrue(LiveDataTestUtil.getOrAwaitValue(userDao.getUserList()).isEmpty());
    }

    @Test
    public void getManagerDashboardMetrics_countsStatusesOnlineAndRecentAudits() throws Exception {
        Instant now = Instant.now();

        // 1. Online active user
        userDao.createUser(new UserEntity("MGR1", UserRole.MANAGER, "Manager", "h1", UserStatus.ACTIVE));
        long mgrId = userDao.getUserForAuthentication("MGR1").getId();
        userDao.updateUserOnlineStatus(mgrId, UserOnlineStatus.ONLINE);

        // 2. Pending hire user (offline)
        userDao.createUser(new UserEntity("NEW1", UserRole.ASSOCIATE, "New Hire", "h2", UserStatus.PENDING_HIRE));

        // 3. Pending fire user (offline)
        userDao.createUser(new UserEntity("FIRE1", UserRole.ASSOCIATE, "Leaving", "h3", UserStatus.PENDING_FIRE));

        // 4. One recent audit log (within 7 days) + one old audit log (10 days ago)
        auditLogDao.createAuditLog(new AuditLogEntity(mgrId, "LOGIN", "Recent login", now.minus(1, ChronoUnit.DAYS)));
        auditLogDao.createAuditLog(new AuditLogEntity(mgrId, "LOGIN", "Old login", now.minus(10, ChronoUnit.DAYS)));

        ManagerDashboardMetrics metrics = LiveDataTestUtil.getOrAwaitValue(
                userDao.getManagerDashboardMetrics(InventoryConfig.getWeekAgo()
        ));

        assertEquals(1, metrics.getPendingHiresCount());
        assertEquals(1, metrics.getPendingFiresCount());
        assertEquals(1, metrics.getOnlineUsersCount());
        assertEquals(1, metrics.getRecentAuditsCount());
    }
}
