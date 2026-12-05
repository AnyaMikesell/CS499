/*
 * FILE: EnumConverters.java
 *
 * PURPOSE: This file implements the EnumConverters class, which is responsible
 * for converting between strings and enum types. Allows Android Room to
 * automatically convert Java objects to SQL types.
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
 * - Convert Strings to Enum values.
 * - Convert Enum values to string types.
 */

package cs360.inventoryapp.database.converters;

import androidx.room.TypeConverter;

import cs360.inventoryapp.enums.ActionType;
import cs360.inventoryapp.enums.UserStatus;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.NotificationFilters;
import cs360.inventoryapp.enums.UserRole;

public class EnumConverters {
    // Convert strings to UserRole enum values
    @TypeConverter
    public static UserRole userRoleFromString(String value) {
        try {
            return UserRole.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // Return a default value if the string is not recognized
            return UserRole.ASSOCIATE;
        }

    }

    // Convert UserRole enum values to Strings
    @TypeConverter
    public static String userRoleToString(UserRole role) {
        return role.name();
    }

    // Convert strings to UserOnlineStatus enum values
    @TypeConverter
    public static UserOnlineStatus userOnlineStatusFromString(String value) {
        try {
            return UserOnlineStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // Return a default value if the string is not recognized
            return UserOnlineStatus.OFFLINE;
        }
    }

    // Convert UserOnlineStatus enum values to strings
    @TypeConverter
    public static String userOnlineStatusToString(UserOnlineStatus status) {
        return status.name();
    }

    // Convert strings to UserStatus enum values
    @TypeConverter
    public static UserStatus userStatusFromString(String value) {
        try {
            return UserStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // Return a default value if the string is not recognized
            return UserStatus.ACTIVE;
        }
    }

    // Convert UserStatus enum values to strings
    @TypeConverter
    public static String userStatusToString(UserStatus status) {
        return status.name();
    }

    // Convert strings to NotificationFilters enum values
    @TypeConverter
    public static NotificationFilters notificationFilterFromString(String value) {
        try {
            return NotificationFilters.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // Return a default value if the string is not recognized
            return NotificationFilters.ALL;
        }
    }

    // Convert NotificationFilters enum values to strings
    @TypeConverter
    public static String notificationFilterToString(NotificationFilters filter) {
        return filter.name();
    }

    // Convert strings to ActionType enum values
    @TypeConverter
    public static ActionType actionTypeFromString(String value) {
        try {
            return ActionType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // Return a default value if the string is not recognized
            return ActionType.UNKNOWN;
        }
    }

    // Convert ActionType enum values to strings
    @TypeConverter
    public static String actionTypeToString(ActionType action) {
        if (action == null) {
            return "UNKNOWN";
        }
        return action.name();
    }
}
