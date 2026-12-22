package tech.techouse.kaibuild.auth.data.mapper

import tech.techouse.kaibuild.auth.data.model.response.AuthenticatedUserDto
import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.core.data.mapper.Mapper

class AuthenticatedUserMapper :
    Mapper<AuthenticatedUserDto, AuthenticatedUser, Unit>() {

    override fun dtoToDomain(model: AuthenticatedUserDto) =
        AuthenticatedUser(
            id = model.id,
            username = model.username,
            email = model.email,
            firstName = model.firstName,
            lastName = model.lastName,
            roles = model.roles,
            programIds = model.programIds,
            projectIds = model.projectIds,
            isActive = model.isActive,
            positionTitle = model.positionTitle,
            accessTokenExpiresAt = model.accessTokenExpiresAt,
        )
}