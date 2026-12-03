/*
 * FILE: UserRepository.java
 *
 * PURPOSE: This file implements the UserRepository class, which is responsible
 * for abstracting database operations related to inventory users.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/01/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Fetches data from the database.
 * - Provides methods to perform CRUD operations on inventory users.
 * - Communicates with the UserDao to perform database operations.
 */

package cs360.inventoryapp.database.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserStatus;

public class UserRepository {
    private final UserDao userDao;
    private final ExecutorService executorService;

    public UserRepository(UserDao userDao, ExecutorService executorService) {
        this.userDao = userDao;
        this.executorService = executorService;
    }

    // Wrapper method to get all users
    // Room queries using LiveData prevent race conditions
    // and execute asynchronously.
    public LiveData<List<UserEntity>> getAllUsers() {
        return userDao.getUserList();
    }

    // Wrapper method for creating user
    // ExecutorService prevents race conditions by executing queries on a separate thread
    public void createUser(UserEntity user) {
        executorService.execute(() -> {
            try {
                // Try to create new user by inserting into database
                userDao.createUser(user);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to create user.", e);
            }
        });
    }

    // Wrapper method for activating user
    public void activateUser(UserEntity user) {
        try {
            executorService.execute(() -> userDao.activateUser(user));
        } catch (Exception e) {
            // Log error if query fails
            Log.e("UserRepository", "Failed to activate user.", e);
        }
    }

    // Wrapper method for removing user
    public void removeUser(long userId) {
        try {
            executorService.execute(() -> userDao.removeUser(userId, UserStatus.DEACTIVATED));
        } catch (Exception e) {
            // Log error if query fails
            Log.e("UserRepository", "Failed to remove user.", e);
        }
    }

    // Wrapper method for retrieving user by employee ID
    public LiveData<UserEntity> getUserByEmployeeId(String employeeId) {
        return userDao.getUserByEmployeeId(employeeId);
    }

    // Wrapper method for retrieving user by user ID
    public LiveData<UserEntity> getUserByUserId(long userId) {
        return userDao.getUserByUserId(userId);
    }

    // Wrapper method for retrieving password hash by employee ID
    public LiveData<String> getPasswordHashByEmployeeId(String employeeId) {
        return userDao.getPasswordHashByEmployeeId(employeeId);
    }

    // Wrapper method for updating user role
    public void updateUserRole(long userId, String newRole) {
        try {
            executorService.execute(() -> userDao.updateUserRole(userId, newRole));
        } catch (Exception e) {
            // Log error if query fails
            Log.e("UserRepository", "Failed to update user role.", e);
        }
    }

    // Wrapper method for updating user online status
    public void updateUserOnlineStatus(long userId, UserOnlineStatus status) {
        try {
            executorService.execute(() -> userDao.updateUserOnlineStatus(userId, status));
        } catch (Exception e) {
            // Log error if query fails
            Log.e("UserRepository", "Failed to update user online status.", e);
        }
    }
}
