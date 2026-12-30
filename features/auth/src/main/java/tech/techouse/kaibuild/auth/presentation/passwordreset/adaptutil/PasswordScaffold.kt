package tech.techouse.kaibuild.auth.presentation.passwordreset.adaptutil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun PasswordScaffold(
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(PasswordLayoutSpec) -> Unit,
) {
    val layout = LocalKaiLayout.current
    val spec = remember(layout) { layout.passwordSpec() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.background.screen)
            .windowInsetsPadding(WindowInsets.safeDrawing), // includes the keyboard
    ) {
        val height = maxHeight
        when (spec.arrangement) {
            PasswordArrangement.SingleColumn -> SingleColumn(spec, height, brand, header, footer, content)
            PasswordArrangement.Card -> CardArrangement(spec, height, brand, header, footer, content)
            PasswordArrangement.SplitPane -> SplitPane(spec, brand, header, footer, content)
        }
    }
}

/** Logo, header and fields at the top, button at the bottom. */
@Composable
private fun SingleColumn(
    spec: PasswordLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(PasswordLayoutSpec) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = spec.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minHeight)
                .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
        ) {
            brand()
            Spacer(Modifier.height(spacing.large))
            header()
            Spacer(Modifier.height(spacing.large))
            content(spec)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(spacing.large))
            footer()
        }
    }
}

/** Everything in one centered card. */
@Composable
private fun CardArrangement(
    spec: PasswordLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(PasswordLayoutSpec) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .heightIn(min = minHeight)
            .padding(horizontal = spec.horizontalPadding, vertical = spec.verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = spec.cardMaxWidth).fillMaxWidth(),
            shape = RoundedCornerShape(KaiBuildTheme.radius.small),
            color = KaiBuildTheme.colors.background.card,
            border = BorderStroke(1.dp, KaiBuildTheme.colors.border.default),
        ) {
            Column(
                modifier = Modifier.padding(spec.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                brand()
                Column(content = header)
                Column { content(spec) }
                Column(content = footer)
            }
        }
    }
}

/** Logo and header on the left, scrolling form and button on the right. */
@Composable
private fun SplitPane(
    spec: PasswordLayoutSpec,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(PasswordLayoutSpec) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val padding = PaddingValues(spec.horizontalPadding, spec.verticalPadding)

    Row(Modifier.fillMaxSize()) {
        Box(Modifier.weight(spec.brandShare).fillMaxHeight().padding(padding)) {
            Box(Modifier.align(Alignment.TopStart)) { brand() }
            Column(Modifier.align(Alignment.CenterStart), content = header)
        }
        Box(
            modifier = Modifier.weight(1f - spec.brandShare).fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .widthIn(max = spec.contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(padding),
            ) {
                content(spec)
                Spacer(Modifier.height(spacing.medium))
                footer()
            }
        }
    }
}