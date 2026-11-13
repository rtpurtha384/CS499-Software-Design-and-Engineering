package com.example.purtha_r_cs360_eventtrackingapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.Calendar;
import java.util.Locale;
import com.example.purtha_r_cs360_eventtrackingapp.service.EventService;
import android.content.Intent;
import com.example.purtha_r_cs360_eventtrackingapp.session.SessionManager;

// EditEventActivity allows users to add a new event or edit an existing one
public class EditEventActivity extends AppCompatActivity {
    // Database helper for CRUD operations
    private EventService eventService;
    // UI components for user input
    private TextInputEditText titleInput, notesInput, offsetInput;
    private SwitchMaterial smsSwitch;
    private TextInputLayout offsetLayout;
    private Button dateButton, timeButton;
    // ID of the event being edited (-1 indicates a new event is being added)
    private int eventId = -1;
    // Formatted date and time strings for database storage
    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!SessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        // Set the layout for this activity
        setContentView(R.layout.activity_edit_event);

        // Initialize database helper
        eventService = new EventService(this);

        // Link UI components to their XML counterparts
        titleInput = findViewById(R.id.eventTitleInput);
        notesInput = findViewById(R.id.notesInput);
        offsetInput = findViewById(R.id.reminderOffsetInput);
        smsSwitch = findViewById(R.id.smsReminderSwitch);
        offsetLayout = findViewById(R.id.reminderOffsetLayout);
        dateButton = findViewById(R.id.dateButton);
        timeButton = findViewById(R.id.timeButton);
        View deleteButton = findViewById(R.id.deleteButton);

        // Listener to dynamically show/hide the reminder offset input based on SMS switch state
        if (smsSwitch != null && offsetLayout != null) {
            smsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
                offsetLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE));
        }

        // Click listeners to launch date and time pickers
        dateButton.setOnClickListener(v -> showDatePicker());
        timeButton.setOnClickListener(v -> showTimePicker());

        // Determine if we are in "Edit" mode or "Add" mode
        if (getIntent().hasExtra("EVENT_ID")) {
            // Edit Mode: Load existing event data
            eventId = getIntent().getIntExtra("EVENT_ID", -1);
            loadEventData();
            if (isFinishing()) {
                return;
            }
            ((TextView) findViewById(R.id.header)).setText(R.string.edit_event_header);
            // Show the delete button only when editing
            if (deleteButton != null) deleteButton.setVisibility(View.VISIBLE);
        }
        else {
            // Add Mode: Initialize for a new entry
            ((TextView) findViewById(R.id.header)).setText(R.string.add_event_header);
            // Hide the delete button for new events
            if (deleteButton != null) deleteButton.setVisibility(View.GONE);
            selectedDate = "";
            selectedTime = "";
        }

        // Set up save and delete button listeners
        findViewById(R.id.saveButton).setOnClickListener(v -> saveEvent());
        if (deleteButton != null) deleteButton.setOnClickListener(v -> deleteEvent());
    }

    // Displays a DatePickerDialog to allow the user to select an event date
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> 
            updateDate(year, month, dayOfMonth), 
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    // Displays a TimePickerDialog to allow the user to select an event time
    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> 
            updateTime(hourOfDay, minute), 
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show();
    }

    // Updates the selectedDate string and updates the date button's text
    private void updateDate(int year, int month, int day) {
        selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
        dateButton.setText(selectedDate);
    }

    // Updates the selectedTime string and updates the time button's text
    private void updateTime(int hour, int minute) {
        selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
        timeButton.setText(selectedTime);
    }

    // Loads existing event data from the database and populates the form fields

    private void loadEventData() {

        Cursor cursor = eventService.getEvent(eventId);

        if (cursor == null) {
            Toast.makeText(
                    this,
                    "Event not found or access denied",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        try {
            if (!cursor.moveToFirst()) {
                Toast.makeText(
                        this,
                        "Event not found or access denied",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                return;
            }

            int titleIdx = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_TITLE
            );

            int dateIdx = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_DATE
            );

            int timeIdx = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_TIME
            );

            int notesIdx = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_NOTES
            );

            int smsEnabledIdx = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_SMS_ENABLED
            );

            int smsOffsetIdx = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_SMS_OFFSET
            );

            titleInput.setText(cursor.getString(titleIdx));

            selectedDate = cursor.getString(dateIdx);
            dateButton.setText(selectedDate);

            selectedTime = cursor.getString(timeIdx);
            timeButton.setText(selectedTime);

            notesInput.setText(cursor.getString(notesIdx));

            boolean smsEnabled =
                    cursor.getInt(smsEnabledIdx) == 1;

            smsSwitch.setChecked(smsEnabled);

            offsetLayout.setVisibility(
                    smsEnabled ? View.VISIBLE : View.GONE
            );

            offsetInput.setText(
                    String.valueOf(cursor.getInt(smsOffsetIdx))
            );

        } finally {
            cursor.close();
        }
    }


    // Validates user input and saves the event to the database
    private void saveEvent() {
        String title = titleInput.getText() != null ? titleInput.getText().toString() : "";
        String notes = notesInput.getText() != null ? notesInput.getText().toString() : "";
        boolean isSmsEnabled = smsSwitch != null && smsSwitch.isChecked();

        // Ensure mandatory fields (Title, Date, Time) are filled
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
        }
        else if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
        }
        else if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show();
        }
        else {
            // Parse reminder offset, defaulting to 0 if invalid
            int offset = 0;
            if (offsetInput != null && offsetInput.getText() != null) {
                String offsetStr = offsetInput.getText().toString();
                if (!offsetStr.isEmpty()) {
                    try {
                        offset = Integer.parseInt(offsetStr);
                    }
                    catch (NumberFormatException ignored) {}
                }
            }

            try {
                // Perform database operation based on mode
                if (eventId == -1) {
                    // ADD MODE: Insert new row
                    long result = eventService.createEvent(title, selectedDate, selectedTime, notes, isSmsEnabled, offset);
                    if (result != -1) {
                        Toast.makeText(this, R.string.event_added, Toast.LENGTH_SHORT).show();
                        // Close activity and return to Home
                        finish();
                    }
                    else {
                        Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
                    }
                }
                else {
                    // EDIT MODE: Update existing row
                    boolean success = eventService.updateEvent(eventId, title, selectedDate, selectedTime, notes, isSmsEnabled, offset);
                    if (success) {
                        Toast.makeText(this, R.string.event_updated, Toast.LENGTH_SHORT).show();
                        // Close activity and return to Home
                        finish();
                    }
                    else {
                        Toast.makeText(this, R.string.error_update_failed, Toast.LENGTH_SHORT).show();
                    }
                }
            }
            catch (IllegalArgumentException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Deletes the currently selected event from the database

    private void deleteEvent() {
        boolean deleted = eventService.deleteEvent(eventId);

        if (deleted) {
            Toast.makeText(
                    this,
                    R.string.event_deleted,
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        } else {
            Toast.makeText(
                    this,
                    "Event not found or access denied",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }
    }


    // Ensures the service releases the database helper when the activity is destroyed.
    @Override
    protected void onDestroy() {
        if (eventService != null) {
            eventService.close();
        }

        super.onDestroy();
    }
}
