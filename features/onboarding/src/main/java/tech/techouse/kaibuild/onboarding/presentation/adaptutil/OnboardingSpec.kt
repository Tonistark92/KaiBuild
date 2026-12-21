package tech.techouse.kaibuild.onboarding.presentation.adaptutil

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp

@Immutable
data class OnboardingSpec(
    val arrangement: OnboardingArrangement,
    val sheetShare: Float,
    val mediaPadding: Dp,
    val sheetContentMaxWidth: Dp,
)