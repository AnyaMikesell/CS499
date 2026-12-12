package cs360.inventoryapp.activities;

import android.Manifest;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.drawerlayout.widget.DrawerLayout;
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

import cs360.inventoryapp.BuildConfig;
import cs360.inventoryapp.InventoryAdapter;
import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.permissions.UserRole;

public class InventoryDisplayActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private InventoryDatabase db;
    private InventoryAdapter adapter;
    private Menu optionsMenu;
    private List<InventoryDatabase.InventoryListItem> itemsList = new ArrayList<>();
    private TextView totalQuantity;
    private TextView totalProducts;
    private TextView lowStock;
    private TextView expiredProducts;
    private ImageButton deleteButton;
    private RecyclerView inventoryItemsGrid;
    private FloatingActionButton addItemButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Instantiate layout for inventory screen
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_display);

        // Instantiate database object
        db = new InventoryDatabase(getApplicationContext());

        // Initialize the drawerLayout, navigationView, and toolbar views
        drawerLayout = findViewById(R.id.inventory_drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.inventory_display_toolbar);

        // Initialize the recyclerView for the inventoryGridDisplay
        inventoryItemsGrid = findViewById(R.id.inventory_recycler_view);

        // Initialize the totalQuantity, totalProducts, lowStock, and expiredProducts views
        totalProducts = findViewById(R.id.total_products_info);
        totalQuantity = findViewById(R.id.total_quantity_info);
        lowStock = findViewById(R.id.low_stock_info);
        expiredProducts = findViewById(R.id.expired_products_info);

        // Set the values for the totalQuantity, totalProducts, lowStock, and expiredProducts views
        totalProducts.setText(String.valueOf(db.getTotalProducts()));
        totalQuantity.setText(String.valueOf(db.getTotalQuantity()));
        lowStock.setText(String.valueOf(db.getLowStockCount()));
        expiredProducts.setText(String.valueOf(db.getExpiredItemsCount()));

        // Initialize the addItemButton
        addItemButton = findViewById(R.id.add_item_button);
        addItemButton.setOnClickListener(this::onAddItemClick);

        // Set the layout manager for the inventoryItemsGrid display
        inventoryItemsGrid.setLayoutManager(new GridLayoutManager(this, 2));

        // Get all active items
        itemsList = db.getInventoryItemList();

        // Initialize the adapter for the inventoryItemsGrid display (handles inventory display actions)
        adapter = new InventoryAdapter(itemsList);
        inventoryItemsGrid.setAdapter(adapter);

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
                        boolean success = db.removeItem(item.getItemId());
                        if (success) {
                            // Notify user that item was deleted
                            Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                            // Refresh the UI
                            refreshInventory();
                        }
                    })
                    // Set the negative button to cancel the deletion
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Initialize loading overlay view
        View overlay = findViewById(R.id.loading_overlay);

        new Thread(() -> {
            try {
                // Only add fake items to db if db is currently empty
                if (db.getTotalProducts() == 0) {
                    addTestData();
                }
            }
            // Handle exceptions
            catch (Exception e) {
                Log.e("DB_FATAL", "Error in background thread", e);
            } finally {
                // This ensures the overlay loader disappears
                runOnUiThread(() -> {
                    overlay.setVisibility(View.GONE);
                    refreshInventory();
                });
            }
        }).start();
    }

    // Refresh metrics and inventory display when resuming activity
    @Override
    protected void onResume() {
        super.onResume();
        refreshInventory();
    }

    // Refresh inventory display
    private void refreshInventory() {
        List<InventoryDatabase.InventoryListItem> items = db.getInventoryItemList();
        adapter.setItems(items);
        adapter.notifyDataSetChanged();
        refreshMetrics();
    }

    // Refresh four-card metric overview data
    private void refreshMetrics() {
        totalProducts.setText(String.valueOf(db.getTotalProducts()));
        totalQuantity.setText(String.valueOf(db.getTotalQuantity()));
        lowStock.setText(String.valueOf(db.getLowStockCount()));
        expiredProducts.setText(String.valueOf(db.getExpiredItemsCount()));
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

        // Initialize instance of AuthManager class
        AuthManager authManager = new AuthManager(this);

        // Handle sort options
        if (item.getGroupId() == R.id.sort_group) {
            // If it's already checked, uncheck it
            if (item.isChecked()) {
                item.setChecked(false);
                // Reset list to original state
                refreshInventory();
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
                // Reset list to original state
                refreshInventory();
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
            refreshInventory();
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
            // Sync low stock notifications
            db.syncLowStockNotifications();

            startActivity(new Intent(this, NotificationsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Handle sort options
    private void sortList(int id) {
        // Early exit safety if list is null or empty
        if (itemsList == null || itemsList.isEmpty()) return;

        try {
            if (id == R.id.alphabetic) {
                // Sort items alphabetically by title
                itemsList.sort(Comparator.comparing(InventoryDatabase.InventoryListItem::getTitle, String.CASE_INSENSITIVE_ORDER));
            } else if (id == R.id.desc_alphabetic) {
                // Sort items in reverse alphabetical order by title
                itemsList.sort(Comparator.comparing(InventoryDatabase.InventoryListItem::getTitle, String.CASE_INSENSITIVE_ORDER).reversed());
            } else if (id == R.id.quantity_low_high) {
                // Sort items by quantity in ascending order
                itemsList.sort(Comparator.comparingInt(InventoryDatabase.InventoryListItem::getQuantity));
            } else if (id == R.id.quantity_high_low) {
                // Sort items by quantity in descending order
                itemsList.sort(Comparator.comparingInt(InventoryDatabase.InventoryListItem::getQuantity).reversed());
            } else if (id == R.id.nearing_expiration) {
                // Sort items by expiration date in ascending order
                itemsList.sort(Comparator.comparing(InventoryDatabase.InventoryListItem::getExpiration, Comparator.nullsLast(Comparator.naturalOrder())));
            }

            adapter.notifyDataSetChanged();

        } // Catch and log exceptions that may occur
        catch (Exception e) {
            Log.e("SortError", "Failed to sort list", e);
            Toast.makeText(this, "Error sorting items", Toast.LENGTH_SHORT).show();
        }
    }

    // Handle filter options
    private void filterList(int id, MenuItem menuItem) {
        List<InventoryDatabase.InventoryListItem> filteredList = new ArrayList<>();
        try {
            for (InventoryDatabase.InventoryListItem item : itemsList) {
                // Handle filter option for Low Stock items
                if (id == R.id.low_stock && item.isLowStock()) {
                    filteredList.add(item);
                }
                // Handle filter option for Expired items
                else if (id == R.id.expired && item.isExpired()) {
                    filteredList.add(item);
                }
            }
            // Handle empty list
            if (filteredList.isEmpty()) {
                Toast.makeText(this, "No matching items found", Toast.LENGTH_SHORT).show();
                // Uncheck the item if no results found and refresh the display
                menuItem.setChecked(false);
                refreshInventory();
            } else {
                // Update the adapter with the filtered list
                adapter.updateList(filteredList);
            }
        } // Catch and log exceptions that may occur
        catch (Exception e) {
            Log.e("FilterError", "Failed to filter list", e);
            Toast.makeText(this, "Error filtering items", Toast.LENGTH_SHORT).show();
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

            // Add item to database via createItem() method
            InventoryDatabase db = new InventoryDatabase(this);
            long itemId = db.createItem(title, sku, description, location, quantity);

            // Update the inventory display
            if (itemId != -1) {
                adapter.updateList(db.getInventoryItemList());
                // Close bottom sheet
                dialog.dismiss();
            }
        });
        // Handle cancel button logic (close dialog)
        cancelButton.setFocusable(false);
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }

    // Method to add fake testing data to the database. This enables full execution and testing of application
    private void addTestData() {
        // Add test items to the database. First two have normal quantities
        long item1Id = db.createItem("Charmin Ultra Strong 12 ct", "abc123",
                "Charmin Ultra Strong toilet paper - 12 jumbo rolls.", "Shelf 5, Row 2", 12);
        long item2Id = db.createItem("Charmin Ultra Strong 18 ct", "def456",
                "Charmin Ultra Strong toilet paper - 24 jumbo rolls.", "Shelf 5, Row 1", 24);
        // Add two items with low quantity amounts
        long item3Id = db.createItem("Kroger Paper Plates 300 ct", "ghi789",
                "Kroger Everyday 9in Paper Plates - 300 ct.", "Shelf 2, Row 3", 3);
        long item4Id = db.createItem("Kroger Napkins 250 ct", "jkl012",
                "Kroger Everyday strong and absorbent 2-ply napkins - 250 ct.", "Shelf 2, Row 1", 4);
        // Add two items with zero quantity
        long item5Id = db.createItem("Kroger Plastic Dinnerware set 48 ct", "mno345",
                "Kroger Everyday plastic dinnerware set with 16 sets. Includes spoons, " +
                        "knifes, and forks with a total of 48 pieces.", "Shelf 2, Row 3", 0);
        long item6Id = db.createItem("Choice 12oz Paper Cups 200 ct", "pqr678",
                "Choice Kraft Poly Paper 12oz Cups - 200 ct.", "Shelf 2, Row 3", 0);
        // Add four items with normal info and then update to add expiration dates
        long item7Id = db.createItem("Candy Assortment 500 ct", "stu910",
                "Mixed Candy Assortment bag - 500 pieces.", "Shelf 7, Row 1", 50);
        long item8Id = db.createItem("Candy Assortment 100 ct", "vwx123",
                "Mixed Candy Assortment bag - 100 pieces.", "Shelf 7, Row 1", 10);
        long item9Id = db.createItem("Trail Mix Energy Blend 24oz", "yza456",
                "Mixed nuts and dried fruit energy blend trail mix - 24oz.", "Shelf 7, Row 2", 12);
        long item10Id = db.createItem("Trail Mix Dark Chocolate 24oz", "bcd789",
                "Mixed nuts and dark chocolate trail mix - 24oz.", "Shelf 7, Row 2", 34);

        // Check that all items were added
        if (item1Id == -1 || item2Id == -1 || item3Id == -1 || item4Id == -1 || item5Id == -1 || item6Id == -1 ||
                item7Id == -1 || item8Id == -1 || item9Id == -1 || item10Id == -1) {
            Log.e("DB_ERROR", "Failed to insert fake item");
        } else {
            // Log action of adding fake data to database
            Log.d("DB_SEED", "Database seeded with 10 items.");
        }

        // Update the four items above to add expiration dates (2 that are expired, and 2 that are close to expiration)
        boolean update1 = db.updateInventoryItem(item7Id, null, null, null, null, "2026-02-22");
        boolean update2 = db.updateInventoryItem(item8Id, null, null, null, null, "2025-03-01");
        boolean update3 = db.updateInventoryItem(item9Id, null, null, null, null, "2026-04-29");
        boolean update4 = db.updateInventoryItem(item10Id, null, null, null, null, "2026-05-23");

        if (!update1 || !update2 || !update3 || !update4) {
            // Log exception if update fails
            Log.e("DB_ERROR", "Failed to update fake item");
        } else {
            // Log action of adding expiration dates to fake database items
            Log.d("DB_SEED", "Database seeded with expiration dates.");
        }
    }
}