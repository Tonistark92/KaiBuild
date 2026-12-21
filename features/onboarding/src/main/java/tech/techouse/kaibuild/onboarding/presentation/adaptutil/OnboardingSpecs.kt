package tech.techouse.kaibuild.onboarding.presentation.adaptutil

import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.spacing.KaiBuildSpacing

internal fun onboardingPhoneSpec(
    spacing: KaiBuildSpacing,
) = OnboardingSpec(
    arrangement = OnboardingArrangement.Stacked,
    sheetShare = 0.38f,
    mediaPadding = spacing.large,
    sheetContentMaxWidth = 480.dp,
)

internal fun onboardingTabletPortraitSpec(
    spacing: KaiBuildSpacing,
) = OnboardingSpec(
    arrangement = OnboardingArrangement.Stacked,
    sheetShare = 0.30f,
    mediaPadding = spacing.huge,
    sheetContentMaxWidth = 520.dp,
)

internal fun onboardingLandscapeSpec(
    spacing: KaiBuildSpacing,
) = OnboardingSpec(
    arrangement = OnboardingArrangement.SideBySide,
    sheetShare = 0.42f,
    mediaPadding = spacing.extraLarge,
    sheetContentMaxWidth = 480.dp,
)