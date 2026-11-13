package com.example.purtha_r_cs360_eventtrackingapp;

import com.example.purtha_r_cs360_eventtrackingapp.service.EventValidator;

import org.junit.Test;

/**
 * Local JUnit tests for event validation.
 * These tests do not require an Android emulator or access to the application database.
 */
public class EventValidatorTest {

    @Test
    public void validEventShouldPass() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                "2026-11-20",
                "14:30",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyTitleShouldFail() {
        EventValidator.validateEvent(
                "",
                "2026-11-20",
                "14:30",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void whitespaceTitleShouldFail() {
        EventValidator.validateEvent(
                "   ",
                "2026-11-20",
                "14:30",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullTitleShouldFail() {
        EventValidator.validateEvent(
                null,
                "2026-11-20",
                "14:30",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyDateShouldFail() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                "",
                "14:30",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullDateShouldFail() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                null,
                "14:30",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyTimeShouldFail() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                "2026-11-20",
                "",
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullTimeShouldFail() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                "2026-11-20",
                null,
                15
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeReminderOffsetShouldFail() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                "2026-11-20",
                "14:30",
                -1
        );
    }

    @Test
    public void zeroReminderOffsetShouldPass() {
        EventValidator.validateEvent(
                "Doctor Appointment",
                "2026-11-20",
                "14:30",
                0
        );
    }

    @Test
    public void titleWithSurroundingSpacesShouldPass() {
        EventValidator.validateEvent(
                "  Doctor Appointment  ",
                "2026-11-20",
                "14:30",
                15
        );
    }
}
