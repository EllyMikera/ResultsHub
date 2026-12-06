package services;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Small password helper (bcrypt).
 * NOTE: AuthenticationService was not found in the project at implementation time.
 * If the team adds AuthenticationService, align this helper with its hashing method.
 * Passwords are hashed with BCrypt; plain-text passwords must never be stored.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    public static boolean checkPassword(String plainPassword, String passwordHash) {
        if (plainPassword == null || passwordHash == null || passwordHash.isEmpty()) {
            return false;
        }
        return BCrypt.checkpw(plainPassword, passwordHash);
    }
}
