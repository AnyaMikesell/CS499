/*
 * FILE: ProductBatchEntity.java
 *
 * PURPOSE: This file implements the ProductBatchEntity class, which represents
 * the inventory product batch Room Entity.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/01/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Define product batch entity.
 * - Define product_batches table and columns.
 * - Define foreign key relationships and indices.
 */

package cs360.inventoryapp.database.entities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.Instant;

@Entity(tableName = "product_batches",
        foreignKeys = @ForeignKey(
                entity = ProductEntity.class,
                parentColumns = "item_id",
                childColumns = "product_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("product_id")}
)
public class ProductBatchEntity {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "batch_id")
    public long batchId;
    @ColumnInfo(name = "product_id")
    public long productId;
    public int quantity;
    @Nullable
    public Instant expiration;
    @NonNull
    public Instant modified;

    public ProductBatchEntity(long batchId, long productId, int quantity,
                              @Nullable Instant expiration, @NonNull Instant modified) {
        this.batchId = batchId;
        this.productId = productId;
        this.quantity = quantity;
        this.expiration = expiration;
        this.modified = modified;
    }

    // Overloaded constructor to allow setting default values
    @Ignore
    public ProductBatchEntity(long productId, int quantity, @NonNull Instant modified) {
        this(0, productId, quantity, null, modified);
    }

    // Fluent setter to enable chaining while avoiding Gradle warnings
    public ProductBatchEntity setExpiration(Instant expiration) {
        this.expiration = expiration;
        return this;
    }

    // Method to get an item's batch ID
    public long getBatchId() {
        return this.batchId;
    }

    // Method to get an item's nearest expiration date
    @Nullable
    public Instant getExpiration() {
        return this.expiration;
    }

    // Method to get an item's quantity
    public int getQuantity() {
        return this.quantity;
    }

    // Method to set an item's quantity
    public void setQuantity(int quantity) {
        this.quantity = quantity;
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
}
