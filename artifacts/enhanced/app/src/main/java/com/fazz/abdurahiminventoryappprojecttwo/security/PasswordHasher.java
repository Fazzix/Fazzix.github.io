package com.fazz.abdurahiminventoryappprojecttwo.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Salted PBKDF2-HMAC-SHA256 password hashing.
 *
 * <p>Stored format: {@code pbkdf2_sha256$<iterations>$<base64 salt>$<base64 hash>}. Keeping the
 * iteration count in the stored value lets the count be raised later without breaking existing
 * accounts; {@link #needsRehash(String)} reports when a stored hash should be upgraded.</p>
 */
public final class PasswordHasher {

    /** OWASP's current minimum for PBKDF2-HMAC-SHA256. Hashing runs on a background thread. */
    public static final int DEFAULT_ITERATIONS = 600_000;

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2_sha256";
    private static final String SEPARATOR = "$";
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private final int iterations;
    private final SecureRandom random;

    public PasswordHasher() {
        this(DEFAULT_ITERATIONS, new SecureRandom());
    }

    /** Tests use a lower iteration count to stay fast; production always uses the default. */
    public PasswordHasher(int iterations, SecureRandom random) {
        if (iterations < 1) {
            throw new IllegalArgumentException("iterations must be positive");
        }
        this.iterations = iterations;
        this.random = random;
    }

    /** Returns a new salted hash string for the password. */
    public String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        byte[] derived = derive(password, salt, iterations);
        Base64.Encoder encoder = Base64.getEncoder().withoutPadding();
        return PREFIX + SEPARATOR + iterations + SEPARATOR
                + encoder.encodeToString(salt) + SEPARATOR + encoder.encodeToString(derived);
    }

    /**
     * Checks a password against a stored value in constant time. Stored values from before
     * hashing was introduced are plain text and are compared directly so those users can still
     * log in once; callers should then replace them using {@link #needsRehash(String)}.
     */
    public boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        if (isLegacyPlainText(stored)) {
            return MessageDigest.isEqual(
                    password.getBytes(StandardCharsets.UTF_8),
                    stored.getBytes(StandardCharsets.UTF_8)
            );
        }
        ParsedHash parsed = ParsedHash.parse(stored);
        if (parsed == null) {
            return false;
        }
        byte[] candidate = derive(password, parsed.salt, parsed.iterations);
        return MessageDigest.isEqual(candidate, parsed.hash);
    }

    /** True if the stored value is plain text or was hashed with fewer iterations than now. */
    public boolean needsRehash(String stored) {
        if (stored == null || isLegacyPlainText(stored)) {
            return true;
        }
        ParsedHash parsed = ParsedHash.parse(stored);
        return parsed == null || parsed.iterations < iterations;
    }

    private static boolean isLegacyPlainText(String stored) {
        return !stored.startsWith(PREFIX + SEPARATOR);
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("PBKDF2 is unavailable on this device", exception);
        } finally {
            spec.clearPassword();
            Arrays.fill(chars, '\0');
        }
    }

    private static final class ParsedHash {
        final int iterations;
        final byte[] salt;
        final byte[] hash;

        private ParsedHash(int iterations, byte[] salt, byte[] hash) {
            this.iterations = iterations;
            this.salt = salt;
            this.hash = hash;
        }

        static ParsedHash parse(String stored) {
            String[] parts = stored.split("\\$");
            if (parts.length != 4 || !PREFIX.equals(parts[0])) {
                return null;
            }
            try {
                int iterations = Integer.parseInt(parts[1]);
                if (iterations < 1) {
                    return null;
                }
                Base64.Decoder decoder = Base64.getDecoder();
                return new ParsedHash(iterations, decoder.decode(parts[2]), decoder.decode(parts[3]));
            } catch (IllegalArgumentException exception) {
                return null;
            }
        }
    }
}
