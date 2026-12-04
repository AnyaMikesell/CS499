package cs360.inventoryapp.removed;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import cs360.inventoryapp.R;
import cs360.inventoryapp.activities.AdminActivity;
import cs360.inventoryapp.activities.InventoryDisplayActivity;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.enums.UserRole;

/*public class IncomingShipmentsActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ListView mListView;
    private MaterialButtonToggleGroup mFilterGroup;
    private InventoryDatabase db;
    private List<InventoryDatabase.Shipments> currentShipments;
    private MaterialToolbar mToolbar;
    private Menu optionsMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incoming_shipments);

        // Initialize views and database
        db = new InventoryDatabase(this);
        mListView = findViewById(R.id.shipments_list_view);
        mFilterGroup = findViewById(R.id.shipments_segmented_button);

        // Toolbar setup
        drawerLayout = findViewById(R.id.shipments_drawer_layout);
        navigationView = findViewById(R.id.shipments_navigation_view);
        // Explicitly highlight the menu item for this activity
        navigationView.setCheckedItem(R.id.shipments_option);
        mToolbar = findViewById(R.id.shipments_toolbar);
        setSupportActionBar(mToolbar);

        // Create ActionBarDrawerToggle to handle the navigation drawer's opened and closed states
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                mToolbar,
                R.string.open_drawer,
                R.string.close_drawer
        );

        // Ensure correct color for the navigation drawer icon
        toggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, android.R.color.white)
        );

        // Set toggle as the listener for the navigation drawer
        drawerLayout.addDrawerListener(toggle);
        // Sync toggle and drawerLayout states
        toggle.syncState();

        // Set a listener for handling navigation menu item clicks
        navigationView.setNavigationItemSelectedListener(this);

        // Use navigationView menu file to set the navigation drawer menu options
        Menu menu = navigationView.getMenu();

        // Hides Admin option if user is not an admin
        if (SessionManager.getRole() != UserRole.ADMIN) {
            menu.findItem(R.id.admin_option).setVisible(false);
        }

        // Force the "pending" button to be pressed
        mFilterGroup.check(R.id.pending_button);

        // Segmented button filter listener
        mFilterGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.arrived_button) loadShipments(InventoryDatabase.ShipmentFilter.fromString("arrived"));
                else if (checkedId == R.id.void_button) loadShipments(InventoryDatabase.ShipmentFilter.fromString("voided"));
                else loadShipments(InventoryDatabase.ShipmentFilter.fromString("pending"));
            }
        });
        // Load all Shipments
        loadShipments(InventoryDatabase.ShipmentFilter.fromString("pending"));
    }

    // Refresh Shipments when resuming activity
    @Override
    protected void onResume() {
        super.onResume();
        refreshShipments();
    }

    // Inflate toolbar menus
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Clear menu to ensure no old items exist
        menu.clear();
        // Inflate the inventory screen specific menu file
        getMenuInflater().inflate(R.menu.base_toolbar_menu, menu);
        // Inflate navigation drawer menu
        getMenuInflater().inflate(R.menu.nav_drawer_menu, menu);
        this.optionsMenu = menu;
        return true;
    }

    // Handle navigation menu item clicks
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // If user selects current screen, close drawer
        if (id == R.id.shipments_option) {
            drawerLayout.closeDrawers();
            return true;
        }

        // If user selects inventory display screen, navigate to that screen and close the drawer
        else if (id == R.id.inventory_option) {
            // Navigate to the Inventory Display screen
            startActivity(new Intent(this, InventoryDisplayActivity.class));
            // Close the navigation drawer menu
            drawerLayout.closeDrawers();
            return true;
        }

        // If user selects purchase orders screen, navigate to that screen and close the drawer
        else if (id == R.id.purchase_orders_option) {
            // Navigate to the Purchase Orders screen
            startActivity(new Intent(this, PurchaseOrdersActivity.class));
            // Close the navigation drawer menu
            drawerLayout.closeDrawers();
            return true;
        }

        // If user selects admin screen, navigate to that screen and close the drawer
        else if (id == R.id.admin_option) {
            // Restrict access to admins only for the Admin screen
            if (!PermissionManager.canAccessAdmin(SessionManager.getRole())) {
                // Notify users if they are not permitted to access the admin screen
                Toast.makeText(this, "Admins only", Toast.LENGTH_SHORT).show();
                return true;
            }

            // Navigate to the Admin screen if user's role is 'ADMIN'
            startActivity(new Intent(this, AdminActivity.class));
            // Close the navigation drawer menu
            drawerLayout.closeDrawers();
            return true;
        }
        return false;
    }

    // Handle overflow menu item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        // Initialize instance of AuthManager class
        AuthManager authManager = new AuthManager(this);

        // Handle refreshing screen
        if (id == R.id.action_refresh) {
            // Call refresh method to refresh the Shipments and update the screen
            refreshShipments();
            return true;
        }

        // Handle logging out
        if (id == R.id.action_log_out) {
            // Log user out
            authManager.logout();
            // Navigate back to the login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Load Shipments
    private void loadShipments(InventoryDatabase.ShipmentFilter filter) {
        // Get all Shipments from db based on filter
        currentShipments = db.getAllShipments(filter);

        // Create a list of char strings to display in the ListView
        // CharSequence is used to enable text styling for easy visual distinction between read/unread messages
        List<CharSequence> displayList = new ArrayList<>();
        for (InventoryDatabase.Shipments n : currentShipments) {
            if (n.getStatus() == InventoryDatabase.ShipmentFilter.PENDING) {
                displayList.add(n.getShipmentTitle() + n.getOrderedTimestamp());
            }
            else {
                displayList.add(n.getShipmentTitle() + n.getOrderedTimestamp() + n.getCompletedTimestamp());
            }
        }
        // Create an ArrayAdapter using the string array and a default layout
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayList){
            @Override
            public boolean areAllItemsEnabled() {
                // Force list view to draw dividers for every item
                return true;
            }
            @Override
            public boolean isEnabled(int position) {
                // Disables the actual click and selection highlight for every item
                return false;
            }
        };

        // Populate the ListView
        mListView.setAdapter(adapter);
    }

    // Get the selected filter from the segmented button
    private InventoryDatabase.ShipmentFilter getSelectedFilter() {
        // Get the ID of the button currently checked in the group
        int checkedId = mFilterGroup.getCheckedButtonId();

        // Return the corresponding filter based on the checked button
        if (checkedId == R.id.arrived_button) {
            return InventoryDatabase.ShipmentFilter.ARRIVED;
        } else if (checkedId == R.id.void_button) {
            return InventoryDatabase.ShipmentFilter.VOIDED;
        } else {
            // Default to PENDING if nothing is selected or the "Pending" button is checked
            return InventoryDatabase.ShipmentFilter.PENDING;
        }
    }

    // Refresh Shipments
    private void refreshShipments(){
        // Force the "Pending" button to be pressed and load pending Shipments
        mFilterGroup.check(R.id.pending_button);
        loadShipments(InventoryDatabase.ShipmentFilter.fromString("pending"));
    }
} */