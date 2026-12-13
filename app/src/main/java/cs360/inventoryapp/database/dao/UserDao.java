/*
 * FILE: UserDao.java
 *
 * PURPOSE: This file implements the UserDao class, which is responsible for
 * managing database operations related to user accounts.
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
 * - Create and manage user accounts.
 * - Interface with the database to perform CRUD operations on user accounts.
 */

package cs360.inventoryapp.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.time.Instant;
import java.util.List;

import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.database.models.ManagerDashboardMetrics;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

@Dao
public interface UserDao {
    // Create user by admin
    @Insert
    void createUser(UserEntity user);

    // Activate user account by user
    @Update(onConflict = OnConflictStrategy.REPLACE)
    void activateUser(UserEntity user);

    // Method to update user
    @Update(onConflict = OnConflictStrategy.REPLACE)
    void updateUser(UserEntity user);

    // Soft delete user (deactivate account)
    @Query("UPDATE users SET status = :status WHERE user_id = :userId")
    void removeUser(long userId, UserStatus status);

    // Get user list
    @Query("SELECT * FROM users")
    LiveData<List<UserEntity>> getUserList();

    // Get data for ManagerDashboardMetrics
    @Query("SELECT " +
            "(SELECT COUNT(*) FROM users WHERE status = 'PENDING_HIRE') AS pendingHiresCount, " +
            "(SELECT COUNT(*) FROM users WHERE status = 'PENDING_FIRE') AS pendingFiresCount, " +
            "(SELECT COUNT(*) FROM users WHERE is_online = 'ONLINE') AS onlineUsersCount, " +
            "(SELECT COUNT(*) FROM audit_logs WHERE timestamp > :weekAgo) AS recentAuditsCount")
    LiveData<ManagerDashboardMetrics> getManagerDashboardMetrics(Instant weekAgo);

    // Get user by employee ID
    @Query("SELECT * FROM users WHERE employee_id = :employeeId")
    LiveData<UserEntity> getUserByEmployeeId(String employeeId);

    // Get user by user ID
    @Query("SELECT * FROM users WHERE user_id = :userId")
    LiveData<UserEntity> getUserByUserId(long userId);

    // Authentication methods
    // Get user by employee ID, not live data, one-time read
    @Query("SELECT * FROM users WHERE employee_id = :employeeId")
    UserEntity getUserForAuthentication(String employeeId);

    // Get user by user ID
    @Query("SELECT * FROM users WHERE user_id = :userId")
    UserEntity getUserForAuthenticationByUserId(long userId);

    // Get password hash by employee ID
    @Query("SELECT password_hash FROM users WHERE employee_id = :employeeId")
    String getPasswordHashByEmployeeId(String employeeId);

    // Get user ID by employee ID
    @Query("SELECT user_id FROM users WHERE employee_id = :employeeId")
    long getUserIdByEmployeeId(String employeeId);

    // Update user online status
    @Query("UPDATE users SET is_online = :status WHERE user_id = :userId")
    void updateUserOnlineStatus(long userId, UserOnlineStatus status);

    // Update user role
    @Query("UPDATE users SET role = :newRole WHERE user_id = :userId")
    void updateUserRole(long userId, UserRole newRole);

    // Delete user by employeeID
    @Query("DELETE FROM users WHERE employee_id = :employeeId")
    void deleteUserByEmployeeId(String employeeId);

    // Set user account lockout duration
    @Query("UPDATE users SET locked_until = :time WHERE user_id = :userId")
    void setLockedUntil(long userId, Instant time);

    // Set user login attempts
    @Query("UPDATE users SET login_attempts = :loginAttempts WHERE user_id = :userId")
    void setLoginAttempts(long userId, int loginAttempts);

    // Set user lockout count
    @Query("UPDATE users SET lockout_count = :lockoutCount WHERE user_id = :userId")
    void setLockoutCount(long userId, int lockoutCount);

    // Get count of all users
    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();
}