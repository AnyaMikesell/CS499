/*
 * FILE: AuditLogViewModel.java
 *
 * PURPOSE: This file implements the AuditLogViewModel class, which is responsible
 * for abstracting Room database operations, caching data, and providing CRUD methods
 * for inventory audit logs.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Provides methods to perform CRUD operations on inventory audit logs.
 * - Communicates with the AuditLogRepository to perform database operations.
 * - Cleans and formats data before returning it to the UI/View layer.
 */

package cs360.inventoryapp.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.database.entities.AuditLogEntity;
import cs360.inventoryapp.database.repositories.AuditLogRepository;
import cs360.inventoryapp.enums.ActionType;

public class AuditLogViewModel extends AndroidViewModel {
    private final AuditLogRepository repository;
    private final LiveData<List<AuditLogEntity>> auditLogs;

    public AuditLogViewModel(@NonNull Application application) {
        super(application);
        InventoryApplication app = (InventoryApplication) application;
        repository = app.getAuditLogRepository();
        auditLogs = repository.getAllAuditLogs();
    }

    // Wrapper method to create a new audit log
    public void createAuditLog(long userId, ActionType action, String description,
                               @Nullable Long itemId, @Nullable Long affectedUserId) {
        repository.createAuditLog(userId, action, description, itemId, affectedUserId);
    }

    // Wrapper method to get all audit logs
    public LiveData<List<AuditLogEntity>> getAllAuditLogs() {
        return auditLogs;
    }

    // Wrapper method to get audit logs from the last week
    public LiveData<List<AuditLogEntity>> getAuditLogsFromLastWeek() {
        return repository.getAuditLogsFromLastWeek();
    }
}
