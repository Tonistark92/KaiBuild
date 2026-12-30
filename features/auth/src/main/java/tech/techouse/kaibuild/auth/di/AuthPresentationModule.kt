package tech.techouse.kaibuild.auth.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import tech.techouse.kaibuild.auth.presentation.forgetpassword.ForgetPasswordViewModel
import tech.techouse.kaibuild.auth.presentation.login.LoginViewModel
import tech.techouse.kaibuild.auth.presentation.otp.OtpViewModel
import tech.techouse.kaibuild.auth.presentation.passwordreset.ResetPasswordViewModel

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
    viewModelOf(::ResetPasswordViewModel)
    viewModelOf(::ForgetPasswordViewModel)
}