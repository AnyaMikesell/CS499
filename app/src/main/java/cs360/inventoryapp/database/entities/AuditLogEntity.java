/*
 * FILE: AuditLogEntity.java
 *
 * PURPOSE: This file implements the AuditLogEntity class, which represents
 * the inventory audit log Room Entity within the database.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Manage inventory audit logs.
 *
 * NOTE: Maintains original database's column names using snake case.
 * This maintains compatibility with the previously stored data while
 * improving maintainability.
 * Audit logs cannot be modified after creation.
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

@Entity(tableName = "audit_logs",
        foreignKeys = {@ForeignKey(
                entity = UserEntity.class,
                parentColumns = "user_id",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE
        ), @ForeignKey(
                entity = ProductEntity.class,
                parentColumns = "item_id",
                childColumns = "item_id",
                onDelete = ForeignKey.CASCADE
        ), @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "user_id",
                childColumns = "affected_user_id",
                onDelete = ForeignKey.CASCADE
        )},
        indices = {
                @Index(value = "user_id"),
                @Index(value = "affected_user_id"),
                @Index(value = "item_id")
        }
)
public class AuditLogEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "log_id")
    private final long id;
    @ColumnInfo(name = "user_id")
    private long userId;
    @ColumnInfo(name = "affected_user_id")
    private long affectedUserId;
    @NonNull
    @ColumnInfo(name = "inventory_action")
    private final String action;
    @NonNull
    @ColumnInfo(name = "action_description")
    private final String description;
    @ColumnInfo(name = "item_id")
    private long itemId;
    @NonNull
    private final Instant timestamp; //*default

    public AuditLogEntity(long id, long userId, long affectedUserId, @NonNull String action, @NonNull String description,
                   long itemId, @NonNull Instant timestamp) {
        this.id = id;
        this.userId = userId;
        this.affectedUserId = affectedUserId;
        this.action = action;
        this.description = description;
        this.itemId = itemId;
        this.timestamp = timestamp;
    }

    // Overloaded constructor for setting defaults
    @Ignore
    public AuditLogEntity(long userId, @NonNull String action, @NonNull String description, @NonNull Instant timestamp) {
        this(0, userId, 0, action, description, 0, timestamp);
    }

    // Fluent setters to enable chaining
    public AuditLogEntity setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public AuditLogEntity setAffectedUserId(long affectedUserId) {
        this.affectedUserId = affectedUserId;
        return this;
    }

    public AuditLogEntity setItemId(long itemId) {
        this.itemId = itemId;
        return this;
    }

    // Method to get audit log ID
    public long getAuditLogId() {
        return this.id;
    }

    // Method to get audit log user ID
    public long getAuditLogUserId() {
        return this.userId;
    }

    // Method to get audit log affected user ID
    public long getAffectedUserId() {
        return this.affectedUserId;
    }

    // Method to get audit log action
    public String getAuditAction() {
        return this.action;
    }

    // Method to get audit log description
    public String getAuditLogDescription() {
        return this.description;
    }

    // Method to get audit log timestamp
    public Instant getAuditLogTimestamp() {
        return this.timestamp;
    }

    // Method to get audit log item ID
    public long getAuditLogItemId() {
        return this.itemId;
    }
}
