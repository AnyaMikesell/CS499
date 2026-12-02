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
 * LAST REVISED: 12/01/2026
 *
 * RESPONSIBILITIES:
 * - Fetches data from the database.
 * - Provides methods to perform CRUD operations on inventory notifications.
 * - Communicates with the NotificationDao to perform database operations.
 * - Cleans and formats data before returning it to the UI/View layer.
 */

package cs360.inventoryapp.database.repositories;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

import cs360.inventoryapp.database.dao.NotificationDao;
import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.enums.NotificationFilters;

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
        executorService.execute(() -> notificationDao.createNotification(notification));
    }

    public LiveData<List<NotificationEntity>> getAllNotifications(NotificationFilters filter) {
        return notificationDao.getAllNotifications(filter);
    }

    public void updateNotification(long notificationId, boolean isRead) {
        executorService.execute(() -> notificationDao.updateNotification(notificationId, isRead));
    }

    public void deleteNotification(NotificationEntity notification) {
        executorService.execute(() -> notificationDao.deleteNotification(notification));
    }
}
