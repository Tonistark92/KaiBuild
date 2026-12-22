package tech.techouse.kaibuild.core.data.datasource.remote.request


enum class RequestContractType {
    HEADERS,
    QUERIES,
    BODY,
}


object NetworkHeaders {

    // Authentication
    const val AUTHORIZATION = "Authorization"
    const val BEARER = "Bearer"
    const val NO_AUTH = "No-Auth"

    // Content negotiation
    const val CONTENT_TYPE = "Content-Type"
    const val ACCEPT = "Accept"
    const val ACCEPT_LANGUAGE = "Accept-Language"
    const val ACCEPT_ENCODING = "Accept-Encoding"

    // Request metadata
    const val USER_AGENT = "User-Agent"
    const val CACHE_CONTROL = "Cache-Control"
    const val PRAGMA = "Pragma"

    // Custom headers
    const val X_REQUEST_ID = "X-Request-ID"
    const val X_CORRELATION_ID = "X-Correlation-ID"


    const val USE_REFRESH_COOKIE = "X-Use-Refresh-Cookie"
    const val CAPTURE_REFRESH_COOKIE = "X-Capture-Refresh-Cookie"
}
fun noAuthHeaders(): HashMap<String, Any> =
    hashMapOf(
        NetworkHeaders.NO_AUTH to "true"
    )