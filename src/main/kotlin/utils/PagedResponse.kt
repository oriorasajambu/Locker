package id.minion.utils

import kotlinx.serialization.Serializable

/**
 * Data structure for paginated API responses.
 *
 * This generic class encapsulates a list of items along with pagination metadata
 * (current page, limit, and total count).
 *
 * @param T The type of the data items in the list.
 * @property data The list of items for the current page.
 * @property page The current page number.
 * @property limit The number of items per page.
 * @property total The total number of items available across all pages.
 */
@Serializable
data class PagedResponse<T>(
    val data: List<T>,
    val page: Int,
    val limit: Int,
    val total: Long
)