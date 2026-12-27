package tech.techouse.kaibuild.auth.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import tech.techouse.kaibuild.auth.presentation.login.LoginViewModel
import tech.techouse.kaibuild.auth.presentation.otp.OtpViewModel

val authPresentationModule = module {

    viewModel {
        LoginViewModel(
            loginUseCase = get(),
        )
    }

    viewModel {
        OtpViewModel(
            verifyOtpUseCase = get(),
            resendOtpUseCase = get(),
        )
    }
}