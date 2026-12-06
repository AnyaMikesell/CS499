/*
 * FILE: NotificationDaoTest.java
 *
 * PURPOSE: This file implements the NotificationDaoTest class, which is responsible
 * for testing the functionality of the NotificationDao class.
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
 * - Test the functionality of the NotificationDao Room database interface.
 * - Ensure that the NotificationDao queries are working correctly.
 */

package cs360.inventoryapp;


import static org.junit.Assert.assertEquals;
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
import java.util.List;

import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.dao.NotificationDao;
import cs360.inventoryapp.database.dao.ProductDao;
import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.database.entities.ProductEntity;

@RunWith(AndroidJUnit4.class)
public class NotificationDaoTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private InventoryRoomDatabase db;
    private NotificationDao notificationDao;
    private long testProductId;

    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        notificationDao = db.notificationDao();
        ProductDao productDao = db.productDao();

        // Insert a valid parent product so foreign key constraints on item_id succeed
        testProductId = productDao.insertProduct(
                new ProductEntity(0, null, "Test Item", "Desc", "SKU", "Aisle 1", true, Instant.now())
        );
    }

    @After
    public void closeDb() {
        db.close();
    }

    // Verify functionality of notification insert and retrieval
    @Test
    public void createAndGetAllNotifications() throws Exception {
        Instant older = Instant.now().minus(2, ChronoUnit.HOURS);
        Instant newer = Instant.now();

        // Create notifications with different timestamps
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Older Alert", "Low stock", false, older)
        );
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Newer Alert", "Expired item", false, newer)
        );

        // Verify both notifications exist
        List<NotificationEntity> all = LiveDataTestUtil.getOrAwaitValue(notificationDao.getAllNotifications());
        assertEquals(2, all.size());
        // Newest timestamp should be returned first (ORDER BY timestamp DESC)
        assertEquals("Newer Alert", all.get(0).getTitle());
        assertEquals("Older Alert", all.get(1).getTitle());
    }

    @Test(expected = SQLiteConstraintException.class)
    public void createNotificationForNonExistentProductThrowsConstraintException() {
        notificationDao.createNotification(
                new NotificationEntity(0, 9999L, "Orphan", "Invalid product ID", false, Instant.now())
        );
    }

    // Verify functionality of notification query; should return unread and read notifications
    @Test
    public void getReadAndUnreadNotifications() throws Exception {
        Instant now = Instant.now();
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Unread 1", "Msg 1", false, now)
        );
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Read 1", "Msg 2", true, now)
        );

        // Verify notifications exist
        List<NotificationEntity> unread = LiveDataTestUtil.getOrAwaitValue(notificationDao.getUnreadNotifications());
        List<NotificationEntity> read = LiveDataTestUtil.getOrAwaitValue(notificationDao.getReadNotifications());

        // Verify correct notifications are returned and that they are correctly marked as read/unread
        assertEquals(1, unread.size());
        assertEquals("Unread 1", unread.get(0).getTitle());

        assertEquals(1, read.size());
        assertEquals("Read 1", read.get(0).getTitle());
    }

    // Verify functionality of notification update; should mark notification as read
    @Test
    public void updateNotification() throws Exception {
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Alert", "Check stock", false, Instant.now())
        );

        // Verify notification exists
        List<NotificationEntity> initial = LiveDataTestUtil.getOrAwaitValue(notificationDao.getUnreadNotifications());
        assertEquals(1, initial.size());
        long notifId = initial.get(0).getId();

        // Mark as read
        notificationDao.updateNotification(notifId, true);

        // Verify notification is marked as read
        assertEquals(0, LiveDataTestUtil.getOrAwaitValue(notificationDao.getUnreadNotifications()).size());
        assertEquals(1, LiveDataTestUtil.getOrAwaitValue(notificationDao.getReadNotifications()).size());
    }

    // Verify functionality of notification query; should return notifications that were generated within the last week
    @Test
    public void getNotificationsFromLastWeek() {
        Instant now = Instant.now();
        Instant twoDaysAgo = now.minus(2, ChronoUnit.DAYS);
        Instant tenDaysAgo = now.minus(10, ChronoUnit.DAYS);
        Instant sevenDaysAgo = now.minus(7, ChronoUnit.DAYS);

        // Create notifications with different timestamps
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Recent", "Within 7 days", false, twoDaysAgo)
        );
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Old", "Over 7 days ago", false, tenDaysAgo)
        );

        // Verify only one notification is returned
        List<NotificationEntity> recentList = notificationDao.getNotificationsFromLastWeek(sevenDaysAgo);
        assertEquals(1, recentList.size());
        assertEquals("Recent", recentList.get(0).getTitle());
    }

    // Verify functionality of notification insert and delete
    @Test
    public void deleteNotification() throws Exception {
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "To Delete", "Msg", false, Instant.now())
        );

        // Verify notification exists
        List<NotificationEntity> all = LiveDataTestUtil.getOrAwaitValue(notificationDao.getAllNotifications());
        assertEquals(1, all.size());

        notificationDao.deleteNotification(all.get(0));

        // Verify notification no longer exists
        assertTrue(LiveDataTestUtil.getOrAwaitValue(notificationDao.getAllNotifications()).isEmpty());
    }

    // Cascade delete test; should delete notifications when parent product is deleted
    @Test
    public void deleteParentProduct() throws Exception {
        notificationDao.createNotification(
                new NotificationEntity(0, testProductId, "Cascade Test", "Msg", false, Instant.now())
        );
        assertEquals(1, LiveDataTestUtil.getOrAwaitValue(notificationDao.getAllNotifications()).size());

        // Deleting product should cascade to notifications
        db.getOpenHelper().getWritableDatabase().execSQL(
                "DELETE FROM products WHERE item_id = ?", new Object[]{testProductId}
        );

        assertTrue(LiveDataTestUtil.getOrAwaitValue(notificationDao.getAllNotifications()).isEmpty());
    }
}
