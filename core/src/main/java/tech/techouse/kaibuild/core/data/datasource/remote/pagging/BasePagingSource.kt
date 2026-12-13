package tech.techouse.kaibuild.core.data.datasource.remote.pagging

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import androidx.paging.PagingSource
import androidx.paging.PagingState
import tech.techouse.kaibuild.core.data.model.base.Pagination
import java.io.IOException
import kotlinx.coroutines.CancellationException
import tech.techouse.kaibuild.core.data.datasource.remote.util.handlePagingResponse
import tech.techouse.kaibuild.core.data.model.base.BaseResponse
import tech.techouse.kaibuild.core.data.model.base.PaginationResponse
import tech.techouse.kaibuild.core.domain.model.error.toAppException

private const val TAG = "BasePagingSource"

/**
 * Base PagingSource for handling paginated API responses.
 *
 * @param T The type of items in the list
 *
 * Usage example:
 * ```
 * class NotificationsPagingSource(
 *     private val endpoint: NotificationsEndPoint
 * ) : BasePagingSource<NotificationModel>() {
 *
 *     override suspend fun fetchPage(page: Int, pageSize: Int): PageResult<NotificationModel> {
 *         val response = endpoint.getNotifications(page = page, perPage = pageSize)
 *         return PageResult(
 *             response = response,
 *             list = response.data?.data,
 *             pagination = response.data?.pagination
 *         )
 *     }
 * }
 * ```
 */
abstract class BasePagingSource<T : Any> : PagingSource<Int, T>() {

    /**
     * Override this to fetch a page from your API endpoint.
     *
     * @param page The page number to fetch (1-indexed)
     * @param pageSize The number of items per page
     * @return A [PageResult] containing the response, list, and pagination data
     */
    protected abstract suspend fun fetchPage(page: Int, pageSize: Int): PageResult<T>

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, T> {
        return try {
            val pageIndex = params.key ?: 1
            val result = fetchPage(pageIndex, params.loadSize)

            handlePagingResponse(
                pageIndex = pageIndex,
                response = result.response,
                list = result.list,
                pagination = result.pagination
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Error loading page: ${exception.message}", exception)

            LoadResult.Error(
                exception.toAppException()
            )
        }
    }

    /**
     * Container for API response data needed for pagination.
     */
    data class PageResult<T>(
        val response: BaseResponse<*>,
        val list: List<T>?,
        val pagination: Pagination?
    )
}

/**
 * Extension function to create a PageResult from a PaginationResponse.
 *
 * Usage:
 * ```
 * override suspend fun fetchPage(page: Int, pageSize: Int): PageResult<Item> {
 *     val response = endpoint.getItems(page, pageSize)
 *     return response.toPageResult(response.data)
 * }
 * ```
 */
fun <T> BaseResponse<PaginationResponse<T>>.toPageResult(): BasePagingSource.PageResult<T> {
    return BasePagingSource.PageResult(
        response = this,
        list = this.data?.data,
        pagination = this.data?.pagination
    )
}
