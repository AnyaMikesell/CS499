package cs360.inventoryapp.activities;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;

import org.jetbrains.annotations.UnknownNullability;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Locale;

import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.authentication.LoginActivity;
import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.models.ProductDetails;
import cs360.inventoryapp.permissions.PermissionManager;
import cs360.inventoryapp.viewmodels.ProductViewModel;

public class ItemDetailsActivity extends AppCompatActivity {
    private MaterialToolbar mToolbar;
    private ImageView mItemImageView;
    private EditText mItemTitleEditTextView;
    private EditText mItemDescriptionEditTextView;
    private EditText mItemSkuEditTextView;
    private TextView mItemModDateTextView;
    private TextView mItemLocationTextView;
    private TextView mItemQuantityTextView;
    private EditText mItemExpirationEditTextView;
    private Button mMoveItemButton;
    private ImageView mIncrementButton;
    private Menu optionsMenu;
    private ProductViewModel productViewModel;
    private LiveData<ProductDetails> inventoryItem;
    private boolean isEditing = false;
    private String sku;
    private String modified;
    private String location;
    private String quantity;
    private String expiration;
    private static final int SMS_PERMISSION_CODE = 100;
    private String userPhoneNumber = "";
    private InventoryApplication app;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_details);

        // Initialize app object
        app = (InventoryApplication) getApplication();

        mToolbar = findViewById(R.id.item_details_toolbar);

        // Initialize product view model
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        // Set up app toolbar
        setSupportActionBar(mToolbar);

        // Ensure the UP arrow button is displayed
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Get item ID from intent
        long itemId = getIntent().getLongExtra("item_id", -1);

        // Initialize views
        mItemImageView = findViewById(R.id.item_details_image);
        mItemTitleEditTextView = findViewById(R.id.item_details_title);
        mItemDescriptionEditTextView = findViewById(R.id.item_details_description);
        mItemSkuEditTextView = findViewById(R.id.item_sku_view);
        mItemModDateTextView = findViewById(R.id.item_mod_date_view);
        mItemLocationTextView = findViewById(R.id.item_location);
        mItemQuantityTextView = findViewById(R.id.quantity_view);
        mItemExpirationEditTextView = findViewById(R.id.expiration_view);
        mMoveItemButton = findViewById(R.id.move_item_button);
        mIncrementButton = findViewById(R.id.button_increment);

        productViewModel
                .getProductDetailsById(itemId)
                .observe(this, inventoryItem -> {

                    if (inventoryItem == null) {
                        finish();
                        return;
                    }

                    // Set the values for the title and description TextViews
                    mItemTitleEditTextView.setText(String.valueOf(inventoryItem.getTitle()));
                    mItemDescriptionEditTextView.setText(String.valueOf(inventoryItem.getDescription()));

                    // Set and format the Editable Views (EditText views will be uneditable unless edit is selected)
                    String skuHeader = getString(R.string.item_sku_header);
                    sku = skuHeader + "\n" + inventoryItem.getSku();
                    // Format the string so that the label/header is bolded
                    SpannableString skuSpannable = formatStringInfo(sku, skuHeader);
                    mItemSkuEditTextView.setText(skuSpannable);

                    String expHeader = getString(R.string.item_expiration_header);
                    expiration = expHeader + "\n" + inventoryItem.getNearestExpiration().toString();
                    // Format the string so that the label/header is bolded
                    SpannableString expSpannable = formatStringInfo(expiration, expHeader);
                    mItemExpirationEditTextView.setText(expSpannable);

                    // Set the values for the other TextViews
                    // First get the item's details and headers
                    String modDate = inventoryItem.getLastModified().toString();
                    modified = getString(R.string.item_last_modified_header, modDate);
                    location = getString(R.string.item_location_header, inventoryItem.getLocation());
                    quantity = getString(R.string.item_quantity_header, inventoryItem.getTotalQuantity());

                    // Convert the escaped HTML from strings.xml back into styled text
                    mItemModDateTextView.setText(Html.fromHtml(modified, Html.FROM_HTML_MODE_LEGACY));
                    mItemLocationTextView.setText(Html.fromHtml(location, Html.FROM_HTML_MODE_LEGACY));
                    mItemQuantityTextView.setText(Html.fromHtml(quantity, Html.FROM_HTML_MODE_LEGACY));
                });

        // Set button listeners
        mMoveItemButton.setOnClickListener(v -> {
            // Handle move item button click
            onMoveItemSelection(inventoryItem);
        });
        mIncrementButton.setOnClickListener(v -> {
            // Handle increment button click
            onUpdateQuantity(inventoryItem);
        });

        // Check if the user has previously enabled SMS notifications
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        if (!prefs.contains("sms_enabled")) {
            showSmsPermissionDialog();
        }

    }

    // Refresh item details when resuming activity
    @Override
    protected void onResume() {
        super.onResume();
        refreshItemDetails();
    }

    // Refresh item details
    /*private void refreshItemDetails() {
        // Set and format the Editable Views (sku and expiration date)
        String skuHeader = getString(R.string.item_sku_header);
        sku = skuHeader + "\n" + inventoryItem.getSku();
        // Format the string so that the label/header is bolded
        SpannableString skuSpannable = formatStringInfo(sku, skuHeader);
        mItemSkuEditTextView.setText(skuSpannable);

        String expHeader = getString(R.string.item_expiration_header);
        expiration = expHeader + "\n" + convertDateToString(inventoryItem.getExpiration());
        // Format the string so that the label/header is bolded
        SpannableString expSpannable = formatStringInfo(expiration, expHeader);
        mItemExpirationEditTextView.setText(expSpannable);

        // Get the item's details again in case of updates or changes
        mItemTitleEditTextView.setText(String.valueOf(inventoryItem.getItemTitle()));
        mItemDescriptionEditTextView.setText(String.valueOf(inventoryItem.getDescription()));
        // Convert modification date to a string so it represents a proper date rather than milliseconds
        String modDate = convertDateToString(inventoryItem.getModified());
        modified = getString(R.string.item_last_modified_header, modDate);
        location = getString(R.string.item_location_header, inventoryItem.getLocation());
        quantity = getString(R.string.item_quantity_header, inventoryItem.getQuantity());

        // Convert the escaped HTML from strings.xml back into styled text
        mItemModDateTextView.setText(Html.fromHtml(modified, Html.FROM_HTML_MODE_LEGACY));
        mItemLocationTextView.setText(Html.fromHtml(location, Html.FROM_HTML_MODE_LEGACY));
        mItemQuantityTextView.setText(Html.fromHtml(quantity, Html.FROM_HTML_MODE_LEGACY));
    }*/

    // Prepare the options menu - runs before it is loaded
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        // Get the menu items
        MenuItem editItem = menu.findItem(R.id.action_edit);
        MenuItem deleteItem = menu.findItem(R.id.action_delete);

        // Disable delete option for associates
        deleteItem.setVisible(PermissionManager.canDeleteItem(SessionManager.getRole()));

        // Set the icon for the edit button
        if (editItem != null) {
            // In edit mode, show the checkmark icon
            if (isEditing) {
                editItem.setIcon(R.drawable.outline_check_24);
            }
            // Otherwise, show the edit icon
            else {
                editItem.setIcon(R.drawable.ic_edit_24);
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }

    // Inflate toolbar menus
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Clear menu to ensure no old items exist
        menu.clear();

        // Inflate the inventory screen specific menu file
        getMenuInflater().inflate(R.menu.itemdetails_toolbar_menu, menu);

        this.optionsMenu = menu;
        return true;
    }

    // Handle overflow menu item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Get the ID for the option selected
        int id = item.getItemId();

        // Initialize instance of AuthManager class
        AuthManager authManager = app.getAuthManager();

        // Handle navigation back to previous screen
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        // Handle deleting item
        if (id == R.id.action_delete) {
            // Check if user is an associate and prevent action if true
            if (!PermissionManager.canDeleteItem(SessionManager.getRole())) {
                Toast.makeText(this, "Associates cannot remove items", Toast.LENGTH_SHORT).show();
                return true;
            }
            // Show the confirmation check instead of deleting immediately
            // Confirmation dialog calls the deleteItem() method if user confirms action
            showDeleteConfirmationDialog();
            return true;
        }

        // Handle editing item information
        if (id == R.id.action_edit) {
            // Second click of icon button ends editing mode
            if (isEditing) {
                // Save item changes
                boolean saved = saveItemChanges();
                if (saved) {
                    // If save was successful, lock the UI
                    isEditing = false;
                    enableEditing(false);
                }
                else {
                    // If save failed, edit mode remains so user can fix the error
                    Toast.makeText(this, "Save failed, please check your input", Toast.LENGTH_SHORT).show();
                }
            }
            // First click of icon button begins editing mode
            else {
                isEditing = true;
                enableEditing(true);
            }
            // Force stable menu state
            // This also updates the icon image for the icon button
            invalidateOptionsMenu();
            return true;
        }

        // Handle refreshing screen
        if (id == R.id.action_refresh) {
            // Call refresh method to refresh the item details and update the screen
            refreshItemDetails();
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

    // Enable/disable editing of item details
    private void enableEditing(boolean enable) {
        // Set the EditText fields to be editable or not
        mItemTitleEditTextView.setEnabled(enable);
        mItemDescriptionEditTextView.setEnabled(enable);
        mItemSkuEditTextView.setEnabled(enable);
        mItemExpirationEditTextView.setEnabled(enable);

        // EditText array to hold all fields that can be edited
        // Major/common field updates (quantity and location) are handled via explicit buttons for easier access
        EditText[] allFields = {mItemTitleEditTextView, mItemDescriptionEditTextView,
                mItemSkuEditTextView, mItemExpirationEditTextView};

        // For each field, set the additional editable fields using boolean passed in
        for (EditText field : allFields) {
            field.setFocusable(enable);
            field.setFocusableInTouchMode(enable);
            field.setCursorVisible(enable);

            // If the field is not editable, clear focus
            if (!enable) {
                field.clearFocus();
            }
        }
        // Handle first click of edit icon button
        if (enable) {
            // Indicate views are editable by restoring the default editText background
            mItemTitleEditTextView.setBackgroundResource(android.R.drawable.edit_text);
            mItemDescriptionEditTextView.setBackgroundResource(android.R.drawable.edit_text);
            mItemSkuEditTextView.setBackgroundResource(android.R.drawable.edit_text);
            mItemExpirationEditTextView.setBackgroundResource(android.R.drawable.edit_text);

            // Strip headers so user sees raw data to edit
            // This prevents the bold labels from being part of the edited string
            mItemSkuEditTextView.setText(inventoryItem.getSKU());
            mItemExpirationEditTextView.setText(convertDateToString(inventoryItem.getExpiration()));
            mItemTitleEditTextView.setText(inventoryItem.getItemTitle());
            mItemDescriptionEditTextView.setText(inventoryItem.getDescription());

            // Focus the first field and show keyboard
            mItemTitleEditTextView.requestFocus();
        }
        // Handle second click of button
        else {
            // Remove background again for a clean text view look
            mItemTitleEditTextView.setBackground(null);
            mItemDescriptionEditTextView.setBackground(null);
            mItemSkuEditTextView.setBackgroundResource(R.drawable.text_view_border);
            mItemExpirationEditTextView.setBackgroundResource(R.drawable.text_view_border);

            // Give focus to the toolbar so it doesn't jump to the UP arrow
            mToolbar.requestFocus();

            // Disable editing and reset header/label formatting to include bolding
            refreshItemDetails();

            // Hide the keyboard in case user doesn't close it
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (getCurrentFocus() != null) {
                imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
            }
        }
    }

    // Save new item details
    private boolean saveItemChanges() {
        try {
            long itemId = inventoryItem.getItemId();
            if (itemId == -1 || inventoryItem == null) return false;
            // Get new values for the item's fields
            String title = mItemTitleEditTextView.getText().toString();
            String desc = mItemDescriptionEditTextView.getText().toString();
            String sku = mItemSkuEditTextView.getText().toString();
            String expiration = mItemExpirationEditTextView.getText().toString();

            // Update inventory item with the new values
            boolean success = db.updateInventoryItem(itemId, null, title, desc, sku, expiration);

            if (success) {
                inventoryItem = db.getItemById(itemId);
                return true;
            }
            // Alert users if error occurs while updating
            else {
                Toast.makeText(this, "Update failed (Check SKU uniqueness)", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        // Handle exceptions that may be thrown
        catch (DateTimeParseException e) {
            // Handle invalid date format
            mItemExpirationEditTextView.setError("Use format YYYY-MM-DD or YYYY/MM/DD");
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return false;
        } catch (Exception e) {
            // Handle other exceptions
            Log.e("SaveError", "Unexpected error", e);
            return false;
        }
    }

    // Method to handle updates to an item's location
    public void onMoveItemSelection(@UnknownNullability LiveData<ProductDetails> item) {
        // Get new item location with EditText dialog
        final EditText input = new EditText(this);
        // Fill input with current location
        input.setText(item.getLocation());
        // Show dialog to update location
        new AlertDialog.Builder(this)
                // Title for dialog
                .setTitle("Update Location")
                .setView(input)
                // Save changes with Positive button
                .setPositiveButton("Save", (dialog, which) -> {
                    // Get new location input
                    String newLocation = input.getText().toString().trim();

                    // Remove TextView label if it somehow exists
                    newLocation = newLocation.replace("Location:", "").trim();

                    // Save new location to database if entered
                    if (!newLocation.isEmpty()) {
                        boolean success = db.updateItemLocation(item, newLocation);
                        // Update the text view to reflect the new location
                        if (success) {
                            mItemLocationTextView.setText(newLocation);
                        }
                    }
                })
                // Allow user to cancel via Negative button
                .setNegativeButton("Cancel", null)
                .show();
        // Refresh screen to reflect changes
        refreshItemDetails();
    }

    // Method to handle updates to an item's quantity
    private void onUpdateQuantity(LiveData<ProductDetails> item) {
        // Build dialog to update quantity
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        // Inflate the update_quantity dialog
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_update_quantity, null);
        // Set the dialog view
        builder.setView(dialogView);
        builder.setCancelable(true);
        AlertDialog dialog = builder.create();

        // Make default white rectangle transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        // Initialize dialog view components
        TextView quantityText = dialogView.findViewById(R.id.itemQuantity);
        ImageView decrementButton = dialogView.findViewById(R.id.decrementButton);
        ImageView incrementButton = dialogView.findViewById(R.id.incrementButton);
        Button saveButton = dialogView.findViewById(R.id.saveQuantityButton);
        ImageButton closeButton = dialogView.findViewById(R.id.closeWindowButton);

        // Set initial value
        final int[] currentQty = {item.getQuantity()};
        quantityText.setText(String.valueOf(currentQty[0]));

        // Decrement button listener
        decrementButton.setOnClickListener(v -> {
            // Prevent negative quantities
            if (currentQty[0] > 0) {
                currentQty[0]--;
                quantityText.setText(String.valueOf(currentQty[0]));
            }
        });

        // Increment button listener
        incrementButton.setOnClickListener(v -> {
            currentQty[0]++;
            quantityText.setText(String.valueOf(currentQty[0]));
        });

        // Save button listener
        saveButton.setOnClickListener(v -> {
            // Update database to reflect new quantity
            boolean success = db.updateItemQuantity(item, currentQty[0]);
            if (success) {
                // Update local object's quantity
                item.setQuantity(currentQty[0]);

                // This is the point where the quantity has officially changed
                db.checkAndSendSmsAlert(item.getItemTitle(), currentQty[0]);

                // Refresh UI
                refreshItemDetails();
                // Close dialog and notify user
                dialog.dismiss();
                Toast.makeText(this, "Quantity updated", Toast.LENGTH_SHORT).show();
            }
        });
        // Close button listener (closes dialog)
        closeButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // Show SMS permission dialog
    private void showSmsPermissionDialog() {
        Dialog dialog = new Dialog(this);
        // Set dialog content using the dialog_sms_permission layout
        dialog.setContentView(R.layout.dialog_sms_permission);

        // As with the update quantity dialog, make the background transparent to remove the white rectangle
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        // Initialize the sms_permission_dialog views
        ImageButton closeSmsWindowButton = dialog.findViewById(R.id.close_sms_window_button);
        Button enableSmsButton = dialog.findViewById(R.id.enable_sms_button);
        TextView optOutButton = dialog.findViewById(R.id.opt_out_button);
        EditText smsPhoneNumberInput = dialog.findViewById(R.id.sms_phone_number_input);

        // Enable SMS button path (clicking 'enable' will enable SMS notifications)
        enableSmsButton.setOnClickListener(v -> {
            // Get the user's phone number from the input field
            userPhoneNumber = smsPhoneNumberInput.getText().toString().trim();
            if (userPhoneNumber.length() < 10) {
                // Handle invalid phone number and notify user of length requirement
                smsPhoneNumberInput.setError("Enter 10-digit number");
            }
            // Else, enable SMS notifications and save user preference via requestSmsSystemPermission method
            else {
                requestSmsSystemPermission();
                dialog.dismiss();
            }
        });

        // If user selects the opt-out button, disable SMS notifications and save user preference
        optOutButton.setOnClickListener(v -> {
            saveSmsPreference(false);
            dialog.dismiss();
        });
        // Close button listener (closes dialog)
        closeSmsWindowButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // Request SMS permission
    private void requestSmsSystemPermission() {
        // Request permission to send SMS quantity notifications
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
    }

    // Handle permission results
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            // If permission granted, enable SMS notifications and save user preference
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveSmsPreference(true);
                // Notify user of their choice
                Toast.makeText(this, "SMS Notifications Enabled", Toast.LENGTH_SHORT).show();
            }
            // Else, disable SMS notifications and save user preference
            else {
                saveSmsPreference(false);
                // Notify user of their choice
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Save user's SMS preference to SharedPreferences
    private void saveSmsPreference(boolean enabled) {
        // Save to SharedPreferences so app remembers user's choice
        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                .putBoolean("sms_enabled", enabled)
                .putString("user_phone", userPhoneNumber)
                .apply();
    }

    // Handle item deletion
    private void deleteItem() {
        try {
            // Attempt to soft delete inventory item
            boolean removed = db.removeItem(inventoryItem.getItemId());
            // If successful, notify user and return to previous screen
            if (removed) {
                Toast.makeText(this, "Item removed", Toast.LENGTH_SHORT).show();
                finish();
            }
            // Else, throw exception
            else {
                throw new Exception("Failed to remove item");
            }
        }
        // Handle exceptions that may be thrown
        catch (Exception e) {
            Log.e("RemovalError", "Failed to remove item", e);
            Toast.makeText(this, "Error removing item", Toast.LENGTH_SHORT).show();
        }
    }

    // Helper method to build and show the dialog that confirms user wants to remove inventory item
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                // Set title for dialog
                .setTitle("Delete Item")
                // Set message for dialog
                .setMessage("Are you sure you want to delete this item?")
                // Enable 'yes' option to confirm item deletion
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Call method to remove item
                        deleteItem();
                    }
                })
                // Enable 'cancel' option (closes dialog)
                .setNegativeButton("No", null)
                .show();
    }

    // Convert millisecond style timestamps to proper dates
    public String convertDateToString(Long timestamp) {
        try {
            // Create a Date object from the milliseconds timestamp passed in
            Date date = new Date(timestamp);

            // Define the format for the date ("yyyy/MM/dd")
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());

            // Convert the timestamp date to a String and return
            return formatter.format(date);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    // Format a string with a header label to enable formatted EditText content
    public SpannableString formatStringInfo(String fullText, String header) {
        // Create a spannable string to enable use of rich styling (bold header/label)
        SpannableString spannable = new SpannableString(fullText);

        // Apply bold style to the header text
        spannable.setSpan(
                new StyleSpan(Typeface.BOLD),
                0,
                header.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        return spannable;
    }
}