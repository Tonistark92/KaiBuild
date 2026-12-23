package tech.techouse.kaibuild.designsystem.foundations.motion

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween

fun <S> verticalSlideFadeSpec(
    enterMillis: Int = KaiBuildMotion.Short,
    exitMillis: Int = KaiBuildMotion.Quick,
    offsetFraction: Float = 0.5f,
    reverse: Boolean = false,
): AnimatedContentTransitionScope<S>.() -> ContentTransform = {

    val sign = if (reverse) -1 else 1

    (
            fadeIn(
                animationSpec = tween(
                    durationMillis = enterMillis,
                    delayMillis = exitMillis,
                    easing = KaiBuildMotion.Emphasized,),) +
                    slideInVertically(
                        animationSpec = tween(
                            durationMillis = enterMillis,
                            delayMillis = exitMillis,
                            easing = KaiBuildMotion.Emphasized,),) {
                        (it * offsetFraction).toInt() * sign }
            ).togetherWith(
            fadeOut(
                animationSpec = tween(
                    durationMillis = exitMillis,
                    easing = KaiBuildMotion.Emphasized,),) +
                    slideOutVertically(
                        animationSpec = tween(
                            durationMillis = exitMillis,
                            easing = KaiBuildMotion.Emphasized,),)
                    { -(it * offsetFraction).toInt() * sign },)
}

//AnimatedContent(
//targetState = count,
//transitionSpec = {
//    verticalSlideFadeSpec<Int>(reverse = targetState < initialState).invoke(this)
//},
//label = "counter",
//) { Text("$it") }

