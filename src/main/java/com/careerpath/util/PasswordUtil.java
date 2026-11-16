package com.careerpath.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    /**
     * Hashes a plain text password using BCrypt.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
    }

    /**
     * Verifies a plain text password against a BCrypt hash or plain text string.
     */
    public static boolean checkPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        storedHash = storedHash.trim();
        if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$")) {
            try {
                return BCrypt.checkpw(plainPassword, storedHash);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return plainPassword.equals(storedHash);
    }

    // Main method to run locally and generate a hash for SQL updates
    public static void main(String[] args) {
        String passwordToHash = "adminA123"; // Change to desired password
        String hashed = hashPassword(passwordToHash);

        System.out.println("=========================================");
        System.out.println("Plaintext Password : " + passwordToHash);
        System.out.println("BCrypt Hash        : " + hashed);
        System.out.println("=========================================");
        System.out.println("SQL Query to Update Admin Password:");
        System.out.println("UPDATE ADMIN SET PASSWORD = '" + hashed + "' WHERE LOWER(EMAIL) = 'admin@example.com';");
        System.out.println("=========================================");
    }
}