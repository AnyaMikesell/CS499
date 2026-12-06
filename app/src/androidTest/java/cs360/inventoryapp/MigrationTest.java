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
 * LAST REVISED: 12/04/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the Room database migration.
 * - Verify that the new Room database schema matches the old SQLite database schema.
 * - Ensure that the Room database migrations are accurate and effective.
 */

package cs360.inventoryapp;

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

import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.migrations.DatabaseMigrations;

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
        }
    }

    // Test the migration by inserting sample data into the database
    private void seedLegacyTestData(InventoryDatabase db) {
        // Add test items to the database. First two have normal quantities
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

        assertTrue(db.updateInventoryItem(item7Id, null, null, null, null, "2026-02-22"));
        assertTrue(db.updateInventoryItem(item8Id, null, null, null, null, "2025-03-01"));
        assertTrue(db.updateInventoryItem(item9Id, null, null, null, null, "2026-04-29"));
        assertTrue(db.updateInventoryItem(item10Id, null, null, null, null, "2026-05-23"));
    }
}