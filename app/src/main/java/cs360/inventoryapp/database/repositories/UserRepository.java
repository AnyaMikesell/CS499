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

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.common.DatabaseResult;
import cs360.inventoryapp.config.InventoryConfig;
import cs360.inventoryapp.database.dao.UserDao;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.database.models.ManagerDashboardMetrics;
import cs360.inventoryapp.enums.ActionType;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

public class UserRepository {
    private final UserDao userDao;
    private final ExecutorService executorService;
    private final AuditLogRepository auditLogRepository;
    private final LiveData<ManagerDashboardMetrics> managerDashboardMetrics;

    public UserRepository(UserDao userDao, AuditLogRepository auditLogRepository, ExecutorService executorService) {
        this.userDao = userDao;
        this.executorService = executorService;
        this.auditLogRepository = auditLogRepository;
        this.managerDashboardMetrics = userDao.getManagerDashboardMetrics(InventoryConfig.getWeekAgo());
    }

    // Wrapper method to get all users
    // Room queries using LiveData prevent race conditions
    // and execute asynchronously.
    public LiveData<List<UserEntity>> getAllUsers() {
        return userDao.getUserList();
    }

    // Wrapper method to get manager dashboard metrics
    public LiveData<ManagerDashboardMetrics> getManagerDashboardMetrics() {
        return managerDashboardMetrics;
    }

    // Wrapper method for creating user
    // ExecutorService prevents race conditions by executing queries on a separate thread
    public void createUser(UserEntity user) {
        executorService.execute(() -> {
            try {
                // Try to create new user by inserting into database
                userDao.createUser(user);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.USER_ADDED,
                        "User Account for Employee: " + user.getEmployeeId() + " created.",
                        null,
                        user.getId()
                );
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to create user.", e);
            }
        });
    }

    // Wrapper method for activating user
    public void activateUser(UserEntity user) {
        executorService.execute(() -> {
            try {
                userDao.activateUser(user);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.USER_UPDATED,
                        "User Account for Employee: " + user.getEmployeeId() + " activated by employee.",
                        null,
                        user.getId()
                );
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to activate user.", e);
            }
        });
    }

    // Wrapper method for updating user
    public void updateUser(UserEntity user) {
        executorService.execute(() -> {
            try {
                userDao.updateUser(user);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.USER_UPDATED,
                        "User Account for Employee: " + user.getEmployeeId() + " modified.",
                        null,
                        user.getId()
                );
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to update user.", e);
            }
        });
    }

    // Wrapper method for removing user
    public void removeUser(long userId) {
        executorService.execute(() -> {
            try {
                userDao.removeUser(userId, UserStatus.DEACTIVATED);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.USER_DELETED,
                        "User Account: " + userId + " was deactivated.",
                        null,
                        userId
                );
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to remove user.", e);
            }
        });
    }

    // Wrapper method for retrieving user by employee ID
    public LiveData<UserEntity> getUserByEmployeeId(String employeeId) {
        return userDao.getUserByEmployeeId(employeeId);
    }

    // Wrapper method for retrieving user by user ID
    public LiveData<UserEntity> getUserByUserId(long userId) {
        return userDao.getUserByUserId(userId);
    }

    // Authentication methods
    // Wrapper method for retrieving user for authentication
    public Future<DatabaseResult<UserEntity>> getUserForAuthentication(String employeeId) {
        return executorService.submit(() -> {
            try {
                // Try to retrieve user by employee ID and return result if successful
                UserEntity user = userDao.getUserForAuthentication(employeeId);
                return DatabaseResult.querySuccess(user);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to retrieve user for authentication.", e);
                return DatabaseResult.queryFailure("Failed to retrieve user account.");
            }
        });
    }

    // Wrapper method for retrieving user for authentication by user ID
    public Future<DatabaseResult<UserEntity>> getUserForAuthenticationByUserId(long userId) {
        return executorService.submit(() -> {
            try {
                // Try to retrieve user by user ID and return result if successful
                UserEntity user = userDao.getUserForAuthenticationByUserId(userId);
                return DatabaseResult.querySuccess(user);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to retrieve user for authentication.", e);
                return DatabaseResult.queryFailure("Failed to retrieve user account.");
            }
        });
    }

    // Wrapper method for retrieving password hash by employee ID
    public Future<DatabaseResult<String>> getPasswordHashByEmployeeId(String employeeId) {
        return executorService.submit(() -> {
            try {
                // Try to retrieve password hash by employee ID and return result if successful
                String passwordHash = userDao.getPasswordHashByEmployeeId(employeeId);
                return DatabaseResult.querySuccess(passwordHash);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to retrieve password hash by employee ID.", e);
                return DatabaseResult.queryFailure("Failed to retrieve password hash.");
            }
        });
    }

    // Wrapper method for updating user online status
    public void updateUserOnlineStatus(long userId, UserOnlineStatus status) {
        executorService.execute(() -> {
            try {
                userDao.updateUserOnlineStatus(userId, status);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to update user online status.", e);
            }
        });
    }

    // Wrapper method for updating user role
    public void updateUserRole(long userId, UserRole newRole) {
        executorService.execute(() -> {
            try {
                userDao.updateUserRole(userId, newRole);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.USER_UPDATED,
                        "Permissions for user: " + userId + " updated to " + newRole.name() + ".",
                        null,
                        userId
                );
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to update user role.", e);
            }
        });
    }

    // Wrapper method for deleting user by employee ID
    public void deleteUserByEmployeeId(String employeeId) {
        executorService.execute(() -> {
            try {
                userDao.deleteUserByEmployeeId(employeeId);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.USER_DELETED,
                        "User Account for Employee: " + employeeId + " deleted.",
                        null,
                        null
                );
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to delete user.", e);
            }
        });
    }

    // Wrapper method for setting user account lockout time
    public void setLockedUntil(long userId, Instant time) {
        executorService.execute(() -> {
            try {
                userDao.setLockedUntil(userId, time);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to set user account lockout duration.", e);
            }
        });
    }

    // Wrapper method for setting user login attempts
    public void setLoginAttempts(long userId, int loginAttempts) {
        executorService.execute(() -> {
            try {
                userDao.setLoginAttempts(userId, loginAttempts);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to set user login attempts.", e);
            }
        });
    }

    // Wrapper method for setting user lockout count
    public void setLockoutCount(long userId, int lockoutCount) {
        executorService.execute(() -> {
            try {
                userDao.setLockoutCount(userId, lockoutCount);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("UserRepository", "Failed to set user lockout count.", e);
            }
        });
    }
}
