/*
 * FILE: AdminActivity.java
 *
 * PURPOSE: This file implements the AdminActivity class, which is responsible
 * for managing the admin screen.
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
 * - Manage the admin screen.
 * - Manage administrative functionalities.
 * - Display user information.
 * - Handle administrative user options.
 */


package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.R;
import cs360.inventoryapp.UsersAdapter;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.entities.UserEntity;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.enums.UserRole;
import cs360.inventoryapp.utils.InputValidator;
import cs360.inventoryapp.viewmodels.UserViewModel;

public class AdminActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout mDrawerLayout;
    private UsersAdapter adapter;
    private List<UserEntity> mUsersList;
    private TextView mActiveUsers;
    private TextView mPendingApprovals;
    private TextView mNewUsers;
    private TextView mTerminatedUsers;
    private InventoryApplication app;
    private UserViewModel userViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        app = (InventoryApplication) getApplication();
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Ensure that only admins can access this screen (additional safeguard)
        if (!PermissionManager.canAccessAdmin(SessionManager.getRole())) {
            finish();
            return;
        }
        // Initialize toolbar, drawerLayout, and navigationView
        MaterialToolbar mToolbar = findViewById(R.id.admin_toolbar);
        setSupportActionBar(mToolbar);
        mDrawerLayout = findViewById(R.id.admin_drawer_layout);
        NavigationView mNavigationView = findViewById(R.id.admin_navigation_view);
        // Explicitly highlight the menu item for this activity
        mNavigationView.setCheckedItem(R.id.admin_option);

        // Initialize views
        mActiveUsers = findViewById(R.id.active_users_info);
        mPendingApprovals = findViewById(R.id.approvals_info);
        mNewUsers = findViewById(R.id.new_users_info);
        mTerminatedUsers = findViewById(R.id.terminated_users_info);
        FloatingActionButton mAddUserButton = findViewById(R.id.add_user_button);
        Button mActivityLogButton = findViewById(R.id.activity_log_button);
        RecyclerView mUsersListView = findViewById(R.id.users_list_view);

        // Observe the manager dashboard metrics; LiveData
        userViewModel
                .getManagerDashboardMetrics()
                .observe(this, metrics -> {
                            if (metrics == null) {
                                return;
                            }
                            // Set the values for the active users, pending approvals, new users, and terminated users views
                            mActiveUsers.setText(String.valueOf(metrics.getOnlineUsersCount()));
                            mPendingApprovals.setText(String.valueOf(metrics.getRecentAuditsCount()));
                            mNewUsers.setText(String.valueOf(metrics.getPendingHiresCount()));
                            mTerminatedUsers.setText(String.valueOf(metrics.getPendingFiresCount()));
                        });

        // Set listeners the addUserButton
        mAddUserButton.setOnClickListener(this::onAddUserClick);

        // Set the layout manager for the user list view
        mUsersListView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the adapter for the user list view
        adapter = new UsersAdapter();

        mUsersListView.setAdapter(adapter);

        // Observe the user list; LiveData
        userViewModel
                .getAllUsers()
                .observe(this, users -> {
                    mUsersList = new ArrayList<>(users);
                    adapter.setUsers(mUsersList);
                });

        // Set up app toolbar
        setSupportActionBar(mToolbar);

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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Handle options button click
        adapter.setOnOptionsClickListener(this::handleUserOptions);

        // Set listener for activity log button
        mActivityLogButton.setOnClickListener(v -> startActivity(new Intent(this, AuditLogsActivity.class)));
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

        // If user selects purchase orders screen, navigate to that screen and close the drawer
        else if (id == R.id.purchase_orders_option) {
            // Navigate to the Purchase Orders screen
            startActivity(new Intent(this, PurchaseOrdersActivity.class));
            // Close the navigation drawer menu
            mDrawerLayout.closeDrawers();
            return true;
        }

        // If user selects current screen, close the drawer
        else if (id == R.id.admin_option) {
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
        AuthManager authManager = app.getAuthManager();

        // Handle manual refresh if selected
        if (id == R.id.action_refresh) {
            // This resets the list to original state and undoes any filters so
            // item must be unchecked
            // LiveData is used so data refreshes automatically
            Toast.makeText(this, "Refreshed", Toast.LENGTH_SHORT).show();
            item.setChecked(false);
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

    // Method to handle user options
    private void handleUserOptions(View anchor, UserEntity user) {
        // Initialize popup menu anchored to the options button
        PopupMenu popup = new PopupMenu(this, anchor);

        // Inflate menu
        popup.getMenuInflater().inflate(R.menu.users_list_item_actions, popup.getMenu());

        // Handle menu item clicks
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            // Handle deactivate user option
            if (id == R.id.users_list_deactivate) {
                // Logic to deactivate user
                // Show confirmation dialog to prevent accidental deletions
                new AlertDialog.Builder(this)
                        .setTitle("Deactivate User")
                        .setMessage("Are you sure you want to deactivate " + user.getName() + "?")
                        // Set the positive button to enable user confirmation
                        .setPositiveButton("Deactivate", (dialog, which) -> {
                            // Call db method to deactivate user
                            userViewModel.removeUser(user.getId());
                            // Notify admin that user was deactivated
                            Toast.makeText(this, "User deactivated", Toast.LENGTH_SHORT).show();
                        })
                        // Set the negative button to cancel the deletion
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            }
            else if (id == R.id.users_list_manage_role) {
                // Get a list of UserRole values from enum
                UserRole[] roles = UserRole.values();
                String[] roleNames = new String[roles.length];
                int currentRoleIndex = 0;

                // Populate the String array with role names
                for (int i = 0; i < roles.length; i++) {
                    roleNames[i] = roles[i].name();
                    // Pre-select the user's current role in the list as default option
                    if (roles[i] == user.getRole()) {
                        currentRoleIndex = i;
                    }
                }
                // Array to hold the selected index
                final int[] selectedIndex = {currentRoleIndex};

                // Show a dialog to allow the user to select a new role
                new AlertDialog.Builder(this)
                        .setTitle("Manage Permissions for " + user.getName())
                        .setSingleChoiceItems(roleNames, currentRoleIndex, (dialog, which) -> {
                            // Update when a radio button is clicked
                            selectedIndex[0] = which;
                        })
                        .setPositiveButton("Update", (dialog, which) -> {
                            // Get the chosen Enum index
                            UserRole chosenRole = roles[selectedIndex[0]];

                            // Call updateUserRole() method to update the user's role
                            userViewModel.updateUserRole(user.getId(), chosenRole);
                            // Notify admin that role was updated
                            Toast.makeText(this, "Role updated to " + chosenRole.name(), Toast.LENGTH_SHORT).show();
                        })
                        // Set the negative button to cancel the update
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            }
            return false;
        });
        // Show the menu for user management actions
        popup.show();
    }

    // Method to handle floating action button click
    public void onAddUserClick(View view) {
        // Initialize dialog view by inflating the layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_user, null);
        // Initialize input fields
        EditText employeeIdInput = dialogView.findViewById(R.id.create_user_employee_id_input);
        EditText employeeNameInput = dialogView.findViewById(R.id.create_user_employee_name_input);
        RadioGroup roleRadioGroup = dialogView.findViewById(R.id.create_user_radio_group_options);

        // Show dialog to allow user to enter details -- to prevent closing of dialog before info
        // is entered, the positive button is overridden
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New User Information")
                .setView(dialogView)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();
        // Override the button click manually to prevent closing dialog unless all fields are filled in
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    // Get text inputs from EditText fields
                    String employeeId = employeeIdInput.getText().toString().trim();
                    String employeeName = employeeNameInput.getText().toString().trim();

                    // Get the radio button selection immediately upon "Save"
                    int selectedId = roleRadioGroup.getCheckedRadioButtonId();

                    // Validate input fields (all must be filled in)
                    if (employeeId.isEmpty() || employeeName.isEmpty() || selectedId == -1) {
                        Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show();
                    }

                    else {
                        boolean employeeIdIsValid = true;
                        boolean employeeNameIsValid = true;
                        boolean employeeExists = false;

                        // Validate user inputs using whitelisting
                        if (!InputValidator.isValidEmployeeId(employeeId)) {
                            employeeIdIsValid = false;
                            Toast.makeText(this, "Invalid employee ID", Toast.LENGTH_SHORT).show();
                        }

                        if (!InputValidator.isValidEmployeeName(employeeName)) {
                            employeeNameIsValid = false;
                            Toast.makeText(this, "Invalid employee name", Toast.LENGTH_SHORT).show();
                        }

                        // Check if user already exists
                        if (userAlreadyExists(employeeId)) {
                            employeeExists = true;
                            Toast.makeText(this, "User already exists", Toast.LENGTH_SHORT).show();
                        }

                        // If all fields are valid, create a new user
                        if (employeeIdIsValid && employeeNameIsValid && !employeeExists) {
                            // Search within dialogView
                            RadioButton selectedButton = dialogView.findViewById(selectedId);
                            String selectedRole = selectedButton.getText().toString();
                            // Convert string to enum
                            UserRole selectedRoleEnum = UserRole.fromString(selectedRole);
                            // Call method to save user to database
                            userViewModel.createUser(employeeId, selectedRoleEnum, employeeName, null);
                            // Notify admin that user was created
                            Toast.makeText(this, "New User: " + employeeName +
                                    " created", Toast.LENGTH_SHORT).show();
                            // Close dialog
                            dialog.dismiss();
                        }
                    }
                });
    }

    // Method to check if user already exists
    private boolean userAlreadyExists(String employeeId) {
        for (UserEntity user : mUsersList) {
            if (user.getEmployeeId().equals(employeeId)) {
                return true;
            }
        }
        return false;
    }
}