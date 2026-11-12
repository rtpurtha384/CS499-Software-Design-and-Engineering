
package com.example.purtha_r_cs360_eventtrackingapp.repository;

import android.content.Context;
import android.database.Cursor;

import com.example.purtha_r_cs360_eventtrackingapp.DatabaseHelper;

/**
 * Repository responsible for event database operations.
 * Encapsulates access to DatabaseHelper so that
 * activities and services do not directly manage SQL.
 */
public class EventRepository {

    private final DatabaseHelper databaseHelper;

    public EventRepository(Context context) {
        databaseHelper = new DatabaseHelper(
                context.getApplicationContext()
        );
    }

    public Cursor getEvent(int eventId) {
        return databaseHelper.getEvent(eventId);
    }

    public Cursor getAllEventsChronological() {
        return databaseHelper.getAllEventsChronological();
    }

    public long insertEvent(
            String title,
            String date,
            String time,
            String notes,
            boolean smsEnabled,
            int offset) {

        return databaseHelper.insertEvent(
                title, date, time, notes, smsEnabled, offset
        );
    }

    public boolean updateEvent(
            int eventId,
            String title,
            String date,
            String time,
            String notes,
            boolean smsEnabled,
            int offset) {

        return databaseHelper.updateEvent(
                eventId, title, date, time,
                notes, smsEnabled, offset
        );
    }

    public void deleteEvent(int eventId) {
        databaseHelper.deleteEvent(eventId);
    }

    public void close() {
        databaseHelper.close();
    }
}
