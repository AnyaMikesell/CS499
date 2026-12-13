/*
 * FILE: AuthViewModel.java
 *
 * PURPOSE: This file implements the AuthViewModel class, which is responsible for
 * interacting with the authentication logic.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Manage user logins.
 */

package cs360.inventoryapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.common.AuthResult;
import cs360.inventoryapp.enums.UserRole;

public class AuthViewModel extends AndroidViewModel {
    private final AuthManager authManager;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        InventoryApplication app = (InventoryApplication) application;
        authManager = app.getAuthManager();
    }

    public AuthResult login(String employeeId, String password) {
        return authManager.login(employeeId, password);
    }

    public void createAccountByAdmin(String employeeId, String fullName, UserRole role) {
        authManager.createAccountByAdmin(employeeId, fullName, role);
    }

    public boolean createInitialAccount(String employeeId, String name, String password, String verifyPassword) {
        return authManager.createInitialAccount(employeeId, name, password, verifyPassword);
    }

    public boolean activateUserAccount(String employeeId, String name,
                                       String password, String verifyPassword) {
        return authManager.activateUserAccount(employeeId, name, password, verifyPassword);
    }

    public void logout() {
        authManager.logout();
    }
}
