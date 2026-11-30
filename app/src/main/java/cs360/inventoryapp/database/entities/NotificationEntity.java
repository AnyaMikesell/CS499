/*
 * FILE: NotificationEntity.java
 *
 * PURPOSE: This file implements the NotificationEntity class, which represents
 * the inventory notification Room Entity within the database.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Manage inventory notifications.
 *
 * NOTE: Maintains original database's column names using snake case.
 * This maintains compatibility with the previously stored data while
 * improving maintainability.
 */

package cs360.inventoryapp.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications",
        foreignKeys = @ForeignKey(
                entity = ProductEntity.class,
                parentColumns = "item_id",
                childColumns = "item_id",
                onDelete = ForeignKey.CASCADE
        )
)
public class NotificationEntity {
    @PrimaryKey
    @ColumnInfo(name = "notification_id")
    private final long id;
    @ColumnInfo(name = "item_id")
    private final long itemId;
    private final String title;
    private final String message;
    @ColumnInfo(name = "is_read")
    private boolean isRead;
    private final long timestamp;

    NotificationEntity(long id, long itemId, String title, String message, boolean isRead, long timestamp) {
        this.id = id;
        this.itemId = itemId;
        this.title = title;
        this.message = message;
        this.isRead = isRead;
        this.timestamp = timestamp;
    }

    // Method to get notification ID
    public long getId() {
        return this.id;
    }

    // Method to get notification item ID
    public long getItemId() {
        return this.itemId;
    }

    // Method to get notification title
    public String getTitle() {
        return this.title;
    }

    // Method to get notification message
    public String getMessage() {
        return this.message;
    }

    // Method to check if notification is read
    public boolean isRead() {
        return this.isRead;
    }

    // Method to set notification read status
    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }

    // Method to get notification timestamp
    public long getTimestamp() {
        return this.timestamp;
    }
}
