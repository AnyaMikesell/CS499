/*
 * FILE: NotificationsActivity.java
 *
 * PURPOSE: This file implements the NotificationsActivity class, which is responsible
 * for displaying a list of notifications to the user.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 04/02/2026
 * LAST REVISED: 12/04/2026
 *
 * RESPONSIBILITIES:
 * - Display a list of notifications to the user.
 * - Allow the user to mark notifications as read.
 */

package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.database.entities.NotificationEntity;
import cs360.inventoryapp.enums.NotificationFilters;
import cs360.inventoryapp.viewmodels.LoginViewModel;
import cs360.inventoryapp.viewmodels.NotificationViewModel;

public class NotificationsActivity extends AppCompatActivity {
    private ListView mListView;
    private MaterialButtonToggleGroup mFilterGroup;
    private List<NotificationEntity> currentNotifications = Collections.emptyList();
    private Menu optionsMenu;
    private NotificationViewModel notificationViewModel;
    private LoginViewModel loginViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        // Initialize notification view model
        notificationViewModel = new ViewModelProvider(this).get(NotificationViewModel.class);
        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Initialize views and database
        mListView = findViewById(R.id.notifications_list_view);
        mFilterGroup = findViewById(R.id.notifications_segmented_button);

        // Toolbar setup
        MaterialToolbar mToolbar = findViewById(R.id.notifications_toolbar);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Observe LiveData once, this will auto update UI upon changes
        notificationViewModel
                .getNotifications()
                .observe(this, notifications -> {
            if (notifications != null) {
                currentNotifications = notifications;
            } else {
                currentNotifications = Collections.emptyList();
            }
            loadNotifications(currentNotifications);
        });

        // Force the "All" button to be pressed
        // Default = ALL
        mFilterGroup.check(R.id.all_button);
        notificationViewModel.setFilter(NotificationFilters.ALL);

        // Segmented button filter listener
        // Tell view model which filter to utilize
        mFilterGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.unread_button) notificationViewModel.setFilter(NotificationFilters.UNREAD);
                else if (checkedId == R.id.read_button) notificationViewModel.setFilter(NotificationFilters.READ);
                else notificationViewModel.setFilter(NotificationFilters.ALL);
            }
        });


        // Click a notification to mark as read
        mListView.setOnItemClickListener((parent, view, position, id) -> {
            NotificationEntity item = currentNotifications.get(position);
            long notificationId = item.getId();

            notificationViewModel.updateNotification(notificationId, true);
            
            // Allow the user to undo the mark
            Snackbar.make(findViewById(R.id.main), "Notification marked as read", Snackbar.LENGTH_LONG)
                    .setAction("UNDO", v -> {
                        // Undo the mark
                        notificationViewModel.updateNotification(notificationId, false);
                    }).show();
        });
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

        // Handle navigation back to previous screen
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        // Handle refreshing screen
        if (id == R.id.action_refresh) {
            // Call refresh method to refresh the notifications and update the screen
            mFilterGroup.check(R.id.all_button);
            notificationViewModel.setFilter(NotificationFilters.ALL);
            return true;
        }

        // Handle logging out
        if (id == R.id.action_log_out) {
            // Log user out
            loginViewModel.logout();
            // Navigate back to the login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Load notifications
    private void loadNotifications(List<NotificationEntity> notifications) {
        List<CharSequence> displayList = new ArrayList<>();

        // Create a list of char strings to display in the ListView
        // CharSequence is used to enable text styling for easy visual distinction between read/unread messages
        for (NotificationEntity n : currentNotifications) {
            if (!n.getIsRead()) {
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
}