
package tech.techouse.kaibuild.auth.presentation.forgetpassword.adaptutil

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
fun ForgetPasswordScaffold(
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(ForgetPasswordLayoutSpec) -> Unit,
) {
    val layout = LocalKaiLayout.current
    val spec = remember(layout) {
        layout.forgetPasswordSpec()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.background.screen)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        val availableHeight = maxHeight

        when (spec.arrangement) {
            ForgetPasswordArrangement.SingleColumn -> {
                SingleColumn(
                    spec = spec,
                    minHeight = availableHeight,
                    brand = brand,
                    header = header,
                    footer = footer,
                    content = content,
                )
            }

            ForgetPasswordArrangement.Card -> {
                CardArrangement(
                    spec = spec,
                    minHeight = availableHeight,
                    brand = brand,
                    header = header,
                    footer = footer,
                    content = content,
                )
            }

            ForgetPasswordArrangement.SplitPane -> {
                SplitPane(
                    spec = spec,
                    brand = brand,
                    header = header,
                    footer = footer,
                    content = content,
                )
            }
        }
    }
}

/**
 * Logo, header and form scroll together.
 * Footer stays at the bottom when the available height permits.
 */
@Composable
private fun SingleColumn(
    spec: ForgetPasswordLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(ForgetPasswordLayoutSpec) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = spec.contentMaxWidth)
            .fillMaxWidth()
            .padding(
                horizontal = spec.horizontalPadding,
                vertical = spec.verticalPadding,
            ),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            brand()

            Spacer(Modifier.height(spacing.large))

            header()

            Spacer(Modifier.height(spacing.large))

            content(spec)
        }

        Spacer(Modifier.height(spacing.large))

        Column(
            modifier = Modifier.fillMaxWidth(),
            content = footer,
        )
    }
}

/**
 * Everything in one centered card.
 */
@Composable
private fun CardArrangement(
    spec: ForgetPasswordLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(ForgetPasswordLayoutSpec) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .heightIn(min = minHeight)
            .padding(
                horizontal = spec.horizontalPadding,
                vertical = spec.verticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = spec.cardMaxWidth)
                .fillMaxWidth(),
            shape = RoundedCornerShape(KaiBuildTheme.radius.small),
            color = KaiBuildTheme.colors.background.card,
            border = BorderStroke(
                1.dp,
                KaiBuildTheme.colors.border.default,
            ),
        ) {
            Column(
                modifier = Modifier.padding(spec.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                brand()

                Column(content = header)

                Column {
                    content(spec)
                }

                Column(content = footer)
            }
        }
    }
}

/**
 * Logo and header on the left.
 * Scrollable form and footer on the right.
 */
@Composable
private fun SplitPane(
    spec: ForgetPasswordLayoutSpec,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.(ForgetPasswordLayoutSpec) -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val padding = PaddingValues(
        horizontal = spec.horizontalPadding,
        vertical = spec.verticalPadding,
    )

    Row(
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .weight(spec.brandShare)
                .fillMaxHeight()
                .padding(padding),
        ) {
            Box(
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                brand()
            }

            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                content = header,
            )
        }

        Box(
            modifier = Modifier
                .weight(1f - spec.brandShare)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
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
