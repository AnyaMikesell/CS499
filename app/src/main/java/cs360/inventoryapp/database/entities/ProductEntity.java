/*
 * FILE: ProductEntity.java
 *
 * PURPOSE: This file implements the ProductEntity class, which represents
 * the inventory product Room Entity within the database.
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
 * - Manage inventory products.
 */

package cs360.inventoryapp.database.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.Instant;

@Entity(tableName = "products",
        indices = {
                @Index(value = {"sku"}, unique = true)
        }
)
public class ProductEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "item_id")
    private final long id;
    @ColumnInfo(name = "image_path")
    private String imagePath;
    @NonNull
    private String title;
    @NonNull
    private String description;
    private String sku;
    @NonNull
    private Instant modified;
    @NonNull
    private String location;
    private int quantity;
    private Instant expiration;
    @ColumnInfo(name = "is_active")
    private boolean isActive;

    // Full constructor
    public ProductEntity(long id, String imagePath, @NonNull String title, @NonNull String description,
                  String sku, @NonNull Instant modified, @NonNull String location,
                  int quantity, Instant expiration, boolean isActive) {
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

    // Overloaded constructor to allow setting default values
    @Ignore
    public ProductEntity(@NonNull String title, @NonNull String description, @NonNull Instant modified,
                  @NonNull String location, int quantity) {
        this(0, null, title, description, null, modified, location,
                quantity, null, true);
    }

    // Fluent setters to enable chaining while avoiding Gradle warnings
    public ProductEntity setImagePath(String imagePath) {
        this.imagePath = imagePath;
        return this;
    }

    public ProductEntity setSku(String sku) {
        this.sku = sku;
        return this;
    }

    public ProductEntity setExpiration(Instant expiration) {
        this.expiration = expiration;
        return this;
    }

    public ProductEntity setIsActive(boolean active) {
        isActive = active;
        return this;
    }

    // Method to get an item's ID
    public long getId() {
        return this.id;
    }

    // Method to get an item's title
    @NonNull
    public String getTitle() {
        return this.title;
    }

    // Method to set an item's title
    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    // Method to get an item's image path
    public String getImagePath() {
        return this.imagePath;
    }

    // Method to get an item's quantity
    public int getQuantity() {
        return this.quantity;
    }

    // Method to set an item's quantity
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Method to get an item's location
    @NonNull
    public String getLocation() {
        return this.location;
    }

    // Method to set an item's location
    public void setLocation(@NonNull String location) {
        this.location = location;
    }

    // Method to get an item's description
    @NonNull
    public String getDescription() {
        return this.description;
    }

    // Method to set an item's description
    public void setDescription(@NonNull String description) {
        this.description = description;
    }

    // Method to get an item's SKU
    public String getSKU() {
        return this.sku;
    }

    // Method to get an item's nearest expiration date
    public Instant getExpiration() {
        return this.expiration;
    }

    // Method to get an item's last modified date
    @NonNull
    public Instant getModified() {
        return this.modified;
    }

    // Method to set an item's last modified date
    public void setModified(@NonNull Instant modified) {
        this.modified = modified;
    }

    // Method to check if an item is active
    public boolean getIsActive() {
        return this.isActive;
    }
}
