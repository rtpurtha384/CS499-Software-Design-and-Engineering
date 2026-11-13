package com.example.purtha_r_cs360_eventtrackingapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.purtha_r_cs360_eventtrackingapp.security.PasswordHasher;

// DatabaseHelper manages the SQLite database for the application
public class DatabaseHelper extends SQLiteOpenHelper {
    // Database name and version
    private static final String DATABASE_NAME = "event_tracker.db";
    private static final int DATABASE_VERSION = 4;

    // Constants for the Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_PASSWORD_HASH = "password_hash";

    // Constants for the Events table
    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "event_id";
    public static final String COL_TITLE = "title";
    public static final String COL_DATE = "date"; // Stores date as yyyy-MM-dd
    public static final String COL_TIME = "time"; // Stores time as HH:mm
    public static final String COL_NOTES = "notes";
    public static final String COL_SMS_ENABLED = "sms_enabled"; // 1 for true, 0 for false
    public static final String COL_SMS_OFFSET = "sms_offset"; // Minutes before the event
    public static final String COL_EVENT_USER_ID = "user_id";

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
                        COL_USERNAME + " TEXT UNIQUE NOT NULL," +
                        COL_PASSWORD + " TEXT," +
                        COL_PASSWORD_HASH + " TEXT)"
        );

        // Create Events Table to store user-defined reminders
        db.execSQL(
                "CREATE TABLE " + TABLE_EVENTS + " (" +
                        COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                        COL_EVENT_USER_ID + " INTEGER NOT NULL," +
                        COL_TITLE + " TEXT," +
                        COL_DATE + " TEXT," +
                        COL_TIME + " TEXT," +
                        COL_NOTES + " TEXT," +
                        COL_SMS_ENABLED + " INTEGER," +
                        COL_SMS_OFFSET + " INTEGER," +
                        "FOREIGN KEY (" + COL_EVENT_USER_ID + ") REFERENCES " +
                        TABLE_USERS + "(" + COL_USER_ID + "))"
        );
    }

    // Called when the database needs to be upgraded
    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        // Version 3 introduced salted password hashes.
        if (oldVersion < 3) {
            db.execSQL(
                    "ALTER TABLE " + TABLE_USERS +
                            " ADD COLUMN " + COL_PASSWORD_HASH + " TEXT"
            );
        }

        // Version 4 introduces user-owned events.
        if (oldVersion < 4) {

            // The original shared events contain only test data.
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);

            db.execSQL(
                    "CREATE TABLE " + TABLE_EVENTS + " (" +
                            COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                            COL_EVENT_USER_ID + " INTEGER NOT NULL," +
                            COL_TITLE + " TEXT," +
                            COL_DATE + " TEXT," +
                            COL_TIME + " TEXT," +
                            COL_NOTES + " TEXT," +
                            COL_SMS_ENABLED + " INTEGER," +
                            COL_SMS_OFFSET + " INTEGER," +
                            "FOREIGN KEY (" + COL_EVENT_USER_ID +
                            ") REFERENCES " + TABLE_USERS +
                            "(" + COL_USER_ID + "))"
            );
        }

        if (newVersion > 4) {
            throw new IllegalStateException(
                    "Unsupported database version: " + newVersion
            );
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     *   USER AUTHENTICATION
     */

    // Registers a new user in the database using the password hash
    public boolean registerUser(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        String passwordHash = PasswordHasher.hashPassword(password);

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username.trim());
        values.putNull(COL_PASSWORD);
        values.put(COL_PASSWORD_HASH, passwordHash);

        return db.insert(
                TABLE_USERS,
                null,
                values
        ) != -1;
    }

    public long getUserId(String username) {
        if (username == null || username.trim().isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USERNAME + "=?",
                new String[]{username.trim()},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }

        return -1;
    }

    // Validates user credentials against the database's user table
    public boolean validateLogin(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {
            long userId;
            String legacyPassword;
            String storedHash;

            try (Cursor cursor = db.query(
                    TABLE_USERS,
                    new String[]{
                            COL_USER_ID,
                            COL_PASSWORD,
                            COL_PASSWORD_HASH
                    },
                    COL_USERNAME + "=?",
                    new String[]{username.trim()},
                    null,
                    null,
                    null,
                    "1"
            )) {

                if (!cursor.moveToFirst()) {
                    db.setTransactionSuccessful();
                    return false;
                }

                userId = cursor.getLong(
                        cursor.getColumnIndexOrThrow(COL_USER_ID)
                );

                legacyPassword = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_PASSWORD)
                );

                storedHash = cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_PASSWORD_HASH)
                );
            }

            // Modern account: verify the stored password hash.
            if (storedHash != null && !storedHash.isEmpty()) {
                boolean valid = PasswordHasher.verifyPassword(
                        password, storedHash
                );

                db.setTransactionSuccessful();
                return valid;
            }

            // Legacy account: verify its old plaintext password.
            if (legacyPassword == null
                    || !legacyPassword.equals(password)) {
                db.setTransactionSuccessful();
                return false;
            }

            // Successful legacy login: migrate to hashed storage.
            String newHash = PasswordHasher.hashPassword(password);

            ContentValues values = new ContentValues();
            values.put(COL_PASSWORD_HASH, newHash);
            values.putNull(COL_PASSWORD);

            int updatedRows = db.update(
                    TABLE_USERS,
                    values,
                    COL_USER_ID + "=? AND " +
                            COL_PASSWORD_HASH + " IS NULL",
                    new String[]{String.valueOf(userId)}
            );

            if (updatedRows != 1) {
                return false;
            }

            db.setTransactionSuccessful();
            return true;

        } finally {
            db.endTransaction();
        }
    }


    /**
     *    EVENT CRUD OPERATIONS
     */

    // Fetches a specific event by its unique ID
    public Cursor getEvent(int eventId, long userId) {
        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_EVENTS,
                null,
                COL_EVENT_ID + "=? AND " + COL_EVENT_USER_ID + "=?",
                new String[]{
                        String.valueOf(eventId),
                        String.valueOf(userId)
                },
                null, null, null
        );
    }

    // Returns a Cursor containing all events sorted chronologically by date and time
    public Cursor getAllEventsChronological(long userId) {
        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_EVENTS,
                null,
                COL_EVENT_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null,
                COL_DATE + " ASC, " + COL_TIME + " ASC"
        );
    }

    // Inserts a new event into the database
    public long insertEvent(long userId, String title, String date, String time, String notes, boolean sms, int offset) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_EVENT_USER_ID, userId);
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_NOTES, notes);
        values.put(COL_SMS_ENABLED, sms ? 1 : 0);
        values.put(COL_SMS_OFFSET, offset);

        return db.insert(TABLE_EVENTS, null, values);
    }

    // Updates an existing event with new information
    public boolean updateEvent(int eventId, long userId, String title, String date, String time, String notes, boolean sms, int offset) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_DATE, date);
        values.put(COL_TIME, time);
        values.put(COL_NOTES, notes);
        values.put(COL_SMS_ENABLED, sms ? 1 : 0);
        values.put(COL_SMS_OFFSET, offset);

        return db.update(
                TABLE_EVENTS,
                values,
                COL_EVENT_ID + "=? AND " + COL_EVENT_USER_ID + "=?",
                new String[]{
                        String.valueOf(eventId),
                        String.valueOf(userId)
                }
        ) > 0;
    }

    // Removes an event from the database based on its ID
    public boolean deleteEvent(int eventId, long userId) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_EVENTS,
                COL_EVENT_ID + "=? AND " + COL_EVENT_USER_ID + "=?",
                new String[]{
                        String.valueOf(eventId),
                        String.valueOf(userId)
                }
        ) > 0;
    }
}
