package com.example.purtha_r_cs360_eventtrackingapp;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.purtha_r_cs360_eventtrackingapp.security.PasswordHasher;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DatabaseMigrationTest {

    private MigrationDatabaseHelper helper;
    private SQLiteDatabase db;

    /**
     * Redirects DatabaseHelper operations to an in-memory SQLite database, keeping event_tracker.db untouched.
     */
    private static class MigrationDatabaseHelper extends DatabaseHelper {

        private final SQLiteDatabase testDatabase;

        MigrationDatabaseHelper(Context context) {
            super(context);
            testDatabase = SQLiteDatabase.create(null);
            onConfigure(testDatabase);
        }

        @Override
        public synchronized SQLiteDatabase getWritableDatabase() {
            return testDatabase;
        }

        @Override
        public synchronized SQLiteDatabase getReadableDatabase() {
            return testDatabase;
        }

        @Override
        public synchronized void close() {
            if (testDatabase.isOpen()) {
                testDatabase.close();
            }
        }
    }

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        helper = new MigrationDatabaseHelper(context);
        db = helper.getWritableDatabase();
    }

    @After
    public void tearDown() {
        if (helper != null) {
            helper.close();
        }
    }

    /**
     * Recreates the legacy version 2 schema.
     * Passwords were stored as plaintext and events were not associated with individual users.
     */
    private void createVersion2Schema() {
        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "username TEXT UNIQUE NOT NULL," +
                        "password TEXT)"
        );

        db.execSQL(
                "CREATE TABLE events (" +
                        "event_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "title TEXT," +
                        "date TEXT," +
                        "time TEXT," +
                        "notes TEXT," +
                        "sms_enabled INTEGER," +
                        "sms_offset INTEGER)"
        );
    }

    /**
     * Recreates the version 3 schema with password
     * hashes but without user-owned events.
     */
    private void createVersion3Schema() {
        createVersion2Schema();

        db.execSQL(
                "ALTER TABLE users ADD COLUMN password_hash TEXT"
        );
    }

    private void insertLegacyUser(String username, String password) {
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);

        assertTrue(db.insert("users", null, values) > 0);
    }

    private void insertLegacyEvent(String title) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("date", "2026-12-01");
        values.put("time", "10:00");
        values.put("notes", "Old shared event");
        values.put("sms_enabled", 0);
        values.put("sms_offset", 0);

        assertTrue(db.insert("events", null, values) > 0);
    }

    private boolean columnExists(String table, String column) {
        try (Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + table + ")", null)) {

            int nameIndex = cursor.getColumnIndexOrThrow("name");

            while (cursor.moveToNext()) {
                if (column.equals(cursor.getString(nameIndex))) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Executes the production upgrade method inside a
     * transaction, as SQLiteOpenHelper normally does.
     */
    private void upgrade(int oldVersion, int newVersion) {
        db.beginTransaction();

        try {
            helper.onUpgrade(db, oldVersion, newVersion);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Test
    public void version2To3AddsPasswordHashColumn() {
        createVersion2Schema();
        insertLegacyUser("LegacyUser", "OldPassword123!");

        upgrade(2, 3);

        assertTrue(columnExists("users", "password_hash"));
        assertTrue(helper.getUserId("LegacyUser") > 0);

        try (Cursor cursor = db.query(
                "users",
                new String[]{"password", "password_hash"},
                "username=?",
                new String[]{"LegacyUser"},
                null, null, null)) {

            assertTrue(cursor.moveToFirst());
            assertEquals("OldPassword123!", cursor.getString(0));
            assertTrue(cursor.isNull(1));
        }
    }

    @Test
    public void version3To4PreservesExistingPasswordHashes() {
        createVersion3Schema();

        String originalHash =
                PasswordHasher.hashPassword("SecurePassword123!");

        ContentValues values = new ContentValues();
        values.put("username", "HashedUser");
        values.putNull("password");
        values.put("password_hash", originalHash);

        assertTrue(db.insert("users", null, values) > 0);

        upgrade(3, 4);

        try (Cursor cursor = db.query(
                "users",
                new String[]{"password", "password_hash"},
                "username=?",
                new String[]{"HashedUser"},
                null, null, null)) {

            assertTrue(cursor.moveToFirst());
            assertTrue(cursor.isNull(0));
            assertEquals(originalHash, cursor.getString(1));
        }

        assertTrue(helper.validateLogin(
                "HashedUser", "SecurePassword123!"
        ));
    }

    @Test
    public void version3To4CreatesUserOwnedEvents() {
        createVersion3Schema();
        insertLegacyUser("UserA", "Password123!");
        insertLegacyEvent("Old Shared Event");

        upgrade(3, 4);

        assertTrue(columnExists("events", "user_id"));

        try (Cursor cursor = db.query(
                "events", null, null, null, null, null, null)) {

            assertEquals(0, cursor.getCount());
        }

        long userId = helper.getUserId("UserA");
        assertTrue(userId > 0);

        long eventId = helper.insertEvent(
                userId,
                "New Private Event",
                "2026-12-02",
                "11:00",
                "Owned event",
                false,
                0
        );

        assertTrue(eventId > 0);

        try (Cursor cursor = helper.getEvent((int) eventId, userId)) {
            assertEquals(1, cursor.getCount());
        }
    }

    @Test
    public void version2To4PreservesUsersAndUpgradesSchema() {
        createVersion2Schema();

        insertLegacyUser("UserA", "PasswordA123!");
        insertLegacyUser("UserB", "PasswordB123!");
        insertLegacyEvent("Shared Event");

        upgrade(2, 4);

        assertTrue(columnExists("users", "password_hash"));
        assertTrue(columnExists("events", "user_id"));

        assertTrue(helper.getUserId("UserA") > 0);
        assertTrue(helper.getUserId("UserB") > 0);

        try (Cursor cursor = db.query(
                "users", null, null, null, null, null, null)) {

            assertEquals(2, cursor.getCount());
        }

        try (Cursor cursor = db.query(
                "events", null, null, null, null, null, null)) {

            assertEquals(0, cursor.getCount());
        }
    }

    @Test
    public void legacyLoginUpgradesPlaintextPassword() {
        createVersion2Schema();
        insertLegacyUser("LegacyUser", "OldPassword123!");

        upgrade(2, 4);

        assertTrue(helper.validateLogin(
                "LegacyUser", "OldPassword123!"
        ));

        try (Cursor cursor = db.query(
                "users",
                new String[]{"password", "password_hash"},
                "username=?",
                new String[]{"LegacyUser"},
                null, null, null)) {

            assertTrue(cursor.moveToFirst());
            assertTrue(cursor.isNull(0));

            String storedHash = cursor.getString(1);

            assertNotNull(storedHash);
            assertTrue(storedHash.startsWith("pbkdf2_sha1$"));
            assertTrue(PasswordHasher.verifyPassword(
                    "OldPassword123!", storedHash
            ));
        }

        assertTrue(helper.validateLogin(
                "LegacyUser", "OldPassword123!"
        ));

        assertFalse(helper.validateLogin(
                "LegacyUser", "WrongPassword"
        ));
    }

    @Test
    public void migratedDatabaseEnforcesForeignKeys() {
        createVersion3Schema();
        insertLegacyUser("UserA", "Password123!");

        upgrade(3, 4);

        try (Cursor cursor = db.rawQuery("PRAGMA foreign_keys", null)) {
            assertTrue(cursor.moveToFirst());
            assertEquals(1, cursor.getInt(0));
        }

        long invalidEventId = helper.insertEvent(
                999999L,
                "Invalid Owner Event",
                "2026-12-03",
                "12:00",
                "Should not be inserted",
                false,
                0
        );

        assertEquals(-1L, invalidEventId);

        long validUserId = helper.getUserId("UserA");

        long validEventId = helper.insertEvent(
                validUserId,
                "Valid Owner Event",
                "2026-12-03",
                "12:00",
                "Valid event",
                false,
                0
        );

        assertTrue(validEventId > 0);
    }
}
