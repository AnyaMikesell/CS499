/*
 * FILE: ProductRepository.java
 *
 * PURPOSE: This file implements the ProductRepository class, which is responsible
 * for abstracting database operations related to inventory products.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/01/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Fetches data from the database.
 * - Provides methods to perform CRUD operations on inventory products.
 * - Communicates with the ProductDao to perform database operations.
 */

package cs360.inventoryapp.database.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import cs360.inventoryapp.common.DatabaseResult;
import cs360.inventoryapp.config.InventoryConfig;
import cs360.inventoryapp.database.dao.ProductDao;
import cs360.inventoryapp.database.entities.ProductBatchEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.models.InventoryDisplayMetrics;
import cs360.inventoryapp.database.models.InventoryListItem;
import cs360.inventoryapp.database.models.ProductDetails;

public class ProductRepository {
    // Get product DAO and executor service from InventoryApplication
    private final ProductDao productDao;
    private final ExecutorService executorService;
    private final LiveData<List<InventoryListItem>> allInventoryListProducts;
    public ProductRepository(ProductDao productDao, ExecutorService executorService) {
        this.productDao = productDao;
        this.executorService = executorService;
        // Landing screen is inventory grid list
        allInventoryListProducts = productDao.getInventoryItemList();
    }

    // Wrapper method to insert product into database
    // Must use executor service to avoid blocking the UI
    public void insertProduct(ProductEntity product, int quantity) {
        executorService.execute(() -> {
            try {
                long productId = productDao.insertProduct(product);
                if (quantity > 0) {
                    ProductBatchEntity batch = new ProductBatchEntity(productId, quantity, InventoryConfig.getCurrentTime());
                    productDao.insertBatch(batch);
                }
            } catch (Exception e) {
                Log.e("ProductRepository ", "Failed to insert product. ", e);
            }
        });
    }

    // Wrapper method to insert product batch into database
    // Must use executor service to avoid blocking the UI
    public void insertBatch(ProductBatchEntity batch) {
        executorService.execute(() -> {
            try {
                productDao.insertBatch(batch);
            } catch (Exception e) {
                Log.e("ProductRepository ", "Failed to insert product batch. ", e);
            }
        });
    }

    // Wrapper method returns all inventory list products
    // LiveData notifies observers when data changes
    public LiveData<List<InventoryListItem>> getInventoryItemList() {
        return allInventoryListProducts;
    }

    // Wrapper method to get all products
    public LiveData<List<ProductEntity>> getAllProducts() {
        return productDao.getAllProducts();
    }

    // Wrapper method to get product by ID
    public LiveData<ProductEntity> getProductById(long itemId) {
        return productDao.getProductById(itemId);
    }

    // Wrapper method to get product details by ID
    public LiveData<ProductDetails> getProductDetailsById(long itemId) {
        return productDao.getProductDetailsById(itemId);
    }

    // Wrapper method to get inventory display metrics
    public LiveData<InventoryDisplayMetrics> getInventoryDisplayMetrics() {
        return productDao.getInventoryDisplayMetrics(InventoryConfig.LOW_STOCK_THRESHOLD, InventoryConfig.getCurrentTime());
    }

    // Wrapper method to get low stock products
    public Future<DatabaseResult<List<ProductEntity>>> getLowStockProducts() {
        return executorService.submit(() -> {
            try {
                List<ProductEntity> lowStockProducts = productDao.getLowStockProducts(InventoryConfig.LOW_STOCK_THRESHOLD);
                return DatabaseResult.querySuccess(lowStockProducts);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to retrieve low stock products.", e);
                return DatabaseResult.queryFailure("Failed to retrieve low stock products.");
            }
        });
    }

    // Wrapper method to get batch by ID
    public LiveData<List<ProductBatchEntity>> getBatchesByProductId(long productId) {
        return productDao.getBatchesByProductId(productId);
    }

    // Wrapper method to get batch by ID
    public LiveData<ProductBatchEntity> getBatchById(long batchId) {
        return productDao.getBatchById(batchId);
    }

    // Wrapper method to update product
    // Executor service is used to avoid blocking the UI
    public void updateProduct(ProductEntity product) {
        executorService.execute(() -> {
            try {
                productDao.updateProduct(product);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to update product.", e);
            }
        });
    }

    // Wrapper method to update product quantity
    // Executor service is used to avoid blocking the UI
    public void updateQuantity(long batchId, int newQuantity) {
        executorService.execute(() -> {
            try {
                productDao.updateQuantity(batchId, newQuantity, InventoryConfig.getCurrentTime());
            } catch(Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to update product quantity.", e);
            }
        });
    }

    // Wrapper method to update product location
    // Executor service is used to avoid blocking the UI
    public void updateLocation(long itemId, String newLocation) {
        executorService.execute(() -> {
            try {
                productDao.updateLocation(itemId, newLocation, InventoryConfig.getCurrentTime());
            } catch (Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to update product location.", e);
            }
        });
    }

    // Wrapper method to soft-delete product
    // Executor service is used to avoid blocking the UI
    public void remove(long itemId) {
        executorService.execute(() -> {
            try {
                productDao.softDelete(itemId, InventoryConfig.getCurrentTime());
            } catch(Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to remove product.", e);
            }
        });
    }
}
