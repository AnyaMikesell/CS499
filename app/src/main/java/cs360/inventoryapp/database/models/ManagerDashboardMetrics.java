/*
 * FILE: ManagerDashboardMetrics.java
 *
 * PURPOSE: This file implements the ManagerDashboardMetrics class, which acts as
 * a container for the manager dashboard metrics.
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
 * - Manage the manager dashboard metrics.
 * - Bundle manager dashboard metrics into a single object.
 */

package cs360.inventoryapp.database.models;

public class ManagerDashboardMetrics {
    private final long pendingHiresCount;
    private final long pendingFiresCount;
    private final long onlineUsersCount;
    private final long recentAuditsCount;

    public ManagerDashboardMetrics(long pendingHiresCount, long pendingFiresCount,
                                   long onlineUsersCount, long recentAuditsCount) {
        this.pendingHiresCount = pendingHiresCount;
        this.pendingFiresCount = pendingFiresCount;
        this.onlineUsersCount = onlineUsersCount;
        this.recentAuditsCount = recentAuditsCount;
    }
    public long getPendingHiresCount() {
        return pendingHiresCount;
    }
    public long getPendingFiresCount() {
        return pendingFiresCount;
    }
    public long getOnlineUsersCount() {
        return onlineUsersCount;
    }
    public long getRecentAuditsCount() {
        return recentAuditsCount;
    }
}
