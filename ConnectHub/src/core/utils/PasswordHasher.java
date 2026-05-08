package core.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/*
----------------
Class Description:
Represents a utility class for secure password hashing and verification.

Main Responsibility:
Its main responsibility is to convert plain passwords into PBKDF2 hashes and check passwords during login.

Important Data Members:
Important data members include the hashing algorithm name, iteration count, salt size, separator, and secure random generator.

Project Role:
It fits into the overall project by providing secure password storage for user accounts.
----------------
*/
public final class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final String SEPARATOR = ":";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /*
    ----------------
    Description:
    Creates a new PasswordHasher object and initializes the data it needs to work.

    Pre-condition:
    None.

    Post-condition:
    A new PasswordHasher instance is created with its internal fields initialized.
    ----------------
    */
    private PasswordHasher() {
        // Utility class.
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by hash password.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public static String hashPassword(String password) {
        if (password == null) {
            throw new IllegalArgumentException("password cannot be null");
        }
        char[] passwordChars = password.toCharArray();
        try {
            return hashPassword(passwordChars);
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by hash password.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public static String hashPassword(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("password cannot be empty");
        }

        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, ITERATIONS, KEY_LENGTH_BITS);

        return ALGORITHM
                + SEPARATOR + ITERATIONS
                + SEPARATOR + Base64.getEncoder().encodeToString(salt)
                + SEPARATOR + Base64.getEncoder().encodeToString(hash);
    }

    /*
    ----------------
    Description:
    Performs the verify password operation for this password hasher.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static boolean verifyPassword(String password, String storedHash) {
        if (password == null) {
            return false;
        }
        char[] passwordChars = password.toCharArray();
        try {
            return verifyPassword(passwordChars, storedHash);
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    /*
    ----------------
    Description:
    Performs the verify password operation for this password hasher.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    public static boolean verifyPassword(char[] password, String storedHash) {
        if (password == null || password.length == 0 || !isHashString(storedHash)) {
            return false;
        }

        String[] parts = storedHash.split(SEPARATOR, -1);
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
            byte[] actualHash = pbkdf2(password, salt, iterations, expectedHash.length * 8);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /*
    ----------------
    Description:
    Checks whether this operation satisfies the condition described by is hash string.

    Pre-condition:
    None.

    Post-condition:
    Returns true when the condition is satisfied; otherwise returns false.
    ----------------
    */
    public static boolean isHashString(String storedHash) {
        if (storedHash == null || storedHash.trim().isEmpty()) {
            return false;
        }

        String[] parts = storedHash.split(SEPARATOR, -1);
        if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            Base64.getDecoder().decode(parts[2]);
            Base64.getDecoder().decode(parts[3]);
            return iterations > 0;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /*
    ----------------
    Description:
    Performs the pbkdf2 operation for this password hasher.

    Pre-condition:
    The provided arguments should be suitable for this operation.

    Post-condition:
    Returns the result produced by the operation. The object state is updated only if the method logic requires it.
    ----------------
    */
    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLengthBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLengthBits);
            try {
                SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
                return factory.generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing is not available on this Java runtime.", ex);
        }
    }
}
