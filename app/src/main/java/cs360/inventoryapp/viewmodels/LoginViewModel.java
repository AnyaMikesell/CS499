/*
 * FILE: LoginViewModel.java
 *
 * PURPOSE: This file implements the LoginViewModel class, which is responsible for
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

//TODO: during refactor, wire activities to use this instead of AuthManager

public class LoginViewModel extends AndroidViewModel {
    private final AuthManager authManager;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        InventoryApplication app = (InventoryApplication) application;
        authManager = app.getAuthManager();
    }

    public AuthResult login(String employeeId, String password) {
        return authManager.login(employeeId, password);
    }

    public boolean createAccountByAdmin(String employeeId, String fullName, UserRole role) {
        return authManager.createAccountByAdmin(employeeId, fullName, role);
    }

    public boolean activateUserAccount(String employeeId, String name,
                                       String password, String verifyPassword) {
        return authManager.activateUserAccount(employeeId, name, password, verifyPassword);
    }

    public void logout() {
        authManager.logout();
    }

    public AuthManager getAuthManager() {
        return authManager;
    }
}
