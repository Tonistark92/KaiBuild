package tech.techouse.kaibuild.core.data.datasource.remote.headers


import tech.techouse.kaibuild.core.data.datasource.remote.auth.TokenAuthenticator
import tech.techouse.kaibuild.core.data.datasource.remote.auth.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

class HeaderInterceptor(
    private val tokenStore: TokenStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // Login / refresh requests must never carry a token (a stale one after logout, for example).
        val noAuth = original.header(TokenAuthenticator.NO_AUTH_HEADER) != null
        // Read on every request so a refreshed token is used immediately.
        val token = tokenStore.accessToken

        val request = original.newBuilder().apply {
            if (!noAuth && !token.isNullOrBlank() && original.header(AUTHORIZATION) == null) {
                addHeader(AUTHORIZATION, "Bearer $token")
            }
            addHeader(ACCEPT, APP_JSON)
            // Content-Type is set by Retrofit from the request body, so it is not added here.
        }.build()

        return chain.proceed(request)
    }

    private companion object {
        const val AUTHORIZATION = "Authorization"
        const val ACCEPT = "Accept"
        const val APP_JSON = "application/json"
    }
}