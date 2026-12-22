package tech.techouse.kaibuild.core.data.datasource.remote.auth

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import tech.techouse.kaibuild.core.domain.model.TokenRefreshResult
import tech.techouse.kaibuild.core.domain.repo.remote.TokenRefreshRepository

/**
 * Refreshes the access token when the server answers 401, then retries the request once.
 *
 * - Login / refresh requests carry [NO_AUTH_HEADER] and are never retried.
 * - Requests that were sent without a token (not logged in) are never retried.
 * - Parallel 401s share one refresh (the lock) and reuse its result.
 * - Only an answer from the server that the refresh token is invalid ends the session.
 *   Offline, timeouts and 5xx throw an IOException, so the user stays logged in and the
 *   original call fails as a normal (retryable) network error.
*/



class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshRepository: TokenRefreshRepository,
    private val sessionEvents: SessionEvents,
) : Authenticator {

    override fun authenticate(
        route: Route?,
        response: Response,
    ): Request? {

        // Never retry indefinitely.
        if (response.responseCount() >= MAX_RETRIES) {
            return null
        }

        // Requests explicitly marked as no-auth must not refresh.
        if (response.request.header(NO_AUTH_HEADER) == "true") {
            return null
        }

        val failedToken = response.request
            .header("Authorization")
            ?.removePrefix("Bearer ")
            ?: return null

        synchronized(this) {
            val currentToken = tokenStore.accessToken

            // Another concurrent request may already have refreshed it.
            if (!currentToken.isNullOrBlank() &&
                currentToken != failedToken
            ) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            if (tokenStore.refreshToken.isNullOrBlank()) {
                expireSession()
                return null
            }

            return when (val result = refreshRepository.refresh()) {

            is TokenRefreshResult.Success -> {
            tokenStore.save(
                access = result.accessToken,
                refresh = null,
            )

            response.request.newBuilder()
                .header(
                    "Authorization",
                    "Bearer ${result.accessToken}",
                )
                .build()
        }

            is TokenRefreshResult.Rejected -> {
            expireSession()
            null
        }

            is TokenRefreshResult.RetryableFailure -> {
            // Do not destroy the existing session.
            null
        }

            is TokenRefreshResult.InvalidResponse -> {
            // Do not retry with an invalid token.
            // Keep the session unless the backend explicitly rejects it.
            null
        }
        }
        }
    }

    private fun expireSession() {
        tokenStore.clear()
        sessionEvents.notifyExpired()
    }

    private fun Response.responseCount(): Int {
        var count = 1
        var prior = priorResponse

        while (prior != null) {
            count++
            prior = prior.priorResponse
        }

        return count
    }

    private companion object {
        const val MAX_RETRIES = 2
        const val NO_AUTH_HEADER = "No-Auth"
    }
}
//class TokenAuthenticator(
//    private val tokenStore: TokenStore,
//    private val refreshApi: AuthRefreshApi,
//    private val sessionEvents: SessionEvents,
//) : Authenticator {
//
//    override fun authenticate(
//        route: Route?,
//        response: Response,
//    ): Request? {
//        val request = response.request
//
//        // Login / refresh itself: never retry with a refreshed token.
//        if (request.header(NO_AUTH_HEADER) != null) return null
//        // Sent without a token: there is no session to refresh or expire.
//        if (request.header(AUTHORIZATION) == null) return null
//        // Give up after one retry to avoid infinite loops.
//        if (response.responseCount() >= 2) return expire()
//
//        synchronized(this) {
//            val sentToken = request.header(AUTHORIZATION)?.removePrefix("Bearer ")?.trim()
//            val currentToken = tokenStore.accessToken
//
//            // Another request already refreshed the token while this one waited for the lock.
//            if (!currentToken.isNullOrBlank() && currentToken != sentToken) {
//                return request.withToken(currentToken)
//            }
//
//            val refreshToken = tokenStore.refreshToken ?: return expire()
//
//            // An IOException (offline, timeout) propagates on purpose.
//            val result = refreshApi.refresh(RefreshRequest(refreshToken)).execute()
//            val body = result.body()
//
//            return when {
//                result.isSuccessful && body != null -> {
//                    tokenStore.save(body.accessToken, body.refreshToken ?: refreshToken)
//                    request.withToken(body.accessToken)
//                }
//
//                // The server rejected the refresh token: the session is really over.
//                result.code() in 400..403 -> {
//                    result.errorBody()?.close()
//                    expire()
//                }
//
//                // 5xx or anything else unexpected: keep the session, fail this call.
//                else -> {
//                    result.errorBody()?.close()
//                    throw IOException("Token refresh failed: HTTP ${result.code()}")
//                }
//            }
//        }
//    }
//
//    private fun expire(): Request? {
//        tokenStore.clear()
//        sessionEvents.notifyExpired()
//        return null
//    }
//
//    private fun Request.withToken(token: String): Request =
//        newBuilder().header(AUTHORIZATION, "Bearer $token").build()
//
//    private fun Response.responseCount(): Int {
//        var count = 0
//        var r: Response? = this
//        while (r != null) {
//            count++
//            r = r.priorResponse
//        }
//        return count
//    }
//
//    companion object {
//        const val NO_AUTH_HEADER = "X-No-Auth"
//        private const val AUTHORIZATION = "Authorization"
//    }
//}