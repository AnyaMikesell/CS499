package cs360.inventoryapp.permissions;

import java.util.EnumSet;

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
