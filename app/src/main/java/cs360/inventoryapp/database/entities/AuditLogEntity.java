/*
 * FILE: AuditLogEntity.java
 *
 * PURPOSE: This file implements the AuditLogEntity class, which represents
 * the inventory audit log Room Entity within the database.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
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

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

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
        )}
)
public class AuditLogEntity {
    @PrimaryKey
    @ColumnInfo(name = "log_id")
    private final long id;
    @ColumnInfo(name = "user_id")
    private final long userId;
    @ColumnInfo(name = "affected_user_id")
    private final long affectedUserId;
    @ColumnInfo(name = "inventory_action")
    private final String action;
    @ColumnInfo(name = "action_description")
    private final String description;
    @ColumnInfo(name = "item_id")
    private final long itemId;
    private final long timestamp;

    AuditLogEntity(long id, long userId, long affectedUserId, String action, String description,
                   long itemId, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.affectedUserId = affectedUserId;
        this.action = action;
        this.description = description;
        this.itemId = itemId;
        this.timestamp = timestamp;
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
    public long getAuditLogTimestamp() {
        return this.timestamp;
    }

    // Method to get audit log item ID
    public long getAuditLogItemId() {
        return this.itemId;
    }
}
