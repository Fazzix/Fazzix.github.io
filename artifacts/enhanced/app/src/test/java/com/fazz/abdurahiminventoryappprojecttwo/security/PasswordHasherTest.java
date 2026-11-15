package com.fazz.abdurahiminventoryappprojecttwo.security;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.security.SecureRandom;

public class PasswordHasherTest {

    private static final int TEST_ITERATIONS = 1_000;

    private final PasswordHasher hasher = new PasswordHasher(TEST_ITERATIONS, new SecureRandom());

    @Test
    public void hash_neverContainsThePassword() {
        String stored = hasher.hash("inventory123");
        assertFalse(stored.contains("inventory123"));
        assertTrue(stored.startsWith("pbkdf2_sha256$1000$"));
    }

    @Test
    public void hash_usesARandomSalt() {
        assertNotEquals(hasher.hash("inventory123"), hasher.hash("inventory123"));
    }

    @Test
    public void verify_acceptsCorrectAndRejectsWrongPassword() {
        String stored = hasher.hash("inventory123");
        assertTrue(hasher.verify("inventory123", stored));
        assertFalse(hasher.verify("inventory124", stored));
        assertFalse(hasher.verify("Inventory123", stored));
    }

    @Test
    public void verify_rejectsMalformedAndNullValues() {
        assertFalse(hasher.verify("x", "pbkdf2_sha256$abc$$"));
        assertFalse(hasher.verify("x", "pbkdf2_sha256$1000$!!!$!!!"));
        assertFalse(hasher.verify(null, hasher.hash("x")));
        assertFalse(hasher.verify("x", null));
    }

    @Test
    public void legacyPlainText_verifiesAndNeedsRehash() {
        assertTrue(hasher.verify("oldpass", "oldpass"));
        assertFalse(hasher.verify("wrong", "oldpass"));
        assertTrue(hasher.needsRehash("oldpass"));
    }

    @Test
    public void needsRehash_whenIterationCountIsRaised() {
        String stored = hasher.hash("inventory123");
        assertFalse(hasher.needsRehash(stored));

        PasswordHasher stronger = new PasswordHasher(TEST_ITERATIONS * 2, new SecureRandom());
        assertTrue(stronger.needsRehash(stored));
        assertTrue(stronger.verify("inventory123", stored));
    }
}
