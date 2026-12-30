package tech.techouse.kaibuild.auth.di


import org.koin.core.qualifier.named
import org.koin.dsl.module
import tech.techouse.kaibuild.auth.data.repo.AuthRepositoryImpl
import tech.techouse.kaibuild.auth.domain.repo.AuthRepository

val authDataModule = module {

    single<AuthRepository> {
        AuthRepositoryImpl(
            network = get(),
            loginChallengeMapper = get(named(LOGIN_CHALLENGE_MAPPER)),
            authenticatedUserMapper = get(named(AUTHENTICATED_USER_MAPPER)),
            operationMapper = get(named("operationMapper")),
            sessionTokenStore = get(),
        )
    }
}