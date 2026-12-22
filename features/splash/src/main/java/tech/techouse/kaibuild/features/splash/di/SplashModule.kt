package tech.techouse.kaibuild.features.splash.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import tech.techouse.kaibuild.features.splash.presentation.SplashViewModel

val splashModule = module {
    viewModel {
        SplashViewModel(
            preferenceRepository = get()
        )
    }
}