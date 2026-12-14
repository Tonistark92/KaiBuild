package tech.techouse.kaibuild.core.di

import tech.techouse.kaibuild.core.domain.util.coroutine.DefaultDispatcherProvider
import tech.techouse.kaibuild.core.domain.util.coroutine.DispatcherProvider
import org.koin.dsl.module

val coroutineModule =
    module {

        single<DispatcherProvider> {
            DefaultDispatcherProvider()
        }
    }