
package com.example.purtha_r_cs360_eventtrackingapp.repository;

import android.content.Context;

import com.example.purtha_r_cs360_eventtrackingapp.DatabaseHelper;

/**
 * Repository responsible for user database operations.
 * Separates database access from the authentication
 * service and Android activities.
 */
public class UserRepository {

    private final DatabaseHelper databaseHelper;

    public UserRepository(Context context) {
        databaseHelper = new DatabaseHelper(
                context.getApplicationContext()
        );
    }

    public boolean registerUser(String username, String password) {
        return databaseHelper.registerUser(username, password);
    }

    public boolean validateLogin(String username, String password) {
        return databaseHelper.validateLogin(username, password);
    }

    public long getUserId(String username) {
        return databaseHelper.getUserId(username);
    }

    public void close() {
        databaseHelper.close();
    }
}