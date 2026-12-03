/*
 * FILE: PermissionManager.java
 *
 * PURPOSE: This file implements the PermissionManager class, which is responsible
 * for managing user permissions for the inventory management system.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 04/2/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Manage user permissions.
 */

package cs360.inventoryapp.permissions;

import java.util.EnumSet;

import cs360.inventoryapp.enums.UserRole;

// User role permissions manager class
public class PermissionManager {

    // Item deletion permission
    private static final EnumSet<UserRole> CAN_DELETE_ITEM =
            EnumSet.of(UserRole.ADMIN, UserRole.MANAGER, UserRole.SPECIALIST);

    // Item creation permission
    private static final EnumSet<UserRole> CAN_CREATE_ITEM =
            EnumSet.of(UserRole.ADMIN, UserRole.MANAGER, UserRole.SPECIALIST);

    // User creation permission
    private static final EnumSet<UserRole> CAN_CREATE_USER =
            EnumSet.of(UserRole.ADMIN);

    // Accessing audit logs permission
    private static final EnumSet<UserRole> CAN_VIEW_AUDIT_LOGS =
            EnumSet.of(UserRole.ADMIN);

    // Accessing admin screen permission
    private static final EnumSet<UserRole> CAN_ACCESS_ADMIN_SCREEN =
            EnumSet.of(UserRole.ADMIN);

    // Methods to handle permissions
    public static boolean canDeleteItem(UserRole role) {
        return CAN_DELETE_ITEM.contains(role);
    }

    public static boolean canCreateItem(UserRole role) {
        return CAN_CREATE_ITEM.contains(role);
    }

    public static boolean canCreateUser(UserRole role) {
        return CAN_CREATE_USER.contains(role);
    }

    public static boolean canViewLogs(UserRole role) {
        return CAN_VIEW_AUDIT_LOGS.contains(role);
    }

    public static boolean canAccessAdmin(UserRole role) {
        return CAN_ACCESS_ADMIN_SCREEN.contains(role);
    }
}
