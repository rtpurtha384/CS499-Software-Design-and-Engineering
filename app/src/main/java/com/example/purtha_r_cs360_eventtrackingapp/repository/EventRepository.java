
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


    public Cursor getEvent(int eventId, long userId) {
        return databaseHelper.getEvent(eventId, userId);
    }

    public Cursor getAllEventsChronological(long userId) {
        return databaseHelper.getAllEventsChronological(userId);
    }

    public long insertEvent(
            long userId,
            String title,
            String date,
            String time,
            String notes,
            boolean smsEnabled,
            int offset) {

        return databaseHelper.insertEvent(
                userId, title, date, time,
                notes, smsEnabled, offset
        );
    }

    public boolean updateEvent(
            int eventId,
            long userId,
            String title,
            String date,
            String time,
            String notes,
            boolean smsEnabled,
            int offset) {

        return databaseHelper.updateEvent(
                eventId, userId, title, date,
                time, notes, smsEnabled, offset
        );
    }

    public boolean deleteEvent(int eventId, long userId) {
        return databaseHelper.deleteEvent(eventId, userId);
    }

    public void close() {
        databaseHelper.close();
    }
}
