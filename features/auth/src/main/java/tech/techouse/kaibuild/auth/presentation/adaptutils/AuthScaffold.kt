package tech.techouse.kaibuild.auth.presentation.adaptutils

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
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.foundations.layout.kaiWindowClassOf
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme


@Composable
fun AuthScaffold(
    modifier: Modifier = Modifier,
    brand: @Composable () -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.background.screen)
            // bars and cutouts, but NOT the keyboard: the layout choice must not flip while typing
            .windowInsetsPadding(WindowInsets.safeDrawing.exclude(WindowInsets.ime)),
    ) {
        val spec = formLayoutSpec(kaiWindowClassOf(maxWidth, maxHeight), KaiBuildTheme.spacing)

        Box(Modifier.fillMaxSize().imePadding()) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val visibleHeight = maxHeight // shrinks when the keyboard opens

                when (spec.arrangement) {
                    FormArrangement.SingleColumn ->
                        SingleColumnLayout(spec, visibleHeight, brand, footer, content)
                    FormArrangement.Card ->
                        CardLayout(spec, visibleHeight, brand, footer, content)
                    FormArrangement.SplitPane ->
                        SplitPaneLayout(spec, brand, footer, content)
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
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = spec.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minHeight) // fills the screen, grows past it if needed
                .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                brand()
                Spacer(Modifier.height(spacing.large))
                content()
            }
            Column(
                modifier = Modifier.padding(top = spacing.large),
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
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val colors = KaiBuildTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = minHeight)
            .padding(spec.verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = spec.contentMaxWidth + spec.horizontalPadding * 2),
            shape = RoundedCornerShape(spacing.extraLarge),
            color = colors.background.card,
            border = BorderStroke(1.dp, colors.border.default),
        ) {
            Column(Modifier.padding(spec.horizontalPadding)) {
                brand()
                Spacer(Modifier.height(spacing.large))
                content()
                Spacer(Modifier.height(spacing.large))
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small), content = footer)
            }
        }
    }
}

@Composable
private fun SplitPaneLayout(
    spec: FormLayoutSpec,
    brand: @Composable () -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Row(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.weight(spec.brandShare).fillMaxHeight(),
            contentAlignment = Alignment.TopStart,
        ) { brand() }

        // Centered when it fits, scrolls when it doesn't
        Box(
            modifier = Modifier.weight(1f - spec.brandShare).fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = spec.contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
            ) {
                content()
                Spacer(Modifier.height(spacing.large))
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small), content = footer)
            }
        }
    }
}