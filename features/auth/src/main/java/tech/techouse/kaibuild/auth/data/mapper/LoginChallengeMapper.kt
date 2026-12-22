package tech.techouse.kaibuild.auth.data.mapper


import tech.techouse.kaibuild.auth.data.model.response.LoginChallengeDto
import tech.techouse.kaibuild.auth.domain.model.LoginChallenge
import tech.techouse.kaibuild.core.data.mapper.Mapper

class LoginChallengeMapper :
    Mapper<LoginChallengeDto, LoginChallenge, Unit>() {

    override fun dtoToDomain(model: LoginChallengeDto) =
        LoginChallenge(
            userId = model.userId,
            email = model.email,
            firstName = model.firstName,
            lastName = model.lastName,
            roles = model.roles,
            programIds = model.programIds,
            projectIds = model.projectIds,
            isActive = model.isActive,
            requiresOtpVerification = model.requiresOtpVerification,
        )
}

