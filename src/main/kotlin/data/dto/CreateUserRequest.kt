package id.minion.data.dto

import id.minion.domain.model.User
import id.minion.domain.model.UserRole
import id.minion.exception.AppException
import id.minion.utils.validation.Validatable
import id.minion.utils.isValidEmail
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used for creating a new user.
 *
 * This class encapsulates the request body for user creation and includes
 * validation rules and a method to convert the data into the domain model.
 *
 * @property name The full name of the user.
 * @property email The email address of the user.
 * @property role The role of the user (defaults to "USER").
 */
@Serializable
data class CreateUserRequest(
    val name: String,
    val email: String,
    val role: String = "USER"
) : Validatable {

    /**
     * Defines the validation rules for the request fields.
     *
     * Rules include checks for non-blank values, maximum length constraints,
     * and ensuring the role is a valid-predefined role.
     */
    override fun Validator.rules() {
        rule("name", name.isNotBlank()) { "cannot be blank" }
        rule("name", name.length <= 50) { "cannot exceed 50 characters" }
        rule("email", email.isValidEmail()) { "must be a valid email address" }
        rule("email", email.length <= 255) { "cannot exceed 255 characters" }
        rule("role", role.isNotBlank()) { "cannot be blank" }
        rule("role", role in UserRole.entries.map { it.name }) { "must be admin or user" }
    }

    /**
     * Converts the DTO data into the domain model [User].
     *
     * Performs trimming and lowercasing on name and email, and validates the role
     * against known [UserRole] values.
     *
     * @return The fully constructed [User] domain object.
     * @throws AppException If the provided role string is invalid.
     */
    fun toDomain() = User(
        name = name.trim(),
        email = email.trim().lowercase(),
        role = runCatching { UserRole.valueOf(role.uppercase()) }
            .getOrElse { throw AppException.BadRequest("Invalid role: $role") }
    )
}