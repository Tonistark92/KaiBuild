package tech.techouse.kaibuild.designsystem.foundations.motion


import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Easing

object KaiBuildMotion {
    const val Quick = 90
    const val Short = 220
    const val Medium = 350
    const val Long = 1100

    const val Enter = 350
    const val Exit = 250

    val Emphasized: Easing = FastOutSlowInEasing
    val Standard: Easing = LinearOutSlowInEasing
}