package com.fridgeguard.app.utils;

import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtils {

    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;

    private PasswordUtils() {
    }

    // Bam mat khau khi dang ky hoac doi mat khau
    public static String hashPassword(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Mat khau khong duoc de trong"
            );
        }

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generateHash(password, salt, ITERATIONS);

        return ITERATIONS + ":" +
                Base64.encodeToString(salt, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    // Kiem tra mat khau khi dang nhap
    public static boolean verifyPassword(
            String password, String storedPassword) {

        if (password == null || storedPassword == null) {
            return false;
        }

        try {
            String[] parts = storedPassword.split(":");

            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);

            if (iterations < 1 || iterations > 2000000) {
                return false;
            }

            byte[] salt = Base64.decode(
                    parts[1], Base64.NO_WRAP
            );

            byte[] expectedHash = Base64.decode(
                    parts[2], Base64.NO_WRAP
            );

            if (salt.length != SALT_LENGTH ||
                    expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = generateHash(
                    password, salt, iterations
            );

            return MessageDigest.isEqual(
                    expectedHash, actualHash
            );

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] generateHash(
            String password, byte[] salt, int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Khong the bam mat khau", e
            );

        } finally {
            spec.clearPassword();
        }
    }
}
