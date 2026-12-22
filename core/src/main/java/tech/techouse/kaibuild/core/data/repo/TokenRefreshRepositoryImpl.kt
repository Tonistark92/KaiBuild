package tech.techouse.kaibuild.core.data.repo

import retrofit2.Response
import tech.techouse.kaibuild.core.data.datasource.remote.auth.AuthRefreshApi
import tech.techouse.kaibuild.core.data.model.base.BaseResponse
import tech.techouse.kaibuild.core.domain.model.TokenRefreshResult
import tech.techouse.kaibuild.core.domain.model.error.AppException
import tech.techouse.kaibuild.core.domain.model.error.ErrorHandler
import tech.techouse.kaibuild.core.domain.repo.remote.TokenRefreshRepository

class TokenRefreshRepositoryImpl(
    private val refreshApi: AuthRefreshApi,
    private val errorHandler: ErrorHandler,
) : TokenRefreshRepository {

    override fun refresh(): TokenRefreshResult {
        return try {
            val response = refreshApi.refresh().execute()

            handleResponse(response)

        } catch (throwable: Throwable) {

            // Never swallow coroutine cancellation if this implementation
            // is ever called from a coroutine-aware wrapper.
            if (throwable is kotlinx.coroutines.CancellationException) {
                throw throwable
            }

            val error = errorHandler.getError(
                throwable = throwable,
                source = SOURCE,
            )

            when (error) {
                is AppException.Network.NoConnection,
                is AppException.Network.Timeout,
                is AppException.Network.RequestFailed,
                    -> TokenRefreshResult.RetryableFailure(error)

                else -> TokenRefreshResult.InvalidResponse(error)
            }
        }
    }

    private fun handleResponse(
        response: Response<BaseResponse<tech.techouse.kaibuild.core.data.model.auth.RefreshResponse>>,
    ): TokenRefreshResult {

        return when (response.code()) {

            401, 403 -> {
                TokenRefreshResult.Rejected()
            }

            429 -> {
                TokenRefreshResult.RetryableFailure(
                    error = AppException.Remote.RateLimited(
                        apiError = AppException.Remote.RateLimited::class
                            .let { tech.techouse.kaibuild.core.data.model.error.ApiError() },
                    ),
                )
            }

            in 500..599 -> {
                TokenRefreshResult.RetryableFailure()
            }

            !in 200..299 -> {
                TokenRefreshResult.Rejected()
            }

            else -> {
                val body = response.body()
                    ?: return TokenRefreshResult.InvalidResponse()

                if (body.success != true) {
                    return TokenRefreshResult.Rejected()
                }

                val data = body.data
                    ?: return TokenRefreshResult.InvalidResponse()

                if (data.token.isBlank()) {
                    return TokenRefreshResult.InvalidResponse()
                }

                TokenRefreshResult.Success(
                    accessToken = data.token,
                    expiresAt = data.accessTokenExpiresAt,
                )
            }
        }
    }

    private companion object {
        const val SOURCE = "TokenRefreshRepository"
    }
}