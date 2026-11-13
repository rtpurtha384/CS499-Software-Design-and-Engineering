
package com.example.purtha_r_cs360_eventtrackingapp.service;

import android.content.Context;

import com.example.purtha_r_cs360_eventtrackingapp.repository.UserRepository;

/**
 * Service responsible for authentication business logic.
 * Performs input validation before calling the repository.
 */
public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(Context context) {
        userRepository = new UserRepository(context);
    }

    public boolean registerUser(String username, String password) {
        if (!areCredentialsValid(username, password)) {
            return false;
        }

        return userRepository.registerUser(
                username.trim(), password
        );
    }

    public boolean login(String username, String password) {
        if (!areCredentialsValid(username, password)) {
            return false;
        }

        return userRepository.validateLogin(
                username.trim(), password
        );
    }

    public long loginAndGetUserId(
            String username,
            String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return -1;
        }

        if (!userRepository.validateLogin(username.trim(), password)) {
            return -1;
        }

        return userRepository.getUserId(username.trim());
    }

    private boolean areCredentialsValid(
            String username, String password) {

        return username != null
                && password != null
                && !username.trim().isEmpty()
                && !password.isEmpty();
    }

    public void close() {
        userRepository.close();
    }
}
