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
 * LAST REVISED: 12/01/2026
 *
 * RESPONSIBILITIES:
 * - Fetches data from the database.
 * - Provides methods to perform CRUD operations on inventory users.
 * - Communicates with the UserDao to perform database operations.
 * - Cleans and formats data before returning it to the UI/View layer.
 */

package cs360.inventoryapp.database.repositories;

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
    public LiveData<List<UserEntity>> getAllUsers() {
        return userDao.getUserList();
    }

    // Wrapper methods for UserDao CRUD operations
    public void createUser(UserEntity user) {
        executorService.execute(() -> userDao.createUser(user));
    }

    public void activateUser(UserEntity user) {
        executorService.execute(() -> userDao.activateUser(user));
    }

    public void removeUser(long userId) {
        executorService.execute(() -> userDao.removeUser(userId, UserStatus.DEACTIVATED));
    }

    public LiveData<UserEntity> getUserByEmployeeId(String employeeId) {
        return userDao.getUserByEmployeeId(employeeId);
    }

    public LiveData<UserEntity> getUserByUserId(long userId) {
        return userDao.getUserByUserId(userId);
    }

    public LiveData<String> getPasswordHashByEmployeeId(String employeeId) {
        return userDao.getPasswordHashByEmployeeId(employeeId);
    }

    public void updateUserRole(long userId, String newRole) {
        executorService.execute(() -> userDao.updateUserRole(userId, newRole));
    }

    public void updateUserOnlineStatus(long userId, UserOnlineStatus status) {
        executorService.execute(() -> userDao.updateUserOnlineStatus(userId, status));
    }
}
