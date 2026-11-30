package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.permissions.UserRole;

public class AuditLogsActivity extends AppCompatActivity {
    private MaterialToolbar mToolbar;
    private InventoryDatabase db;
    private Menu mOptionsMenu;
    private ListView mAuditLogsListView;
    private List<InventoryDatabase.AuditLogs> mAuditLogs;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_audit_logs);

        // Instantiate database object
        db = new InventoryDatabase(getApplicationContext());

        // Initialize toolbar and navigationView
        mToolbar = findViewById(R.id.audits_toolbar);
        setSupportActionBar(mToolbar);

        // Initialize list view
        mAuditLogsListView = findViewById(R.id.audits_list_view);

        // Ensure the UP arrow button is displayed
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Load all purchase orders
    }

    // Inflate toolbar menus
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Clear menu to ensure no old items exist
        menu.clear();
        // Inflate the base menu file
        getMenuInflater().inflate(R.menu.base_toolbar_menu, menu);
        this.mOptionsMenu = menu;
        return true;
    }

    // Handle overflow menu item clicks
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        // Initialize instance of AuthManager class
        AuthManager authManager = new AuthManager(this);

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
            refreshAuditLogsScreen();
            return true;
        }

        // Handle logout option if selected
        else if (id == R.id.action_logout) {
            // Log user out
            authManager.logout();
            // Navigate back to the login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Method to refresh screen
    public void refreshAuditLogsScreen() {
        // Implement method to refresh screen
    }
}