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

import android.app.Application;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cs360.inventoryapp.BuildConfig;
import cs360.inventoryapp.InventoryApplication;
import cs360.inventoryapp.activities.CreateAccountActivity;
import cs360.inventoryapp.R;
import cs360.inventoryapp.activities.InventoryDisplayActivity;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.database.repositories.UserRepository;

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

        Application application = (Application) getApplication();
        InventoryApplication app = (InventoryApplication) application;

        // Create AuthManager instance
        AuthManager authManager = new AuthManager(app.getUserRepository());

        // Set click listeners for buttons

        // Click listener for create account button
        mSignUp.setOnClickListener(
                v -> manageCreateAccount()
        );

        // Click listener for login button
        mLoginButton.setOnClickListener(
                v -> manageLogin(authManager)
        );

        if (BuildConfig.DEBUG) {
            InventoryDatabase db = new InventoryDatabase(this);
            db.resetTestAccount();
        }

    }

    // Login method
    private void manageLogin(AuthManager authManager) {
        // Get employee ID and password input from EditText views
        String employeeId = mEmployeeIdLoginInput.getText().toString().trim();
        String password = mPasswordInput.getText().toString();

        // All fields required Toast notification
        if (employeeId.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pass inputs to AuthManager class to handle login authentication
        boolean success = authManager.login(employeeId, password).isSuccess();

        // If login succeeds, open InventoryDisplay
        if (success) {
            startActivity(new Intent(this, InventoryDisplayActivity.class));
            // Prevent navigation back to Log in screen once logged in
            finish();
        }
        // Else, notify user of invalid input
        else {
            Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
        }
    }

    // Create account button method
    private void manageCreateAccount() {
        startActivity(new Intent(this, CreateAccountActivity.class));
    }
}
