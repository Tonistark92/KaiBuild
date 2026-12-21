package tech.techouse.kaibuild.navigation


import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.EntryProviderScope
import tech.techouse.kaibuild.features.splash.SplashScreen
import tech.techouse.kaibuild.navigation.compose.LocalNavigator
import tech.techouse.kaibuild.designsystem.components.toolbar.HomeNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.LoginNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.OnBoardingNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.SplashNavKey
import tech.techouse.kaibuild.navigation.utils.ResultStore
import tech.techouse.kaibuild.onboarding.presentation.OnBoardingRoute

fun EntryProviderScope<NavKey>.appNavigationEntries(resultStore: ResultStore) {

    entry<SplashNavKey> {
        val navigator = LocalNavigator.current
        SplashScreen(
            toLoginScreen = {
                navigator.navigateAndClearBackStack(LoginNavKey)
            },
            toOnBoardingScreen = {
                navigator.navigate(OnBoardingNavKey)
            },
            toHomeScreen = {
                navigator.navigate(HomeNavKey)
            }
        )
    }

    entry<OnBoardingNavKey> {
        val navigator = LocalNavigator.current
        OnBoardingRoute() { navigator.navigate(LoginNavKey) }

    }

    entry<LoginNavKey> {
        val navigator = LocalNavigator.current
    }




    entry<HomeNavKey> {
        val navigator = LocalNavigator.current

    }

}