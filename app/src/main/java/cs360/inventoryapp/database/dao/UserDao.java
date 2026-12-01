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
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage user accounts.
 * - Interface with the database to perform CRUD operations on user accounts.
 */

package cs360.inventoryapp.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserStatus;

//TODO: fix account creation logic so that admin creates account with basic password and employee simply changes password
//TODO: add login attempt cap
//TODO: add password complexity requirements
//TODO: complete undo action functionality

@Dao
public interface UserDao {
    // Create user by admin
    @Insert
    void createUserByAdmin(UserEntity user);

    // Activate user account by user
    @Insert
    void activateUser(UserEntity user);

    // Get user list
    @Query("SELECT * FROM users")
    List<UserEntity> getUserList();

    // Get user by employee ID
    @Query("SELECT * FROM users WHERE employee_id = :employeeId")
    UserEntity getUserByEmployeeId(String employeeId);

    // Get user by user ID
    @Query("SELECT * FROM users WHERE user_id = :userId")
    UserEntity getUserByUserId(long userId);

    // Get online users count
    @Query("SELECT COUNT(*) FROM users WHERE is_online = :status")
    int getOnlineUsersCount(UserOnlineStatus status);

    // Update user online status
    @Query("UPDATE users SET is_online = :status WHERE user_id = :userId")
    void updateUserOnlineStatus(long userId, UserOnlineStatus status);

    // Update user role
    @Query("UPDATE users SET role = :newRole WHERE user_id = :userId")
    void updateUserRole(long userId, String newRole);

    // Soft delete user (deactivate account)
    @Query("UPDATE users SET status = :status WHERE user_id = :userId")
    void removeUser(long userId, UserStatus status);

    // Get password hash by employee ID
    @Query("SELECT password_hash FROM users WHERE employee_id = :employeeId")
    String getPasswordHashByEmployeeId(String employeeId);

    // Get total number of recently hired employees whose accounts need activated
    @Query("SELECT COUNT(*) FROM users WHERE status = :status")
    int getTotalNewHires(UserStatus status);

    // Get total number of recently fired employees whose accounts need deactivated
    @Query("SELECT COUNT(*) FROM users WHERE status = :status")
    int getTotalNewFires(UserStatus status);
}