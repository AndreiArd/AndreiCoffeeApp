package com.andrei.coffee.andreicoffeeapp.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * utility class for security operations
 * all methods are static and can be called globally without instantiating the class
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * hashes a plain text password using the sha-256 algorithm
     *
     * @param password the plain text password
     * @return the hashed password as a 64-character hex string
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("hashing algorithm not found", e);
        }
    }
}