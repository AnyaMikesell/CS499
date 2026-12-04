/*
 * FILE: CreateAccountActivity.java
 *
 * PURPOSE: This file implements the CreateAccountActivity class, which is responsible
 * for managing the creation of new accounts.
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
 * - Handle the creation of new accounts.
 * - Validate user input.
 * - Display specific error messages.
 */


package cs360.inventoryapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;

import cs360.inventoryapp.R;
import cs360.inventoryapp.common.AuthResult;
import cs360.inventoryapp.viewmodels.LoginViewModel;
import cs360.inventoryapp.utils.InputValidator;

// TODO: complete NotificationsActivity refactoring
// TODO: complete ItemDetailsActivity refactoring
// TODO: verify CreateAccountActivity refactoring is correct
// TODO: TEST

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

        LoginViewModel loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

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

        // Set click listeners for buttons
        // Click listener for create account button
        mCreateAccountButton.setOnClickListener(
                v -> manageNewAccountCreation(loginViewModel)
        );

        // Click listener for terms and conditions checkbox
        mCheckboxTerms.setOnCheckedChangeListener((buttonView, isChecked) -> mCreateAccountButton.setEnabled(isChecked));
    }

    // Create new account method
    private void manageNewAccountCreation(LoginViewModel loginViewModel) {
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

        // Validate user inputs
        if (!InputValidator.isValidEmployeeId(employeeId)) {
            Toast.makeText(this, "Invalid employee ID", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!InputValidator.isValidEmployeeName(name)) {
            Toast.makeText(this, "Invalid employee name", Toast.LENGTH_SHORT).show();
            return;
        }
        // Validate password and retrieve authentication result
        AuthResult passwordResult = InputValidator.validatePassword(password);

        if (!passwordResult.isSuccess()) {
            // Notify user of invalid password and display specific Authentication error message
            // This will inform user of what went wrong with the password
            // Ex: too few characters, missing upper case, missing lower case, missing digits, missing special characters, etc.
            Toast.makeText(this, passwordResult.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!mCheckboxTerms.isChecked()) {
            Toast.makeText(this, "Must accept terms and conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pass inputs to LoginViewModel class to handle account activation
        boolean success = loginViewModel.activateUserAccount(employeeId, name, password, confirmPassword);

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