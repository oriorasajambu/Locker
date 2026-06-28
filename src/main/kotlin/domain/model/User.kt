package id.minion.domain.model

data class User(
    val id: Int = 0,
    val name: String,
    val email: String,
    val role: UserRole = UserRole.USER,
    val createdAt: Long = System.currentTimeMillis()
)