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
 * LAST REVISED: 11/30/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage the Room database.
 */

package cs360.inventoryapp;

import android.app.Application;

import androidx.room.Room;

import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.migrations.DatabaseMigrations;

public class InventoryApplication extends Application {
    // Instantiate singleton instance of database
    private InventoryRoomDatabase database;

    // Create database when application is created
    // Ensure that migrations are applied
    @Override
    public void onCreate() {
        super.onCreate();
        database = Room.databaseBuilder(
                getApplicationContext(),
                InventoryRoomDatabase.class,
                "inventory_database"
        ).addMigrations(
                DatabaseMigrations.MIGRATION_6_7
        ).build();
    }
    public InventoryRoomDatabase getDatabase() {
        return database;
    }
}
