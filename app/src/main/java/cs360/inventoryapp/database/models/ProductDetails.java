/*
 * FILE: ProductDetails.java
 *
 * PURPOSE: This file implements the ProductDetails class, which acts as
 * a container for the product details UI screen.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/01/2026
 * LAST REVISED: 12/01/2026
 *
 * RESPONSIBILITIES:
 * - Manage the product details data and bundle it into a single object.
 */

package cs360.inventoryapp.database.models;

import java.time.Instant;

public class ProductDetails {
    private long id;
    private final String title;
    private final String description;
    private final String sku;
    private final String location;
    private final String imagePath;
    private final boolean isActive;

    // Aggregated data from product_batches table
    private final int totalQuantity;
    private final Instant nearestExpiration;
    private final Instant lastModified;

    public ProductDetails(long id, String title, String description, String sku, String location,
                          String imagePath, boolean isActive, int totalQuantity,
                          Instant nearestExpiration, Instant lastModified) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.sku = sku;
        this.location = location;
        this.imagePath = imagePath;
        this.isActive = isActive;
        this.totalQuantity = totalQuantity;
        this.nearestExpiration = nearestExpiration;
        this.lastModified = lastModified;
    }
    // Getters for all fields
    public long getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getDescription() {
        return description;
    }
    public String getSku() {
        return sku;
    }
    public String getLocation() {
        return location;
    }
    public String getImagePath() {
        return imagePath;
    }
    public boolean getIsActive() {
        return isActive;
    }
    public int getTotalQuantity() {
        return totalQuantity;
    }
    public Instant getNearestExpiration() {
        return nearestExpiration;
    }
    public Instant getLastModified() {
        return lastModified;
    }
}
