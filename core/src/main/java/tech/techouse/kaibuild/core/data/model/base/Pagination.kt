package tech.techouse.kaibuild.core.data.model.base

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pagination(
    @SerialName("total_items") val totalItems: Int? = null,
    @SerialName("count_items") val countItems: Int? = null,
    @SerialName("per_page") val perPage: Int? = null,
    @SerialName("total_pages") val totalPages: Int? = null,
    @SerialName("current_page") val currentPage: Int? = null,
    @SerialName("next_page_url") val nextPageUrl: String? = null,
    @SerialName("perv_page_url") val prevPageUrl: String? = null,
) {
    val hasNextPage: Boolean
        get() = currentPage != null && currentPage < (totalPages ?: 1)
}

@Serializable
data class PaginationResponse<T>(
    @SerialName("data") val data: List<T>? = null,
    val pagination: Pagination? = null
)