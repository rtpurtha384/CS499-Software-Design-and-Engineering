package com.example.purtha_r_cs360_eventtrackingapp;

import static org.junit.Assert.*;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DatabaseIntegrationTest {

    private TestDatabaseHelper db;
    private long userA;
    private long userB;

    /**
     * Uses an in-memory database instead of the application's persistent event_tracker.db database.
     */
    private static class TestDatabaseHelper extends DatabaseHelper {

        private final SQLiteDatabase testDatabase;

        TestDatabaseHelper(Context context) {
            super(context);

            testDatabase = SQLiteDatabase.create(null);
            onConfigure(testDatabase);
            onCreate(testDatabase);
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

        db = new TestDatabaseHelper(context);

        assertTrue(db.registerUser("UserA", "PasswordA123!"));
        assertTrue(db.registerUser("UserB", "PasswordB123!"));

        userA = db.getUserId("UserA");
        userB = db.getUserId("UserB");

        assertTrue(userA > 0);
        assertTrue(userB > 0);
        assertNotEquals(userA, userB);
    }

    @After
    public void tearDown() {
        if (db != null) {
            db.close();
        }
    }

    private long createEvent(long userId, String title) {
        return db.insertEvent(
                userId,
                title,
                "2026-12-01",
                "10:00",
                "Integration test event",
                false,
                0
        );
    }

    @Test
    public void registerUserStoresNewAccount() {
        assertTrue(db.registerUser("UserC", "PasswordC123!"));

        long userC = db.getUserId("UserC");

        assertTrue(userC > 0);
        assertTrue(db.validateLogin("UserC", "PasswordC123!"));
    }

    @Test
    public void createEventAssociatesCorrectUser() {
        long eventId = createEvent(userA, "User A Event");

        assertTrue(eventId > 0);

        try (Cursor cursor = db.getEvent((int) eventId, userA)) {
            assertTrue(cursor.moveToFirst());

            long ownerId = cursor.getLong(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_EVENT_USER_ID
                    )
            );

            assertEquals(userA, ownerId);
        }
    }

    @Test
    public void retrieveEventsReturnsOnlyOwnEvents() {
        createEvent(userA, "Event A");
        createEvent(userB, "Event B");

        try (Cursor cursor = db.getAllEventsChronological(userA)) {
            assertEquals(1, cursor.getCount());
            assertTrue(cursor.moveToFirst());

            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_TITLE
                    )
            );

            assertEquals("Event A", title);
        }
    }

    @Test
    public void updateOwnEventSucceeds() {
        long eventId = createEvent(userA, "Original Event");

        boolean updated = db.updateEvent(
                (int) eventId,
                userA,
                "Updated Event",
                "2026-12-02",
                "11:00",
                "Updated notes",
                false,
                0
        );

        assertTrue(updated);

        try (Cursor cursor = db.getEvent((int) eventId, userA)) {
            assertTrue(cursor.moveToFirst());

            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_TITLE
                    )
            );

            assertEquals("Updated Event", title);
        }
    }

    @Test
    public void updateAnotherUsersEventIsRejected() {
        long eventId = createEvent(userA, "Private Event");

        boolean updated = db.updateEvent(
                (int) eventId,
                userB,
                "Unauthorized Update",
                "2026-12-02",
                "11:00",
                "Should not change",
                false,
                0
        );

        assertFalse(updated);

        try (Cursor cursor = db.getEvent((int) eventId, userA)) {
            assertTrue(cursor.moveToFirst());

            String title = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_TITLE
                    )
            );

            assertEquals("Private Event", title);
        }
    }

    @Test
    public void deleteOwnEventSucceeds() {
        long eventId = createEvent(userA, "Delete Me");

        assertTrue(db.deleteEvent((int) eventId, userA));

        try (Cursor cursor = db.getEvent((int) eventId, userA)) {
            assertEquals(0, cursor.getCount());
        }
    }

    @Test
    public void deleteAnotherUsersEventIsRejected() {
        long eventId = createEvent(userA, "Protected Event");

        assertFalse(db.deleteEvent((int) eventId, userB));

        try (Cursor cursor = db.getEvent((int) eventId, userA)) {
            assertEquals(1, cursor.getCount());
        }
    }

    @Test
    public void userCannotRetrieveAnotherUsersEvent() {
        long eventId = createEvent(userA, "User A Private Event");

        try (Cursor cursor = db.getEvent((int) eventId, userB)) {
            assertEquals(0, cursor.getCount());
        }

        try (Cursor cursor = db.getEvent((int) eventId, userA)) {
            assertEquals(1, cursor.getCount());
        }
    }
}
