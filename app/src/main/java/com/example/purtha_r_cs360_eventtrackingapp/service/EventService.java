
package com.example.purtha_r_cs360_eventtrackingapp.service;

import android.content.Context;
import android.database.Cursor;

import com.example.purtha_r_cs360_eventtrackingapp.repository.EventRepository;
import com.example.purtha_r_cs360_eventtrackingapp.session.SessionManager;

/**
 * Service layer for event management.
 * Validates event data and restricts database operations
 * to the currently authenticated user.
 */
public class EventService {

    private final EventRepository eventRepository;

    public EventService(Context context) {
        eventRepository = new EventRepository(context);
    }

    public Cursor getEvent(int eventId) {
        if (eventId < 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        return eventRepository.getEvent(
                eventId,
                SessionManager.requireUserId()
        );
    }

    public Cursor getAllEventsChronological() {
        return eventRepository.getAllEventsChronological(
                SessionManager.requireUserId()
        );
    }

    public long createEvent(
            String title,
            String date,
            String time,
            String notes,
            boolean smsEnabled,
            int offset) {

        validateEvent(title, date, time, offset);

        return eventRepository.insertEvent(
                SessionManager.requireUserId(),
                title.trim(),
                date,
                time,
                notes,
                smsEnabled,
                offset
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

        if (eventId < 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        validateEvent(title, date, time, offset);

        return eventRepository.updateEvent(
                eventId,
                SessionManager.requireUserId(),
                title.trim(),
                date,
                time,
                notes,
                smsEnabled,
                offset
        );
    }

    public boolean deleteEvent(int eventId) {
        if (eventId < 0) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        return eventRepository.deleteEvent(
                eventId,
                SessionManager.requireUserId()
        );
    }

    private void validateEvent(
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

    public void close() {
        eventRepository.close();
    }
}
