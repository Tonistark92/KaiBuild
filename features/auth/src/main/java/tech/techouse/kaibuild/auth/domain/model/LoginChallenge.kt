package tech.techouse.kaibuild.auth.domain.model

import kotlinx.serialization.Serializable


@Serializable
data class LoginChallenge(
    val userId: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val roles: List<String>,
    val programIds: List<String>,
    val projectIds: List<String>,
    val isActive: Boolean,
    val requiresOtpVerification: Boolean,
)