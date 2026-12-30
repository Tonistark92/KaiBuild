
package tech.techouse.kaibuild.core.domain.model.error

import tech.techouse.kaibuild.core.data.model.error.ApiError
import kotlin.reflect.KClass

/**
 * Stable, language-independent diagnostic identifiers.
 *
 * These values are for internal diagnostics only.
 * Never display them directly to users.
 */
object ExceptionReason {
    const val VALIDATION_FAILED = "validation_failed"
    const val INVALID_REQUEST_CONTRACT = "invalid_request_contract"
    const val INVALID_RESPONSE = "invalid_response"
    const val REMOTE_FAILURE = "remote_failure"

    const val USE_CASE_BODY_MISSING = "use_case_body_missing"
}

sealed class AppException(
    message: String?,
    cause: Throwable? = null,
) : Exception(message, cause) {

    /**
     * Backend response information.
     * EMPTY for exceptions that did not originate from an API response.
     */
    open val apiError: ApiError?
        get() = ApiError.EMPTY

    /**
     * Whether this exception should be reported to Crashlytics.
     */
    open val isReportable: Boolean
        get() = false

    fun isUnauthorized(): Boolean = this is Remote.Unauthorized

    // -------------------------------------------------------------------------
    // NETWORK
    // Communication failures where no usable HTTP response was received.
    // -------------------------------------------------------------------------

    sealed class Network(
        message: String,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class NoConnection(
            cause: Throwable? = null,
        ) : Network("no_connection", cause)

        class Timeout(
            cause: Throwable? = null,
        ) : Network("request_timeout", cause)

        class RequestFailed(
            val retryable: Boolean = true,
            cause: Throwable? = null,
        ) : Network("network_request_failed", cause)

        class UntrustedConnection(
            cause: Throwable? = null,
        ) : Network("untrusted_connection", cause) {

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
    ) : AppException(
        message = ExceptionReason.REMOTE_FAILURE,
        cause = cause,
    ) {

        class Unauthorized(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = 401,
            apiError = apiError,
            cause = cause,
        )

        class SessionExpired(
            cause: Throwable? = null,
        ) : Remote(
            statusCode = 401,
            cause = cause,
        )

        class Blocked(
            apiError: ApiError = ApiError.EMPTY,
            statusCode: Int = 403,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            apiError = apiError,
            cause = cause,
        )

        class Forbidden(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = 403,
            apiError = apiError,
            cause = cause,
        )

        class NotFound(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = 404,
            apiError = apiError,
            cause = cause,
        )

        class Conflict(
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = 409,
            apiError = apiError,
            cause = cause,
        )

        class RateLimited(
            val retryAfterSeconds: Int? = null,
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = 429,
            apiError = apiError,
            cause = cause,
        )

        class ValidationFailure(
            apiError: ApiError,
            statusCode: Int = 400,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            apiError = apiError,
            cause = cause,
        ) {

            val errors: Map<String, String>
                get() = apiError.firstPerField()
        }

        class ApiRejected(
            apiError: ApiError,
            statusCode: Int? = null,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            apiError = apiError,
            cause = cause,
        )

        class ServerFailure(
            apiError: ApiError = ApiError.EMPTY,
            statusCode: Int = 500,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            apiError = apiError,
            cause = cause,
        ) {

            override val isReportable: Boolean
                get() = true
        }

        class HttpFailure(
            statusCode: Int,
            apiError: ApiError = ApiError.EMPTY,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            apiError = apiError,
            cause = cause,
        ) {

            override val isReportable: Boolean
                get() = true
        }

        class InvalidResponse(
            val reason: String = ExceptionReason.INVALID_RESPONSE,
            statusCode: Int? = null,
            cause: Throwable? = null,
        ) : Remote(
            statusCode = statusCode,
            cause = cause,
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
            val reason: String = ExceptionReason.VALIDATION_FAILED,
            val fields: Map<String, FieldValidation> = emptyMap(),
        ) : Business(
            message = reason,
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
        ) : Storage(
            message = "database_operation_failed: $operation",
            cause = cause,
        ) {

            override val isReportable: Boolean
                get() = true
        }

        class Preferences(
            val operation: String,
            cause: Throwable? = null,
        ) : Storage(
            message = "preferences_operation_failed: $operation",
            cause = cause,
        ) {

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
        ) : Storage(
            message = "file_operation_failed: $operation",
            cause = cause,
        ) {

            override val isReportable: Boolean
                get() = true
        }

        /**
         * A required single item is missing.
         * An empty collection is not an error.
         */
        class DataNotFound(
            val source: String,
        ) : Storage(
            message = "required_data_not_found: $source",
        )

        class DataCorruption(
            val source: String,
            cause: Throwable? = null,
        ) : Storage(
            message = "data_corruption: $source",
            cause = cause,
        ) {

            override val isReportable: Boolean
                get() = true
        }
    }

    // -------------------------------------------------------------------------
    // SECURITY
    // Cryptographic operations and secure key management.
    // -------------------------------------------------------------------------

    sealed class Security(
        message: String?,
        cause: Throwable? = null,
    ) : AppException(message, cause) {

        class EncryptionFailed(
            cause: Throwable? = null,
        ) : Security("encryption_failed", cause) {

            override val isReportable: Boolean
                get() = true
        }

        class DecryptionFailed(
            cause: Throwable? = null,
        ) : Security("decryption_failed", cause)

        class KeyUnavailable(
            cause: Throwable? = null,
        ) : Security("encryption_key_unavailable", cause) {

            override val isReportable: Boolean
                get() = true
        }

        class KeyInvalidated(
            cause: Throwable? = null,
        ) : Security("encryption_key_invalidated", cause) {

            override val isReportable: Boolean
                get() = true
        }

        class KeyGenerationFailed(
            cause: Throwable? = null,
        ) : Security("encryption_key_generation_failed", cause) {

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
            message = ExceptionReason.INVALID_REQUEST_CONTRACT,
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
        ) : Device("permission_denied")

        class FeatureUnavailable(
            val feature: String,
        ) : Device("feature_unavailable")

        class FeatureDisabled(
            val feature: String,
        ) : Device("feature_disabled")

        class SensorFailure(
            val sensor: String,
            cause: Throwable? = null,
        ) : Device("sensor_failure", cause) {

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

// -----------------------------------------------------------------------------
// FIELD VALIDATION
// -----------------------------------------------------------------------------

enum class FieldError {
    Required,
    Invalid,

    InvalidEmail,
    InvalidPhone,
    InvalidName,
    InvalidUsername,
    InvalidOtp,

    TooShort,
    TooLong,
    Weak,
    Mismatch,

    MissingLetter,
    MissingNumber,
    MissingSpecialCharacter,
}

data class FieldIssue(
    val code: FieldError,
    val arguments: List<Any> = emptyList(),
)
