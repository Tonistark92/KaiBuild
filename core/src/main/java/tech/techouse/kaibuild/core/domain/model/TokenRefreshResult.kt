package tech.techouse.kaibuild.core.domain.model

import tech.techouse.kaibuild.core.domain.model.error.AppException


sealed interface TokenRefreshResult {

    data class Success(
        val accessToken: String,
        val expiresAt: String,
    ) : TokenRefreshResult

    data class Rejected(
        val error: AppException? = null,
    ) : TokenRefreshResult

    data class RetryableFailure(
        val error: AppException? = null,
    ) : TokenRefreshResult

    data class InvalidResponse(
        val error: AppException? = null,
    ) : TokenRefreshResult
}