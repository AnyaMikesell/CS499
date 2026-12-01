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
 * LAST REVISED: 11/29/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage inventory products.
 * - Interface with the database to perform CRUD operations on inventory products.
 */

package cs360.inventoryapp.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.time.Instant;
import java.util.List;

import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.models.InventoryListItem;

@Dao
public interface ProductDao {
    // Create/Insert new product
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ProductEntity product);

    // Get all products
    @Query("SELECT * FROM products")
    List<ProductEntity> getAllProducts();

    // Get all products for inventory list item grid
    @Query("SELECT item_id AS id, image_path AS imagePath, title, location, quantity, " +
            "expiration FROM products WHERE is_active = 1")
    List<InventoryListItem> getInventoryItemList();

    // Get product by ID
    @Query("SELECT * FROM products WHERE item_id = :itemId")
    ProductEntity getProductById(long itemId);

    // Get the total number of products
    @Query("SELECT COUNT(*) FROM products")
    long getTotalProducts();

    // Get the total number of active products
    @Query("SELECT COUNT(*) FROM products WHERE is_active = 1")
    long getTotalActiveProducts();

    // Get the total number of inactive products
    @Query("SELECT COUNT(*) FROM products WHERE is_active = 0")
    long getTotalInactiveProducts();

    // Get the total quantity across all products
    @Query("SELECT SUM(quantity) FROM products WHERE is_active = 1")
    long getTotalQuantity();

    // Get the total number of products with a low quantity
    @Query("SELECT COUNT(*) FROM products WHERE quantity <= :lowStockThreshold AND is_active = 1")
    long getLowStockCount(int lowStockThreshold);

    // Get the total number of expired products (active only)
    @Query("SELECT COUNT(*) FROM products WHERE expiration < :currentDate AND is_active = 1")
    long getExpiredProductsCount(Instant currentDate);

    // Basic product update
    @Update
    void update(ProductEntity product);

    // Update product quantity
    @Query("UPDATE products SET quantity = :newQuantity, modified = :modified WHERE item_id = :itemId")
    void updateQuantity(long itemId, int newQuantity, Instant modified);

    // Update product location
    @Query("UPDATE products SET location = :newLocation, modified = :modified WHERE item_id = :itemId")
    void updateLocation(long itemId, String newLocation, Instant modified);

    // Soft delete product by updating is_active to 0
    @Query("UPDATE products SET is_active = 0, modified = :modified WHERE item_id = :itemId")
    void softDelete(long itemId, Instant modified);
}
