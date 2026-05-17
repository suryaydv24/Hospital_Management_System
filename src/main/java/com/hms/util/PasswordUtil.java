package com.hms.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Provides password hashing and verification helpers. */
public final class PasswordUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String plainPassword) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return "{sha256}" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(sha256(plainPassword, salt));
    }

    public static boolean verify(String plainPassword, String passwordHash) {
        if (plainPassword == null || passwordHash == null) {
            return false;
        }
        if (passwordHash.startsWith("{plain}")) {
            return plainPassword.equals(passwordHash.substring("{plain}".length()));
        }
        if (!passwordHash.startsWith("{sha256}")) {
            return false;
        }
        String[] parts = passwordHash.substring("{sha256}".length()).split(":");
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = sha256(plainPassword, salt);
        return constantTimeEquals(expected, actual);
    }

    private static byte[] sha256(String password, byte[] salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash password.", e);
        }
    }

    private static boolean constantTimeEquals(byte[] left, byte[] right) {
        int diff = left.length ^ right.length;
        for (int i = 0; i < left.length && i < right.length; i++) {
            diff |= left[i] ^ right[i];
        }
        return diff == 0;
    }
}
