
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

        return eventRepository.getEvent(eventId, SessionManager.requireUserId());
    }

    public Cursor getAllEventsChronological() {
        return eventRepository.getAllEventsChronological(
                SessionManager.requireUserId()
        );
    }

    public long createEvent(String title, String date, String time, String notes, boolean smsEnabled, int offset) {
        EventValidator.validateEvent(title, date, time, offset);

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

        EventValidator.validateEvent(title, date, time, offset);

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

    public void close() {
        eventRepository.close();
    }
}
