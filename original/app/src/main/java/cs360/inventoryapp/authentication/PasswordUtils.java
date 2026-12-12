package cs360.inventoryapp.authentication;

import at.favre.lib.crypto.bcrypt.BCrypt;

// Handles password hashing and authentication for users logging in
public class PasswordUtils {

    // Method to handle hashing passwords using BCrypt
    public static String hashPassword(String password) {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray());
    }

    // Method to handle password verifications
    public static boolean verifyPassword(String password, String storedHash) {
        // Check if entered password and stored password hash match, then return the boolean result
        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), storedHash);
        return result.verified;
    }
}
