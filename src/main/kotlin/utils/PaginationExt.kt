package id.minion.utils

import id.minion.constant.AppConstants

data class PageRequest(val page: Int, val limit: Int) {
    val offset: Long get() = ((page - 1) * limit).toLong()

    companion object {
        fun from(pageParam: String?, limitParam: String?): PageRequest {
            val page  = pageParam?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val limit = limitParam?.toIntOrNull()
                ?.coerceIn(1, AppConstants.Pagination.MAX_LIMIT)
                ?: AppConstants.Pagination.DEFAULT_LIMIT
            return PageRequest(page, limit)
        }
    }
}

