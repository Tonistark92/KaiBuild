package tech.techouse.kaibuild.auth.di

import org.koin.dsl.module
import tech.techouse.kaibuild.auth.domain.usecase.LoginUseCase
import tech.techouse.kaibuild.auth.domain.usecase.VerifyOtpUseCase

val authDomainModule = module {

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