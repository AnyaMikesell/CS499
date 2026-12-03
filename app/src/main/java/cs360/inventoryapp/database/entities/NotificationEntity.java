/*
 * FILE: NotificationEntity.java
 *
 * PURPOSE: This file implements the NotificationEntity class, which represents
 * the inventory notification Room Entity.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Define notification entity.
 * - Define notifications table and columns.
 * - Define foreign key relationships and indices.
 *
 * NOTE: Maintains original database's column names using snake case.
 * This maintains compatibility with the previously stored data while
 * improving maintainability.
 */

package cs360.inventoryapp.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.Instant;

@Entity(tableName = "notifications",
        foreignKeys = @ForeignKey(
                entity = ProductEntity.class,
                parentColumns = "item_id",
                childColumns = "item_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = @Index(value = "item_id")
)
public class NotificationEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "notification_id")
    private final long id;
    @ColumnInfo(name = "item_id")
    private final long itemId;
    @NonNull
    private final String title;
    @NonNull
    private final String message;
    @ColumnInfo(name = "is_read")
    private boolean isRead;
    @NonNull
    private final Instant timestamp;

    public NotificationEntity(long id, long itemId, @NonNull String title, @NonNull String message,
                       boolean isRead, @NonNull Instant timestamp) {
        this.id = id;
        this.itemId = itemId;
        this.title = title;
        this.message = message;
        this.isRead = isRead;
        this.timestamp = timestamp;
    }

    // Overloaded constructor for enabling auto incremented id
    @Ignore
    public NotificationEntity(long itemId, @NonNull String title, @NonNull String message,
                       boolean isRead, @NonNull Instant timestamp) {
        this(0, itemId, title, message, isRead, timestamp);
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
    @NonNull
    public String getTitle() {
        return this.title;
    }

    // Method to get notification message
    @NonNull
    public String getMessage() {
        return this.message;
    }

    // Method to check if notification is read
    public boolean getIsRead() {
        return this.isRead;
    }

    // Method to set notification read status
    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
    }

    // Method to get notification timestamp
    @NonNull
    public Instant getTimestamp() {
        return this.timestamp;
    }
}
