/*
 * FILE: DatabaseMigrations.java
 *
 * PURPOSE: This file implements the DatabaseMigrations class, which is responsible
 * for migrating the Room database between versions.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/29/2026
 * LAST REVISED: 12/12/2026
 *
 * RESPONSIBILITIES:
 * - Define database migrations.
 * - Migrate the Room database between defined versions.
 */

package cs360.inventoryapp.database.migrations;

import android.database.Cursor;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

public class DatabaseMigrations {
    public static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("PRAGMA foreign_keys = OFF;");
            // Drop tables from original database (version 6) that are unused in this new version
            database.execSQL("DROP TABLE IF EXISTS new_hires_and_fires");
            database.execSQL("DROP TABLE IF EXISTS shipments");
            database.execSQL("DROP TABLE IF EXISTS purchase_orders");

            // Migrate products table to set variable changes
            database.execSQL("CREATE TABLE IF NOT EXISTS `products_new` (" +
                    "`item_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`image_path` TEXT, " +
                    "`title` TEXT NOT NULL, " +
                    "`description` TEXT NOT NULL, " +
                    "`sku` TEXT, " +
                    "`location` TEXT NOT NULL, " +
                    "`is_active` INTEGER NOT NULL, " +
                    "`modified` INTEGER)"
            );

            // Copy data from old table to new table and set defaults
            database.execSQL("INSERT INTO `products_new` (" +
                    "`item_id`, `image_path`, `title`, `description`, `sku`, " +
                    "`location`, `is_active`, `modified`) " +
                    "SELECT `item_id`, `image_path`, " +
                    "IFNULL(`title`, ''), " +
                    "IFNULL(`description`, ''), " +
                    "`sku`, " +
                    "IFNULL(`location`, ''), " +
                    "IFNULL(`is_active`, 1), " +
                    "IFNULL(`modified`, 0) " +
                    "FROM `products`"
            );

            // Create NEW child table 'product_batches'
            database.execSQL("CREATE TABLE IF NOT EXISTS `product_batches_new` (" +
                    "`batch_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`product_id` INTEGER NOT NULL, " +
                    "`quantity` INTEGER NOT NULL, " +
                    "`expiration` INTEGER, " +
                    "`modified` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`product_id`) " +
                    "REFERENCES `products`(`item_id`) " +
                    "ON UPDATE NO ACTION " +
                    "ON DELETE CASCADE)"
            );

            // Copy old product quantities, expiration dates, and modified dates to new table
            database.execSQL("INSERT INTO `product_batches_new` (" +
                    "`product_id`, `quantity`, `expiration`, `modified`) " +
                    "SELECT `item_id`, " +
                    "IFNULL(`quantity`, 0), " +
                    "`expiration`, " +
                    "IFNULL(`modified`, 0) " +
                    "FROM `products`"
            );

            // Drop old products table
            database.execSQL("DROP TABLE `products`");
            // Rename new table to old table name
            database.execSQL("ALTER TABLE `products_new` RENAME TO `products`");
            database.execSQL("ALTER TABLE `product_batches_new` RENAME TO `product_batches`");
            // Unique index for products table
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_products_sku` ON `products` (`sku`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_product_batches_product_id` ON `product_batches` (`product_id`)");

            // Migrate users table to set variable changes
            database.execSQL("CREATE TABLE IF NOT EXISTS `users_new` (" +
                    "`user_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`employee_id` TEXT NOT NULL, " +
                    "`role` TEXT NOT NULL, " +
                    "`status` TEXT NOT NULL, " +
                    "`full_name` TEXT NOT NULL, " +
                    "`password_hash` TEXT NOT NULL, " +
                    "`is_online` TEXT NOT NULL, " +
                    "`locked_until` INTEGER, " +
                    "`login_attempts` INTEGER NOT NULL, " +
                    "`lockout_count` INTEGER NOT NULL)"
            );

            // Copy data from old table to new table and set defaults
            database.execSQL("INSERT INTO `users_new` (" +
                    "`user_id`, `employee_id`, `role`, `status`, `full_name`, `password_hash`, " +
                    "`is_online`, `locked_until`, `login_attempts`, `lockout_count`) " +
                    "SELECT `user_id`, " +
                    "IFNULL(`employee_id`, ''), " +
                    "IFNULL(`role`, 'ASSOCIATE'), " +
                    "IFNULL(`status`, 'PENDING_HIRE'), " +
                    "IFNULL(`full_name`, ''), " +
                    "IFNULL(`password_hash`, ''), " +
                    "IFNULL(`is_online`, 'OFFLINE'), " +
                    "NULL, " +  // Default value for locked_until
                    "0, " +     // Default value for login_attempts
                    "0 " +      // Default value for lockout_count
                    "FROM `users`"
            );

