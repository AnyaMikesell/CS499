/*
 * FILE: InventoryConfig.java
 *
 * PURPOSE: This file implements the InventoryConfig class, which is responsible
 * for managing inventory configurations.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/29/2026
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage inventory configurations.
 * - Store shared inventory configuration data.
 * - Provide access to shared inventory configuration data.
 */

package cs360.inventoryapp.config;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class InventoryConfig {
    private InventoryConfig() {}

    // Inventory item low stock threshold; items with quantity less than this value are low stock
    public static final int LOW_STOCK_THRESHOLD = 5;

    public static Instant currentTime = Instant.now();

    public static Instant WEEK_AGO = Instant.now().minus(7, ChronoUnit.DAYS);
}
