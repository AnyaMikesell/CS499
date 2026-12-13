/*
 * FILE: MigrationTest.java
 *
 * PURPOSE: This file implements the MigrationTest class, which is responsible
 * for testing the functionality of the database migrations.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/12/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the Room database migration.
 * - Verify that the new Room database schema matches the old SQLite database schema.
 * - Ensure that the Room database migrations are accurate and effective.
 */

package cs360.inventoryapp.database;

import android.content.Context;
import android.database.Cursor;

import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import java.io.IOException;

import cs360.inventoryapp.database.migrations.DatabaseMigrations;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

@RunWith(AndroidJUnit4.class)
public class MigrationTest {

    private static final String TEST_DB = "migration-test";

    @Rule
    public MigrationTestHelper helper = new MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            InventoryRoomDatabase.class
    );

    // Test the migration from version 6 to 7
    // This is the migration from SQLite OpenHelper to Android Room
    @Test
    public void migrate6to7_fromSqliteOpenHelper() throws IOException {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        // Delete leftover test database from previous runs
        appContext.deleteDatabase(TEST_DB);

        // Create version 6 database using original/old SQLiteOpenHelper class
        try (InventoryDatabase legacyHelper = new InventoryDatabase(appContext, TEST_DB)){
            // Insert sample version 6 data into the database tables
            seedLegacyTestData(legacyHelper);
        }

        // Test the migration by attempting to run it
        try (SupportSQLiteDatabase roomDb = helper.runMigrationsAndValidate(
                TEST_DB,
                7,
                true,
                DatabaseMigrations.MIGRATION_6_7
        )) {
            // Verify that the new database contains the original data
            try (Cursor productCount = roomDb.query("SELECT COUNT(*) FROM products")) {
                assertTrue(productCount.moveToFirst());
                assertEquals(10, productCount.getInt(0));
            }

            try (Cursor batchCount = roomDb.query("SELECT COUNT(*) FROM product_batches")) {
                assertTrue(batchCount.moveToFirst());
                assertEquals(10, batchCount.getInt(0));
            }

            // Verify item data persisted migration
            try (Cursor itemCursor = roomDb.query(
                    "SELECT products.title, batches.quantity, batches.expiration " +
                            "FROM products " +
                            "INNER JOIN product_batches batches ON products.item_id = batches.product_id " +
                            "WHERE products.sku = ?",
                    new Object[]{"stu910"}
            )) {
                assertTrue(itemCursor.moveToFirst());
                assertEquals("Candy Assortment 500 ct", itemCursor.getString(0));
                assertEquals(50, itemCursor.getInt(1));
                assertFalse(itemCursor.isNull(2));
                assertTrue(itemCursor.getLong(2) > 0L);
            }

            // Verify all five users persisted migration
            try (Cursor userCursor = roomDb.query("SELECT COUNT(*) FROM users")) {
                assertTrue(userCursor.moveToFirst());
                assertEquals(5, userCursor.getInt(0));
            }

            // Verify user data persisted migration
            try (Cursor userCursor = roomDb.query(
                    "SELECT users.employee_id, users.full_name, users.role, users.status " +
                            "FROM users " +
                            "WHERE users.employee_id = ?",
                    new Object[]{"flash556"}
            )) {
                assertTrue(userCursor.moveToFirst());
                assertEquals("flash556", userCursor.getString(0));
                assertEquals("Barry Allen", userCursor.getString(1));
                assertEquals("MANAGER", userCursor.getString(2));
            }

            // Verify specific user data persisted migration
            try (Cursor userCursor = roomDb.query(
                    "SELECT COUNT(*) FROM users WHERE users.role = ?",
                    new Object[]{UserRole.SPECIALIST.name()}
            )) {
                assertTrue(userCursor.moveToFirst());
                assertEquals(2, userCursor.getInt(0));
            }

            try (Cursor userCursor = roomDb.query(
                    "SELECT COUNT(*) FROM users WHERE users.status = ?",
                    new Object[]{UserStatus.ACTIVE.name()}
            )) {
                assertTrue(userCursor.moveToFirst());
                assertEquals(5, userCursor.getInt(0));
            }

            // Verify audit logs persisted migration
            try (Cursor auditLogCursor = roomDb.query("SELECT COUNT(*) FROM audit_logs")) {
                assertTrue(auditLogCursor.moveToFirst());
                assertEquals(26, auditLogCursor.getInt(0));
            }

            // Verify notifications persisted migration
            try (Cursor notificationCursor = roomDb.query("SELECT COUNT(*) FROM notifications")) {
                assertTrue(notificationCursor.moveToFirst());
                assertTrue(notificationCursor.getInt(0) >= 2);
            }

        }
    }

    // Test the migration by inserting sample data into the database
    private void seedLegacyTestData(InventoryDatabase db) {
        // Add test items to the database. First two have normal quantities
        // Item creations automatically create audit logs; auditLogCount = 10
        long item1Id = db.createItem("Charmin Ultra Strong 12 ct", "abc123",
                "Charmin Ultra Strong toilet paper - 12 jumbo rolls.", "Shelf 5, Row 2", 12);
        long item2Id = db.createItem("Charmin Ultra Strong 18 ct", "def456",
                "Charmin Ultra Strong toilet paper - 24 jumbo rolls.", "Shelf 5, Row 1", 24);
        // Add two items with low quantity amounts
        long item3Id = db.createItem("Kroger Paper Plates 300 ct", "ghi789",
                "Kroger Everyday 9in Paper Plates - 300 ct.", "Shelf 2, Row 3", 3);
        long item4Id = db.createItem("Kroger Napkins 250 ct", "jkl012",
                "Kroger Everyday strong and absorbent 2-ply napkins - 250 ct.", "Shelf 2, Row 1", 4);
        // Add two items with zero quantity
        long item5Id = db.createItem("Kroger Plastic Dinnerware set 48 ct", "mno345",
                "Kroger Everyday plastic dinnerware set with 16 sets. Includes spoons, " +
                        "knifes, and forks with a total of 48 pieces.", "Shelf 2, Row 3", 0);
        long item6Id = db.createItem("Choice 12oz Paper Cups 200 ct", "pqr678",
                "Choice Kraft Poly Paper 12oz Cups - 200 ct.", "Shelf 2, Row 3", 0);

        long item7Id = db.createItem("Candy Assortment 500 ct", "stu910",
                "Mixed Candy Assortment bag - 500 pieces.", "Shelf 7, Row 1", 50);
        long item8Id = db.createItem("Candy Assortment 100 ct", "vwx123",
                "Mixed Candy Assortment bag - 100 pieces.", "Shelf 7, Row 1", 10);
        long item9Id = db.createItem("Trail Mix Energy Blend 24oz", "yza456",
                "Mixed nuts and dried fruit energy blend trail mix - 24oz.", "Shelf 7, Row 2", 12);
        long item10Id = db.createItem("Trail Mix Dark Chocolate 24oz", "bcd789",
                "Mixed nuts and dark chocolate trail mix - 24oz.", "Shelf 7, Row 2", 34);

        // Check that all items were added (default itemID is -1)
        assertNotEquals(-1L, item1Id);
        assertNotEquals(-1L, item2Id);
        assertNotEquals(-1L, item3Id);
        assertNotEquals(-1L, item4Id);
        assertNotEquals(-1L, item5Id);
        assertNotEquals(-1L, item6Id);
        assertNotEquals(-1L, item7Id);
        assertNotEquals(-1L, item8Id);
        assertNotEquals(-1L, item9Id);
        assertNotEquals(-1L, item10Id);

        // Item updates automatically create audit logs
        // auditLogCount += 4; 14
        assertTrue(db.updateInventoryItem(item7Id, null, null, null, null, "2026-02-22"));
        assertTrue(db.updateInventoryItem(item8Id, null, null, null, null, "2025-03-01"));
        assertTrue(db.updateInventoryItem(item9Id, null, null, null, null, "2026-04-29"));
        assertTrue(db.updateInventoryItem(item10Id, null, null, null, null, "2026-05-23"));


        // Seed users
        // This should also create audit logs; auditLogCount += 5; 19
        long userId1 = db.createUserByAdmin("flash556", "Barry Allen", UserRole.MANAGER);
        long userId2 = db.createUserByAdmin("mrsflash556", "Iris West-Allen", UserRole.ADMIN);
        long userId3 = db.createUserByAdmin("vibe1", "Cisco Ramon", UserRole.SPECIALIST);
        long userId4 = db.createUserByAdmin("frost1", "Caitlin Snow", UserRole.SPECIALIST);
        long userId5 = db.createUserByAdmin("west", "Joe West", UserRole.ASSOCIATE);

        // Check that all users were added (default userID is -1)
        assertNotEquals(-1L, userId1);
        assertNotEquals(-1L, userId2);
        assertNotEquals(-1L, userId3);
        assertNotEquals(-1L, userId4);
        assertNotEquals(-1L, userId5);

        // Activate users
        // This should also create audit logs; auditLogCount += 5; 24
        assertTrue(db.activateUserAccountByUser("flash556", "123_THE_FLASH"));
        assertTrue(db.activateUserAccountByUser("mrsflash556", "123_REPORTER"));
        assertTrue(db.activateUserAccountByUser("vibe1", "123_VIBE"));
        assertTrue(db.activateUserAccountByUser("frost1", "123_KILLER_FROST"));
        assertTrue(db.activateUserAccountByUser("west", "123_DETECTIVE"));


        // Manually seed audit logs (there should already be some due to item updates above)
        // auditLogCount += 2; 26
        db.logAction(userId1, item1Id, null, InventoryDatabase.ActionType.UPDATE_ITEM, "Updated item: Charmin Ultra Strong 12 ct, item ID: " + item1Id + ", fields updated: description");
        db.logAction(userId3, item2Id, null, InventoryDatabase.ActionType.UPDATE_ITEM, "Updated item: Charmin Ultra Strong 18 ct, item ID: " + item2Id + ", fields updated: description");

        // Seed notifications
        db.createNotification(item3Id, "Low Stock Alert", "Item Kroger Paper Plates 300 ct is low on stock.");
        db.createNotification(item4Id, "Low Stock Alert", "Item Kroger Napkins 250 ct is low on stock.");

        assertFalse(db.getAllNotifications(InventoryDatabase.NotificationFilter.ALL).isEmpty());
        assertTrue(db.getAllNotifications(InventoryDatabase.NotificationFilter.ALL).size() >= 2);
    }
}