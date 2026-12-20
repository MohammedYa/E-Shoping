
package user.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class responsible for hashing passwords and verifying
 * plain-text passwords against their stored BCrypt hashes.
 */
public class PasswordUtil {

    /**
     * Hashes a plain-text password using the BCrypt algorithm.
     * A random salt is generated automatically for each password.
     *
     * @param password the plain-text password to hash
     * @return the generated BCrypt password hash
     * @throws IllegalArgumentException if the password is null or blank
     */
    public String hashPassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                "Password cannot be null or blank"
            );
        }

        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * Verifies whether a plain-text password matches a stored BCrypt hash.
     *
     * @param password the plain-text password entered by the user
     * @param hashedPassword the previously stored BCrypt password hash
     * @return true if the password matches the hash; otherwise false
     */
    public boolean verifyPassword(String password, String hashedPassword) {

        if (password == null || password.isBlank()
                || hashedPassword == null || hashedPassword.isBlank()) {
            return false;
        }

        return BCrypt.checkpw(password, hashedPassword);
    }
}
