/*
 * FILE: InventoryDisplayActivity.java
 *
 * PURPOSE: This file implements the InventoryDisplayActivity class, which is responsible
 * for displaying inventory items in a grid layout.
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
 * - Display inventory items in a grid layout.
 * - Handle user actions.
 * - Handle add item logic.
 * - Handle filter and sort options.
 * - Handle navigation menu item clicks.
 */

package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import cs360.inventoryapp.InventoryAdapter;
import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.models.InventoryListItem;
import cs360.inventoryapp.managers.NotificationManager;
import cs360.inventoryapp.utils.InputValidator;
import cs360.inventoryapp.viewmodels.ProductViewModel;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.enums.UserRole;

public class InventoryDisplayActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    private ProductViewModel productViewModel;
    private DrawerLayout drawerLayout;
    private InventoryAdapter adapter;
    private Menu optionsMenu;
    private TextView totalQuantity;
    private TextView totalProducts;
    private TextView lowStock;
    private TextView expiredProducts;
    private List<InventoryListItem> itemsList;
    private InventoryApplication app;
    private Integer currentFilter = null;
    private Integer currentSort = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Instantiate layout for inventory screen
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_display);

        app = (InventoryApplication) getApplication();
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        // Initialize the drawerLayout, navigationView, and toolbar views
        drawerLayout = findViewById(R.id.inventory_drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        MaterialToolbar toolbar = findViewById(R.id.inventory_display_toolbar);

        // Initialize the recyclerView for the inventoryGridDisplay
        RecyclerView inventoryItemsGrid = findViewById(R.id.inventory_recycler_view);

        // Initialize the totalQuantity, totalProducts, lowStock, and expiredProducts views
        totalProducts = findViewById(R.id.total_products_info);
        totalQuantity = findViewById(R.id.total_quantity_info);
        lowStock = findViewById(R.id.low_stock_info);
        expiredProducts = findViewById(R.id.expired_products_info);

        // Observe the inventory display metrics; LiveData
        productViewModel
                .getInventoryDisplayMetrics()
                .observe(this, metrics -> {
            if (metrics == null) {
                return;
            }

            totalProducts.setText(String.valueOf(metrics.getTotalProductsCount()));
            totalQuantity.setText(String.valueOf(metrics.getTotalQuantity()));
            lowStock.setText(String.valueOf(metrics.getLowStockCount()));
            expiredProducts.setText(String.valueOf(metrics.getExpiredProductsCount()));
        });

        // Initialize the addItemButton
        FloatingActionButton addItemButton = findViewById(R.id.add_item_button);
        addItemButton.setOnClickListener(this::onAddItemClick);

        // Set the layout manager for the inventoryItemsGrid display
        inventoryItemsGrid.setLayoutManager(new GridLayoutManager(this, 2));

        // Initialize the adapter for the inventoryItemsGrid display
        adapter = new InventoryAdapter();

        inventoryItemsGrid.setAdapter(adapter);

        // Observe the inventory display items; LiveData
        productViewModel
                .getInventoryItemList()
                .observe(this, items -> {
                    itemsList = new ArrayList<>(items);
                    applyCurrentView();
                });

        // Set up app toolbar
        setSupportActionBar(toolbar);

        // Create ActionBarDrawerToggle to handle the navigation drawer's opened and closed states
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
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
        // Prevent unauthorized users from creating new inventory items
        if (SessionManager.getRole() == UserRole.ASSOCIATE) {
            addItemButton.setVisibility(View.GONE);
        }

        // Set item click listener for the inventory display adapter
        // When an item is clicked, navigate to the ItemDetails screen
        adapter.setOnItemClickListener(item -> {
            // Navigate to the ItemDetails screen
            Intent intent = new Intent(this, ItemDetailsActivity.class);
            intent.putExtra("item_id", item.getItemId());
            startActivity(intent);
        });

        // Set delete item click listener for the inventory display adapter
        // Soft delete item when delete icon is selected
        adapter.setOnDeleteClickListener(item -> {
            // Prevent unauthorized users from deleting items (secondary safeguard)
            if (!PermissionManager.canDeleteItem(SessionManager.getRole())) {
                Toast.makeText(this, "Associates cannot delete items", Toast.LENGTH_SHORT).show();
                return;
            }
            // Show confirmation dialog to prevent accidental deletions
            new AlertDialog.Builder(this)
                    .setTitle("Delete Item")
                    .setMessage("Are you sure you want to delete " + item.getTitle() + "?")
                    // Set the positive button to enable user confirmation of item deletion
                    .setPositiveButton("Delete", (dialog, which) -> {
                        // Call db method to delete item
                        productViewModel.remove(item.getItemId());

                        // Notify user that item was deleted
                        Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                    })
                    // Set the negative button to cancel the deletion
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // Refresh metrics and inventory display when resuming activity
    @Override
    protected void onResume() {
        super.onResume();
    }

    // Inflate toolbar menus
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Clear menu to ensure no old items exist
        menu.clear();
        // Inflate the inventory screen specific menu file
        getMenuInflater().inflate(R.menu.inventory_toolbar_menu, menu);
        this.optionsMenu = menu;
        return true;
    }

    // Handle navigation menu item clicks
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // If user selects current screen, close drawer
        if (id == R.id.inventory_option) {
            drawerLayout.closeDrawers();
            return true;
        }

        // If user selects incoming shipments screen, navigate to that screen and close the drawer
        else if (id == R.id.shipments_option) {
            // Navigate to the Incoming Shipments screen
            startActivity(new Intent(this, IncomingShipmentsActivity.class));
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
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        // Get instance of AuthManager
        AuthManager authManager = app.getAuthManager();

        // Handle sort options
        if (item.getGroupId() == R.id.sort_group) {
            // If it's already checked, uncheck it
            if (item.isChecked()) {
                item.setChecked(false);
                currentSort = null;
                // Reset list to original state
                applyCurrentView();
            }
            else {
                // Set the chosen menu option to checked
                item.setChecked(true);
                // Apply the specific sort logic
                sortList(id);
            }
            return true;
        }

        // Handle filter options
        else if (item.getGroupId() == R.id.filter_group) {
            // If it's already checked, uncheck it
            if (item.isChecked()) {
                item.setChecked(false);
                currentFilter = null;
                // Reset list to original state
                applyCurrentView();
            }
            else {
                // Uncheck other items in the filter group first
                optionsMenu.findItem(R.id.low_stock).setChecked(false);
                optionsMenu.findItem(R.id.expired).setChecked(false);
                // Set the chosen item to checked
                item.setChecked(true);
                // Apply the specific filter logic
                filterList(id, item);
            }
            return true;
        }

        // Handle manual refresh if selected
        else if (id == R.id.action_refresh) {
            // This resets the list to original state and undoes any filters so
            // item must be unchecked
            item.setChecked(false);
            currentFilter = null;
            currentSort = null;
            applyCurrentView();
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

        // Handle notifications option if selected
        if (item.getItemId() == R.id.action_notification) {
            // Navigate to notifications screen
            // Sync low stock notifications using NotificationManager
            NotificationManager notificationManager = app.getNotificationManager();
            notificationManager.syncLowStockNotifications();

            startActivity(new Intent(this, NotificationsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Handle sort options
    private void sortList(int id) {
        // Early exit safety if list is null or empty
        if (itemsList == null || itemsList.isEmpty()) return;

        // Set the chosen menu option to checked
        currentSort = id;

        // Apply the specific sort logic
        applyCurrentView();
    }

    // Handle filter options
    private void filterList(int id, MenuItem menuItem) {
        currentFilter = id;

        applyCurrentView();

        if (adapter.getItemCount() == 0) {
            currentFilter = null;
            menuItem.setChecked(false);
            applyCurrentView();
            Toast.makeText(this, "No matching products found", Toast.LENGTH_SHORT).show();
        }
    }

    // Method to handle floating action button click
    public void onAddItemClick(View view) {
        if (!PermissionManager.canCreateItem(SessionManager.getRole())) {
            Toast.makeText(this, "Associates cannot add items", Toast.LENGTH_SHORT).show();
            return;
        }
        // Navigate to the Add Item screen
        showAddItemBottomSheet();
    }

    // Method to handle add item logic
    private void showAddItemBottomSheet() {
        // Open add item bottom sheet
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_add_item, null);
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(view);

        // Initialize the EditTexts for the bottom sheet
        EditText titleInput = view.findViewById(R.id.new_item_name_input);
        EditText skuInput = view.findViewById(R.id.new_item_sku_input);
        EditText descInput = view.findViewById(R.id.new_item_description_input);
        EditText locationInput = view.findViewById(R.id.new_item_location_input);
        EditText quantityInput = view.findViewById(R.id.new_item_quantity_input);
        Button addButton = view.findViewById(R.id.submit_form_button);
        TextView cancelButton = view.findViewById(R.id.cancel_option);

        // Handle add item logic
        addButton.setOnClickListener(v -> {
            // Get user input for new item information
            String title = titleInput.getText().toString().trim();
            String sku = skuInput.getText().toString().trim();
            String description = descInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();
            String quantityStr = quantityInput.getText().toString().trim();

            // Validate user input - complete button is disabled until all required fields are filled
            if (title.isEmpty() || description.isEmpty() || location.isEmpty() || quantityStr.isEmpty()) {
                Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
                addButton.setEnabled(false);
                return;
            }
            else {
                addButton.setEnabled(true);
            }
            // Convert quantity string to integer
            int quantity = Integer.parseInt(quantityStr);

            if (sku.isEmpty()) {
                sku = null;
            }

            // Validate user input
            if (!InputValidator.isValidTitle(title)) {
                Toast.makeText(this, "Invalid title", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!InputValidator.isValidSku(sku)) {
                Toast.makeText(this, "Invalid SKU", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!InputValidator.isValidDescription(description)) {
                Toast.makeText(this, "Invalid description", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!InputValidator.isValidLocation(location)) {
                Toast.makeText(this, "Invalid location", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!InputValidator.isValidQuantity(quantity)) {
                Toast.makeText(this, "Invalid quantity", Toast.LENGTH_SHORT).show();
                return;
            }

            // Add item to database
            // Automatically adds batch if quantity is greater than 0
            productViewModel.insertProduct(title, sku, description, location, quantity);

            // Close bottom sheet
            dialog.dismiss();
        });
        // Handle cancel button logic (close dialog)
        cancelButton.setFocusable(false);
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }


    // Method to apply current view based on filter and sort options
    private void applyCurrentView() {
        List<InventoryListItem> displayList = new ArrayList<>(itemsList);

        // Filter items based on current filter option
        if (currentFilter != null) {
            List<InventoryListItem> filtered = new ArrayList<>();

            for (InventoryListItem item : displayList) {
                if (currentFilter == R.id.low_stock && item.isLowStock()) {
                    filtered.add(item);
                } else if (currentFilter == R.id.expired && item.isExpired()) {
                    filtered.add(item);
                }
            }
            displayList = filtered;
        }

        // Sort items based on current sort option
        if (currentSort != null) {
            if (currentSort == R.id.alphabetic) {
                displayList.sort(Comparator.comparing(InventoryListItem::getTitle, String.CASE_INSENSITIVE_ORDER));
            }
            else if (currentSort == R.id.desc_alphabetic) {
                displayList.sort(Comparator.comparing(InventoryListItem::getTitle, String.CASE_INSENSITIVE_ORDER).reversed());
            }
            else if (currentSort == R.id.quantity_low_high) {
                displayList.sort(Comparator.comparingInt(InventoryListItem::getQuantity));
            }
            else if (currentSort == R.id.quantity_high_low) {
                displayList.sort(Comparator.comparingInt(InventoryListItem::getQuantity).reversed());
            }
            else if (currentSort == R.id.nearing_expiration) {
                displayList.sort(Comparator.comparing(InventoryListItem::getExpiration, Comparator.nullsLast(Comparator.naturalOrder())));
            }
        }
        adapter.updateList(displayList);
        }
    }