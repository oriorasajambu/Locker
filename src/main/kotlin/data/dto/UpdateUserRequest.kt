package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.UserColumn
import id.minion.domain.model.User
import id.minion.domain.model.UserRole
import id.minion.exception.AppException
import id.minion.utils.isValidEmail
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used for updating an existing user.
 *
 * This class encapsulates the request body for user updates and includes
 * validation rules to ensure data integrity before conversion to the domain model.
 *
 * @property name The full name of the user.
 * @property email The email address of the user.
 * @property role The role of the user (defaults to "USER").
 */
@Serializable
data class UpdateUserRequest(
    val name: String,
    val email: String,
    val role: String = UserRole.USER.name
) : Validatable {

    /**
     * Defines the validation rules for the request fields.
     *
     * Rules include checks for non-blank values, maximum length constraints,
     * and ensuring the role is a valid-predefined role.
     */
    override fun Validator.rules() {
        rule(UserColumn.NAME, name.isNotBlank()) {
            AppConstants.Message.BLANK_MESSAGE
        }
        rule(UserColumn.NAME, name.length <= UserColumn.MAX_NAME_LENGTH) {
            AppConstants.Message.EXCEED_CHAR_MESSAGE.format(UserColumn.MAX_NAME_LENGTH)
        }
        rule(UserColumn.EMAIL, email.isValidEmail()) {
            AppConstants.Message.NOT_VALID_EMAIL_MESSAGE
        }
        rule(UserColumn.EMAIL, email.length <= UserColumn.MAX_EMAIL_LENGTH) {
            AppConstants.Message.EXCEED_CHAR_MESSAGE.format(UserColumn.MAX_EMAIL_LENGTH)
        }
        rule(UserColumn.ROLE, role.isNotBlank()) {
            AppConstants.Message.BLANK_MESSAGE
        }
        rule(UserColumn.ROLE, role.uppercase() in UserRole.entries.map { it.name }) {
            AppConstants.Message.MUST_BE_ONE_OF_MESSAGE.format(
                UserRole.entries.joinToString(", ") { it.name.lowercase() }
            )
        }
    }

    /**
     * Converts the DTO data into the domain model [User], setting the provided ID.
     *
     * Performs trimming and lowercasing on name and email, and validates the role
     * against known [UserRole] values.
     *
     * @param id The unique ID of the user being updated.
     * @return The fully constructed [User] domain object.
     * @throws AppException If the provided role string is invalid.
     */
    fun toDomain(id: Int) = User(
        id = id,
        name = name.trim(),
        email = email.trim().lowercase(),
        role = UserRole.entries.find { it.name == role.uppercase() }
            ?: throw AppException.BadRequest(
                AppConstants.Message.INVALID_ROLE_MESSAGE.format(role)
            )
    )
}