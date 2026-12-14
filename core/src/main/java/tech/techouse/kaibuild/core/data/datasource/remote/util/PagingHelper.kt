package tech.techouse.kaibuild.core.data.datasource.remote.util


import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import androidx.paging.PagingSource
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import tech.techouse.kaibuild.core.data.model.error.ApiError
import tech.techouse.kaibuild.core.data.model.base.BaseResponse
import tech.techouse.kaibuild.core.data.model.base.Pagination
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.toAppException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val TAG = "PagingHelper"

/**
 * Helper function to handle paging responses from the API.
 *
 * @param pageIndex Current page index
 * @param response The BaseResponse from the API
 * @param list The list of items from the response
 * @param pagination The pagination metadata from the response
 * @return LoadResult.Page on success or LoadResult.Error on failure
 */
@RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
fun <T : Any> handlePagingResponse(
    pageIndex: Int,
    response: BaseResponse<*>,
    list: List<T>?,
    pagination: Pagination?
): PagingSource.LoadResult<Int, T> {

    return try {
        val nextKey =
            if (pageIndex >= (pagination?.totalPages ?: 0)) {
                null
            } else {
                pageIndex + 1
            }

        when {
            response.statusCode == StatusCodes.SUCCESS || response.success == true -> {
                PagingSource.LoadResult.Page(
                    data = list ?: emptyList(),
                    prevKey = if (pageIndex == 1) null else pageIndex - 1,
                    nextKey = nextKey
                )
            }

            else -> {
                PagingSource.LoadResult.Error(
                    AppException.Remote.ApiRejected(
                        apiError = ApiError.EMPTY,
                        statusCode = response.statusCode
                    )
                )
            }
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: HttpException) {
        Log.e(TAG, "HttpException: ${exception.message}", exception)

        PagingSource.LoadResult.Error(
            exception.toAppException()
        )
    } catch (exception: SocketTimeoutException) {
        Log.e(TAG, "SocketTimeoutException: ${exception.message}", exception)

        PagingSource.LoadResult.Error(
            AppException.Network.Timeout(cause = exception)
        )
    } catch (exception: UnknownHostException) {
        Log.e(TAG, "UnknownHostException: ${exception.message}", exception)

        PagingSource.LoadResult.Error(
            AppException.Network.NoConnection(cause = exception)
        )
    } catch (exception: ConnectException) {
        Log.e(TAG, "ConnectException: ${exception.message}", exception)

        PagingSource.LoadResult.Error(
            AppException.Network.NoConnection(cause = exception)
        )
    } catch (exception: IOException) {
        Log.e(TAG, "IOException: ${exception.message}", exception)

        PagingSource.LoadResult.Error(
            AppException.Network.RequestFailed(
                retryable = true,
                cause = exception
            )
        )
    } catch (exception: AppException) {
        PagingSource.LoadResult.Error(exception)
    } catch (exception: Exception) {
        Log.e(TAG, "Unexpected exception: ${exception.message}", exception)

        PagingSource.LoadResult.Error(
            AppException.Unknown(
                message = "Unexpected paging failure.",
                cause = exception
            )
        )
    }
}

