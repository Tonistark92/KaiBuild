package tech.techouse.kaibuild.onboarding.presentation.adaptutil

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import tech.techouse.kaibuild.designsystem.foundations.layout.KaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.foundations.layout.rememberKaiBuildWidthClass
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun rememberOnboardingSpec(): OnboardingSpec {
    val configuration = LocalConfiguration.current
    val widthClass = rememberKaiBuildWidthClass()
    val spacing = KaiBuildTheme.spacing

    val isLandscape =
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    return when {
        isLandscape -> onboardingLandscapeSpec(spacing)

        widthClass == KaiBuildWidthClass.Medium ||
                widthClass == KaiBuildWidthClass.Expanded ->
            onboardingTabletPortraitSpec(spacing)

        else -> onboardingPhoneSpec(spacing)
    }
}