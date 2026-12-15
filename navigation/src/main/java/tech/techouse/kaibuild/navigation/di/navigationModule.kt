package tech.techouse.kaibuild.navigation.di

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.koin.dsl.module
import tech.techouse.kaibuild.navigation.navigator.Navigator
import tech.techouse.kaibuild.navigation.navigator.NavigatorImpl

val navigationModule =
    module {
        factory<Navigator> { (backStack: NavBackStack<NavKey>) ->
            NavigatorImpl(
                backStack = backStack,
            )
        }
    }