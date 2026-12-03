/*
 * FILE: NotificationViewModel.java
 *
 * PURPOSE: This file implements the NotificationViewModel class, which is responsible
 * for abstracting Room database operations, caching data, and providing CRUD methods
 * for inventory notifications.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Provides methods to perform CRUD operations on inventory notifications.
 * - Communicates with the NotificationRepository to perform database operations.
 * - Cleans and formats data before returning it to the UI/View layer.
 */

package cs360.inventoryapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.database.repositories.NotificationRepository;
import cs360.inventoryapp.enums.NotificationFilters;

public class NotificationViewModel extends AndroidViewModel {
    private final NotificationRepository repository;
    private final MutableLiveData<NotificationFilters> currentFilter = new MutableLiveData<>(NotificationFilters.ALL);
    private final LiveData<List<NotificationEntity>> notifications;

    public NotificationViewModel(@NonNull Application application) {
        super(application);
        InventoryApplication app = (InventoryApplication) application;
        repository = app.getNotificationRepository();

        // Use switchMap to switch between notification filters and update notifications LiveData
        this.notifications = Transformations.switchMap(currentFilter, filter -> {
            // Handle potential null values
            if (filter == null) {
                return repository.getAllNotifications();
            }

            switch (filter) {
                case READ:
                    return repository.getReadNotifications();
                case UNREAD:
                    return repository.getUnreadNotifications();
                case ALL:
                default:
                    return repository.getAllNotifications();
            }
        });
    }

    // Switch to get desired notifications list
    public LiveData<List<NotificationEntity>> getNotifications() {
        return notifications;
    }

    // Create new notification
    public void createNotification(NotificationEntity notification) {
        repository.createNotification(notification);
    }

    // Update notification read status
    public void updateNotification(long notificationId, boolean isRead) {
        repository.updateNotification(notificationId, isRead);
    }

    // Delete notification
    public void deleteNotification(NotificationEntity notification) {
        repository.deleteNotification(notification);
    }

    // Update notification filter
    public void setFilter(NotificationFilters filter) {
        currentFilter.setValue(filter);
    }
}
