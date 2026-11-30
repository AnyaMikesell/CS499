/*
 * FILE: UserEntity.java
 *
 * PURPOSE: This file implements the UserEntity class, which represents
 * the inventory user Room Entity within the database.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Manage inventory users.
 */


package cs360.inventoryapp.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserStatus;
import cs360.inventoryapp.permissions.UserRole;

@Entity(tableName = "users",
        indices = {
                @Index(value = {"employee_id"}, unique = true)
        }
)
public class UserEntity {
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    private final long id;
    @ColumnInfo(name = "employee_id")
    private final String employeeID;
    private UserRole role;
    @ColumnInfo(name = "full_name")
    private String name;
    @ColumnInfo(name = "password_hash")
    private String passwordHash;
    private UserStatus status;
    @ColumnInfo(name = "is_online")
    private UserOnlineStatus isOnline;

    UserEntity(long id, String employeeID, UserRole role, String name, String passwordHash,
               UserStatus status, UserOnlineStatus isOnline) {
        this.id = id;
        this.employeeID = employeeID;
        this.role = role;
        this.name = name;
        this.passwordHash = passwordHash;
        this.status = status;
        this.isOnline = isOnline;
    }

    // Method to get user's ID
    public long getId() {
        return this.id;
    }

    // Method to get user's employeeID
    public String getEmployeeId() {
        return this.employeeID;
    }

    // Method to get user's role
    public UserRole getRole() {
        return this.role;
    }

    // Method to set user's role purposes
    public void setRole(UserRole role) {
        this.role = role;
    }

    // Method to get user's name
    public String getName() {
        return this.name;
    }

    // Method to get user's hashed password
    public String getPasswordHash() {
        return this.passwordHash;
    }

    // Method to get user's status
    public UserStatus getStatus() {
        return this.status;
    }

    // Method to get a user's online status
    public UserOnlineStatus getOnline() {
        return this.isOnline;
    }

    // Method to set a user's online status
    public void setOnline(UserOnlineStatus isOnline) {
        this.isOnline = isOnline;
    }
}
