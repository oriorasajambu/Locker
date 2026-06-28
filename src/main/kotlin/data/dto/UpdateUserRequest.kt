package id.minion.data.dto

import id.minion.domain.model.User
import id.minion.domain.model.UserRole
import id.minion.exception.AppException
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserRequest(
    val name: String,
    val email: String,
    val role: String = "USER"
) : Validatable {

    override fun Validator.rules() {
        rule("name", name.isNotBlank()) { "cannot be blank" }
        rule("name", name.length <= 50) { "cannot exceed 50 characters" }
        rule("email", email.isNotEmpty()) { "cannot be blank" }
        rule("email", email.length <= 255) { "cannot exceed 255 characters" }
        rule("role", role.isNotBlank()) { "cannot be blank" }
        rule("role", role in UserRole.entries.map { it.name }) { "must be admin or user" }
    }

    fun toDomain(id: Int) = User(
        id = id,
        name = name.trim(),
        email = email.trim().lowercase(),
        role = runCatching { UserRole.valueOf(role.uppercase()) }
            .getOrElse { throw AppException.BadRequest("Invalid role: $role") }
    )
}