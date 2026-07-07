package id.minion.domain.model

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