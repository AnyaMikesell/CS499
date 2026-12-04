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
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

public class AuditLogDaoTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private InventoryRoomDatabase db;
    private AuditLogDao auditLogDao;
    private UserDao userDao;
    private long actorUserId;
    private long targetUserId;
    private long testItemId;

    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        auditLogDao = db.auditLogDao();
        userDao = db.userDao();
        ProductDao productDao = db.productDao();

        // Seed valid parent users and product for foreign key relationships
        userDao.createUser(new UserEntity("EMP-ACTOR", UserRole.MANAGER, "Admin", "hash1", UserStatus.ACTIVE));
        userDao.createUser(new UserEntity("EMP-TARGET", UserRole.ASSOCIATE, "Staff", "hash2", UserStatus.ACTIVE));
        actorUserId = userDao.getUserForAuthentication("EMP-ACTOR").getId();
        targetUserId = userDao.getUserForAuthentication("EMP-TARGET").getId();

        testItemId = productDao.insertProduct(
                new ProductEntity(0, null, "Test Product", "Desc", "SKU-AUDIT", "Aisle 3", true, Instant.now())
        );
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void createAndGetAllAuditLogs_ordersByTimestampDescending() throws Exception {
        Instant older = Instant.now().minus(3, ChronoUnit.HOURS);
        Instant newer = Instant.now();

        AuditLogEntity olderLog = new AuditLogEntity(actorUserId, "CREATE_ITEM", "Created item", older)
                .setItemId(testItemId);
        AuditLogEntity newerLog = new AuditLogEntity(actorUserId, "UPDATE_USER", "Updated role", newer)
                .setAffectedUserId(targetUserId);

        auditLogDao.createAuditLog(olderLog);
        auditLogDao.createAuditLog(newerLog);

        List<AuditLogEntity> logs = LiveDataTestUtil.getOrAwaitValue(auditLogDao.getAllAuditLogs());
        assertEquals(2, logs.size());
        // Newest log must appear first
        assertEquals("UPDATE_USER", logs.get(0).getAction());
        assertEquals(Long.valueOf(targetUserId), logs.get(0).getAffectedUserId());
        assertEquals("CREATE_ITEM", logs.get(1).getAction());
        assertEquals(Long.valueOf(testItemId), logs.get(1).getItemId());
    }

    @Test
    public void getAuditLogsFromLastWeek_filtersOutOlderEntries() throws Exception {
        Instant now = Instant.now();
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);

        auditLogDao.createAuditLog(
                new AuditLogEntity(actorUserId, "RECENT_ACTION", "2 days ago", now.minus(2, ChronoUnit.DAYS))
        );
        auditLogDao.createAuditLog(
                new AuditLogEntity(actorUserId, "OLD_ACTION", "10 days ago", now.minus(10, ChronoUnit.DAYS))
        );

        List<AuditLogEntity> recentLogs = LiveDataTestUtil.getOrAwaitValue(
                auditLogDao.getAuditLogsFromLastWeek(weekAgo)
        );
        assertEquals(1, recentLogs.size());
        assertEquals("RECENT_ACTION", recentLogs.get(0).getAction());
    }

    @Test(expected = SQLiteConstraintException.class)
    public void createAuditLogWithInvalidUserId_throwsForeignKeyException() {
        auditLogDao.createAuditLog(
                new AuditLogEntity(9999L, "INVALID", "Non-existent user", Instant.now())
        );
    }

    @Test
    public void deleteParentUserAndProduct_setsForeignKeysToNullWithoutDeletingLog() throws Exception {
        AuditLogEntity log = new AuditLogEntity(actorUserId, "FULL_REF", "Has all FKs", Instant.now())
                .setAffectedUserId(targetUserId)
                .setItemId(testItemId);
        auditLogDao.createAuditLog(log);

        // Delete both parent users and parent product
        userDao.deleteUserByEmployeeId("EMP-ACTOR");
        userDao.deleteUserByEmployeeId("EMP-TARGET");
        db.getOpenHelper().getWritableDatabase().execSQL(
                "DELETE FROM products WHERE item_id = ?", new Object[]{testItemId}
        );

        // Audit log must still exist, with userId, affectedUserId, and itemId set to null
        List<AuditLogEntity> logs = LiveDataTestUtil.getOrAwaitValue(auditLogDao.getAllAuditLogs());
        assertEquals(1, logs.size());
        AuditLogEntity survivingLog = logs.get(0);
        assertEquals("FULL_REF", survivingLog.getAction());
        assertNull(survivingLog.getUserId());
        assertNull(survivingLog.getAffectedUserId());
        assertNull(survivingLog.getItemId());
    }
}
