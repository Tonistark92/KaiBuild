package tech.techouse.kaibuild.core.data.model.auth

import com.google.gson.annotations.SerializedName

data class RefreshResponse(
    @SerializedName("token")
    val token: String = "",

    @SerializedName("accessTokenExpiresAt")
    val accessTokenExpiresAt: String = "",
)