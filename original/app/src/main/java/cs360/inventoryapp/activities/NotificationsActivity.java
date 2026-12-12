package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.PermissionManager;

public class NotificationsActivity extends AppCompatActivity {
    private ListView mListView;
    private MaterialButtonToggleGroup mFilterGroup;
    private InventoryDatabase db;
    private List<InventoryDatabase.Notifications> currentNotifications;
    private MaterialToolbar mToolbar;
    private Menu optionsMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        // Initialize views and database
        db = new InventoryDatabase(this);
        mListView = findViewById(R.id.notifications_list_view);
        mFilterGroup = findViewById(R.id.notifications_segmented_button);

        // Toolbar setup
        mToolbar = findViewById(R.id.notifications_toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Force the "All" button to be pressed
        mFilterGroup.check(R.id.all_button);

        // Segmented button filter listener
        mFilterGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.unread_button) loadNotifications(InventoryDatabase.NotificationFilter.fromString("unread"));
                else if (checkedId == R.id.read_button) loadNotifications(InventoryDatabase.NotificationFilter.fromString("read"));
                else loadNotifications(InventoryDatabase.NotificationFilter.fromString("all"));
            }
        });

        // Click a notification to mark as read
        mListView.setOnItemClickListener((parent, view, position, id) -> {
            InventoryDatabase.Notifications item = currentNotifications.get(position);
            item.setRead(true);
            db.updateNotification(item);
            
            // Allow the user to undo the mark
            Snackbar.make(findViewById(R.id.main), "Notification marked as read", Snackbar.LENGTH_LONG)
                    .setAction("UNDO", v -> {
                        // Undo the mark
                        item.setRead(false);
                        db.updateNotification(item);
                        // Refresh the list
                        loadNotifications(getSelectedFilter());
                    }).show();
            // Refresh the list
            loadNotifications(InventoryDatabase.NotificationFilter.fromString("all"));
        });
        // Load all notifications
        loadNotifications(InventoryDatabase.NotificationFilter.fromString("all"));
    }

    // Refresh notifications when resuming activity
    @Override
    protected void onResume() {
        super.onResume();
        refreshNotifications();
    }

    // Inflate toolbar menus
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Clear menu to ensure no old items exist
        menu.clear();
        // Inflate the base shared overflow menu file
        getMenuInflater().inflate(R.menu.base_toolbar_menu, menu);
        this.optionsMenu = menu;
        return true;
    }

    // Handle overflow menu item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        // Initialize instance of AuthManager class
        AuthManager authManager = new AuthManager(this);

        // Handle navigation back to previous screen
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        // Handle refreshing screen
        if (id == R.id.action_refresh) {
            // Call refresh method to refresh the notifications and update the screen
            refreshNotifications();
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

    // Load notifications
    private void loadNotifications(InventoryDatabase.NotificationFilter filter) {
        // Get all notifications from db based on filter
        currentNotifications = db.getAllNotifications(filter);

        // Create a list of char strings to display in the ListView
        // CharSequence is used to enable text styling for easy visual distinction between read/unread messages
        List<CharSequence> displayList = new ArrayList<>();
        for (InventoryDatabase.Notifications n : currentNotifications) {
            if (!n.isRead()) {
                // Unread messages are bolded
                String boldMessage = "<b>" + n.getMessage() + "</b>";
                displayList.add(Html.fromHtml(boldMessage, Html.FROM_HTML_MODE_LEGACY));
            } else {
                // Read messages are normal
                displayList.add(n.getMessage());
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
        };

        // Populate the ListView
        mListView.setAdapter(adapter);
    }

    // Get the selected filter from the segmented button
    private InventoryDatabase.NotificationFilter getSelectedFilter() {
        // Get the ID of the button currently checked in the group
        int checkedId = mFilterGroup.getCheckedButtonId();

        // Return the corresponding filter based on the checked button
        if (checkedId == R.id.unread_button) {
            return InventoryDatabase.NotificationFilter.UNREAD;
        } else if (checkedId == R.id.read_button) {
            return InventoryDatabase.NotificationFilter.READ;
        } else {
            // Default to ALL if nothing is selected or the "All" button is checked
            return InventoryDatabase.NotificationFilter.ALL;
        }
    }

    // Refresh notifications
    private void refreshNotifications(){
        // Force the "All" button to be pressed and load all notifications
        mFilterGroup.check(R.id.all_button);
        loadNotifications(InventoryDatabase.NotificationFilter.fromString("all"));
    }
}