/*
 * FILE: InventoryListItem.java
 *
 * PURPOSE: This file implements the InventoryListItem class, which is responsible
 * for managing inventory grid items.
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
 * - Create and manage inventory grid items.
 */

package cs360.inventoryapp.database.models;

import static cs360.inventoryapp.config.InventoryConfig.LOW_STOCK_THRESHOLD;

import org.jspecify.annotations.Nullable;

import java.time.Instant;

public class InventoryListItem {
    private final long id;
    private final String imagePath;
    private final String title;
    private final String location;
    private final int quantity;

    @Nullable
    private final Instant expiration;

    public InventoryListItem(long id, String imagePath, String title, String location, int quantity, @Nullable Instant expiration) {
        this.id = id;
        this.imagePath = imagePath;
        this.title = title;
        this.location = location;
        this.quantity = quantity;
        this.expiration = expiration;
    }
    // Method to get item's ID
    public long getItemId() {
        return this.id;
    }

    // Method to get item imagePath
    public String getImagePath() {
        return this.imagePath;
    }

    // Method to get item's title
    public String getTitle() {
        return this.title;
    }

    // Method to get item's quantity
    public int getQuantity() {
        return this.quantity;
    }

    // Method to get item's location
    public String getLocation() {
        return this.location;
    }

    // Method to get item's formatted quantity
    public String getFormattedQuantity() {
        return "Qty: " + quantity;
    }

    // Method to get item's formatted location
    public String getFormattedLocation() {
        return "Loc: " + location;
    }

    // Method to check if item is low on stock
    public boolean isLowStock() {
        return this.quantity < LOW_STOCK_THRESHOLD;
    }

    // Method to get item's nearest expiration date
    @Nullable
    public Instant getExpiration() {
        return this.expiration;
    }

    // Method to check if item is expired
    public boolean isExpired() {
        return this.expiration != null && this.expiration.isBefore(Instant.now());
    }
}
