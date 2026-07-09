package id.minion.security

import org.mindrot.jbcrypt.BCrypt

/**
 * Utility class for securely hashing and verifying passwords using bcrypt.
 *
 * Bcrypt is a strong, slow hashing algorithm designed to resist brute-force attacks.
 * This class provides methods to hash raw passwords and verify them against stored hashes.
 */
class PasswordHasher {
    /**
     * Hashes a raw password using a secure salt and a defined cost factor.
     *
     * @param rawPassword The plain-text password to be hashed.
     * @return The resulting bcrypt hash string.
     */
    fun hash(rawPassword: String): String =
        BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_COST))

    /**
     * Verifies a raw password against a stored bcrypt hash.
     *
     * @param rawPassword The plain-text password provided by the user.
     * @param hashed The stored bcrypt hash string.
     * @return True if the password matches the hash, false otherwise.
     */
    fun verify(rawPassword: String, hashed: String): Boolean =
        BCrypt.checkpw(rawPassword, hashed)

    companion object {
        /**
         * The cost factor used for bcrypt hashing. Higher values mean more computation
         * and thus greater security, but slower hashing. 12 is a common secure default.
         */
        private const val BCRYPT_COST = 12
    }
}