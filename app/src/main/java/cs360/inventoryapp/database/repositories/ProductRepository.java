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

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.common.DatabaseResult;
import cs360.inventoryapp.config.InventoryConfig;
import cs360.inventoryapp.database.dao.ProductDao;
import cs360.inventoryapp.database.entities.ProductBatchEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.models.InventoryDisplayMetrics;
import cs360.inventoryapp.database.models.InventoryListItem;
import cs360.inventoryapp.database.models.ProductDetails;
import cs360.inventoryapp.enums.ActionType;

public class ProductRepository {
    // Get product DAO and executor service from InventoryApplication
    private final ProductDao productDao;
    private final AuditLogRepository auditLogRepository;
    private final ExecutorService executorService;
    private final LiveData<List<InventoryListItem>> allInventoryListProducts;
    public ProductRepository(ProductDao productDao, AuditLogRepository auditLogRepository, ExecutorService executorService) {
        this.productDao = productDao;
        this.executorService = executorService;
        this.auditLogRepository = auditLogRepository;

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
                    // Create audit log entry
                    auditLogRepository.createAuditLog(
                            SessionManager.getUserId(),
                            ActionType.PRODUCT_ADDED,
                            "Product: " + product.getTitle() + " added to inventory.",
                            productId,
                            null
                    );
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

    // Wrapper method to get batch by product ID
    public ProductBatchEntity getBatchByProductId(long productId) {
        return productDao.getBatchByProductId(productId);
    }

    // Wrapper method to get batch by ID
    public LiveData<ProductBatchEntity> getBatchById(long batchId) {
        return productDao.getBatchById(batchId);
    }

    // Wrapper method to update product
    // Executor service is used to avoid blocking the UI
    public void updateProduct(long productId, String title, String sku,
                              String description, Instant expiration) {
        executorService.execute(() -> {
            try {
                ProductEntity product = productDao.getProductForUpdate(productId);

                ProductBatchEntity batch = productDao.getBatchByProductId(productId);
                if (batch != null) {
                    productDao.updateExpiration(batch.getBatchId(), expiration, InventoryConfig.getCurrentTime());
                }
                if (product == null) {
                    return;
                }

                product.setTitle(title);
                product.setSku(sku);
                product.setDescription(description);
                product.setModified(InventoryConfig.getCurrentTime());

                productDao.updateProduct(product);
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.PRODUCT_UPDATED,
                        "Product: " + product.getTitle() + " updated.",
                        productId,
                        null
                );
                } catch (Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to update product.", e);
            }
        });
    }

    // Wrapper method to update product quantity
    // Executor service is used to avoid blocking the UI
    public void updateQuantity(long productId, int newQuantity) {
        executorService.execute(() -> {
            try {
                ProductBatchEntity batch = productDao.getBatchByProductId(productId);
                if (batch != null) {
                    productDao.updateQuantity(batch.getBatchId(), newQuantity, InventoryConfig.getCurrentTime());
                    // Create audit log entry
                    auditLogRepository.createAuditLog(
                            SessionManager.getUserId(),
                            ActionType.QUANTITY_UPDATED,
                            "Batch: " + batch.getBatchId() + " updated.",
                            productId,
                            null
                    );
                }
            } catch(Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to update product quantity.", e);
            }
        });
    }

    // Wrapper method to add/update product expiration date
    public void updateExpiration(long productId, Instant newExpiration) {
        executorService.execute(() -> {
            try {
                ProductBatchEntity batch = productDao.getBatchByProductId(productId);
                if (batch != null) {
                    productDao.updateExpiration(batch.getBatchId(), newExpiration, InventoryConfig.getCurrentTime());
                    // Create audit log entry
                    auditLogRepository.createAuditLog(
                            SessionManager.getUserId(),
                            ActionType.EXPIRATION_UPDATED,
                            "Batch: " + batch.getBatchId() + " updated.",
                            productId,
                            null
                    );
                }
            } catch(Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to update product expiration.", e);
            }
        });
    }

    // Wrapper method to update product location
    // Executor service is used to avoid blocking the UI
    public void updateLocation(long itemId, String newLocation) {
        executorService.execute(() -> {
            try {
                productDao.updateLocation(itemId, newLocation, InventoryConfig.getCurrentTime());
                // Create audit log entry
                auditLogRepository.createAuditLog(
                    SessionManager.getUserId(),
                    ActionType.LOCATION_UPDATED,
                    "Product: " + itemId + ", New Location: " + newLocation,
                    itemId,
                    null
                );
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
                // Create audit log entry
                auditLogRepository.createAuditLog(
                        SessionManager.getUserId(),
                        ActionType.PRODUCT_DELETED,
                        "Product: " + itemId + " set to inactive.",
                        itemId,
                        null
                );
            } catch(Exception e) {
                // Log error if query fails
                Log.e("ProductRepository", "Failed to remove product.", e);
            }
        });
    }
}
