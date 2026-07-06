package id.minion.security

import org.mindrot.jbcrypt.BCrypt

/** Hashes and verifies passwords using bcrypt. */
class PasswordHasher {
    fun hash(rawPassword: String): String =
        BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_COST))

    fun verify(rawPassword: String, hashed: String): Boolean =
        BCrypt.checkpw(rawPassword, hashed)

    companion object {
        private const val BCRYPT_COST = 12
    }
}