package tech.techouse.kaibuild.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import tech.techouse.kaibuild.main.MainViewModel
import tech.techouse.kaibuild.core.presentation.base.UIRepo

val mainModule = module {
    viewModel {
        MainViewModel(
            uiRepo = get<UIRepo>()
        )
    }
}