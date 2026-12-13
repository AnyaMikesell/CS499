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
 * LAST REVISED: 12/12/2026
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
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.database.entities.AuditLogEntity;
import cs360.inventoryapp.viewmodels.AuditLogViewModel;
import cs360.inventoryapp.viewmodels.AuthViewModel;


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
        List<String> displayLogs = new ArrayList<>();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayLogs);
        mAuditLogsListView.setAdapter(adapter);

        // Initialize list view
        auditLogViewModel
                .getAllAuditLogs()
                .observe(this, auditLogs -> {
                    if (auditLogs == null) {
                        return;
                    }
                    displayLogs.clear();

                    DateTimeFormatter formatter = DateTimeFormatter
                            .ofPattern("MMM dd, yyyy h:mm a", Locale.getDefault())
                            .withZone(ZoneId.systemDefault());

                    for (AuditLogEntity auditLog : auditLogs) {
                        String time = formatter.format(auditLog.getTimestamp());
                        Long userId = auditLog.getUserId();
                        String userText = null;
                        if (userId != null) {
                            userText = "User #" + auditLog.getUserId();
                        }
                        else {
                            userText = "System";
                        }
                        displayLogs.add(time + " - " + auditLog.getAction() + "\n" + auditLog.getDescription() +
                                " (" + userText + ")");
                    }
                    adapter.notifyDataSetChanged();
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

        // Initialize instance of AuthViewModel class
        AuthViewModel authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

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
            authViewModel.logout();
            // Navigate back to the login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}