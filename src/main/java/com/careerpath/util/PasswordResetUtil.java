package com.careerpath.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class PasswordResetUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordResetUtil() {}

    /**
     * Generates a random 6-digit numeric verification code (e.g., "482019").
     */
    public static String newCode() {
        int code = RANDOM.nextInt(1_000_000);
        return String.format("%06d", code);
    }

    /**
     * Computes the SHA-256 hash of the code for DB storage.
     */
    public static String hash(String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    /**
     * Validates that input is a 6-digit numeric string.
     */
    public static boolean validCode(String code) {
        return code != null && code.matches("^[0-9]{6}$");
    }
}