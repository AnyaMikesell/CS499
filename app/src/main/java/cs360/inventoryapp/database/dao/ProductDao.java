/*
 * FILE: ProductDao.java
 *
 * PURPOSE: This file implements the ProductDao interface, which is responsible
 * for managing database operations related to inventory products.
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
 * - Create and manage inventory products.
 * - Interface with the database to perform CRUD operations on inventory products.
 */

package cs360.inventoryapp.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.time.Instant;
import java.util.List;

import cs360.inventoryapp.database.entities.ProductBatchEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.models.InventoryDisplayMetrics;
import cs360.inventoryapp.database.models.InventoryListItem;
import cs360.inventoryapp.database.models.ProductDetails;

@Dao
public interface ProductDao {
    // Create/Insert new product
    // Operation fails if product already exists
    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insertProduct(ProductEntity product);

    // Create/Insert new product batch
    @Insert(onConflict = OnConflictStrategy.ABORT)
    void insertBatch(ProductBatchEntity batch);

    // Get product synchronously
    @Query("SELECT * FROM products WHERE item_id = :itemId")
    ProductEntity getProductForUpdate(long itemId);

    // Get all products
    @Query("SELECT * FROM products")
    LiveData<List<ProductEntity>> getAllProducts();

    // Get all products for inventory list item grid
    // Quantity lives in product_batches table so left table join is needed
    @Query("SELECT " +
            "products.item_id AS id, " +
            "products.image_path AS imagePath, " +
            "products.title AS title, " +
            "products.location AS location, " +
            // Calculate total quantity for each product; if null, value summed is 0
            "COALESCE(SUM(batches.quantity), 0) AS quantity, " +
            "MIN(batches.expiration) AS expiration " +
            "FROM products " +
            "LEFT JOIN product_batches batches ON products.item_id = batches.product_id " +
            // Only active inventory products
            "WHERE is_active = 1 " +
            "GROUP BY products.item_id")
    LiveData<List<InventoryListItem>> getInventoryItemList();

    // Get product by ID
    @Query("SELECT * FROM products WHERE item_id = :itemId")
    LiveData<ProductEntity> getProductById(long itemId);

    // Get product details by ID
    @Query("SELECT " +
            "products.item_id AS id, " +
            "products.title AS title, " +
            "products.description AS description, " +
            "products.sku AS sku, " +
            "products.location AS location, " +
            "products.image_path AS imagePath, " +
            "products.is_active AS isActive, " +
            // Calculate total quantity for each product; if null, value summed is 0
            "COALESCE(SUM(batches.quantity), 0) AS totalQuantity, " +
            // Calculate nearest expiration date
            // Nearest expiration date (Instant) is least ms since epoch
            "MIN(batches.expiration) AS nearestExpiration, " +
            // Calculate last modified date
            // Equivalent to maximum/greatest ms since epoch
            "CASE " +
            "WHEN COALESCE(MAX(batches.modified), 0) > COALESCE(products.modified, 0) " +
            "THEN COALESCE(MAX(batches.modified), 0) " +
            "ELSE COALESCE(products.modified, 0) " +
            "END AS lastModified " +
            "FROM products " +
            "LEFT JOIN product_batches batches ON products.item_id = batches.product_id " +
            "WHERE products.item_id = :itemId " +
            "GROUP BY products.item_id")
    LiveData<ProductDetails> getProductDetailsById(long itemId);

    // Get the inventory display metrics
    @Query("SELECT " +
            "(SELECT COUNT(*) FROM products WHERE is_active = 1) AS totalProductsCount, " +
            "(SELECT COALESCE(SUM(batches.quantity), 0) " +
            "FROM product_batches batches " +
            "INNER JOIN products prods ON batches.product_id = prods.item_id " +
            "WHERE prods.is_active = 1) AS totalQuantity, " +
            "(SELECT COUNT(*) FROM ( " +
            "SELECT prods.item_id " +
            "FROM products prods " +
            "LEFT JOIN product_batches batches ON prods.item_id = batches.product_id " +
            "WHERE prods.is_active = 1 " +
            "GROUP BY prods.item_id " +
            "HAVING COALESCE(SUM(batches.quantity), 0) < :lowStockThreshold " +
            ")) AS lowStockCount, " +
            "(SELECT COALESCE(SUM(batches.quantity), 0) " +
            "FROM product_batches batches " +
            "INNER JOIN products prods ON batches.product_id = prods.item_id " +
            "WHERE batches.expiration IS NOT NULL AND batches.expiration < :currentDate AND prods.is_active = 1) AS expiredProductsCount")
    LiveData<InventoryDisplayMetrics> getInventoryDisplayMetrics(int lowStockThreshold, Instant currentDate);

    // Get all products with a low quantity
    @Query("SELECT products.* FROM products " +
            "LEFT JOIN product_batches batches ON products.item_id = batches.product_id " +
            "WHERE products.is_active = 1 " +
            "GROUP BY products.item_id " +
            "HAVING COALESCE(SUM(batches.quantity), 0) < :lowStockThreshold")
    List<ProductEntity> getLowStockProducts(int lowStockThreshold);

    // Get batch by product ID
    @Query("SELECT * FROM product_batches WHERE product_id = :productId")
    ProductBatchEntity getBatchByProductId(long productId);

    // Get a single batch by its id
    @Query("SELECT * FROM product_batches WHERE batch_id = :batchId")
    LiveData<ProductBatchEntity> getBatchById(long batchId);

    // Basic product update
    @Update
    void updateProduct(ProductEntity product);

    // Update batch
    @Update
    void updateBatch(ProductBatchEntity batch);

    // Update product quantity
    @Query("UPDATE product_batches SET quantity = :newQuantity, modified = :modified WHERE batch_id = :batchId")
    void updateQuantity(long batchId, int newQuantity, Instant modified);

    // Update product expiration date
    @Query("UPDATE product_batches SET expiration = :newExpiration, modified = :modified WHERE batch_id = :batchId")
    void updateExpiration(long batchId, Instant newExpiration, Instant modified);

    // Update product location
    @Query("UPDATE products SET location = :newLocation, modified = :modified WHERE item_id = :itemId")
    void updateLocation(long itemId, String newLocation, Instant modified);

    // Soft delete product by updating is_active to 0
    @Query("UPDATE products SET is_active = 0, modified = :modified WHERE item_id = :itemId")
    void softDelete(long itemId, Instant modified);
}
