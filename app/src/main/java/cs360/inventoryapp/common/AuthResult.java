/*
 * FILE: AuthResult.java
 *
 * PURPOSE: This file implements the AuthResult class, which is responsible
 * for managing authentication related database query results.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Performs authentication related database queries by interacting with the repositories.
 * - Handles the database query results.
 */

package cs360.inventoryapp.common;

import cs360.inventoryapp.database.entities.UserEntity;

public class AuthResult {
    private final boolean success;
    private final String message;
    private final UserEntity user;

    private AuthResult(boolean success, String message, UserEntity user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    // Factory methods for creating AuthResult instances
    // Successful instance; query succeeded
    public static AuthResult success(UserEntity user) {
        return new AuthResult(true, null, user);
    }

    // Failed instance; query failed
    public static AuthResult failure(String message) {
        return new AuthResult(false, message, null);
    }

    // Verify success of query
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public UserEntity getUser() {
        return user;
    }
}
