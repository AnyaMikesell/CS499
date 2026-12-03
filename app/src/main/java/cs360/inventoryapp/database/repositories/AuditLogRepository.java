/*
 * FILE: AuditLogRepository.java
 *
 * PURPOSE: This file implements the AuditLogRepository class, which is responsible
 * for abstracting database operations related to inventory audit logs.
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
 * - Fetches data from the database.
 * - Provides methods to perform CRUD operations on inventory audit logs.
 * - Communicates with the AuditLogDao to perform database operations.
 */

package cs360.inventoryapp.database.repositories;

import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

import cs360.inventoryapp.config.InventoryConfig;
import cs360.inventoryapp.database.dao.AuditLogDao;
import cs360.inventoryapp.database.entities.AuditLogEntity;

public class AuditLogRepository {
    //TODO: Implement undoInventoryAction in viewModel? here?
    //TODO: somewhere, implement
    // isSmsEnabled()
    // sendSms()
    // checkAndSendSmsAlert()

    private final AuditLogDao auditLogDao;
    private final ExecutorService executorService;

    public AuditLogRepository(AuditLogDao auditLogDao, ExecutorService executorService) {
        this.auditLogDao = auditLogDao;
        this.executorService = executorService;
    }

    // Wrapper method for creating audit log
    public void createAuditLog(AuditLogEntity log) {
        executorService.execute(() -> {
            try {
                auditLogDao.createAuditLog(log);
            } catch (Exception e) {
                // Log error if query fails
                Log.e("AuditLogRepository", "Failed to create audit log.", e);
            }
        });
    }

    public LiveData<List<AuditLogEntity>> getAllAuditLogs() {
        return auditLogDao.getAllAuditLogs();
    }

    public LiveData<List<AuditLogEntity>> getAuditLogsFromLastWeek() {
        return auditLogDao.getAuditLogsFromLastWeek(InventoryConfig.getWeekAgo());
    }
}
