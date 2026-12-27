package tech.techouse.kaibuild.auth.presentation.otp.adaptutils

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
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.adaptive.LocalKaiLayout
import tech.techouse.kaibuild.designsystem.components.adaptive.ProvideKaiLayout
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

/**
 * Slots:
 *  - brand:   logo, pinned to the top-start
 *  - header:  title + description
 *  - content: the OTP field, timer, notices, resend row (vertically centered)
 *  - footer:  primary action(s), pinned to the bottom
 */
@Composable
fun OtpScaffold(
    modifier: Modifier = Modifier,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
) {
    val layout = LocalKaiLayout.current
    val spec = remember(layout) { layout.otpSpec() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.background.screen)
            // The IME is excluded here and consumed by imePadding() below, so the
            // content resizes above the keyboard instead of being double-padded.
            .windowInsetsPadding(WindowInsets.safeDrawing.exclude(WindowInsets.ime))
            .imePadding(),
    ) {
        // The only BoxWithConstraints we need: it tells the layouts how tall the visible area is.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val availableHeight = maxHeight

            when (spec.arrangement) {
                OtpArrangement.SingleColumn -> OtpSingleColumnLayout(
                    spec = spec,
                    minHeight = availableHeight,
                    brand = brand,
                    header = header,
                    content = content,
                    footer = footer,
                )

                OtpArrangement.Card -> OtpCardLayout(
                    spec = spec,
                    minHeight = availableHeight,
                    brand = brand,
                    header = header,
                    content = content,
                    footer = footer,
                )

                OtpArrangement.SplitPane -> OtpSplitPaneLayout(
                    spec = spec,
                    brand = brand,
                    header = header,
                    content = content,
                    footer = footer,
                )
            }
        }
    }
}

/**
 * Phone layout, three zones:
 *
 *   [ brand ]            pinned to the top
 *   [ header + content ] centered in the space between brand and footer
 *   [ footer ]           pinned to the bottom
 *
 * Arrangement.SpaceBetween with three children gives equal gaps above and below the middle one.
 * We can't use Modifier.weight(1f) here: inside verticalScroll the height is unbounded, so
 * weights are ignored. heightIn(min = visible height) + SpaceBetween works in both cases:
 *  - enough room: zones spread out, content centered
 *  - keyboard open / small window / large font: zones stack and the column scrolls
 */
@Composable
private fun OtpSingleColumnLayout(
    spec: OtpLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = spec.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = minHeight)
                .padding(
                    horizontal = spec.horizontalPadding,
                    vertical = spec.verticalPadding,
                ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Brand
            brand()

            // 2. Middle zone. The vertical padding is the minimum breathing room when space runs out.
            Column(
                modifier = Modifier.padding(vertical = spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                    content = header,
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                    content = content,
                )
            }

            // 3. Footer
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                content = footer,
            )
        }
    }
}

@Composable
private fun OtpCardLayout(
    spec: OtpLayoutSpec,
    minHeight: Dp,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val colors = KaiBuildTheme.colors
    // Was RoundedCornerShape(spacing.extraLarge): a spacing token used as a radius.
    val cardShape = RoundedCornerShape(KaiBuildTheme.radius.small)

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
            Column(
                modifier = Modifier.padding(spec.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                brand()

                Column(
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                    content = header,
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                    content = content,
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                    content = footer,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OtpSplitPaneLayout(
    spec: OtpLayoutSpec,
    brand: @Composable () -> Unit,
    header: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
    footer: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KaiBuildTheme.spacing
    val imeVisible = WindowInsets.isImeVisible

    Row(Modifier.fillMaxSize()) {
        // Left pane: brand pinned top, title + description centered.
        Box(
            modifier = Modifier
                .weight(spec.brandShare)
                .fillMaxHeight()
                .padding(
                    horizontal = spec.horizontalPadding,
                    vertical = spec.verticalPadding,
                ),
        ) {
            Box(Modifier.align(Alignment.TopStart)) { brand() }

            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
                content = header,
            )
        }

        // Right pane: content centered, footer pinned to the bottom (or inline when the IME is up).
        Column(
            modifier = Modifier
                .weight(1f - spec.brandShare)
                .fillMaxHeight()
                .padding(
                    horizontal = spec.horizontalPadding,
                    vertical = spec.verticalPadding,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoxWithConstraints(
                modifier = Modifier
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
                        .heightIn(min = paneHeight),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(spacing.large),
                        content = content,
                    )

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

// -----------------------------------------------------------------------------
// Previews
// -----------------------------------------------------------------------------

@Composable
private fun OtpScaffoldPreviewContent() {
    OtpScaffold(
        brand = {
            Text(
                text = "KAIDOC",
                color = KaiBuildTheme.colors.action.primary,
                style = KaiBuildTheme.typography.titleLarge,
            )
        },
        header = {
            Text(
                text = "Check your email",
                style = KaiBuildTheme.typography.titleLarge,
                color = KaiBuildTheme.colors.text.heading,
            )
            Text(
                text = "Enter the 6-digit code sent to your email address.",
                style = KaiBuildTheme.typography.bodySmall,
                color = KaiBuildTheme.colors.text.secondary,
            )
        },
        content = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = KaiBuildTheme.colors.textField.container,
                shape = RoundedCornerShape(KaiBuildTheme.radius.small),
            ) {
                Text(
                    modifier = Modifier.padding(KaiBuildTheme.spacing.medium),
                    text = "OTP field placeholder",
                    style = KaiBuildTheme.typography.bodyMedium,
                )
            }
            Text(
                text = "Code expires in 09:22",
                style = KaiBuildTheme.typography.bodySmall,
                color = KaiBuildTheme.colors.text.secondary,
            )
        },
        footer = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = KaiBuildTheme.colors.action.primary,
                shape = RoundedCornerShape(KaiBuildTheme.radius.small),
            ) {
                Text(
                    modifier = Modifier.padding(KaiBuildTheme.spacing.medium),
                    text = "Verify",
                    color = KaiBuildTheme.colors.text.body,
                    style = KaiBuildTheme.typography.labelLarge,
                )
            }
        },
    )
}

@Preview(name = "OTP Scaffold - Phone", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OtpScaffoldPhonePreview() {
    KaiBuildTheme {
        ProvideKaiLayout(width = 390.dp, height = 844.dp) { OtpScaffoldPreviewContent() }
    }
}

@Preview(name = "OTP Scaffold - Tablet", showBackground = true, widthDp = 700, heightDp = 1000)
@Composable
private fun OtpScaffoldTabletPreview() {
    KaiBuildTheme {
        ProvideKaiLayout(width = 700.dp, height = 1000.dp) { OtpScaffoldPreviewContent() }
    }
}

@Preview(
    name = "OTP Scaffold - Dark",
    showBackground = true,
    backgroundColor = 0xFF101010,
    widthDp = 390,
    heightDp = 844,
)
@Composable
private fun OtpScaffoldDarkPreview() {
    KaiBuildTheme(darkTheme = true) {
        ProvideKaiLayout(width = 390.dp, height = 844.dp) { OtpScaffoldPreviewContent() }
    }
}