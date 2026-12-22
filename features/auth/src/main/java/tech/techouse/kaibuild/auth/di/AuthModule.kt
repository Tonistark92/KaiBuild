package tech.techouse.kaibuild.auth.di

import org.koin.core.qualifier.named
import org.koin.dsl.module
import tech.techouse.kaibuild.auth.data.mapper.AuthenticatedUserMapper
import tech.techouse.kaibuild.auth.data.mapper.LoginChallengeMapper
import tech.techouse.kaibuild.auth.data.model.response.AuthenticatedUserDto
import tech.techouse.kaibuild.auth.data.model.response.LoginChallengeDto
import tech.techouse.kaibuild.auth.data.repo.AuthRepositoryImpl
import tech.techouse.kaibuild.auth.domain.model.AuthenticatedUser
import tech.techouse.kaibuild.auth.domain.model.LoginChallenge
import tech.techouse.kaibuild.auth.domain.repo.AuthRepository
import tech.techouse.kaibuild.auth.domain.usecase.LoginUseCase
import tech.techouse.kaibuild.auth.domain.usecase.VerifyOtpUseCase
import tech.techouse.kaibuild.core.data.mapper.Mapper

private const val LOGIN_CHALLENGE_MAPPER = "loginChallengeMapper"
private const val AUTHENTICATED_USER_MAPPER = "authenticatedUserMapper"

val authModule = module {

    single<Mapper<LoginChallengeDto, LoginChallenge, Unit>>(
        named(LOGIN_CHALLENGE_MAPPER),
    ) {
        LoginChallengeMapper()
    }

    single<Mapper<AuthenticatedUserDto, AuthenticatedUser, Unit>>(
        named(AUTHENTICATED_USER_MAPPER),
    ) {
        AuthenticatedUserMapper()
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            network = get(),
            loginChallengeMapper = get(named(LOGIN_CHALLENGE_MAPPER)),
            authenticatedUserMapper = get(named(AUTHENTICATED_USER_MAPPER)),
            tokenStore = get(),
        )
    }

    factory {
        LoginUseCase(
            repository = get(),
            errorHandler = get(),
            dispatchers = get(),
        )
    }

    factory {
        VerifyOtpUseCase(
            repository = get(),
            errorHandler = get(),
            dispatchers = get(),
        )
    }
}