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
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Convert Strings to Enum values.
 * - Convert Enum values to string types.
 */

package cs360.inventoryapp.database.converters;

import androidx.room.TypeConverter;

import cs360.inventoryapp.enums.UserStatus;
import cs360.inventoryapp.enums.UserOnlineStatus;
import cs360.inventoryapp.enums.NotificationFilters;
import cs360.inventoryapp.permissions.UserRole;

public class EnumConverters {
    // Convert strings to UserRole enum values
    @TypeConverter
    public static UserRole userRoleFromString(String value) {
        return UserRole.valueOf(value.toUpperCase());
    }

    // Convert UserRole enum values to Strings
    @TypeConverter
    public static String userRoleToString(UserRole role) {
        return role.name();
    }

    // Convert strings to UserOnlineStatus enum values
    @TypeConverter
    public static UserOnlineStatus userOnlineStatusFromString(String value) {
        return UserOnlineStatus.valueOf(value.toUpperCase());
    }

    // Convert UserOnlineStatus enum values to strings
    @TypeConverter
    public static String userOnlineStatusToString(UserOnlineStatus status) {
        return status.name();
    }

    // Convert strings to UserStatus enum values
    @TypeConverter
    public static UserStatus userStatusFromString(String value) {
        return UserStatus.valueOf(value.toUpperCase());
    }

    // Convert UserStatus enum values to strings
    @TypeConverter
    public static String userStatusToString(UserStatus status) {
        return status.name();
    }

    // Convert strings to NotificationFilters enum values
    @TypeConverter
    public static NotificationFilters notificationFilterFromString(String value) {
        return NotificationFilters.valueOf(value.toUpperCase());
    }

    // Convert NotificationFilters enum values to strings
    @TypeConverter
    public static String notificationFilterToString(NotificationFilters filter) {
        return filter.name();
    }
}
