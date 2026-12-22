package tech.techouse.kaibuild.core.data.datasource.remote.auth


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import tech.techouse.kaibuild.core.data.datasource.remote.request.NetworkHeaders

//interface AuthRefreshApi {
//    // PLACEHOLDER: replace path / body / response with the real KaiBuild backend contract.
//    // Blocking Call on purpose: an OkHttp Authenticator runs on an OkHttp thread.
//    // If the backend wraps the answer in BaseResponse, return Call<BaseResponse<RefreshResponse>>
//    // and read body()?.data in TokenAuthenticator.
//    @Headers("X-No-Auth: true")
//    @POST("auth/refresh")
//    fun refresh(
//        @Body body: RefreshRequest,
//    ): Call<RefreshResponse>
//}
//
//// kotlinx converter is used, so these need @Serializable and @SerialName (not Gson annotations).
//@Serializable
//data class RefreshRequest(
//    @SerialName("refresh_token") val refreshToken: String,
//)
//
//@Serializable
//data class RefreshResponse(
//    @SerialName("access_token") val accessToken: String,
//    @SerialName("refresh_token") val refreshToken: String? = null,
//)



import tech.techouse.kaibuild.core.data.model.auth.RefreshResponse
import tech.techouse.kaibuild.core.data.model.base.BaseResponse

interface AuthRefreshApi {

    @Headers(
        "${NetworkHeaders.NO_AUTH}: true",
        "${NetworkHeaders.USE_REFRESH_COOKIE}: true",
        "${NetworkHeaders.CAPTURE_REFRESH_COOKIE}: true",
    )
    @POST("auth/refresh")
    fun refresh(): Call<BaseResponse<RefreshResponse>>
}