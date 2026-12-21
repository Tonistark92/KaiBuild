package tech.techouse.kaibuild.onboarding.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import tech.techouse.kaibuild.onboarding.presentation.OnBoardingViewModel

val onBoardingModule = module {
    viewModel {
        OnBoardingViewModel()
    }
}