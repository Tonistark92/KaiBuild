package tech.techouse.kaibuild.core.domain.model.error

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import tech.techouse.kaibuild.core.data.model.error.ApiError
import tech.techouse.kaibuild.core.data.model.error.ApiErrorsFieldParser
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.cert.CertificateException
import javax.net.ssl.SSLException
import kotlin.text.toIntOrNull

internal object HttpExceptionMapper {

    fun map(code: Int, errorBody: String?, retryAfterSeconds: Int? = null, cause: Throwable? = null): AppException =
        map(code, ApiErrorsFieldParser.parse(errorBody), retryAfterSeconds, cause)

    fun map(code: Int, apiError: ApiError, retryAfterSeconds: Int? = null, cause: Throwable? = null): AppException =
        when (code) {
            400, 422 -> AppException.Remote.ValidationFailure(apiError, code, cause)
            401 -> AppException.Remote.Unauthorized(apiError, cause)
            403 -> AppException.Remote.Forbidden(apiError, cause)
            404 -> AppException.Remote.NotFound(apiError, cause)
            408, 504 -> AppException.Network.Timeout(cause)
            409 -> AppException.Remote.Conflict(apiError, cause)
            429 -> AppException.Remote.RateLimited(retryAfterSeconds, apiError, cause)
            in 500..599 -> AppException.Remote.ServerFailure(apiError, code, cause)
            in 400..499 -> AppException.Remote.HttpFailure(code, apiError, cause)
            // 0 or 2xx with "success": false
            else -> AppException.Remote.ApiRejected(apiError, code.takeIf { it > 0 }, cause)
        }
}

fun Throwable.toAppException(): AppException {
    if (this is CancellationException) throw this

    if (this is AppException) return this

    return when (this) {
        is HttpException -> {
            val errorBody = response()?.errorBody()?.string()

            val retryAfter = response()
                ?.headers()
                ?.get("Retry-After")
                ?.toIntOrNull()

           HttpExceptionMapper.map(
                code = code(),
                errorBody = errorBody,
                retryAfterSeconds = retryAfter,
                cause = this
            )
        }

        is SocketTimeoutException ->
            AppException.Network.Timeout(cause = this)

        is UnknownHostException,
        is ConnectException ->
            AppException.Network.NoConnection(cause = this)

        is SSLException,
        is CertificateException ->
            AppException.Network.UntrustedConnection(cause = this)

        is IOException ->
            AppException.Network.RequestFailed(
                retryable = true,
                cause = this
            )

        else -> AppException.Unknown(
            message = "An unexpected error occurred.",
            cause = this
        )
    }
}