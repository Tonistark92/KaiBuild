package tech.techouse.kaibuild.onboarding.presentation.adaptutil

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

enum class OnboardingArrangement {
    Stacked,
    SideBySide,
}



@Composable
fun OnboardingArrangement.sheetShape(): RoundedCornerShape {
    val spacing = KaiBuildTheme.spacing

    return when (this) {
        OnboardingArrangement.Stacked -> RoundedCornerShape(
            topStart = spacing.extraLarge,
            topEnd = spacing.medium,
        )

        OnboardingArrangement.SideBySide -> RoundedCornerShape(
            topStart = spacing.extraLarge,
            bottomStart = spacing.medium,
        )
    }
}

fun OnboardingArrangement.shadowOffset(
    direction: LayoutDirection,
): DpOffset =
    when (this) {
        OnboardingArrangement.Stacked ->
            DpOffset(0.dp, (-10).dp)

        OnboardingArrangement.SideBySide ->
            DpOffset(
                x = if (direction == LayoutDirection.Ltr) (-10).dp else 10.dp,
                y = 0.dp,
            )
    }