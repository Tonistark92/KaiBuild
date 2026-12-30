package tech.techouse.kaibuild.navigation


import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import tech.techouse.kaibuild.auth.presentation.forgetpassword.ForgetPasswordRoute
import tech.techouse.kaibuild.auth.presentation.login.LoginRoute
import tech.techouse.kaibuild.auth.presentation.otp.OtpRoute
import tech.techouse.kaibuild.auth.presentation.passwordreset.ResetPasswordRoute
import tech.techouse.kaibuild.core.domain.model.UserRole
import tech.techouse.kaibuild.designsystem.components.adaptive.toShell
import tech.techouse.kaibuild.designsystem.components.toolbar.ForgetPasswordNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.LoginNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.OTPNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.OnBoardingNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.PulseNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.ResetPasswordNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.SplashNavKey
import tech.techouse.kaibuild.features.splash.presentation.SplashScreen
import tech.techouse.kaibuild.navigation.compose.LocalNavigator
import tech.techouse.kaibuild.navigation.navigator.Navigator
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
            },
            toHome = { roles -> navigator.openHome(roles) },
        )
    }

    entry<OnBoardingNavKey> {
        val navigator = LocalNavigator.current
        OnBoardingRoute() { navigator.navigateAndClearBackStack(LoginNavKey) }
//        AnimationScreenTest()
    }

    entry<LoginNavKey> {
        val navigator = LocalNavigator.current

        LoginRoute(
            toOTPRoute = { userId, email ->
                navigator.navigate(
                    OTPNavKey(
                        userId = userId,
                        email = email,
                    ),
                )
            },
            toForgotPasswordScreen = {
                navigator.navigate(ForgetPasswordNavKey)
            },
        )
    }

    entry<OTPNavKey> { key ->
        val navigator = LocalNavigator.current

        OtpRoute(
            userId = key.userId,
            email = key.email,
            toForceResetPassword = {
                navigator.navigate(ResetPasswordNavKey)
            },
        )
    }


    entry<ResetPasswordNavKey> {
        val navigator = LocalNavigator.current
        ResetPasswordRoute(
            onPasswordUpdated = { navigator.navigateAndClearBackStack(LoginNavKey) },
        )
    }

    entry<ForgetPasswordNavKey> {
        val navigator = LocalNavigator.current
        ForgetPasswordRoute(onPasswordSent = { navigator.popBackStack() })
    }

    entry<PulseNavKey> {
        val navigator = LocalNavigator.current
//        PulseRoute(
//            onProfileClick = { navigator.navigate(ProfileNavKey) },
//            onNotificationClick = { navigator.navigate(NotificationsNavKey) },
//        )
    }

}

fun Navigator.openHome(roles: Set<UserRole>) {
    // No supported role goes back to login
    navigateAndClearBackStack(roles.toShell()?.home ?: LoginNavKey)
}