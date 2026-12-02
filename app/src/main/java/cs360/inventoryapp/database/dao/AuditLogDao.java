/*
 * FILE: AuditLogDao.java
 *
 * PURPOSE: This file implements the AuditLogDao interface, which is responsible
 * for managing database operations related to audit logs.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 11/28/2026
 * LAST REVISED: 11/28/2026
 *
 * RESPONSIBILITIES:
 * - Create and manage audit logs.
 * - Interface with the database to perform CRUD operations on audit logs.
 */

package cs360.inventoryapp.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.time.Instant;
import java.util.List;

import cs360.inventoryapp.database.entities.AuditLogEntity;

@Dao
public interface AuditLogDao {
    // Insert/create audit log
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public void createAuditLog(AuditLogEntity auditLog);

    // Get all audit logs in descending order
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    public LiveData<List<AuditLogEntity>> getAllAuditLogs();

    // Get all audit logs from the last week
    @Query("SELECT * FROM audit_logs WHERE timestamp >= :weekAgo ORDER BY timestamp DESC")
    public LiveData<List<AuditLogEntity>> getAuditLogsFromLastWeek(Instant weekAgo);
}