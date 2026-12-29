package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// An interface, not a sealed class, so feature modules can declare their own keys.
interface NavScreen : NavKey {
    val topBarState: TopBarState get() = TopBarState.Hidden
    val hasTopPadding: Boolean get() = true
    val hasBottomPadding: Boolean get() = true
}

// Full screen destinations
interface FullScreen : NavScreen {
    override val hasTopPadding get() = false
    override val hasBottomPadding get() = false
}

// Top level tabs: the route draws HomeAppBar itself, which handles the status bar inset.
interface HomeScreen : NavScreen {
    override val hasTopPadding get() = false
}

@Serializable object SplashNavKey : FullScreen
@Serializable object OnBoardingNavKey : NavScreen
@Serializable object LoginNavKey : NavScreen
@Serializable data class OTPNavKey(val userId: String, val email: String) : NavScreen
@Serializable object SignUpNavKey : NavScreen
@Serializable object ForceForgetPasswordNavKey : NavScreen
@Serializable object ForgetPasswordNavKey : NavScreen
@Serializable object ResetPasswordNavKey : NavScreen

// Admin (move to the admin feature modules)
@Serializable object MyTasksNavKey : HomeScreen
@Serializable object TeamTasksNavKey : HomeScreen
@Serializable object DocumentsNavKey : HomeScreen

// Executive (move to the executive feature modules)
@Serializable object PulseNavKey : HomeScreen
@Serializable object ReportsNavKey : HomeScreen

@Serializable
data class ProjectDetailsNavKey(val name: String, val contractor: String) : NavScreen {
    override val topBarState: TopBarState
        get() = TopBarState.Back(title = name, subtitle = contractor)
}
