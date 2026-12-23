package tech.techouse.kaibuild.auth.di

import org.koin.core.qualifier.named
import org.koin.dsl.module
import tech.techouse.kaibuild.auth.data.mapper.AuthenticatedUserMapper
import tech.techouse.kaibuild.auth.data.mapper.LoginChallengeMapper
import tech.techouse.kaibuild.auth.data.model.response.AuthenticatedUserDto
import tech.techouse.kaibuild.auth.data.model.response.LoginChallengeDto
import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.auth.domain.model.LoginChallenge
import tech.techouse.kaibuild.core.data.mapper.Mapper

internal const val LOGIN_CHALLENGE_MAPPER = "loginChallengeMapper"
internal const val AUTHENTICATED_USER_MAPPER = "authenticatedUserMapper"

val authMapperModule = module {

    single<Mapper<LoginChallengeDto, LoginChallenge, Unit>>(
        named(LOGIN_CHALLENGE_MAPPER)
    ) {
        LoginChallengeMapper()
    }

    single<Mapper<AuthenticatedUserDto, AuthenticatedUser, Unit>>(
        named(AUTHENTICATED_USER_MAPPER)
    ) {
        AuthenticatedUserMapper()
    }
}