package tech.techouse.kaibuild.navigation


import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import tech.techouse.kaibuild.auth.presentation.login.LoginRoute
import tech.techouse.kaibuild.designsystem.components.toolbar.ForgetPasswordNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.LoginNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.OTPNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.OnBoardingNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.PulseNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.SplashNavKey
import tech.techouse.kaibuild.features.splash.presentation.SplashScreen
import tech.techouse.kaibuild.navigation.compose.LocalNavigator
import tech.techouse.kaibuild.navigation.utils.ResultStore
import tech.techouse.kaibuild.onboarding.presentation.OnBoardingRoute

fun EntryProviderScope<NavKey>.appNavigationEntries(resultStore: ResultStore) {

    entry<SplashNavKey>(
        metadata = NavDisplay.transitionSpec {
            EnterTransition.None togetherWith ExitTransition.None
        } + NavDisplay.popTransitionSpec {
            EnterTransition.None togetherWith ExitTransition.None
        } + NavDisplay.predictivePopTransitionSpec { _ ->
            EnterTransition.None togetherWith ExitTransition.None
        },
    ) {
        val navigator = LocalNavigator.current
        SplashScreen(
            toLoginScreen = {
                navigator.navigateAndClearBackStack(LoginNavKey)
            },
            toOnBoardingScreen = {
                navigator.navigateAndClearBackStack(OnBoardingNavKey)
            },
            toPulseScreen = {
                navigator.navigateAndClearBackStack(PulseNavKey)
            }
        )
    }

    entry<OnBoardingNavKey> {
        val navigator = LocalNavigator.current
        OnBoardingRoute() { navigator.navigateAndClearBackStack(LoginNavKey) }

    }

    entry<LoginNavKey> {
        val navigator = LocalNavigator.current
        LoginRoute(toOTPRoute = {
            navigator.navigate(OTPNavKey)
        }, toForgotPasswordScreen = {
            navigator.navigate(ForgetPasswordNavKey)
        })
    }




    entry<PulseNavKey> {
        val navigator = LocalNavigator.current

    }

}