package com.example.purtha_r_cs360_eventtrackingapp;

import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.purtha_r_cs360_eventtrackingapp.security.PasswordHasher;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented tests for the password hashing utility.
 * Verifies password security functionality introduced during the CS 499 enhancement.
 */
@RunWith(AndroidJUnit4.class)
public class PasswordHasherTest {

    @Test
    public void correctPasswordShouldVerify() {
        String password = "SecurePassword123!";

        String storedHash = PasswordHasher.hashPassword(password);

        assertTrue(
                PasswordHasher.verifyPassword(password, storedHash)
        );
    }

    @Test
    public void incorrectPasswordShouldFail() {
        String storedHash =
                PasswordHasher.hashPassword("SecurePassword123!");

        assertFalse(
                PasswordHasher.verifyPassword(
                        "IncorrectPassword123!",
                        storedHash
                )
        );
    }

    @Test
    public void identicalPasswordsShouldProduceDifferentHashes() {
        String password = "SamePassword123!";

        String firstHash = PasswordHasher.hashPassword(password);
        String secondHash = PasswordHasher.hashPassword(password);

        assertNotEquals(firstHash, secondHash);

        assertTrue(
                PasswordHasher.verifyPassword(password, firstHash)
        );

        assertTrue(
                PasswordHasher.verifyPassword(password, secondHash)
        );
    }

    @Test
    public void malformedHashShouldFail() {
        assertFalse(
                PasswordHasher.verifyPassword(
                        "SecurePassword123!",
                        "invalid_hash_format"
                )
        );
    }

    @Test
    public void nullPasswordShouldFailVerification() {
        String storedHash =
                PasswordHasher.hashPassword("SecurePassword123!");

        assertFalse(
                PasswordHasher.verifyPassword(null, storedHash)
        );
    }

    @Test
    public void nullStoredHashShouldFailVerification() {
        assertFalse(
                PasswordHasher.verifyPassword(
                        "SecurePassword123!",
                        null
                )
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyPasswordShouldNotBeHashed() {
        PasswordHasher.hashPassword("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullPasswordShouldNotBeHashed() {
        PasswordHasher.hashPassword(null);
    }
}
