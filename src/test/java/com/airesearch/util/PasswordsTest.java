package com.airesearch.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {
    @Test void hashVerifiesTheOriginalPassword() {
        String hash=Passwords.hash("StrongerPass2026!");
        assertNotEquals("StrongerPass2026!",hash);
        assertTrue(Passwords.verify("StrongerPass2026!",hash));
        assertFalse(Passwords.verify("wrong-password",hash));
    }

    @Test void malformedHashIsRejected() {
        assertFalse(Passwords.verify("anything","not-a-bcrypt-hash"));
    }
}
