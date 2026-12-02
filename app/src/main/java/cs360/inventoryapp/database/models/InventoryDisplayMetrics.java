/*
 * FILE: InventoryDisplayMetrics.java
 *
 * PURPOSE: This file implements the InventoryDisplayMetrics class, which acts as
 * a container for inventory display metrics.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/01/2026
 * LAST REVISED: 12/01/2026
 *
 * RESPONSIBILITIES:
 * - Manage inventory display metrics.
 * - Bundle inventory display metrics into a single object.
 */

package cs360.inventoryapp.database.models;

public class InventoryDisplayMetrics {
    private final long totalProductsCount;
    private final long totalQuantity;
    private final long lowStockCount;
    private final long expiredProductsCount;

    public InventoryDisplayMetrics(long totalProductsCount, long totalQuantity,
                                   long lowStockCount, long expiredProductsCount) {
        this.totalProductsCount = totalProductsCount;
        this.totalQuantity = totalQuantity;
        this.lowStockCount = lowStockCount;
        this.expiredProductsCount = expiredProductsCount;
    }

    public long getTotalProductsCount() {
        return totalProductsCount;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public long getLowStockCount() {
        return lowStockCount;
    }
    public long getExpiredProductsCount() {
        return expiredProductsCount;
    }
}