            // Drop old table
            database.execSQL("DROP TABLE `users`");
            // Rename new table to old table name
            database.execSQL("ALTER TABLE `users_new` RENAME TO `users`");
            // Unique index for users table
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_employee_id` ON `users` (`employee_id`)");

            // Migrate audit_logs table to set variable changes
            database.execSQL("CREATE TABLE IF NOT EXISTS `audit_logs_new` (" +
                    "`log_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`user_id` INTEGER, " +
                    "`affected_user_id` INTEGER, " +
                    "`inventory_action` TEXT NOT NULL, " +
                    "`action_description` TEXT NOT NULL, " +
                    "`item_id` INTEGER, " +
                    "`timestamp` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`user_id`) " +
                    "REFERENCES `users`(`user_id`) " +
                    "ON UPDATE NO ACTION " +
                    "ON DELETE SET NULL, " +
                    "FOREIGN KEY(`affected_user_id`) " +
                    "REFERENCES `users`(`user_id`) " +
                    "ON UPDATE NO ACTION " +
                    "ON DELETE SET NULL, " +
                    "FOREIGN KEY(`item_id`) " +
                    "REFERENCES `products`(`item_id`) " +
                    "ON UPDATE NO ACTION " +
                    "ON DELETE SET NULL)"
            );

            // Copy data from old table to new table and set defaults
            // user_id (BEFORE)
            // affected_user_id (BEFORE)
            // description (BEFORE)
            // timestamp (default WAS current_timestamp; now it's Instant.now())
            database.execSQL("INSERT INTO `audit_logs_new` (" +
                    "`log_id`, `user_id`, `affected_user_id`, `inventory_action`, " +
                    "`action_description`, `item_id`, `timestamp`) " +
                    "SELECT `log_id`, " +
                    "`user_id`, " +
                    "CASE " +
                        "WHEN affected_user_id IS NULL THEN NULL " +
                        "WHEN affected_user_id = 0 THEN NULL " +
                        "ELSE affected_user_id " +
                    "END, " +
                    "CASE `inventory_action` " +
                        "WHEN 'CREATE_ITEM' THEN 'PRODUCT_ADDED' " +
                        "WHEN 'UPDATE_ITEM' THEN 'PRODUCT_UPDATED' " +
                        "WHEN 'DELETE_ITEM' THEN 'PRODUCT_DELETED' " +
                        "WHEN 'CREATE_USER' THEN 'USER_ADDED' " +
                        "WHEN 'ACTIVATE_USER' THEN 'USER_UPDATED' " +
                        "WHEN 'DELETE_USER' THEN 'USER_DELETED' " +
                        "WHEN 'UPDATE_QUANTITY' THEN 'QUANTITY_UPDATED' " +
                        "WHEN 'ACTION_REVERSED' THEN 'UNKNOWN' " +
                        "ELSE 'UNKNOWN' " +
                    "END, " +
                    "IFNULL(`action_description`, ''), " +
                    "`item_id`, " +
                    "IFNULL(`timestamp`, 0) " +
                    "FROM `audit_logs`"
            );

            // Drop old table
            database.execSQL("DROP TABLE `audit_logs`");
            // Rename new table to old table name
            database.execSQL("ALTER TABLE `audit_logs_new` RENAME TO `audit_logs`");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_user_id` ON `audit_logs` (`user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_affected_user_id` ON `audit_logs` (`affected_user_id`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_item_id` ON `audit_logs` (`item_id`)");

            // Migrate notifications table to set variable changes
            database.execSQL("CREATE TABLE IF NOT EXISTS `notifications_new` (" +
                    "`notification_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`item_id` INTEGER NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`message` TEXT NOT NULL, " +
                    "`is_read` INTEGER NOT NULL, " +
                    "`timestamp` INTEGER NOT NULL, " +
                    "FOREIGN KEY(`item_id`) " +
                    "REFERENCES `products`(`item_id`) " +
                    "ON DELETE CASCADE)"
            );

            // Copy data from old table to new table and set defaults
            database.execSQL("INSERT INTO `notifications_new` (" +
                    "`notification_id`, `item_id`, `title`, `message`, `is_read`, `timestamp`) " +
                    "SELECT `notification_id`, " +
                    "`item_id`, " +
                    "IFNULL(`title`, ''), " +
                    "IFNULL(`message`, ''), " +
                    "IFNULL(`is_read`, 0), " +
                    "IFNULL(`timestamp`, 0) " +
                    "FROM `notifications`"
            );

            // Drop old table
            database.execSQL("DROP TABLE `notifications`");
            // Rename new table to old table name
            database.execSQL("ALTER TABLE `notifications_new` RENAME TO `notifications`");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_item_id` ON `notifications` (`item_id`)");

            database.execSQL("PRAGMA foreign_keys = ON;");
            try (Cursor foreignKeyCheck = database.query("PRAGMA foreign_key_check")) {
                if (foreignKeyCheck.moveToFirst()) {
                    throw new IllegalStateException("Foreign key violation post migration!");
                }
            }
        }
    };
}
