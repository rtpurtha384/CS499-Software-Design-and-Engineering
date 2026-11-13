package com.example.purtha_r_cs360_eventtrackingapp.session;

/**
 * Holds the authenticated user ID for the active application process.
 * Sessions are intentionally not persisted.
 */
public final class SessionManager {

    private static long currentUserId = -1;

    private SessionManager() {
    }

    public static void login(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID"
            );
        }

        currentUserId = userId;
    }

    public static long requireUserId() {
        if (currentUserId <= 0) {
            throw new IllegalStateException(
                    "No authenticated user"
            );
        }

        return currentUserId;
    }

    public static boolean isLoggedIn() {
        return currentUserId > 0;
    }

    public static void logout() {
        currentUserId = -1;
    }
}
