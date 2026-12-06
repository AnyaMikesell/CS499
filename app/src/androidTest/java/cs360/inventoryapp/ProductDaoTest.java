/*
 * FILE: ProductDaoTest.java
 *
 * PURPOSE: This file implements the ProductDaoTest class, which is responsible
 * for testing the functionality of the ProductDao class.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/04/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the ProductDao Room database interface.
 * - Ensure that the ProductDao queries are working correctly.
 */

package cs360.inventoryapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.TimeoutException;

import cs360.inventoryapp.database.InventoryRoomDatabase;
import cs360.inventoryapp.database.dao.ProductDao;
import cs360.inventoryapp.database.entities.ProductBatchEntity;
import cs360.inventoryapp.database.entities.ProductEntity;
import cs360.inventoryapp.database.models.InventoryDisplayMetrics;
import cs360.inventoryapp.database.models.InventoryListItem;
import cs360.inventoryapp.database.models.ProductDetails;

@RunWith(AndroidJUnit4.class)
public class ProductDaoTest {
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private InventoryRoomDatabase db;
    private ProductDao productDao;

    @Before
    public void createDb() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(context, InventoryRoomDatabase.class)
                .allowMainThreadQueries()
                .build();
        productDao = db.productDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    // Verify functionality of product insert and retrieval
    @Test
    public void insertAndGetProductById() throws Exception {
        Instant now = Instant.now();

        ProductEntity product = new ProductEntity(
                0, null, "Paper Towels", "12-pack", "SKU-001", "Shelf A, Row B", true, now
        );

        // Insert product and verify it is given an auto-incremented ID
        long id = productDao.insertProduct(product);
        assertTrue(id > 0);

        // Verify product exists and can be retrieved by ID
        ProductEntity loaded = LiveDataTestUtil.getOrAwaitValue(productDao.getProductById(id));
        assertNotNull(loaded);

        // Verify product fields match expected values
        assertEquals("Paper Towels", loaded.getTitle());
        assertEquals("12-pack", loaded.getDescription());
        assertEquals("SKU-001", loaded.getSku());
        assertEquals("Shelf A, Row B", loaded.getLocation());
        assertTrue(loaded.isActive());
    }

    // Verify functionality of product insert; should fail if SKU already exists
    @Test(expected = SQLiteConstraintException.class)
    public void insertDuplicateSkuThrowsConstraintException() {
        Instant now = Instant.now();
        productDao.insertProduct(new ProductEntity(0, null, "Item 1", "Description", "THE-SKU", "A1", true, now));
        // This should abort due to duplicate SKU
        productDao.insertProduct(new ProductEntity(0, null, "Item 2", "Description", "THE-SKU", "A2", true, now));
    }

    // Verify functionality of batch insert; should fail if productId does not exist
    @Test(expected = SQLiteConstraintException.class)
    public void insertBatchForNOnExistentProductThrowsForeignKeyConstraintException() {
        // Foreign key constraint should fail if productId does not exist
        ProductBatchEntity batch = new ProductBatchEntity(0, 1, 10, null, Instant.now());
        productDao.insertBatch(batch);
    }

    // Verify functionality of batch insert; should insert a batch for an existing product
    @Test
    public void insertBatchForExistingProduct() throws InterruptedException, TimeoutException {
        Instant now = Instant.now();
        Instant soonerExp = now.plus(5, ChronoUnit.DAYS);
        Instant laterExp = now.plus(30, ChronoUnit.DAYS);

        // Insert two products into the db
        long activeId = productDao.insertProduct(new ProductEntity(0, null, "Item 1", "Description", "SKU-001", "A1", true, now));
        long inactiveId = productDao.insertProduct(new ProductEntity(0, null, "Item 2", "Description", "SKU-002", "A2", false, now));

        // Insert two batches for the active product
        productDao.insertBatch(new ProductBatchEntity(0, activeId, 10, soonerExp, now));
        productDao.insertBatch(new ProductBatchEntity(0, activeId, 15, laterExp, now));
        // Insert one batch for the inactive product
        productDao.insertBatch(new ProductBatchEntity(0, inactiveId, 50, null, now));

        List<InventoryListItem> items = LiveDataTestUtil.getOrAwaitValue(productDao.getInventoryItemList());

        // Verify correct items are returned
        assertEquals(1, items.size());               // Only the active product should be returned
        InventoryListItem item = items.get(0);                // Get first/only item in list
        assertEquals(activeId, item.getItemId());             // Verify item ID matches expected value for active product
        assertEquals("A1", item.getLocation());      // Verify location matches expected value for active product
        assertEquals(25, item.getQuantity());        // Verify quantity matches expected value for active product batches
        assertNotNull(item.getExpiration());                  // Verify expiration date is not null for active product batches
        assertEquals(soonerExp.toEpochMilli(), item.getExpiration().toEpochMilli());    // Verify expiration date returned is the nearest one
    }

