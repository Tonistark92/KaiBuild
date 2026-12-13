package tech.techouse.kaibuild.core.data.datasource.remote.util


import okhttp3.ResponseBody as HttpBody
import retrofit2.HttpException
import retrofit2.Response
import tech.techouse.kaibuild.core.domain.model.error.AppException
import java.lang.reflect.Type

/**
 * Parses a successful API response.
 *
 * A blank or malformed response is an API response problem,
 * not a connectivity failure.
 */
fun <T> HttpBody.parseJson(
    type: Type,
    path: String,
): T = use { body ->

    val raw = body.string()

    if (raw.isBlank()) {
        throw AppException.Remote.InvalidResponse(
            reason = "Empty response body from $path",
        )
    }

    try {
        raw.getModelFromJSON<T>(type)
            ?: throw AppException.Remote.InvalidResponse(
                reason = "Could not parse response from $path",
            )
    } catch (exception: AppException) {
        throw exception
    } catch (exception: Exception) {
        throw AppException.Remote.InvalidResponse(
            reason = "Malformed response from $path",
            cause = exception,
        )
    }
}

/**
 * Handles endpoints returning ResponseBody directly through Retrofit.
 */
private fun <T> HttpBody.parseDirect(
    type: Type,
    path: String,
): T = parseJson(type, path)

/**
 * Handles endpoints returning Response<ResponseBody>.
 */
@Suppress("UNCHECKED_CAST")
private fun <T> Response<HttpBody>.parseOrUnit(
    type: Type,
    path: String,
): T {

    // Always check the HTTP status before interpreting the body.
    if (!isSuccessful) {
        throw HttpException(this)
    }

    if (type == Nothing::class.java || code() == 204) {
        body()?.close()
        return Unit as T
    }

    val responseBody = body()
        ?: throw AppException.Remote.InvalidResponse(
            reason = "Empty response body from $path",
            statusCode = code(),
        )

    return responseBody.parseJson(type, path)
}