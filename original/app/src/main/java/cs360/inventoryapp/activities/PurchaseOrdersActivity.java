package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import cs360.inventoryapp.R;
import cs360.inventoryapp.UsersAdapter;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.permissions.UserRole;

public class PurchaseOrdersActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout mDrawerLayout;
    private NavigationView mNavigationView;
    private MaterialToolbar mToolbar;
    private InventoryDatabase db;
    private Menu mOptionsMenu;
    private ListView mPurchaseOrdersListView;
    private List<InventoryDatabase.PurchaseOrders> mPurchaseOrders;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_purchase_orders);

        // Instantiate database object
        db = new InventoryDatabase(getApplicationContext());

        // Initialize toolbar and navigationView
        mToolbar = findViewById(R.id.purchase_orders_toolbar);
        setSupportActionBar(mToolbar);
        mDrawerLayout = findViewById(R.id.purchase_orders_drawer_layout);
        mNavigationView = findViewById(R.id.purchase_orders_navigation_view);
        // Explicitly highlight the menu item for this activity
        mNavigationView.setCheckedItem(R.id.purchase_orders_option);

        // Initialize list view
        mPurchaseOrdersListView = findViewById(R.id.purchase_orders_list_view);

        // Ensure the window draws the system bar backgrounds
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        // Set the status bar color to theme's primary variant color
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.blue_700));
        WindowInsetsControllerCompat windowInsetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        windowInsetsController.setAppearanceLightStatusBars(false);

        // Create ActionBarDrawerToggle to handle the navigation drawer's opened and closed states
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                mDrawerLayout,
                mToolbar,
                R.string.open_drawer,
                R.string.close_drawer
        );

        // Ensure correct color for the navigation drawer icon
        toggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, android.R.color.white)
        );

        // Set toggle as the listener for the navigation drawer
        mDrawerLayout.addDrawerListener(toggle);
        // Sync toggle and drawerLayout states
        toggle.syncState();

        // Set a listener for handling navigation menu item clicks
        mNavigationView.setNavigationItemSelectedListener(this);

        // Use navigationView menu file to set the navigation drawer menu options
        Menu menu = mNavigationView.getMenu();

        // Hides Admin option if user is not an admin
        if (SessionManager.getRole() != UserRole.ADMIN) {
            menu.findItem(R.id.admin_option).setVisible(false);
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

    // Handle navigation menu item clicks
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // If user selects inventory screen, navigate to that screen and close drawer
        if (id == R.id.inventory_option) {
            // Navigate to the Inventory screen
            startActivity(new Intent(this, InventoryDisplayActivity.class));
            mDrawerLayout.closeDrawers();
            return true;
        }

        // If user selects incoming shipments screen, navigate to that screen and close the drawer
        else if (id == R.id.shipments_option) {
            // Navigate to the Incoming Shipments screen
            startActivity(new Intent(this, IncomingShipmentsActivity.class));
            // Close the navigation drawer menu
            mDrawerLayout.closeDrawers();
            return true;
        }

        // If user selects current screen, close the drawer
        else if (id == R.id.purchase_orders_option) {
            // Close the navigation drawer menu
            mDrawerLayout.closeDrawers();
            return true;
        }

        // If user selects the admin screen, navigate to that screen and close drawer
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
            mDrawerLayout.closeDrawers();
            return true;
        }
        return false;
    }

    // Handle overflow menu item clicks
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        // Initialize instance of AuthManager class
        AuthManager authManager = new AuthManager(this);

        // Handle manual refresh if selected
        if (id == R.id.action_refresh) {
            // This resets the list to original state and undoes any filters so
            // item must be unchecked
            item.setChecked(false);
            refreshOrdersScreen();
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
    public void refreshOrdersScreen() {
        // Implement method to refresh screen -- requires instantiation and loading of purchase orders list
    }

    // Implement method to load all purchase orders (no db method)
}