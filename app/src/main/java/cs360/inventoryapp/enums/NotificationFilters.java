/*
 * FILE: NotificationFilters.java
 *
 * PURPOSE: This file implements the NotificationFilters enum, which is responsible
 * for defining notification filter options for the inventory management system.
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
 * - Define notification filters.
 */

package cs360.inventoryapp.enums;

public enum NotificationFilters {
    // This is the fallback default for any unrecognized values
    // or database errors.
    ALL,
    UNREAD,
    READ;
}
