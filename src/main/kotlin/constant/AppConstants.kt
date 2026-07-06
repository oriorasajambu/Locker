package id.minion.constant

object AppConstants {
    object Route {
        const val API_PREFIX = "/api/v1"
        const val USERS = "/users"
        const val PRODUCTS = "/products"
    }

    object Header {
        const val AUTHORIZATION = "Authorization"
        const val CONTENT_TYPE = "Content-Type"
    }

    object Pagination {
        const val PAGE_PARAMETER = "page"
        const val LIMIT_PARAMETER = "limit"
        const val DEFAULT_PAGE = 1
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 100
    }

    object Message {
        const val UNAUTHORIZED = "Unauthorized"
        const val FORBIDDEN = "Forbidden"
        const val INTERNAL_SERVER_ERROR = "Internal server error"
        const val BLANK_MESSAGE = "cannot be blank"
        const val EXCEED_CHAR_MESSAGE = "cannot exceed %d characters"
        const val MINIMUM_CHAR_MESSAGE = "must be minimum of %d characters"
        const val NOT_VALID_EMAIL_MESSAGE = "must be a valid email address"
        const val MUST_BE_ONE_OF_MESSAGE = "must be one of: %s"
        const val INVALID_ROLE_MESSAGE = "Invalid role: %s"
        const val MUST_BE_INTEGER = "'%s' must be an integer"
        const val EMAIL_IN_USED = "Email '%s' already in use"
        const val INVALID_USER_ID_MESSAGE = "Invalid user ID"
        const val ERROR_OCCURRED = "An error occurred"
        const val UNHANDLED_EXCEPTION = "Unhandled exception [%s]"
        const val ENDPOINT_NOT_FOUND = "Endpoint not found"
        const val METHOD_NOT_ALLOWED = "Method not allowed"
        const val USER_NOT_FOUND = "User not found"
    }
}