package id.minion.constant

object AppConstants {
    object Route {
        const val API_PREFIX = "/api/v1"
        const val USERS      = "/users"
        const val PRODUCTS   = "/products"
    }

    object Header {
        const val AUTHORIZATION = "Authorization"
        const val CONTENT_TYPE  = "Content-Type"
    }

    object Pagination {
        const val DEFAULT_PAGE  = 1
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT     = 100
    }
}