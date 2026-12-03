/*
 * FILE: NotificationRepository.java
 *
 * PURPOSE: This file implements the NotificationRepository class, which is responsible
 * for abstracting database operations related to inventory notifications.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/01/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Fetches data from the database.
 * - Provides methods to perform CRUD operations on inventory notifications.
 * - Communicates with the NotificationDao to perform database operations.
 */

package cs360.inventoryapp.database.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

import cs360.inventoryapp.database.dao.NotificationDao;
import cs360.inventoryapp.database.entities.NotificationEntity;

public class NotificationRepository {
    //TODO: add methods:
    // hasRecentNotification()
    // syncLowStockNotifications - but put this in viewmodel

    private final NotificationDao notificationDao;
    private final ExecutorService executorService;

    public NotificationRepository(NotificationDao notificationDao, ExecutorService executorService) {
        this.notificationDao = notificationDao;
        this.executorService = executorService;
    }

    public void createNotification(NotificationEntity notification) {
        executorService.execute(() -> {
            try {
                notificationDao.createNotification(notification);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("NotificationRepository", "Failed to create notification.", e);
            }
        });
    }

    public LiveData<List<NotificationEntity>> getAllNotifications() {
        return notificationDao.getAllNotifications();
    }

    public LiveData<List<NotificationEntity>> getReadNotifications() {
        return notificationDao.getReadNotifications();
    }

    public LiveData<List<NotificationEntity>> getUnreadNotifications() {
        return notificationDao.getUnreadNotifications();
    }

    // Update notification read status
    public void updateNotification(long notificationId, boolean isRead) {
        executorService.execute(() -> {
            try {
                notificationDao.updateNotification(notificationId, isRead);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("NotificationRepository", "Failed to update notification.", e);
            }
        });
    }

    // Delete notification from db
    public void deleteNotification(NotificationEntity notification) {
        executorService.execute(() -> {
            try {
                notificationDao.deleteNotification(notification);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("NotificationRepository", "Failed to delete notification.", e);
            }
        });
    }
}
