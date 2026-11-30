/*
 * FILE: UserRole.java
 *
 * PURPOSE: This file implements the UserRole class, which is responsible
 * for managing user roles in the inventory management system.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 4/2/2026
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Manage user roles.
 */

package cs360.inventoryapp.permissions;

// Enum to hold user roles -- ensures separation of concerns
// Improved maintainability and scalability
public enum UserRole {
    ADMIN,
    MANAGER,
    SPECIALIST,
    ASSOCIATE;

    // Convert string to role
    public static UserRole fromString(String role) {
        if (role == null || role.isEmpty()) {
            // Default to ASSOCIATE if role is null or empty
            return ASSOCIATE;
        }
        try {
            return UserRole.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Default to ASSOCIATE if role is invalid
            return ASSOCIATE;
        }
    }
}
