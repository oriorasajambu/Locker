package id.minion.utils

import id.minion.constant.AppConstants

/**
 * Represents the parameters required for pagination requests.
 *
 * This data class holds the current page and limit, and provides a computed
 * `offset` property for database queries.
 */
data class PageRequest(val page: Int, val limit: Int) {
    /**
     * The starting index (offset) for the database query.
     */
    val offset: Long get() = ((page - 1) * limit).toLong()

    companion object {
        /**
         * Factory method to create a {@link PageRequest} from optional string parameters.
         *
         * It safely parses the page and limit parameters, applying constraints
         * defined in {@link AppConstants.Pagination}.
         *
         * @param pageParam The string representation of the page number.
         * @param limitParam The string representation of the limit per page.
         * @return A configured {@link PageRequest} instance.
         */
        fun from(pageParam: String?, limitParam: String?): PageRequest {
            val page  = pageParam?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val limit = limitParam?.toIntOrNull()
                ?.coerceIn(1, AppConstants.Pagination.MAX_LIMIT)
                ?: AppConstants.Pagination.DEFAULT_LIMIT
            return PageRequest(page, limit)
        }
    }
}