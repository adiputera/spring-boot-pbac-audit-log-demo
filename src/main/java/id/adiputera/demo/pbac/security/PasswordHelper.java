package id.adiputera.demo.pbac.security;

import id.adiputera.demo.pbac.model.PasswordType;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Utility helper for encoding and verifying passwords based on PasswordType enum (PLAIN or PBKDF2).
 *
 * @author Yusuf F. Adiputera
 */
@Component
public class PasswordHelper {

    private static final byte[] FIXED_SALT = "PbacDemoSalt2026".getBytes();
    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;

    /**
     * Encodes a raw password string using the given PasswordType.
     *
     * @param rawPassword The plain text password.
     * @param passwordType The storage format type (PLAIN or PBKDF2).
     * @return The encoded password string.
     */
    public String encode(String rawPassword, PasswordType passwordType) {
        if (rawPassword == null) {
            return null;
        }
        if (passwordType == null || passwordType == PasswordType.PLAIN) {
            return rawPassword;
        }
        return hashPbkdf2(rawPassword);
    }

    /**
     * Verifies if a raw password matches the stored password according to the specified PasswordType.
     *
     * @param rawPassword The raw input password.
     * @param storedPassword The stored database password.
     * @param passwordType The type of storage format.
     * @return True if passwords match, false otherwise.
     */
    public boolean matches(String rawPassword, String storedPassword, PasswordType passwordType) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (passwordType == null || passwordType == PasswordType.PLAIN) {
            return rawPassword.equals(storedPassword);
        }
        String hashedRaw = hashPbkdf2(rawPassword);
        return hashedRaw.equals(storedPassword);
    }

    /**
     * Computes PBKDF2WithHmacSHA256 hash for a password.
     *
     * @param password The raw password.
     * @return Base64 encoded hash string.
     */
    private String hashPbkdf2(String password) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), FIXED_SALT, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error calculating PBKDF2 hash", e);
        }
    }
}
