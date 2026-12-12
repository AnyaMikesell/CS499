package cs360.inventoryapp.permissions;

import cs360.inventoryapp.database.InventoryDatabase;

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
