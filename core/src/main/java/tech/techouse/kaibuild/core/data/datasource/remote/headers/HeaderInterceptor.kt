package tech.techouse.kaibuild.core.data.datasource.remote.headers

import android.util.Log
import okhttp3.Cookie
import okhttp3.Interceptor
import okhttp3.Response
import tech.techouse.kaibuild.core.BuildConfig
import tech.techouse.kaibuild.core.data.datasource.remote.auth.SessionTokenStore
import tech.techouse.kaibuild.core.data.datasource.remote.request.NetworkHeaders
import tech.techouse.kaibuild.core.domain.util.AppLogger

class HeaderInterceptor(
    private val sessionTokenStore: SessionTokenStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        // Internal request instructions.
        val noAuth = original.header(NetworkHeaders.NO_AUTH) == "true"
        val useRefreshCookie =
            original.header(NetworkHeaders.USE_REFRESH_COOKIE) == "true"
        val captureRefreshCookie =
            original.header(NetworkHeaders.CAPTURE_REFRESH_COOKIE) == "true"

        val request = original.newBuilder().apply {

            // Remove internal headers. They must never reach the backend.
            removeHeader(NetworkHeaders.NO_AUTH)
            removeHeader(NetworkHeaders.USE_REFRESH_COOKIE)
            removeHeader(NetworkHeaders.CAPTURE_REFRESH_COOKIE)

            // Attach Bearer token only to authenticated requests.
            val accessToken = sessionTokenStore.accessToken

            if (
                !noAuth &&
                !accessToken.isNullOrBlank() &&
                original.header(NetworkHeaders.AUTHORIZATION) == null
            ) {
                header(
                    NetworkHeaders.AUTHORIZATION,
                    "${NetworkHeaders.BEARER} $accessToken"
                )
            }

            // Attach refresh cookie only to requests explicitly requesting it.
            if (useRefreshCookie) {
                val refreshToken = sessionTokenStore.refreshToken

                if (!refreshToken.isNullOrBlank()) {
                    header(
                        COOKIE,
                        "$REFRESH_COOKIE_NAME=$refreshToken"
                    )
                }
            }

            // Content-Type is handled by Retrofit.
            if (original.header(NetworkHeaders.ACCEPT) == null) {
                header(
                    NetworkHeaders.ACCEPT,
                    APP_JSON
                )
            }
        }.build()
        if (BuildConfig.DEBUG && useRefreshCookie) {
            AppLogger.d("Cookie attached: ${request.header(COOKIE) != null}")
        }
        val response = chain.proceed(request)

        // Capture the refresh cookie only for OTP/refresh responses.
        if (captureRefreshCookie) {
            captureRefreshCookie(response)
        }

        return response
    }

    private fun captureRefreshCookie(response: Response) {
        response.headers(SET_COOKIE).forEach { setCookie ->

            val cookie = Cookie.parse(
                response.request.url,
                setCookie
            ) ?: return@forEach

            if (cookie.name == REFRESH_COOKIE_NAME) {
                AppLogger.d("Captured refresh cookie: ${cookie.value}")

                sessionTokenStore.saveRefreshToken(cookie.value)
            }
        }
    }

    private companion object {
        const val COOKIE = "Cookie"
        const val SET_COOKIE = "Set-Cookie"
        const val APP_JSON = "application/json"

        const val REFRESH_COOKIE_NAME = "kaidoc_rt"
    }
}