/*
 * FILE: NotificationManager.java
 *
 * PURPOSE: This file implements the NotificationManager class, which is responsible
 * for managing low stock notifications.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Manage low stock notifications.
 * - Send SMS notifications.
 * - Sync low stock notifications between database and SMS messages.
 */

package cs360.inventoryapp.managers;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import java.util.List;

import cs360.inventoryapp.common.DatabaseResult;
import cs360.inventoryapp.config.InventoryConfig;
import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.repositories.NotificationRepository;
import cs360.inventoryapp.database.repositories.ProductRepository;

public class NotificationManager {
    private final Context applicationContext;
    private final SharedPreferences prefs;
    private final NotificationRepository notificationRepository;
    private final ProductRepository productRepository;

    public NotificationManager(Context applicationContext,
                               NotificationRepository notificationRepository,
                               ProductRepository productRepository)
    {
        this.applicationContext = applicationContext.getApplicationContext();
        this.prefs = this.applicationContext.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);

        this.notificationRepository = notificationRepository;
        this.productRepository = productRepository;
    }

    // Check if user enabled SMS notifications
    private boolean isSmsEnabled() {
        return prefs.getBoolean("sms_enabled", false);
    }

    // Send SMS notification
    private void sendSms(String phoneNumber, String message) {
        try {
            SmsManager smsManager = applicationContext.getSystemService(SmsManager.class);

            if (smsManager != null) {
                smsManager.sendTextMessage(
                        phoneNumber,
                        null,
                        message,
                        null,
                        null
                );
            }
        } catch (Exception e) {
            Log.e("NotificationManager", "Error sending SMS notification", e);
        }
    }

    // Check if low stock notification should be sent
    public void checkAndSendSmsAlert(String itemName, int quantity) {
        // Check if SMS notifications are enabled by user
        boolean enabled = isSmsEnabled();

        // If SMS notifications are not enabled, return
        if (!enabled) {
            return;
        }
        // If quantity is not at or below low stock threshold, return
        if (quantity > InventoryConfig.LOW_STOCK_THRESHOLD) {
            return;
        }

        // Get user's phone number
        String phoneNumber = prefs.getString("user_phone", "");

        // If phone number is empty, return
        if (phoneNumber.isEmpty()) {
            return;
        }

        // Check for SMS permission
        boolean hasSystemPermission = ContextCompat.checkSelfPermission(applicationContext,
                Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;

        // If SMS permission is not granted, return
        if (!hasSystemPermission) {
            return;
        }

        // Send SMS notification if all conditions are met
        sendSms(
                phoneNumber,
                "LOW STOCK: " +
                        itemName +
                        " is down to " +
                        quantity +
                        " units."
        );
    }

    // Sync low stock notifications between database and SMS messages
    public void syncLowStockNotifications() {
        try {
            // Get all low stock items
            DatabaseResult<List<ProductEntity>> result = productRepository.getLowStockProducts().get();

            if (!result.isSuccess()) {
                Log.e("NotificationManager", "Failed to retrieve low stock items");
                return;
            }

            List<ProductEntity> lowStockItems = result.getData();

            // Verify list is not empty
            if (lowStockItems == null || lowStockItems.isEmpty()) {
                return;
            }

            // Get notifications from last week
            DatabaseResult<List<NotificationEntity>> notificationResult = notificationRepository
                    .getNotificationsFromLastWeek().get();

            // Verify success
            if (!notificationResult.isSuccess()) {
                Log.e("NotificationManager", "Failed to retrieve notifications");
                return;
            }

            List<NotificationEntity> existingNotifications = notificationResult.getData();

            // Check existing notifications
            for (ProductEntity item : lowStockItems) {
                if (!hasLowStockNotification(item.getId(), existingNotifications)) {
                    // Create new notification
                    NotificationEntity notification = new NotificationEntity(
                            item.getId(),
                            "Low Stock Alert",
                            item.getTitle() + " is running low.",
                            false,
                            InventoryConfig.getCurrentTime()
                    );
                    notificationRepository.createNotification(notification);
                }
            }
        } catch (Exception e) {
            Log.e("NotificationManager", "Error syncing low stock notifications", e);
        }
    }

    // Check if an item already has a low stock notification
    private boolean hasLowStockNotification(long itemId, List<NotificationEntity> notifications) {
        // Verify list is not empty
        if (notifications == null || notifications.isEmpty()) {
            return false;
        }

        // Check each notification for item
        for (NotificationEntity notification : notifications) {
            if (notification.getItemId() == itemId) {
                return true;
            }
        }
        return false;
    }
}
