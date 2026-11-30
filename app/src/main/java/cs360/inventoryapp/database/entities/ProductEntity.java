/*
 * FILE: ProductEntity.java
 *
 * PURPOSE: This file implements the ProductEntity class, which represents
 * the inventory product Room Entity within the database.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Manage inventory products.
 */

package cs360.inventoryapp.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "products",
        indices = {
                @Index(value = {"sku"}, unique = true)
        }
)
public class ProductEntity {
    @PrimaryKey
    @ColumnInfo(name = "item_id")
    private final long id;
    @ColumnInfo(name = "image_path")
    private String imagePath;
    @NonNull
    private String title;
    @NonNull
    private String description;
    @NonNull
    private String sku;
    private long modified;
    @NonNull
    private String location;
    private int quantity;
    private Long expiration;
    @ColumnInfo(name = "is_active")
    private boolean isActive;

    ProductEntity(long id, String imagePath, String title, String description, String sku,
                  long modified, String location, int quantity, Long expiration, boolean isActive) {
        this.id = id;
        this.imagePath = imagePath;
        this.title = title;
        this.description = description;
        this.sku = sku;
        this.modified = modified;
        this.location = location;
        this.quantity = quantity;
        this.expiration = expiration;
        this.isActive = isActive;
    }
    // Method to get an item's ID
    public int getQuantity() {
        return this.quantity;
    }

    // Method to set an item's quantity
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Method to get an item's location
    public String getLocation() {
        return this.location;
    }

    // Method to get an item's description
    public String getDescription() {
        return this.description;
    }

    // Method to get an item's SKU
    public String getSKU() {
        return this.sku;
    }

    // Method to get an item's nearest expiration date
    public Long getExpiration() {
        return this.expiration;
    }

    // Method to get an item's last modified date
    public long getModified() {
        return this.modified;
    }

    // Method to check if an item is active
    public boolean getIsActive() {
        return this.isActive;
    }

    // Method to set an item's active status
    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
}
