/*
 * FILE: InventoryRoomDatabase.java
 *
 * PURPOSE: This file implements the InventoryRoomDatabase class, which contains
 * the Room database for the inventory management system.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 11/30/2026
 *
 * RESPONSIBILITIES:
 * - Define and manage the Room database.
 */

package cs360.inventoryapp.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import cs360.inventoryapp.database.converters.DateConverters;
import cs360.inventoryapp.database.converters.EnumConverters;
import cs360.inventoryapp.database.dao.AuditLogDao;
import cs360.inventoryapp.database.dao.NotificationDao;
import cs360.inventoryapp.database.dao.ProductDao;
import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.AuditLogEntity;
import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.database.entities.ProductBatchEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.entities.UserEntity;

// Define database entities and version (incremented by one)
@Database(
        entities = {
                ProductEntity.class,
                UserEntity.class,
                AuditLogEntity.class,
                NotificationEntity.class,
                ProductBatchEntity.class
        },
        version = 7,
        exportSchema = true
)
// Define type converters class so database can automatically convert Java objects to SQL types
@TypeConverters({
        EnumConverters.class,
        DateConverters.class
        })
public abstract class InventoryRoomDatabase extends RoomDatabase {
    // Define DAOs to enable database queries
    public abstract ProductDao productDao();
    public abstract UserDao userDao();
    public abstract AuditLogDao auditLogDao();
    public abstract NotificationDao notificationDao();
}