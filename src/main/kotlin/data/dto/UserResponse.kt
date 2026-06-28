package id.minion.data.dto

import id.minion.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class UserResponse(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val createdAt: Long
)

fun User.toResponse() = UserResponse(
    id = id,
    name = name,
    email = email,
    role = role.name,
    createdAt = createdAt
)