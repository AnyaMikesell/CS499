/*
 * FILE: LoginActivity.java
 *
 * PURPOSE: This file implements the LoginActivity class, which is responsible for
 * managing the login functionality.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/02/2026
 * LAST REVISED: 12/02/2026
 *
 * RESPONSIBILITIES:
 * - Handle user logins.
 */

package cs360.inventoryapp.authentication;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import cs360.inventoryapp.activities.CreateAccountActivity;
import cs360.inventoryapp.R;
import cs360.inventoryapp.activities.InventoryDisplayActivity;
import cs360.inventoryapp.common.AuthResult;
import cs360.inventoryapp.utils.InputValidator;
import cs360.inventoryapp.viewmodels.LoginViewModel;

public class LoginActivity extends AppCompatActivity{
    private EditText mEmployeeIdLoginInput;
    private EditText mPasswordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Instantiate layout for login screen
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mEmployeeIdLoginInput = findViewById(R.id.employeeIdLoginInput);
        mPasswordInput = findViewById(R.id.passwordInput);
        Button mLoginButton = findViewById(R.id.loginButton);
        TextView mSignUp = findViewById(R.id.createAccount);

        // Add underlines to the link style button option
        mSignUp.setPaintFlags(mSignUp.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        // Initialize instance of LoginViewModel class
        LoginViewModel loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Set click listeners for buttons

        // Click listener for create account button
        mSignUp.setOnClickListener(
                v -> manageCreateAccount()
        );

        // Click listener for login button
        mLoginButton.setOnClickListener(
                v -> manageLogin(loginViewModel)
        );

    }

    // Login method
    private void manageLogin(LoginViewModel loginViewModel) {
        // Get employee ID and password input from EditText views
        String employeeId = mEmployeeIdLoginInput.getText().toString().trim();
        String password = mPasswordInput.getText().toString();

        // All fields required Toast notification
        if (employeeId.isEmpty() || password.trim().isEmpty()) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate employee ID (password is only checked against stored hash)
        // Password validation is only performed at the time of its creation
        if (!InputValidator.isValidEmployeeId(employeeId)) {
            Toast.makeText(this, "Invalid employee ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pass inputs to LoginViewModel class to handle login authentication
        AuthResult result = loginViewModel.login(employeeId, password);

        // If login succeeds, open InventoryDisplay
        if (result.isSuccess()) {
            startActivity(new Intent(this, InventoryDisplayActivity.class));
            // Prevent navigation back to Log in screen once logged in
            finish();
        }
        // Else, notify user of invalid input and display specific error message
        else {
            Toast.makeText(this, result.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Create account button method
    private void manageCreateAccount() {
        startActivity(new Intent(this, CreateAccountActivity.class));
    }
}