    // Verify functionality of product details query
    @Test
    public void getProductDetailsById() throws Exception {
        // Verifies that database is able to store past dates without issues
        // Even if a product is way past expiration date, its expiration date MUST still show in the database
        Instant productModified = Instant.ofEpochMilli(1_000_000L);
        Instant batchModified = Instant.ofEpochMilli(2_000_000L);
        Instant exp1 = Instant.ofEpochMilli(5_000_000L);
        Instant exp2 = Instant.ofEpochMilli(3_000_000L);

        // Insert a product with two batches to the db
        long id = productDao.insertProduct(new ProductEntity(0, null, "Item 1", "Description", "SKU-BOO", "A1", true, productModified));

        productDao.insertBatch(new ProductBatchEntity(0, id, 10, exp1, productModified));
        productDao.insertBatch(new ProductBatchEntity(0, id, 15, exp2, batchModified));

        // Retrieve product details and verify they match expected values
        ProductDetails details = LiveDataTestUtil.getOrAwaitValue(productDao.getProductDetailsById(id));

        assertNotNull(details);                                                                 // Prevent null pointer exception
        assertEquals(25, details.getTotalQuantity());                                  // 10+15
        assertEquals(exp2.toEpochMilli(), details.getNearestExpiration().toEpochMilli());       // First batch expired after second
        assertEquals(batchModified.toEpochMilli(), details.getLastModified().toEpochMilli());   // Retrieved date should match batchModified date since batchModified > productModified
    }

    // Verify functionality of inventory display metrics query
    @Test
    public void getInventoryDisplayMetrics() throws Exception {
        Instant now = Instant.now();
        Instant expiration = now.minus(2, ChronoUnit.DAYS);
        Instant validDate = now.plus(1, ChronoUnit.DAYS);

        // First item; good stock count, not expired
        long product1 = productDao.insertProduct(new ProductEntity(0, null, "Item 1", "Description", "SKU-1", "A1", true, now));
        productDao.insertBatch(new ProductBatchEntity(0, product1, 10, validDate, now));

        // Second item; low stock (3 < 5) and expired
        long product2 = productDao.insertProduct(new ProductEntity(0, null, "Item 2", "Description", "SKU-2", "A2", true, now));
        productDao.insertBatch(new ProductBatchEntity(0, product2, 3, expiration, now));

        // Third item; inactive
        long product3 = productDao.insertProduct(new ProductEntity(0, null, "Item 3", "Description", "SKU-3", "A3", false, now));
        productDao.insertBatch(new ProductBatchEntity(0, product3, 2, expiration, now));

        InventoryDisplayMetrics metrics = LiveDataTestUtil.getOrAwaitValue(productDao.getInventoryDisplayMetrics(5, now));

        // Verify inventory display metrics match expected values
        assertEquals(2, metrics.getTotalProductsCount());     // Only the active products should be counted
        assertEquals(13, metrics.getTotalQuantity());         // 10+3 from active products only
        assertEquals(1, metrics.getLowStockCount());          // Only item 2 is low stock since Item 3 is inactive
        assertEquals(3, metrics.getExpiredProductsCount());   // Only item 2 is expired since item 3 is inactive
    }

    // Verify functionality of soft delete and location update
    @Test
    public void updateLocationAndSoftDelete() throws Exception {
        Instant initial = Instant.ofEpochMilli(1_000L);
        Instant modified = Instant.ofEpochMilli(5_000L);

        long id = productDao.insertProduct(new ProductEntity(0, null, "Item 1", "Description", "SKU-BOO", "A1", true, initial));

        // Verify initial state
        productDao.updateLocation(id, "A2", modified);
        ProductEntity afterMove = LiveDataTestUtil.getOrAwaitValue(productDao.getProductById(id));
        assertEquals("A2", afterMove.getLocation());
        assertEquals(modified, afterMove.getModified());

        // Soft delete should set isActive to false
        productDao.softDelete(id, modified);
        ProductEntity deleted = LiveDataTestUtil.getOrAwaitValue(productDao.getProductById(id));
        assertFalse(deleted.isActive());
    }
}
