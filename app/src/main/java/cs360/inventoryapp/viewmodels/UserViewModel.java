/*
 * FILE: UserViewModel.java
 *
 * PURPOSE: This file implements the UserViewModel class, which is responsible
 * for abstracting Room database operations, caching data, and providing CRUD methods
 * for inventory users.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Provides methods to perform CRUD operations on inventory users.
 * - Communicates with the UserRepository to perform database operations.
 * - Cleans and formats data before returning it to the UI/View layer.
 */

package cs360.inventoryapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.authentication.PasswordUtils;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.database.models.ManagerDashboardMetrics;
import cs360.inventoryapp.database.repositories.UserRepository;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.enums.UserStatus;

public class UserViewModel extends AndroidViewModel {
    private final UserRepository repository;
    private final LiveData<ManagerDashboardMetrics> managerDashboardMetrics;

    // Constructor for UserViewModel
    public UserViewModel(@NonNull Application application) {
        super(application);
        InventoryApplication app = (InventoryApplication) application;
        repository = app.getUserRepository();
        managerDashboardMetrics = repository.getManagerDashboardMetrics();
    }

    // Wrapper method for creating/inserting new user account
    public void createUser(String employeeId, UserRole role, String name, @Nullable UserStatus status) {
        // Default password is employee ID
        String passwordHash = PasswordUtils.hashPassword(employeeId);

        // Set default status if not provided
        if (status == null) {
            status = UserStatus.PENDING_HIRE;
        }

        UserEntity user = new UserEntity(employeeId, role, name, passwordHash, status);
        repository.createUser(user);
    }

    // Wrapper methods for updating user account
    public void activateUser(UserEntity user) {
        repository.activateUser(user);
    }

    // Wrapper method for removing user account
    public void removeUser(long userId) {
        repository.removeUser(userId);
    }

    // Wrapper methods for retrieving user data
    public LiveData<List<UserEntity>> getAllUsers() {
        return repository.getAllUsers();
    }

    public LiveData<ManagerDashboardMetrics> getManagerDashboardMetrics() {
        return managerDashboardMetrics;
    }

    public LiveData<UserEntity> getUserByEmployeeId(String employeeId) {
        return repository.getUserByEmployeeId(employeeId);
    }

    public LiveData<UserEntity> getUserByUserId(long userId) {
        return repository.getUserByUserId(userId);
    }

    public void updateUserRole(long userId, UserRole newRole) {
        repository.updateUserRole(userId, newRole);
    }

    public void updateUserOnlineStatus(long userId, UserOnlineStatus status) {
        repository.updateUserOnlineStatus(userId, status);
    }
}
