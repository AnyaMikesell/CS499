/*
 * FILE: ProductViewModel.java
 *
 * PURPOSE: This file implements the ProductViewModel class, which is responsible
 * for abstracting Room database operations, caching data, and providing CRUD methods
 * for inventory products.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Provides methods to perform CRUD operations on inventory products.
 * - Communicates with the ProductRepository to perform database operations.
 * - Cleans and formats data before returning it to the UI/View layer.
 */

package cs360.inventoryapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.Future;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.common.DatabaseResult;
import cs360.inventoryapp.database.entities.ProductBatchEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.models.InventoryDisplayMetrics;
import cs360.inventoryapp.database.models.InventoryListItem;
import cs360.inventoryapp.database.models.ProductDetails;
import cs360.inventoryapp.database.repositories.ProductRepository;

public class ProductViewModel extends AndroidViewModel {
    private final ProductRepository repository;
    private final LiveData<List<InventoryListItem>> inventoryItems;
    public ProductViewModel(@NonNull Application application) {
        super(application);
        InventoryApplication app = (InventoryApplication) application;
        repository = app.getProductRepository();
        inventoryItems = repository.getInventoryItemList();
    }

    public LiveData<List<InventoryListItem>> getInventoryItemList() {
        return inventoryItems;
    }

    // Wrapper method for creating/inserting new product
    public void insertProduct(String title, @Nullable String sku, String description, String location, int quantity) {
        ProductEntity product;
        if (sku != null) {
            product = new ProductEntity(title, description, location, Instant.now())
                    .setSku(sku)
                    .setIsActive(true);
        }
        else {
            product = new ProductEntity(title, description, location, Instant.now())
                    .setIsActive(true);
        }
        // Call repository method to insert product
        repository.insertProduct(product, quantity);
    }

    // Wrapper methods for retrieving product data
    public LiveData<List<ProductEntity>> getAllProducts() {
        return repository.getAllProducts();
    }

    public LiveData<ProductEntity> getProductById(long itemId) {
        return repository.getProductById(itemId);
    }

    public LiveData<ProductDetails> getProductDetailsById(long itemId) {
        return repository.getProductDetailsById(itemId);
    }

    public LiveData<InventoryDisplayMetrics> getInventoryDisplayMetrics() {
        return repository.getInventoryDisplayMetrics();
    }

    public Future<DatabaseResult<List<ProductEntity>>> getLowStockProducts() {
        return repository.getLowStockProducts();
    }

    public LiveData<List<ProductBatchEntity>> getBatchesByProductId(long productId) {
        return repository.getBatchesByProductId(productId);
    }

    public LiveData<ProductBatchEntity> getBatchById(long batchId) {
        return repository.getBatchById(batchId);
    }

    public void updateProduct(ProductEntity product) {
        repository.updateProduct(product);
    }

    public void updateQuantity(long batchId, int newQuantity) {
        repository.updateQuantity(batchId, newQuantity);
    }

    public void updateLocation(long itemId, String newLocation) {
        repository.updateLocation(itemId, newLocation);
    }

    public void remove(long itemId) {
        repository.remove(itemId);
    }
}
