/*
 * FILE: RoomConverters.java
 *
 * PURPOSE: This file implements the RoomConverters class, which is responsible
 * for converting between strings and enum types.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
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

import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.UserRole;

public class RoomConverters {
    @TypeConverter
    public static UserRole userRoleFromString(String value) {
        return UserRole.valueOf(value.toUpperCase());
    }

    @TypeConverter
    public static String userRoleToString(UserRole role) {
        return role.name();
    }

    @TypeConverter
    public static InventoryDatabase.UserOnlineStatus userOnlineStatusFromString(String value) {
        return InventoryDatabase.UserOnlineStatus.valueOf(value.toUpperCase());
    }

    @TypeConverter
    public static String userOnlineStatusToString(InventoryDatabase.UserOnlineStatus status) {
        return status.name();
    }

    @TypeConverter
    public static InventoryDatabase.UserStatus userStatusFromString(String value) {
        return InventoryDatabase.UserStatus.valueOf(value.toUpperCase());
    }

    @TypeConverter
    public static String userStatusToString(InventoryDatabase.UserStatus status) {
        return status.name();
    }
}
