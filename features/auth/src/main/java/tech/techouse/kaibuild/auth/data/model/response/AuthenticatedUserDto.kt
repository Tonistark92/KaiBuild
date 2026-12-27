package tech.techouse.kaibuild.auth.data.model.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class AuthenticatedUserDto(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("username")
    val username: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("firstName")
    val firstName: String = "",

    @SerializedName("lastName")
    val lastName: String = "",

    @SerializedName("token")
    val token: String = "",

    @SerializedName("roles")
    val roles: List<String> = emptyList(),

    @SerializedName("programIds")
    val programIds: List<String> = emptyList(),

    @SerializedName("projectIds")
    val projectIds: List<String> = emptyList(),

    @SerializedName("isActive")
    val isActive: Boolean = false,

    @SerializedName("positionTitle")
    val positionTitle: String? = null,

    @SerializedName("requiresOtpVerification")
    val requiresOtpVerification: Boolean = false,

    @SerializedName("accessTokenExpiresAt")
    val accessTokenExpiresAt: String = "",
)