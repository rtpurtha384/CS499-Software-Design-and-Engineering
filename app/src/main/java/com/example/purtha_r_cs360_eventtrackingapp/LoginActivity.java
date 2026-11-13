
package com.example.purtha_r_cs360_eventtrackingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.purtha_r_cs360_eventtrackingapp.service.AuthenticationService;
import com.google.android.material.textfield.TextInputEditText;
import com.example.purtha_r_cs360_eventtrackingapp.session.SessionManager;

/**
 * Handles user interactions for login and registration.
 * Authentication rules are delegated to AuthenticationService instead of accessing DatabaseHelper directly.
 */
public class LoginActivity extends AppCompatActivity {

    private AuthenticationService authenticationService;

    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authenticationService = new AuthenticationService(this);

        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);

        findViewById(R.id.loginButton)
                .setOnClickListener(v -> login());

        findViewById(R.id.createAccountButton)
                .setOnClickListener(v -> createAccount());
    }

    private String getUsername() {
        return usernameInput.getText() != null
                ? usernameInput.getText().toString()
                : "";
    }

    private String getPassword() {
        return passwordInput.getText() != null
                ? passwordInput.getText().toString()
                : "";
    }

    private void login() {
        String username = getUsername();
        String password = getPassword();

        if (username.trim().isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter username and password",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        long userId = authenticationService.loginAndGetUserId(username, password);
        if (userId > 0) {
            SessionManager.login(userId);
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        } else {
            Toast.makeText(
                    this,
                    "Invalid login",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void createAccount() {
        String username = getUsername();
        String password = getPassword();

        if (username.trim().isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter username and password",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (authenticationService.registerUser(username, password)) {
            Toast.makeText(
                    this,
                    "Account created",
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "Unable to create account or username already exists",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (authenticationService != null) {
            authenticationService.close();
        }
    }
}
