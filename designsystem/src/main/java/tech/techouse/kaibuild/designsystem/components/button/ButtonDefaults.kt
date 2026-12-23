package tech.techouse.kaibuild.designsystem.components.button

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Immutable
data class KaiButtonColors(
    val container: Color,
    val content: Color,
    val pressedContainer: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
    val border: Color? = null,          // null = no border
    val disabledBorder: Color? = null,
)

object KaiButtonDefaults {
    @Composable
    fun primary(): KaiButtonColors {
        val a = KaiBuildTheme.colors.action
        return KaiButtonColors(
            container = a.primary,
            content = a.onPrimary,
            pressedContainer = a.primaryPressed,
            disabledContainer = a.disabledContainer,
            disabledContent = a.onDisabled,
        )
    }

    /** Neutral outline, like "View transmittals" and "View tasks" in your designs. */
    @Composable
    fun outlined(): KaiButtonColors {
        val c = KaiBuildTheme.colors
        return KaiButtonColors(
            container = Color.Transparent,
            content = c.text.heading,
            pressedContainer = c.background.surfaceVariant,
            disabledContainer = Color.Transparent,
            disabledContent = c.action.onDisabled,
            border = c.border.default,
            disabledBorder = c.border.subtle,
        )
    }
}


enum class ButtonContentTransition { None, Fade, SlideUp, SlideHorizontal }

@Immutable
data class KaiButtonMotion(
    val color: FiniteAnimationSpec<Color>,
    val loading: FiniteAnimationSpec<Float>,
    val text: ButtonContentTransition = ButtonContentTransition.Fade,
    val icon: ButtonContentTransition = ButtonContentTransition.Fade,
)

object KaiButtonMotionDefaults {
    fun standard() = KaiButtonMotion(
        color = tween(KaiBuildMotion.Quick),
        loading = tween(KaiBuildMotion.Short),
    )

    fun instant() = KaiButtonMotion(
        color = tween(0),
        loading = tween(0),
        text = ButtonContentTransition.None,
        icon = ButtonContentTransition.None,
    )
}