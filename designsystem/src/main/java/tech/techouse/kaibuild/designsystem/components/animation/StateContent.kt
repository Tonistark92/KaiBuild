package tech.techouse.kaibuild.designsystem.components.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import kotlin.time.Duration.Companion.milliseconds

// ---- Transitions: the old content leaves first, then the new one enters ----

private fun <T> enterSpec() = tween<T>(
    durationMillis = KaiBuildMotion.Medium,
    delayMillis = KaiBuildMotion.Quick,
    easing = KaiBuildMotion.Emphasized,
)

/** Between screens, used by NavDisplay. */
fun kaiScreenTransition(): ContentTransform =
    fadeIn(enterSpec()) togetherWith fadeOut(tween(KaiBuildMotion.Quick))

/** Between states inside a screen: fade, rise and resize. */
fun kaiStateTransition(): ContentTransform =
    ContentTransform(
        targetContentEnter = fadeIn(enterSpec()) +
                slideInVertically(enterSpec()) { it / 10 },
        initialContentExit = fadeOut(tween(KaiBuildMotion.Quick)),
        sizeTransform = SizeTransform(clip = false),
    )

// ---- Components ----

/** Animates when contentKey changes. */
@Composable
fun <S> StateContent(
    state: S,
    label: String,
    modifier: Modifier = Modifier,
    contentKey: (S) -> Any? = { it },
    content: @Composable AnimatedContentScope.(S) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = { kaiStateTransition() },
        contentKey = contentKey,
        label = label,
        content = content,
    )
}

/** Expands when value appears, and keeps the last value while collapsing. */
@Composable
fun <T : Any> AnimatedPresence(
    value: T?,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    var last by remember { mutableStateOf(value) }
    SideEffect { if (value != null) last = value }

    AnimatedVisibility(
        visible = value != null,
        modifier = modifier,
        enter = fadeIn(tween(KaiBuildMotion.Medium)) +
                expandVertically(tween(KaiBuildMotion.Medium)),
        exit = fadeOut(tween(KaiBuildMotion.Short)) +
                shrinkVertically(tween(KaiBuildMotion.Short)),
    ) {
        (value ?: last)?.let { content(it) }
    }
}

// ---- Modifiers ----

/** Fade and rise on first appearance. Index staggers the pieces. */
@Composable
fun Modifier.screenEntrance(index: Int, stepMillis: Int = 70): Modifier {
    val inPreview = LocalInspectionMode.current
    var played by rememberSaveable { mutableStateOf(inPreview) }
    val progress = remember { Animatable(if (played) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!played) {
            delay((index * stepMillis).milliseconds)
            progress.animateTo(1f, tween(450, easing = KaiBuildMotion.Emphasized))
            played = true
        }
    }

    // Read in the draw phase only: no recomposition while animating
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 20.dp.toPx()
    }
}