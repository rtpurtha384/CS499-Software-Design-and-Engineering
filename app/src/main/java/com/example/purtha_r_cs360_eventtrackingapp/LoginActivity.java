package com.example.purtha_r_cs360_eventtrackingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    // DatabaseHelper for user registration and login validation
    private DatabaseHelper db;
    // Input fields for username and password
    private TextInputEditText usernameInput, passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Load the login screen layout
        setContentView(R.layout.activity_login);

        // Initialize the database helper instance
        db = new DatabaseHelper(this);

        // Link Java variables to UI components defined in XML
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);

        // Set click listeners for the Login and Create Account buttons
        findViewById(R.id.loginButton).setOnClickListener(v -> login());
        findViewById(R.id.createAccountButton).setOnClickListener(v -> createAccount());
    }

    // Attempts to log the user in using the provided credentials.
    private void login() {
        // Safe retrieval of user input
        String username = usernameInput.getText() != null ? usernameInput.getText().toString() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        // Check for empty fields before proceeding to database validation
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate credentials against the SQLite database
        if (db.validateLogin(username, password)) {
            // If valid, proceed to the Home screen and close the Login screen
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        } else {
            // Show error message if authentication fails
            Toast.makeText(this, "Invalid login", Toast.LENGTH_SHORT).show();
        }
    }

    // Attempts to register a new user in the database.
    private void createAccount() {
        // Safe retrieval of user input
        String username = usernameInput.getText() != null ? usernameInput.getText().toString() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        // Ensure both fields are filled out before registration
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Attempt to insert the new user into the database
        if (db.registerUser(username, password)) {
            // Show success message if account is created
            Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();
        } else {
            // Show error message if the username is already taken
            Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
        }
    }
}
