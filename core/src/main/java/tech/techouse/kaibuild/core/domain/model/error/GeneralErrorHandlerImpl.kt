package tech.techouse.kaibuild.core.domain.model.error


import android.database.sqlite.SQLiteException
import com.google.gson.JsonParseException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Retrofit implementation of ErrorHandler that maps Throwables to domain-level [AppException].
 * Moved from core.domain.error to core.data.error: it knows Retrofit and org.json, which are data concerns.
 * Update the import in your Hilt module; the class name is unchanged.
 */

internal class GeneralErrorHandlerImpl  (
//    private val reporter: ErrorReporter,
) : ErrorHandler {

    override fun getError(throwable: Throwable, source: String?): AppException {
        if (throwable is CancellationException) throw throwable
        val error = (throwable as? AppException) ?: map(throwable)
//        reporter.report(error, source)
        return error
    }
//    override fun report(
//        error: AppException,
//        source: String?,
//    ) {
//        // Report only errors marked as reportable.
//        if (!error.isReportable) return
//
//        crashlytics.log("Error source: ${source ?: "Unknown"}")
//        crashlytics.recordException(error)
//    }

    private fun map(throwable: Throwable): AppException = when (throwable) {
        is HttpException -> HttpExceptionMapper.map(
            code = throwable.code(),
            errorBody = throwable.errorText(),
            retryAfterSeconds = throwable.retryAfterSeconds(),
            cause = throwable,
        )

        is SSLPeerUnverifiedException,
        is SSLHandshakeException -> AppException.Network.UntrustedConnection(throwable)

        is UnknownHostException,
        is ConnectException -> AppException.Network.NoConnection(throwable)

        is SocketTimeoutException -> AppException.Network.Timeout(throwable)

        is JsonParseException,
        is SerializationException -> AppException.Remote.InvalidResponse(
            reason = "Failed to parse the server response.",
            cause = throwable,
        )

        // Safety net. Unwrapped local DB failures should have been caught by database { }.
        is SQLiteException -> AppException.Storage.Database("unknown", throwable)

        // Must stay after the specific IOExceptions above.
        is IOException -> AppException.Network.RequestFailed(retryable = true, cause = throwable)

        else -> AppException.Unknown(throwable.message, throwable)
    }

    private fun HttpException.retryAfterSeconds(): Int? =
        response()?.headers()?.get("Retry-After")
            ?.toLongOrNull()
            ?.coerceIn(0L, Int.MAX_VALUE.toLong())
            ?.toInt()

    /** The error body is a one-shot stream: read it once, here. */
    private fun HttpException.errorText(): String? =
        try { response()?.errorBody()?.string() } catch (e: IOException) { null }
}