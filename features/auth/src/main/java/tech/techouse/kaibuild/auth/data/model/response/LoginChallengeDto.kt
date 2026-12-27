package tech.techouse.kaibuild.auth.data.model.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class LoginChallengeDto(
    @SerializedName("userId")
    val userId: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("firstName")
    val firstName: String = "",

    @SerializedName("lastName")
    val lastName: String = "",

    @SerializedName("roles")
    val roles: List<String> = emptyList(),

    @SerializedName("programIds")
    val programIds: List<String> = emptyList(),

    @SerializedName("projectIds")
    val projectIds: List<String> = emptyList(),

    @SerializedName("isActive")
    val isActive: Boolean = false,

    @SerializedName("requiresOtpVerification")
    val requiresOtpVerification: Boolean = true,
)