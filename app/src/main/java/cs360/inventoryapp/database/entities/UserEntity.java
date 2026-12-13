/*
 * FILE: UserEntity.java
 *
 * PURPOSE: This file implements the UserEntity class, which represents
 * the inventory user Room Entity.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Define user entity.
 * - Define users table and columns.
 * - Define foreign key relationships and indices.
 */

package cs360.inventoryapp.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.Instant;

import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

@Entity(tableName = "users",
        indices = {
                @Index(value = {"employee_id"}, unique = true)
        }
)
public class UserEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id")
    private final long id;
    @NonNull
    @ColumnInfo(name = "employee_id")
    private final String employeeId;
    @NonNull
    private UserRole role;
    @NonNull
    private UserStatus status;
    @NonNull
    @ColumnInfo(name = "full_name")
    private String name;
    @NonNull
    @ColumnInfo(name = "password_hash")
    private String passwordHash;
    @NonNull
    @ColumnInfo(name = "is_online")
    private UserOnlineStatus isOnline;

    // NEW FIELDS for authentication purposes
    // Default values are for new accounts/sessions
    @ColumnInfo(name = "locked_until")
    private Instant lockedUntil = null;
    @ColumnInfo(name = "login_attempts")
    private int loginAttempts = 0;
    @ColumnInfo(name = "lockout_count")
    private int lockoutCount = 0;

    public UserEntity(long id, @NonNull String employeeId, @NonNull UserRole role,
               @NonNull String name, @NonNull String passwordHash,
               @NonNull UserStatus status, @NonNull UserOnlineStatus isOnline) {
        this.id = id;
        this.employeeId = employeeId;
        this.role = role;
        this.name = name;
        this.passwordHash = passwordHash;
        this.status = status;
        this.isOnline = isOnline;
    }

    // Overloaded constructor to allow setting default values
    @Ignore
    public UserEntity(@NonNull String employeeId, @NonNull UserRole role,
               @NonNull String name, @NonNull String passwordHash,
               @NonNull UserStatus status) {
        this(0, employeeId, role, name, passwordHash, status, UserOnlineStatus.OFFLINE);
    }

    // Fluent setter
    public void setIsOnline(@NonNull UserOnlineStatus isOnline) {
        this.isOnline = isOnline;
    }

    public void setLockedUntil(Instant time) {
        this.lockedUntil = time;
    }

    public Instant getLockedUntil() {
        return this.lockedUntil;
    }

    public void setLoginAttempts(int loginAttempts) {
        this.loginAttempts = loginAttempts;
    }

    public int getLoginAttempts() {
        return this.loginAttempts;
    }

    public void setLockoutCount(int lockoutCount) {
        this.lockoutCount = lockoutCount;
    }

    public int getLockoutCount() {
        return this.lockoutCount;
    }

    // Method to get user's ID
    public long getId() {
        return this.id;
    }

    // Method to get user's employeeID
    @NonNull
    public String getEmployeeId() {
        return this.employeeId;
    }

    // Method to get user's role
    @NonNull
    public UserRole getRole() {
        return this.role;
    }

    // Method to set user's role
    public void setRole(@NonNull UserRole role) {
        this.role = role;
    }

    // Method to get user's name
    @NonNull
    public String getName() {
        return this.name;
    }

    // Method to set user's name
    public void setName(@NonNull String name) {
        this.name = name;
    }

    // Method to get user's hashed password
    @NonNull
    public String getPasswordHash() {
        return this.passwordHash;
    }

    // Method to set user's hashed password
    public void setPasswordHash(@NonNull String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Method to get user's status
    @NonNull
    public UserStatus getStatus() {
        return this.status;
    }

    // Method to set user's status
    public void setStatus(@NonNull UserStatus status) {
        this.status = status;
    }

    // Method to get a user's online status
    @NonNull
    public UserOnlineStatus isOnline() {
        return this.isOnline;
    }
}
