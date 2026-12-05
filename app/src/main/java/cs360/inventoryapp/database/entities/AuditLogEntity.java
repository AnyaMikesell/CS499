/*
 * FILE: AuditLogEntity.java
 *
 * PURPOSE: This file implements the AuditLogEntity class, which represents
 * the inventory audit log Room Entity.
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
 * - Define audit log entity.
 * - Define audit_logs table and columns.
 * - Define foreign key relationships and indices.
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

import cs360.inventoryapp.enums.ActionType;

@Entity(tableName = "audit_logs",
        foreignKeys = {@ForeignKey(
                entity = UserEntity.class,
                parentColumns = "user_id",
                childColumns = "user_id",
                onDelete = ForeignKey.SET_NULL
        ), @ForeignKey(
                entity = ProductEntity.class,
                parentColumns = "item_id",
                childColumns = "item_id",
                onDelete = ForeignKey.SET_NULL
        ), @ForeignKey(
                entity = UserEntity.class,
                parentColumns = "user_id",
                childColumns = "affected_user_id",
                onDelete = ForeignKey.SET_NULL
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
    private final Long userId;
    @ColumnInfo(name = "affected_user_id")
    private Long affectedUserId;
    @NonNull
    @ColumnInfo(name = "inventory_action")
    private final ActionType action;
    @NonNull
    @ColumnInfo(name = "action_description")
    private final String description;
    @ColumnInfo(name = "item_id")
    private Long itemId;
    @NonNull
    private final Instant timestamp;

    public AuditLogEntity(long id, Long userId, Long affectedUserId, @NonNull ActionType action, @NonNull String description,
                   Long itemId, @NonNull Instant timestamp) {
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
    public AuditLogEntity(long userId, @NonNull ActionType action, @NonNull String description, @NonNull Instant timestamp) {
        this(0, userId, null, action, description, null, timestamp);
    }

    // Fluent setters to enable chaining
    public AuditLogEntity setAffectedUserId(Long affectedUserId) {
        this.affectedUserId = affectedUserId;
        return this;
    }

    public AuditLogEntity setItemId(Long itemId) {
        this.itemId = itemId;
        return this;
    }

    // Method to get audit log ID
    public long getId() {
        return this.id;
    }

    // Method to get audit log user ID
    public Long getUserId() {
        return this.userId;
    }

    // Method to get audit log affected user ID
    public Long getAffectedUserId() {
        return this.affectedUserId;
    }

    // Method to get audit log action
    @NonNull
    public ActionType getAction() {
        return this.action;
    }

    // Method to get audit log description
    @NonNull
    public String getDescription() {
        return this.description;
    }

    // Method to get audit log timestamp
    @NonNull
    public Instant getTimestamp() {
        return this.timestamp;
    }

    // Method to get audit log item ID
    public Long getItemId() {
        return this.itemId;
    }
}
