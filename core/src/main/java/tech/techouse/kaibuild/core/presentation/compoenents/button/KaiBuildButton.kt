package tech.techouse.kaibuild.core.presentation.compoenents.button


import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.NestedStyleKey
import androidx.compose.foundation.style.ProvidableStyleProperty
import androidx.compose.foundation.style.StyleState
import androidx.compose.foundation.style.StyleStateKey
import androidx.compose.foundation.style.rememberStyleResolver
import androidx.compose.foundation.style.styleResolver
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
//import tech.techouse.kaibuild.designsystem.KaiBuildTheme
//import tech.techouse.kaibuild.designsystem.styles.KaiBuildStyleLocals
//import tech.techouse.kaibuild.designsystem.styles.KaiBuildStyleProperties
//import tech.techouse.kaibuild.designsystem.styles.KaiBuildStyles
//
//@OptIn(ExperimentalFoundationStyleApi::class)
//private class KaiBuildButtonStyleCollector(
//    override val state: StyleState,
//    density: Density,
//) : CommonStyleScope {
//    var containerColor: Color = Color.Unspecified
//    var contentColor: Color = Color.Unspecified
//    var shape: Shape = RectangleShape
//    var height: Dp = Dp.Unspecified
//    var horizontalPadding: Dp = Dp.Unspecified
//    var verticalPadding: Dp = Dp.Unspecified
//    var borderColor: Color = Color.Unspecified
//    var borderWidth: Dp = Dp.Unspecified
//    var contentTextStyle: TextStyle = TextStyle.Default
//
//    override val density: Float = density.density
//    override val fontScale: Float = density.fontScale
//
//    @Suppress("UNCHECKED_CAST")
//    override fun <T> ProvidableStyleProperty<T>.provide(value: T) {
//        when (this) {
//            KaiBuildStyleProperties.containerColor -> containerColor = value as Color
//            KaiBuildStyleLocals.contentColor -> contentColor = value as Color
//            KaiBuildStyleProperties.shape -> shape = value as Shape
//            KaiBuildStyleProperties.height -> height = value as Dp
//            KaiBuildStyleProperties.horizontalPadding -> horizontalPadding = value as Dp
//            KaiBuildStyleProperties.verticalPadding -> verticalPadding = value as Dp
//            KaiBuildStyleProperties.borderColor -> borderColor = value as Color
//            KaiBuildStyleProperties.borderWidth -> borderWidth = value as Dp
//            KaiBuildStyleLocals.contentTextStyle -> contentTextStyle = value as TextStyle
//        }
//    }
//
//    override fun <T> state(
//        key: StyleStateKey<T>,
//        block: () -> Unit,
//        active: (StyleStateKey<T>, StyleState) -> Boolean
//    ) {
//        if (active(key, state)) {
//            block()
//        }
//    }
//
//    override fun animate(
//        toSpec: AnimationSpec<Float>,
//        fromSpec: AnimationSpec<Float>,
//        block: () -> Unit
//    ) {
//        block()
//    }
//
//    override fun provideNestedStyle(key: NestedStyleKey, style: CommonStyle) {}
//
//    override fun applyNestedStyle(key: NestedStyleKey) {}
//
//    override fun styleLayer(block: () -> Unit) {
//        block()
//    }
//
//    override val <T> CompositionLocal<T>.currentValue: T
//        get() = error("CompositionLocal reads are not supported during composition collection")
//}
//
//@OptIn(ExperimentalFoundationStyleApi::class)
//@Composable
//fun KaiBuildButton(
//    onClick: () -> Unit,
//    style: CommonStyle,
//    modifier: Modifier = Modifier,
//    enabled: Boolean = true,
//    interactionSource: MutableInteractionSource? = null,
//    content: @Composable () -> Unit,
//) {
//    val actualInteractionSource = remember(interactionSource) {
//        interactionSource ?: MutableInteractionSource()
//    }
//
//    val styleState = remember(actualInteractionSource) {
//        MutableStyleState(actualInteractionSource)
//    }
//
//    // Expose the enabled state to the Styles API.
//    styleState[StyleStateKey.Enabled] = enabled
//
//    val styleResolver = rememberStyleResolver(
//        style = style,
//        styleState = styleState,
//    )
//
//    val density = LocalDensity.current
//    val collector = remember(style, styleState, density) {
//        KaiBuildButtonStyleCollector(styleState, density).apply {
//            with(style) { applyStyle() }
//        }
//    }
//
//    val containerColor =
//        collector.containerColor.takeUnless { it == Color.Unspecified }
//            ?: MaterialTheme.colorScheme.primary
//
//    val contentColor =
//        collector.contentColor.takeUnless { it == Color.Unspecified }
//            ?: MaterialTheme.colorScheme.onPrimary
//
//    val shape =
//        collector.shape.takeUnless { it == RectangleShape }
//            ?: RoundedCornerShape(12.dp)
//
//    val buttonHeight =
//        collector.height.takeUnless { it == Dp.Unspecified }
//            ?: 48.dp
//
//    val horizontalPadding =
//        collector.horizontalPadding.takeUnless { it == Dp.Unspecified }
//            ?: 20.dp
//
//    val verticalPadding =
//        collector.verticalPadding.takeUnless { it == Dp.Unspecified }
//            ?: 12.dp
//
//    val contentTextStyle =
//        collector.contentTextStyle.takeUnless { it == TextStyle.Default }
//            ?: MaterialTheme.typography.labelLarge
//
//    val borderModifier =
//        if (
//            collector.borderWidth != Dp.Unspecified &&
//            collector.borderWidth > 0.dp &&
//            collector.borderColor != Color.Unspecified
//        ) {
//            Modifier.border(
//                width = collector.borderWidth,
//                color = collector.borderColor,
//                shape = shape,
//            )
//        } else {
//            Modifier
//        }
//
//    Row(
//        modifier = modifier
//            .styleResolver(styleResolver)
//            .defaultMinSize(minWidth = 64.dp)
//            .height(buttonHeight)
//            .clip(shape)
//            .background(
//                color = containerColor,
//                shape = shape,
//            )
//            .then(borderModifier)
//            .clickable(
//                interactionSource = actualInteractionSource,
//                indication = LocalIndication.current,
//                enabled = enabled,
//                role = Role.Button,
//                onClick = onClick,
//            )
//            .padding(
//                horizontal = horizontalPadding,
//                vertical = verticalPadding,
//            ),
//        horizontalArrangement = Arrangement.Center,
//        verticalAlignment = Alignment.CenterVertically,
//    ) {
//        CompositionLocalProvider(
//            LocalContentColor provides contentColor,
//            LocalTextStyle provides contentTextStyle,
//        ) {
//            content()
//        }
//    }
//}
//
//
//@Composable
//private fun ButtonPreviewSection(
//    title: String,
//    content: @Composable () -> Unit,
//) {
//    Column(
//        modifier = Modifier.fillMaxWidth(),
//        verticalArrangement = Arrangement.spacedBy(12.dp),
//    ) {
//        Text(
//            text = title,
//            style = MaterialTheme.typography.titleMedium,
//        )
//
//        content()
//    }
//}
//
//@OptIn(ExperimentalFoundationStyleApi::class)
//@Composable
//private fun ButtonPreviewContent() {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(20.dp),
//        verticalArrangement = Arrangement.spacedBy(24.dp),
//    ) {
//
//        // Primary buttons
//        ButtonPreviewSection(title = "Primary") {
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.primary(),
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text("Continue")
//            }
//
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.primary(),
//                enabled = false,
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text("Disabled Primary")
//            }
//        }
//
//        // Secondary buttons
//        ButtonPreviewSection(title = "Secondary") {
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.secondary(),
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text("Cancel")
//            }
//
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.secondary(),
//                enabled = false,
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text("Disabled Secondary")
//            }
//        }
//
//        // Different content
//        ButtonPreviewSection(title = "Button Content") {
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.primary(),
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.Center,
//                ) {
//                    Text("Continue with Google")
//                    Spacer(Modifier.width(8.dp))
//                    Text("→")
//                }
//            }
//
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.primary(),
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text("Create Account")
//            }
//        }
//
//        // Inline buttons
//        ButtonPreviewSection(title = "Inline Buttons") {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(12.dp),
//            ) {
//                KaiBuildButton(
//                    onClick = {},
//                    style = KaiBuildStyles.Button.primary(),
//                    modifier = Modifier.weight(1f),
//                ) {
//                    Text("Accept")
//                }
//
//                KaiBuildButton(
//                    onClick = {},
//                    style = KaiBuildStyles.Button.secondary(),
//                    modifier = Modifier.weight(1f),
//                ) {
//                    Text("Decline")
//                }
//            }
//        }
//
//        // Long text
//        ButtonPreviewSection(title = "Long Content") {
//            KaiBuildButton(
//                onClick = {},
//                style = KaiBuildStyles.Button.primary(),
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text("Continue to the next step")
//            }
//        }
//    }
//}
//
//@Preview(
//    name = "KaiBuild Button - Light",
//    showBackground = true,
//    backgroundColor = 0xFFFFFFFF,
//    widthDp = 360,
//)
//@Composable
//private fun KaiBuildButtonLightPreview() {
//    KaiBuildTheme(darkTheme = false) {
//        ButtonPreviewContent()
//    }
//}
//
//@Preview(
//    name = "KaiBuild Button - Dark",
//    showBackground = true,
//    backgroundColor = 0xFF101820,
//    widthDp = 360,
//)
//@Composable
//private fun KaiBuildButtonDarkPreview() {
//    KaiBuildTheme(darkTheme = true) {
//        ButtonPreviewContent()
//    }
//}
