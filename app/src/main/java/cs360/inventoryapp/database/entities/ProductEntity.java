/*
 * FILE: ProductEntity.java
 *
 * PURPOSE: This file implements the ProductEntity class, which represents
 * the inventory product Room Entity.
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
 * - Define product entity.
 * - Define products table and columns.
 * - Define foreign key relationships and indices.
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
    private String location;
    @ColumnInfo(name = "is_active")
    private boolean isActive;
    @ColumnInfo(name = "modified")
    private Instant modified;

    // Full constructor
    public ProductEntity(long id, String imagePath, @NonNull String title, @NonNull String description,
                  String sku, @NonNull String location, boolean isActive, Instant modified) {
        this.id = id;
        this.imagePath = imagePath;
        this.title = title;
        this.description = description;
        this.sku = sku;
        this.location = location;
        this.isActive = isActive;
        this.modified = modified;
    }

    // Overloaded constructor to allow setting default values
    @Ignore
    public ProductEntity(@NonNull String title, @NonNull String description,
                  @NonNull String location, Instant modified) {
        this(0, null, title, description, null, location, true, modified);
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
    public String getSku() {
        return this.sku;
    }

    // Method to check if an item is active
    public boolean isActive() {
        return this.isActive;
    }

    // Method to get an item's modified date
    public Instant getModified() {
        return this.modified;
    }

    // Method to set an item's modified date
    public void setModified(Instant modified) {
        this.modified = modified;
    }
}

// TODO: check if these need implemented:
//  parseExpiration
//  Implement generic wrapper to check for failed operations.
//  Alter repositories to use Future<> where necessary with executorService.submit() for operations that need success/failure checking.
//  Add return result validation within AuthManager and activities for operations that must be checked for success/failure, using generic wrapper.
