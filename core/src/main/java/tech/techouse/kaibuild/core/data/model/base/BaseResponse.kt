package tech.techouse.kaibuild.core.data.model.base


import android.util.Log
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import tech.techouse.kaibuild.core.data.datasource.remote.util.StatusCodes
import tech.techouse.kaibuild.core.data.model.error.ApiErrorsFieldParser
import tech.techouse.kaibuild.core.domain.model.error.AppException

/**
 * Same envelope as before, parsed by Gson (getModelFromJSON), so:
 *  - no kotlinx @Serializable / @SerialName (Gson ignores them anyway; keep a copy named LegacyBaseResponse
 *    only while an old Retrofit service still uses the kotlinx converter)
 *  - `errors` is a raw JsonElement: any shape, any field names. The old Errors / ErrorMessages /
 *    getErrorMessages() are deleted: ApiErrorParser reads it dynamically.
 *  - `success` is nullable: null means "the server did not say". The old default of false made a missing
 *    flag look like a failure.
 */
class BaseResponse<T>(
    @SerializedName("type") val type: String = "",
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("statusCode") val statusCode: Int = 0,
    @SerializedName("status") val status: Int = 0,
    @SerializedName("message") val message: String = "",
    @SerializedName("title") val title: String? = null,
    @SerializedName("errors") val errors: JsonElement? = null,
    @SerializedName("data") val data: T? = null,
    @SerializedName("timestamp") val timestamp: String? = null,
    @SerializedName("traceId") val traceId: String? = null,
)


/**
 * Second line of defense for a backend that answers HTTP 200 with "success": false.
 * Call it right after the network call. Real HTTP errors never get here: they already became exceptions.
 * Only an explicit false counts: a missing flag (null) is treated as success.
 */
fun <T> BaseResponse<T>.requireSuccess(): BaseResponse<T> {
    Log.e("LOL", "REQUIRE SUCCESS ENTERED")
    val apiError = ApiErrorsFieldParser.parse(
        message = message,
        title = title,
        errors = errors,
    )
    Log.e("LOL", "PARSED ERROR: $apiError")
    Log.d("LOL", "requireSuccess message: ${apiError.message}")
    Log.d("LOL", "requireSuccess fields: ${apiError.fieldErrors}")
    Log.d("LOL", "requireSuccess general: ${apiError.generalErrors}")

    val responseStatusCode = statusCode
        .takeIf { it > 0 }
        ?: status.takeIf { it > 0 }

    return when (success) {
        true -> this

        false -> throw when (responseStatusCode) {
            StatusCodes.UN_AUTHORIZED -> AppException.Remote.Unauthorized(apiError)
            StatusCodes.BLOCKED -> AppException.Remote.Blocked(apiError, responseStatusCode)
            else -> AppException.Remote.ApiRejected(apiError = apiError, statusCode = responseStatusCode)
        }

        null -> throw AppException.Remote.InvalidResponse(
            reason = "The server response did not contain a valid success status.",
            statusCode = responseStatusCode,
        )
    }
}