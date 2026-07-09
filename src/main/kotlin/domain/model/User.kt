package id.minion.domain.model

/**
 * Represents a user in the system.
 *
 * This data class holds core user information, including authentication details
 * and role assignment.
 *
 * @property id The unique identifier of the user.
 * @property name The full name of the user.
 * @property email The unique email address of the user.
 * @property passwordHash The hashed version of the user's password.
 * @property referralCode An optional code used for user referrals.
 * @property referredById The ID of the user who referred this user.
 * @property role The role assigned to the user (e.g., ADMIN, USER).
 * @property isActive Indicates whether the user account is currently active.
 * @property createdAt The timestamp when the user record was created.
 * @property updatedAt The timestamp when the user record was last updated.
 */
data class User(
    val id: Int = 0,
    val name: String,
    val email: String,
    val passwordHash: String,
    val referralCode: String?,
    val referredById: Int? = null,
    val role: UserRole = UserRole.USER,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long? = null
)