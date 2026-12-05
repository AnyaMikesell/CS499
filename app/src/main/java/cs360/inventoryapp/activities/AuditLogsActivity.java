/*
 * FILE: AuditLogsActivity.java
 *
 * PURPOSE: This file implements the AuditLogsActivity class, which is responsible
 * for managing the audit logs screen.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 04/02/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Manage the audit logs screen.
 * - Display audit logs.
 * - Handle audit log user interactions.
 */

package cs360.inventoryapp.activities;

import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.database.entities.AuditLogEntity;
import cs360.inventoryapp.viewmodels.AuditLogViewModel;
import cs360.inventoryapp.viewmodels.LoginViewModel;


public class AuditLogsActivity extends AppCompatActivity {
    private List<AuditLogEntity> mAuditLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_audit_logs);

        AuditLogViewModel auditLogViewModel = new ViewModelProvider(this).get(AuditLogViewModel.class);

        // Initialize toolbar and navigationView
        MaterialToolbar mToolbar = findViewById(R.id.audits_toolbar);
        setSupportActionBar(mToolbar);

        ListView mAuditLogsListView = findViewById(R.id.audits_list_view);

        // Initialize list view
        auditLogViewModel
                .getAllAuditLogs()
                .observe(this, auditLogs -> {
                    mAuditLogs = new ArrayList<>(auditLogs);
                });

        // Ensure the UP arrow button is displayed
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // Inflate toolbar menus
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Clear menu to ensure no old items exist
        menu.clear();
        // Inflate the base menu file
        getMenuInflater().inflate(R.menu.base_toolbar_menu, menu);
        return true;
    }

    // Handle overflow menu item clicks
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        Application application = (Application) getApplication();
        InventoryApplication app = (InventoryApplication) application;

        // Initialize instance of LoginViewModel class
        LoginViewModel loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Handle navigation back to previous screen
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        // Handle manual refresh if selected
        if (id == R.id.action_refresh) {
            // This resets the list to original state and undoes any filters so
            // item must be unchecked
            item.setChecked(false);
            return true;
        }

        // Handle logout option if selected
        else if (id == R.id.action_logout) {
            // Log user out
            loginViewModel.logout();
            // Navigate back to the login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}