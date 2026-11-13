package com.example.purtha_r_cs360_eventtrackingapp.service;

/**
 * Validates event data before database operations.
 * This class has no Android framework or SQLite dependencies, allowing it to be tested using local JUnit tests.
 */
public final class EventValidator {

    private EventValidator() {
        // Utility class: prevent instantiation.
    }

    public static void validateEvent(
            String title,
            String date,
            String time,
            int offset) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Event title is required"
            );
        }

        if (date == null || date.isEmpty()) {
            throw new IllegalArgumentException(
                    "Event date is required"
            );
        }

        if (time == null || time.isEmpty()) {
            throw new IllegalArgumentException(
                    "Event time is required"
            );
        }

        if (offset < 0) {
            throw new IllegalArgumentException(
                    "Reminder offset cannot be negative"
            );
        }
    }
}
