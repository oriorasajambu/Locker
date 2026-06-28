package id.minion.utils

import kotlinx.serialization.Serializable

/**
 * Data structure for a standardized API response.
 *
 * This generic class wraps the actual response data (`T`) and includes metadata
 * such as `success` status and a descriptive `message`.
 *
 * @param T The type of the data being returned in the response.
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
) {
    companion object {
        /**
         * Creates a successful API response.
         *
         * @param data The data payload to include in the response.
         * @param message A descriptive success message.
         * @return A new {@link ApiResponse} instance with `success` set to true.
         */
        fun <T> success(data: T? = null, message: String = "Success") =
            ApiResponse(success = true, message = message, data = data)

        /**
         * Creates an error API response.
         *
         * @param message A descriptive error message.
         * @return A new {@link ApiResponse} instance with `success` set to false.
         */
        fun error(message: String) =
            ApiResponse(success = false, message = message, data = null)
    }
}