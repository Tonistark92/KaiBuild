package tech.techouse.kaibuild.auth.presentation.adaptutils

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.auth.presentation.login.contracts.LoginPhase
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.foundations.motion.KaiBuildMotion
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme


@Composable
fun AuthScaffold(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    centerContent: Boolean = false,
    brand: @Composable () -> Unit = {},
    header: @Composable ColumnScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val layout = LocalKaiLayout.current
    val spec = remember(layout) { layout.formSpec() }

    val safeArea = WindowInsets.safeDrawing.exclude(WindowInsets.ime)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.background.screen),
    ) {
        topBar?.invoke() // handles the status bar inset itself

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(
                    if (topBar == null) safeArea
                    else safeArea.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
                .imePadding(),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val visibleHeight = maxHeight

                when (spec.arrangement) {
                    FormArrangement.SingleColumn ->
                        SingleColumnLayout(
                            spec,
                            visibleHeight,
                            brand,
                            header,
                            footer,
                            content,
                            centerContent
                        )

                    FormArrangement.Card ->
                        CardLayout(spec, visibleHeight, brand, header, footer, content)

                    FormArrangement.SplitPane ->
                        SplitPaneLayout(spec, brand, header, footer, content)
                }
            }
        }
    }
}

@Composable
private fun SingleColumnLayout(
    spec: FormLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    centerContent: Boolean,
) {
    val spacing = KaiBuildTheme.spacing
    val centering by animateFloatAsState(
        targetValue = if (centerContent) 1f else 0f,
        animationSpec = tween(
            durationMillis = 450,
            delayMillis = KaiBuildMotion.Quick, // wait for the old content to fade out
            easing = KaiBuildMotion.Emphasized,
        ),
        label = "centering",
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = spec.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minHeight)
                .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
        ) {
            brand()
            Spacer(Modifier.height(spacing.large)) // header never touches the logo

            if (centering > 0f) Spacer(Modifier.weight(centering)) // weight must be above 0
            // Header and content move together
            Column(content = header)
            Spacer(Modifier.height(spacing.large))
            content()

            Spacer(Modifier.weight(1f)) // pushes the footer to the bottom
            Spacer(Modifier.height(spacing.large))

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                content = footer,
            )
        }
    }
}

@Composable
private fun CardLayout(
    spec: FormLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val colors = KaiBuildTheme.colors
    val cardShape = RoundedCornerShape(spacing.extraLarge)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = minHeight)
            .padding(vertical = spec.verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        val cardWidth = (maxWidth * spec.cardWidthFraction)
            .coerceIn(spec.cardMinWidth, spec.cardMaxWidth)
            .coerceAtMost(maxWidth)

        Surface(
            modifier = Modifier
                .width(cardWidth)
                .dropShadow(
                    shape = cardShape,
                    shadow = Shadow(
                        radius = spacing.large,
                        spread = 0.dp,
                        color = colors.static.black.copy(alpha = 0.12f),
                        offset = DpOffset(0.dp, spacing.extraSmall),
                    ),
                ),
            shape = cardShape,
            color = colors.background.card,
            border = BorderStroke(1.dp, colors.border.default),
        ) {
            Column(Modifier.padding(spec.horizontalPadding)) {
                brand()
                Spacer(Modifier.height(spacing.large))
                Column(content = header)
                Spacer(Modifier.height(spacing.large))
                content()
                Spacer(Modifier.height(spacing.large))
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small), content = footer)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SplitPaneLayout(
    spec: FormLayoutSpec,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val imeVisible = WindowInsets.isImeVisible

    Row(Modifier.fillMaxSize()) {

        // Left: logo at the top, title and subtitle centered in the pane
        Box(
            modifier = Modifier
                .weight(spec.brandShare)
                .fillMaxHeight()
                .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
        ) {
            Box(Modifier.align(Alignment.TopStart)) { brand() }
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                content = header,
            )
        }

        // Right: fields in the middle, button pinned at the bottom
        Column(
            modifier = Modifier
                .weight(1f - spec.brandShare)
                .fillMaxHeight()
                .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoxWithConstraints(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val paneHeight = maxHeight

                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = spec.contentMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = paneHeight), // centered when short, scrolls when tall
                    verticalArrangement = Arrangement.Center,
                ) {
                    content()

                    // With the keyboard open there's almost no height left,
                    // so the footer joins the scrolling content instead of taking space
                    if (imeVisible) {
                        Spacer(Modifier.height(spacing.medium))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(spacing.small),
                            content = footer,
                        )
                    }
                }
            }

            if (!imeVisible) {
                Spacer(Modifier.height(spacing.small))
                Column(
                    modifier = Modifier
                        .widthIn(max = spec.contentMaxWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                    content = footer,
                )
            }
        }
    }
}


