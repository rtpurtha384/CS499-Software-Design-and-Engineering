package com.example.purtha_r_cs360_eventtrackingapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// DatabaseHelper manages the SQLite database for the application
public class DatabaseHelper extends SQLiteOpenHelper {
    // Database name and version
    private static final String DATABASE_NAME = "event_tracker.db";
    private static final int DATABASE_VERSION = 2;

    // Constants for the Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    // Constants for the Events table
    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "event_id";
    public static final String COL_TITLE = "title";
    public static final String COL_DATE = "date"; // Stores date as yyyy-MM-dd
    public static final String COL_TIME = "time"; // Stores time as HH:mm
    public static final String COL_NOTES = "notes";
    public static final String COL_SMS_ENABLED = "sms_enabled"; // 1 for true, 0 for false
    public static final String COL_SMS_OFFSET = "sms_offset"; // Minutes before the event

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Defines the schema for users and events
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create User Table with a unique constraint on username
        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + " (" +
                        COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COL_USERNAME + " TEXT UNIQUE," +
                        COL_PASSWORD + " TEXT)"
        );

        // Create Events Table to store user-defined reminders
        db.execSQL(
                "CREATE TABLE " + TABLE_EVENTS + " (" +
                        COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COL_TITLE + " TEXT," +
                        COL_DATE + " TEXT," +
                        COL_TIME + " TEXT," +
                        COL_NOTES + " TEXT," +
                        COL_SMS_ENABLED + " INTEGER," +
                        COL_SMS_OFFSET + " INTEGER)"
        );
    }

    // Called when the database needs to be upgraded
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple upgrade policy: delete existing data and recreate tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    /**
     *   USER AUTHENTICATION
     */

    // Registers a new user in the database and returns true/false based on success
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values) != -1;
    }

    // Validates user credentials against the database's user table
    public boolean validateLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Query to check if a user with the matching username and password exists
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, password}
        );
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }

    /**
     *    EVENT CRUD OPERATIONS
     */

    // Fetches a specific event by its unique ID
    public Cursor getEvent(int eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_EVENTS,
                null,
                COL_EVENT_ID + "=?",
                new String[]{String.valueOf(eventId)},
                null,
                null,
                null
        );
    }

    // Returns a Cursor containing all events sorted chronologically by date and time
    public Cursor getAllEventsChronological() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                COL_DATE + " ASC, " + COL_TIME + " ASC"
        );
    }

    // Inserts a new event into the database
    public long insertEvent(String title, String date, String time, String notes, boolean sms, int offset) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_NOTES, notes);
        values.put(COL_SMS_ENABLED, sms ? 1 : 0); // Convert boolean to SQLite-compatible integer
        values.put(COL_SMS_OFFSET, offset);
        // Returns the row ID of the newly inserted row, or -1 if an error occurred
        return db.insert(TABLE_EVENTS, null, values);
    }

    // Updates an existing event with new information
    public boolean updateEvent(int eventId, String title, String date, String time, String notes, boolean sms, int offset) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_NOTES, notes);
        values.put(COL_SMS_ENABLED, sms ? 1 : 0);
        values.put(COL_SMS_OFFSET, offset);
        // Use the event_id as the primary key for the update
        // Returns true if the row was successfully updated
        return db.update(TABLE_EVENTS, values, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)}) > 0;
    }

    // Removes an event from the database based on its ID
    public void deleteEvent(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
    }
}
