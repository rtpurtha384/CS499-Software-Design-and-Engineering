package com.example.purtha_r_cs360_eventtrackingapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.purtha_r_cs360_eventtrackingapp.service.EventService;
import com.example.purtha_r_cs360_eventtrackingapp.session.SessionManager;

// Main dashboard of the application using a recycler view for displaying events
public class HomeActivity extends AppCompatActivity {
    private EventService eventService;
    private RecyclerView recyclerView;
    private Cursor currentCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_home);

        // Initialize the Event Service class
        eventService = new EventService(this);

        // Set up the top toolbar and its menu click listener
        Toolbar toolbar = findViewById(R.id.topAppBar);
        if (toolbar != null) {
            toolbar.setOnMenuItemClickListener(this::onMenuItemClick);
        }

        // Initialize the RecyclerView with a 2-column grid layout
        recyclerView = findViewById(R.id.eventRecyclerView);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        }

        // Set up the Floating Action Button to navigate to the Add Event screen
        findViewById(R.id.addEventFab).setOnClickListener(v ->
                startActivity(new Intent(this, EditEventActivity.class)));
    }


     // Handles clicks on the toolbar menu items (Logout, Settings).
    private boolean onMenuItemClick(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            SessionManager.logout();
            // Log out by returning to the Login screen and clearing the current task
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        } else if (itemId == R.id.action_settings) {
            // Navigate to the SMS permissions settings screen
            startActivity(new Intent(this, SmsPermissionActivity.class));
            return true;
        }
        return false;
    }

    // Loads all events from the database into the recycler view
    private void loadEvents() {
        // Close the previous cursor to prevent memory leaks and resource exhaustion
        if (currentCursor != null) {
            currentCursor.close();
        }
        
        // Query the database for events in chronological order
        currentCursor = eventService.getAllEventsChronological();
        
        // Initialize the adapter with the new cursor and bind it to the RecyclerView
        EventAdapter adapter = new EventAdapter(this, currentCursor);
        if (recyclerView != null) {
            recyclerView.setAdapter(adapter);
        }
    }

    // Refresh the event list every time the activity becomes visible
    @Override
    protected void onResume() {
        super.onResume();

        if (!SessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        if (eventService != null) {
            loadEvents();
        }
    }


    // Ensure all resources are properly released when the activity is destroyed
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentCursor != null) {
            currentCursor.close();
        }
        if (eventService != null) {
            eventService.close();
        }
    }
}
