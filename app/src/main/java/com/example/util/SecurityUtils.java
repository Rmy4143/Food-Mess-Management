package com.example.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class SecurityUtils {

    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            return Base64.getEncoder().encodeToString(salt);
        } else {
            return android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP);
        }
    }

    public static String hashMpin(String mpin, String salt) {
        if (mpin == null || salt == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] hash = digest.digest(mpin.getBytes(StandardCharsets.UTF_8));
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                return Base64.getEncoder().encodeToString(hash);
            } else {
                return android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP);
            }
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return "";
        }
    }

    public static boolean verifyMpin(String enteredMpin, String storedHash, String storedSalt) {
        if (enteredMpin == null || storedHash == null || storedSalt == null) return false;
        String calculated = hashMpin(enteredMpin.trim(), storedSalt);
        return storedHash.equals(calculated);
    }
}
