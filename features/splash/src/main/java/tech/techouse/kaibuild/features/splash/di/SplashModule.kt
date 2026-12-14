package tech.techouse.kaibuild.features.splash.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import tech.techouse.kaibuild.features.splash.SplashViewModel

val splashModule = module {
    viewModel {
        SplashViewModel(
            preferenceRepository = get()
        )
    }
}