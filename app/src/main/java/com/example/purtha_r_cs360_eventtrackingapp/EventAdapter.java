package com.example.purtha_r_cs360_eventtrackingapp;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Locale;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Adapter for the RecyclerView in HomeActivity to display event cards.
 * It uses a Cursor to pull data from the local SQLite database.
 */
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
    private final Context context;
    private final Cursor cursor;

    // Constructor initializes context and the database cursor
    public EventAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflates the simple item layout for individual event cards
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_event_simple, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Moves the cursor to the correct row in the dataset
        if (cursor.moveToPosition(position)) {
            // Retrieve column indices for each piece of event data
            int idIdx = cursor.getColumnIndex(DatabaseHelper.COL_EVENT_ID);
            int titleIdx = cursor.getColumnIndex(DatabaseHelper.COL_TITLE);
            int dateIdx = cursor.getColumnIndex(DatabaseHelper.COL_DATE);
            int timeIdx = cursor.getColumnIndex(DatabaseHelper.COL_TIME);
            int smsEnabledIdx = cursor.getColumnIndex(DatabaseHelper.COL_SMS_ENABLED);
            int smsOffsetIdx = cursor.getColumnIndex(DatabaseHelper.COL_SMS_OFFSET);

            // Get the unique event ID for navigation purposes
            final int eventId = idIdx != -1 ? cursor.getInt(idIdx) : -1;

            // Bind basic text data to the views if the columns exist
            if (titleIdx != -1) holder.title.setText(cursor.getString(titleIdx));
            if (dateIdx != -1) holder.date.setText(cursor.getString(dateIdx));
            if (timeIdx != -1) holder.time.setText(cursor.getString(timeIdx));

            // Dynamic logic for the SMS Reminder badge
            if (holder.smsReminder != null && smsEnabledIdx != -1 && smsOffsetIdx != -1) {
                boolean isSmsEnabled = cursor.getInt(smsEnabledIdx) == 1;
                if (isSmsEnabled) {
                    int offset = cursor.getInt(smsOffsetIdx);
                    // Show and format the reminder text if enabled
                    holder.smsReminder.setVisibility(View.VISIBLE);
                    holder.smsReminder.setText(String.format(Locale.getDefault(), "Remind: %d mins before", offset));
                } else {
                    // Hide the badge if reminders are disabled for this event
                    holder.smsReminder.setVisibility(View.GONE);
                }
            }

            // Click listener on the entire card to open the Edit screen
            holder.itemView.setOnClickListener(v -> {
                if (eventId != -1) {
                    Intent intent = new Intent(context, EditEventActivity.class);
                    // Pass the event ID so EditEventActivity knows which row to load
                    intent.putExtra("EVENT_ID", eventId);
                    context.startActivity(intent);
                }
            });
        }
    }

    // Returns the total number of events in the database cursor
    @Override
    public int getItemCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    // Holds the references to the views for a single event item
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, time, smsReminder;

        ViewHolder(View itemView) {
            super(itemView);
            // Link Java variables to XML IDs
            title = itemView.findViewById(R.id.eventTitle);
            date = itemView.findViewById(R.id.eventDate);
            time = itemView.findViewById(R.id.eventTime);
            smsReminder = itemView.findViewById(R.id.smsReminderTime);
        }
    }
}
