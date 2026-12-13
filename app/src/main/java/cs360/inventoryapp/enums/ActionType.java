/*
 * FILE: ActionType.java
 *
 * PURPOSE: This file implements the ActionType enum, which is responsible
 * for defining the different audit log action types.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Define audit log action types.
 */

package cs360.inventoryapp.enums;

public enum ActionType {
    PRODUCT_ADDED,
    PRODUCT_UPDATED,
    PRODUCT_DELETED,
    USER_ADDED,
    USER_UPDATED,
    USER_DELETED,
    QUANTITY_UPDATED,
    LOCATION_UPDATED,
    EXPIRATION_UPDATED,
    UNKNOWN;
}
