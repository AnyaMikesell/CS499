/*
 * FILE: InventoryApplication.java
 *
 * PURPOSE: This file implements the InventoryApplication class, which is responsible
 * for creating the Room database.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/29/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage the Room database.
 */

package cs360.inventoryapp;

import android.app.Application;

import androidx.annotation.VisibleForTesting;
import androidx.room.Room;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.migrations.DatabaseMigrations;
import cs360.inventoryapp.database.repositories.AuditLogRepository;
import cs360.inventoryapp.database.repositories.NotificationRepository;
import cs360.inventoryapp.database.repositories.ProductRepository;
import cs360.inventoryapp.database.repositories.UserRepository;
import cs360.inventoryapp.managers.NotificationManager;

public class InventoryApplication extends Application {

    // Declare shared repository instances
    private ProductRepository productRepository;
    private UserRepository userRepository;
    private AuditLogRepository auditLogRepository;
    private NotificationRepository notificationRepository;
    private NotificationManager notificationManager;

    // Create database when application is created
    // Ensure that migrations are applied
    @Override
    public void onCreate() {
        super.onCreate();

        SessionManager.init(this);

        // Create executor service
        // Declare ExecutorService instance for database operations
        // This ensures database operations and UI operations run on separate threads
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        // Build the database
        // Declare shared singleton instance of database
        InventoryRoomDatabase database = Room.databaseBuilder(
                getApplicationContext(),
                InventoryRoomDatabase.class,
                "inventory_database"
        ).addMigrations(
                DatabaseMigrations.MIGRATION_6_7
        ).build();

        // Create repository instances
        auditLogRepository = new AuditLogRepository(database.auditLogDao(), executorService);
        productRepository = new ProductRepository(database.productDao(), auditLogRepository, executorService);
        userRepository = new UserRepository(database.userDao(), auditLogRepository, executorService);
        notificationRepository = new NotificationRepository(database.notificationDao(), executorService);
        notificationManager = new NotificationManager(this, notificationRepository, productRepository);
    }

    @VisibleForTesting
    public void overrideRepositoriesForTesting(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    public ProductRepository getProductRepository() {
        return this.productRepository;
    }

    public UserRepository getUserRepository() {
        return this.userRepository;
    }

    public AuditLogRepository getAuditLogRepository() {
        return this.auditLogRepository;
    }

    public NotificationRepository getNotificationRepository() {
        return this.notificationRepository;
    }

    public NotificationManager getNotificationManager() {
        return this.notificationManager;
    }

    public AuthManager getAuthManager() {
        return new AuthManager(userRepository);
    }
}
