package tech.techouse.kaibuild.core.domain.model.error


import tech.techouse.kaibuild.core.data.model.error.ApiError
import kotlin.reflect.KClass

sealed class AppException(
    message: String?,
    cause: Throwable? = null,
) : Exception(message, cause) {

    /**
     * What the server said.
     * EMPTY for exceptions that did not originate from an API response.
     */
    open val apiError: ApiError?
        get() = ApiError.EMPTY

    /**
     * Whether this exception should be reported to Crashlytics.
     */
    open val isReportable: Boolean
        get() = false

    fun isUnauthorized() = this is Remote.Unauthorized

    // -------------------------------------------------------------------------
    // NETWORK
    // Communication failures where no usable HTTP response was received.
    // -------------------------------------------------------------------------

    sealed class Network(
        message: String,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class NoConnection(cause: Throwable? = null) :
            Network("No internet connection.", cause)

        class Timeout(cause: Throwable? = null) :
            Network("The request timed out.", cause)

        class RequestFailed(
            val retryable: Boolean = true,
            cause: Throwable? = null,
        ) : Network("The network request failed.", cause)

        class UntrustedConnection(cause: Throwable? = null) :
            Network("The connection is not trusted.", cause) {

            override val isReportable: Boolean
                get() = true
        }
    }

    // -------------------------------------------------------------------------
    // REMOTE
    // The backend returned an HTTP response or an invalid API response.
    // -------------------------------------------------------------------------

    sealed class Remote(
        val statusCode: Int?,
        final override val apiError: ApiError = ApiError.EMPTY,
        cause: Throwable? = null,
        detail: String? = null,
    ) : AppException(
        detail ?: apiError.firstMessage() ?: "HTTP ${statusCode ?: "?"}",
        cause,
    ) {

        class Unauthorized(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(401, apiError, cause)

        class SessionExpired(
            cause: Throwable? = null,
        ) : Remote(401, ApiError.EMPTY, cause)

        class Blocked(
            apiError: ApiError = ApiError.EMPTY,
            statusCode: Int = 403,
            cause: Throwable? = null,
        ) : Remote(statusCode, apiError, cause)

        class Forbidden(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(403, apiError, cause)

        class NotFound(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(404, apiError, cause)

        class Conflict(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(409, apiError, cause)

        class RateLimited(
            val retryAfterSeconds: Int? = null,
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(429, apiError, cause)

        class ValidationFailure(
            apiError: ApiError,
            statusCode: Int = 400,
            cause: Throwable? = null,
        ) : Remote(statusCode, apiError, cause) {

            val errors: Map<String, String>
                get() = apiError.firstPerField()
        }

        class ApiRejected(
            apiError: ApiError,
            statusCode: Int? = null,
            cause: Throwable? = null,
        ) : Remote(statusCode, apiError, cause)

        class ServerFailure(
            apiError: ApiError = ApiError.EMPTY,
            statusCode: Int = 500,
            cause: Throwable? = null,
        ) : Remote(statusCode, apiError, cause) {

            override val isReportable: Boolean
                get() = true
        }

        class HttpFailure(
            statusCode: Int,
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(statusCode, apiError, cause) {

            override val isReportable: Boolean
                get() = true
        }

        class InvalidResponse(
            val reason: String,
            statusCode: Int? = null,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            apiError = ApiError.EMPTY,
            cause = cause,
            detail = reason,
        ) {

            override val isReportable: Boolean
                get() = true
        }
    }

    // -------------------------------------------------------------------------
    // BUSINESS
    // Expected application/domain rule violations.
    // -------------------------------------------------------------------------

    abstract class Business(
        message: String?,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class InputValidation(
            val requestClass: KClass<*>,
            val reason: String,
            val fields: Map<String, FieldValidation> = emptyMap(),
        ) : Business(
            "Input validation failed in ${requestClass.simpleName}: $reason"
        )
    }

    // -------------------------------------------------------------------------
    // STORAGE
    // Local persistence and data access failures.
    // -------------------------------------------------------------------------

    sealed class Storage(
        message: String?,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class Database(
            val operation: String,
            cause: Throwable? = null,
        ) : Storage("Database operation failed: $operation", cause) {

            override val isReportable: Boolean
                get() = true
        }

        class Preferences(
            val operation: String,
            cause: Throwable? = null,
        ) : Storage("Preferences operation failed: $operation", cause) {

            override val isReportable: Boolean
                get() = true
        }

        class Serialization(
            message: String?,
            cause: Throwable? = null,
        ) : Storage(message, cause) {

            override val isReportable: Boolean
                get() = true
        }

        class FileIO(
            val operation: String,
            cause: Throwable? = null,
        ) : Storage("File operation failed: $operation", cause) {

            override val isReportable: Boolean
                get() = true
        }

        /**
         * A required single item is missing.
         * An empty collection is not an error.
         */
        class DataNotFound(
            val source: String,
        ) : Storage("Required data was not found: $source")

        class DataCorruption(
            val source: String,
            cause: Throwable? = null,
        ) : Storage("Invalid local data: $source", cause) {

            override val isReportable: Boolean
                get() = true
        }
    }

    // -------------------------------------------------------------------------
    // PROGRAMMING
    // Application contract violations and programmer mistakes.
    // -------------------------------------------------------------------------

    sealed class Programming(
        message: String?,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class InvalidRequestContract(
            val requestClass: KClass<*>,
            val reason: String,
        ) : Programming(
            "Invalid request contract in ${requestClass.simpleName}: $reason"
        ) {

            override val isReportable: Boolean
                get() = true
        }
    }

    // -------------------------------------------------------------------------
    // DEVICE
    // Hardware, permissions, and device capabilities.
    // -------------------------------------------------------------------------

    sealed class Device(
        message: String?,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class PermissionDenied(
            val permission: String,
            val permanentlyDenied: Boolean = false,
        ) : Device("Permission denied: $permission")

        class FeatureUnavailable(
            val feature: String,
        ) : Device("Feature unavailable: $feature")

        class FeatureDisabled(
            val feature: String,
        ) : Device("Feature disabled: $feature")

        class SensorFailure(
            val sensor: String,
            cause: Throwable? = null,
        ) : Device("Sensor failure: $sensor", cause) {

            override val isReportable: Boolean
                get() = true
        }
    }

    // -------------------------------------------------------------------------
    // UNKNOWN
    // Unexpected failures that have not been classified.
    // -------------------------------------------------------------------------

    class Unknown(
        message: String?,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        override val isReportable: Boolean
            get() = true
    }
}

enum class FieldError {
    Required,
    Invalid,
    TooShort,
    TooLong,
    Weak,
    Mismatch,
}

data class FieldIssue(
    val code: FieldError,
    val arguments: List<Any> = emptyList(),
)