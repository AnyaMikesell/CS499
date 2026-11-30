package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import cs360.inventoryapp.BuildConfig;
import cs360.inventoryapp.R;
import cs360.inventoryapp.authentication.AuthManager;
import cs360.inventoryapp.permissions.UserRole;

public class CreateAccountActivity extends AppCompatActivity {
    private EditText mEmployeeIdInput;
    private EditText mFullNameInput;
    private EditText mPasswordInput;
    private EditText mConfirmPasswordInput;
    private CheckBox mCheckboxTerms;
    private Button mCreateAccountButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        // Retrieve toolbar from the activity's layout file
        MaterialToolbar toolbar = findViewById(R.id.createAccountToolbar);

        // Tells Android to treat this toolbar as the Activity's ActionBar
        setSupportActionBar(toolbar);

        // Ensure the UP arrow button is displayed
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        mEmployeeIdInput = findViewById(R.id.employeeIdInput);
        mFullNameInput = findViewById(R.id.fullNameInput);
        mPasswordInput = findViewById(R.id.createAccountPasswordInput);
        mConfirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        mCheckboxTerms = findViewById(R.id.checkboxTerms);
        mCreateAccountButton = findViewById(R.id.createAccountButton);

        // Create AuthManager instance
        AuthManager authManager = new AuthManager(this);

        // Set click listeners for buttons
        // Click listener for create account button
        mCreateAccountButton.setOnClickListener(
                v -> manageNewAccountCreation(authManager)
        );

        // Click listener for terms and conditions checkbox
        mCheckboxTerms.setOnCheckedChangeListener((buttonView, isChecked) -> {
            mCreateAccountButton.setEnabled(isChecked);
        });

        // Allow test account only in debug builds
        if (BuildConfig.DEBUG) {
            // Check if the test user is already there before trying to create it
            if (authManager.getUser(BuildConfig.TEST_CREATE_ID) == null) {
                // Add fake user to test account creation
                boolean success = authManager.createAccountByAdmin(BuildConfig.TEST_CREATE_ID,
                        BuildConfig.TEST_CREATE_NAME, UserRole.ASSOCIATE);
                if (success) {
                    Toast.makeText(this, "Test account initialized", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Test account creation failed", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // Create new account method
    private void manageNewAccountCreation(AuthManager authManager) {
        // Get employee ID and password input from EditText views
        String employeeId = mEmployeeIdInput.getText().toString().trim();
        String name = mFullNameInput.getText().toString().trim();
        String password = mPasswordInput.getText().toString();
        String confirmPassword = mConfirmPasswordInput.getText().toString();

        // All fields required Toast notification
        if (employeeId.isEmpty() || name.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!mCheckboxTerms.isChecked()) {
            Toast.makeText(this, "Must accept terms and conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pass inputs to AuthManager class to handle account activation
        boolean success = authManager.activateUserAccount(employeeId, name, password, confirmPassword);

        // If activation succeeds, open InventoryDisplay
        if (success) {
            startActivity(new Intent(this, InventoryDisplayActivity.class));
            // Prevent navigation back to createAccount screen once activation has succeeded
            finish();
        }
        // Else, notify user of invalid input
        else {
            Toast.makeText(this, "Account creation failed", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}