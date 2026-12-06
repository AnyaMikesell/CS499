/*
 * FILE: AuditLogDaoTest.java
 *
 * PURPOSE: This file implements the AuditLogDaoTest class, which is responsible
 * for testing the functionality of the AuditLogDao class.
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
 * - Test the functionality of the AuditLogDao Room database interface.
 * - Ensure that the AuditLogDao queries are working correctly.
 */

package cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.dao.AuditLogDao;
import cs360.inventoryapp.database.dao.ProductDao;
import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.AuditLogEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.enums.ActionType;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

public class AuditLogDaoTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private InventoryRoomDatabase db;
    private AuditLogDao auditLogDao;
    private UserDao userDao;
    private Long adminUserId;
    private Long associateUserId;
    private Long testItemId;

    // Create in-memory database for testing
    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        auditLogDao = db.auditLogDao();
        userDao = db.userDao();
        ProductDao productDao = db.productDao();

        // Seed the database with active test users
        userDao.createUser(new UserEntity("ADMIN1", UserRole.MANAGER, "Admin", "hash1", UserStatus.ACTIVE));
        userDao.createUser(new UserEntity("ASSOCIATE1", UserRole.ASSOCIATE, "Associate", "hash2", UserStatus.ACTIVE));
        adminUserId = userDao.getUserForAuthentication("ADMIN1").getId();
        associateUserId = userDao.getUserForAuthentication("ASSOCIATE1").getId();

        // Seed the database with a test product
        testItemId = productDao.insertProduct(
                new ProductEntity(0, null, "Test Product", "Desc", "SKU-AUDIT", "Shelf Z, Row B", true, Instant.now())
        );
    }

    // Close database after testing
    @After
    public void closeDb() {
        db.close();
    }

    // Test the createAuditLog method
    @Test
    public void createAndGetAllAuditLogs() throws Exception {
        Instant older = Instant.now().minus(3, ChronoUnit.HOURS);
        Instant newer = Instant.now();

        // Create two audit logs
        AuditLogEntity olderLog = new AuditLogEntity(adminUserId, ActionType.PRODUCT_ADDED, "Created item", older)
                .setItemId(testItemId);
        AuditLogEntity newerLog = new AuditLogEntity(adminUserId, ActionType.USER_UPDATED, "Updated role", newer)
                .setAffectedUserId(associateUserId);

        auditLogDao.createAuditLog(olderLog);
        auditLogDao.createAuditLog(newerLog);

        // Get all audit logs
        List<AuditLogEntity> logs = LiveDataTestUtil.getOrAwaitValue(auditLogDao.getAllAuditLogs());
        // Verify that two audit logs were created
        assertEquals(2, logs.size());
        // Newest timestamp should be returned first (ORDER BY timestamp DESC)
        assertEquals("USER_UPDATED", logs.get(0).getAction().name());
        assertEquals(associateUserId, logs.get(0).getAffectedUserId());
        assertEquals("PRODUCT_ADDED", logs.get(1).getAction().name());
        assertEquals(testItemId, logs.get(1).getItemId());
    }

    // Test the getAuditLogsFromLastWeek method
    @Test
    public void getAuditLogsFromLastWeek() throws Exception {
        Instant now = Instant.now();
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);

        // Create two audit logs
        auditLogDao.createAuditLog(
                new AuditLogEntity(adminUserId, ActionType.UNKNOWN, "2 days ago", now.minus(2, ChronoUnit.DAYS))
        );
        auditLogDao.createAuditLog(
                new AuditLogEntity(adminUserId, ActionType.UNKNOWN, "10 days ago", now.minus(10, ChronoUnit.DAYS))
        );

        List<AuditLogEntity> recentLogs = LiveDataTestUtil.getOrAwaitValue(
                auditLogDao.getAuditLogsFromLastWeek(weekAgo)
        );
        // Verify that only one audit log was returned since only one was created within the last week
        assertEquals(1, recentLogs.size());
        assertEquals("UNKNOWN", recentLogs.get(0).getAction().name());
    }

    // Test the createAuditLog method with an exaggerated, invalid user ID
    @Test(expected = SQLiteConstraintException.class)
    public void createAuditLogWithInvalidUserIdThrowsForeignKeyException() {
        auditLogDao.createAuditLog(
                new AuditLogEntity(9999L, ActionType.UNKNOWN, "Non-existent user", Instant.now())
        );
    }

    // Test the createAuditLog method with invalid item ID
    // Parent user = admin (user who performed action to create audit log), parent product = test product (item that was affected)
    @Test
    public void deleteParentUserAndProduct() throws Exception {
        // Create audit log
        AuditLogEntity log = new AuditLogEntity(adminUserId, ActionType.UNKNOWN, "something happened", Instant.now())
                .setAffectedUserId(associateUserId)
                .setItemId(testItemId);
        auditLogDao.createAuditLog(log);

        // Delete parent user, affected user, and parent/affected product from users and products tables
        userDao.deleteUserByEmployeeId("ADMIN1");
        userDao.deleteUserByEmployeeId("ASSOCIATE1");
        db.getOpenHelper().getWritableDatabase().execSQL(
                "DELETE FROM products WHERE item_id = ?", new Object[]{testItemId}
        );

        // Audit log should still exist, with userId, affectedUserId, and itemId set to null
        List<AuditLogEntity> logs = LiveDataTestUtil.getOrAwaitValue(auditLogDao.getAllAuditLogs());
        assertEquals(1, logs.size());
        AuditLogEntity survivingLog = logs.get(0);
        // ActionType should not be altered
        assertEquals("UNKNOWN", survivingLog.getAction().name());
        // User and itemIds should be set to null if user/product is removed from db
        assertNull(survivingLog.getUserId());
        assertNull(survivingLog.getAffectedUserId());
        assertNull(survivingLog.getItemId());
    }
}
