/*
 * FILE: UserStatus.java
 *
 * PURPOSE: This file implements the UserStatus enum, which is responsible
 * for defining user/employee statuses in the inventory management system.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Define user statuses.
 */

package cs360.inventoryapp.enums;

public enum UserStatus {
    PENDING_HIRE,
    PENDING_FIRE,
    // This is the fallback default for any unrecognized values
    // or database errors.
    ACTIVE,
    DEACTIVATED,
    ACCOUNT_PERMANENTLY_LOCKED;
}
