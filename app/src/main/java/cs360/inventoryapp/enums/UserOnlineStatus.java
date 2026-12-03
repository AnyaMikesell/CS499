/*
 * FILE: UserOnlineStatus.java
 *
 * PURPOSE: This file implements the UserOnlineStatus enum, which is responsible
 * for define user online/offline statuses in the inventory management system.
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
 * - Define user online/offline statuses.
 */

package cs360.inventoryapp.enums;

public enum UserOnlineStatus {
    ONLINE,
    // This is the fallback default for any unrecognized values
    // or database errors.
    OFFLINE,
    PAUSED;
}
