package tech.techouse.kaibuild.core.data.datasource.remote.pagging

import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadResult.Error
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler

/**
 * PagingSource for the typed error pipeline: [fetchPage] may throw anything (HTTP, IO, `requireSuccess()`),
 * and the failure reaches the UI as `LoadState.Error(error = AppException)`, mapped by [ErrorHandler]
 * exactly as `BaseUseCase` maps it. Map it for display with `fromExceptionToMessage()`.
 *
 * Pages are 1-indexed. Replaces [BasePagingSource] for migrated lists.
 */
abstract class AppPagingSource<T : Any>(
    private val errorHandler: ErrorHandler,
) : PagingSource<Int, T>() {

    data class Page<T>(val items: List<T>, val totalPages: Int?)

    protected abstract suspend fun fetchPage(page: Int, pageSize: Int): Page<T>

    override fun getRefreshKey(state: PagingState<Int, T>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val page = params.key ?: FIRST_PAGE
        return try {
            val result = fetchPage(page, params.loadSize)
            val isLast = result.items.isEmpty() || page >= (result.totalPages ?: page)
            LoadResult.Page(
                data = result.items,
                prevKey = if (page == FIRST_PAGE) null else page - 1,
                nextKey = if (isLast) null else page + 1,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Error(e as? AppException ?: errorHandler.getError(e, this::class.simpleName))
        }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
