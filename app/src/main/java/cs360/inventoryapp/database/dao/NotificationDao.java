/*
 * FILE: NotificationDao.java
 *
 * PURPOSE: This file implements the NotificationDao interface, which is responsible
 * for managing database operations related to notifications.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage notifications.
 * - Interface with the database to perform CRUD operations on notifications.
 */

package cs360.inventoryapp.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.time.Instant;
import java.util.List;

import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.enums.NotificationFilters;

@Dao
public interface NotificationDao {
    // Create/Insert new notification
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void createNotification(NotificationEntity notification);

    // Get list of all notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    LiveData<List<NotificationEntity>> getAllNotifications();

    // Get list of read notifications
    @Query("SELECT * FROM notifications WHERE is_read = 1 ORDER BY timestamp DESC")
    LiveData<List<NotificationEntity>> getReadNotifications();

    // Get list of unread notifications
    @Query("SELECT * FROM notifications WHERE is_read = 0 ORDER BY timestamp DESC")
    LiveData<List<NotificationEntity>> getUnreadNotifications();

    // Get all notifications from last week
    @Query("SELECT * FROM notifications WHERE timestamp >= :lastWeek ORDER BY timestamp DESC")
    List<NotificationEntity> getNotificationsFromLastWeek(Instant lastWeek);

    // Update notification status
    @Query("UPDATE notifications SET is_read = :isRead WHERE notification_id = :notificationId")
    void updateNotification(long notificationId, boolean isRead);

    // Delete notification
    @Delete
    void deleteNotification(NotificationEntity notification);
}
