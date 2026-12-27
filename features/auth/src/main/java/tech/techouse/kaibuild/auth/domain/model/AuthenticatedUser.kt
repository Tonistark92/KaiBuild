package tech.techouse.kaibuild.auth.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthenticatedUser(
    val id: String,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val roles: List<String>,
    val programIds: List<String>,
    val projectIds: List<String>,
    val isActive: Boolean,
    val positionTitle: String?,
    val accessTokenExpiresAt: String,
)