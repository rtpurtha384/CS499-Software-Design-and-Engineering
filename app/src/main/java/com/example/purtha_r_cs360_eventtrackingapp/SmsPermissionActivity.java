package com.example.purtha_r_cs360_eventtrackingapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * SmsPermissionActivity handles the runtime request for SMS permissions.
 * This is required for the app to send reminder notifications via SMS.
 */
public class SmsPermissionActivity extends AppCompatActivity {
    // Unique request code for the SMS permission request
    private static final int SMS_PERMISSION_CODE = 100;
    // TextView to display the current permission status to the user
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Load the UI for the SMS permissions screen
        setContentView(R.layout.activity_sms_permissions);
        
        // Link Java variable to the status TextView in XML
        statusText = findViewById(R.id.smsStatus);
        
        // Initial check and UI update for permission state
        updateStatus();
        checkSmsPermission();

        // Set click listeners for the allow and deny buttons
        findViewById(R.id.allowSmsButton).setOnClickListener(v -> requestSms());
        findViewById(R.id.denySmsButton).setOnClickListener(v -> finish());
    }

    private void updateStatus() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) 
                == PackageManager.PERMISSION_GRANTED) {
            // Permission is already granted
            statusText.setText(R.string.allow_sms_notifications);
        } else {
            // Permission is not granted yet
            statusText.setText(R.string.status_not_granted);
        }
    }

    // Checks if the app already has SMS permission; if not, it requests it.
    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
        ) != PackageManager.PERMISSION_GRANTED) {
            // Permission missing, trigger the system request dialog
            requestSms();
        } else {
            // Permission exists, move forward
            proceedToNextScreen();
        }
    }

    // Triggers the standard Android system dialog to request SMS permission.
    private void requestSms() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.SEND_SMS},
                SMS_PERMISSION_CODE
        );
    }

    // Callback method called when the user responds to the permission request dialog.
    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        // Check if this result matches our specific SMS request code
        if (code == SMS_PERMISSION_CODE) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                // User accepted the permission
                Toast.makeText(this, "SMS enabled", Toast.LENGTH_SHORT).show();
                updateStatus();
                proceedToNextScreen();
            } else {
                // User denied the permission
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
                updateStatus();
            }
        }
    }

    // Handles the transition after a permission decision is made or if permission already exists.
    private void proceedToNextScreen() {
        // Closes the activity to return the user to the previous screen (Home or Settings)
        finish();
    }
}
