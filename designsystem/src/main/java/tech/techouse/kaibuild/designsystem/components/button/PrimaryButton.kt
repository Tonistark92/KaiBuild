package tech.techouse.kaibuild.designsystem.components.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.components.animation.AnimatedButtonContent
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    colors: KaiButtonColors = KaiButtonDefaults.primary(),
    motion: KaiButtonMotion = KaiButtonMotionDefaults.standard(),
    disableAfterClick: Boolean = false,
    clickLockKey: Any? = null,
    loadingContent: (@Composable BoxScope.() -> Unit)? = null,
) {
    KaiButton(
        onClick = onClick,
        colors = colors,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        disableAfterClick = disableAfterClick,
        clickLockKey = clickLockKey,
        motion = motion,
        loadingContent = loadingContent,
    ) {
        ButtonLabel(text, leadingIcon, trailingIcon, motion)
    }
}

/** Slot version: arbitrary content inside the button. */
@Composable
fun PrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    colors: KaiButtonColors = KaiButtonDefaults.primary(),
    motion: KaiButtonMotion = KaiButtonMotionDefaults.standard(),
    content: @Composable RowScope.() -> Unit,
) {
    KaiButton(
        onClick = onClick,
        colors = colors,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        motion = motion,
        content = content,
    )
}

@Composable
fun OutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    colors: KaiButtonColors = KaiButtonDefaults.outlined(),
    motion: KaiButtonMotion = KaiButtonMotionDefaults.standard(),
    disableAfterClick: Boolean = false,
    clickLockKey: Any? = null,
    loadingContent: (@Composable BoxScope.() -> Unit)? = null,
) {
    KaiButton(
        onClick = onClick,
        colors = colors,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        disableAfterClick = disableAfterClick,
        clickLockKey = clickLockKey,
        motion = motion,
        loadingContent = loadingContent,
    ) {
        ButtonLabel(text, leadingIcon, trailingIcon, motion)
    }
}

/** Slot version: arbitrary content inside the button. */
@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    colors: KaiButtonColors = KaiButtonDefaults.outlined(),
    motion: KaiButtonMotion = KaiButtonMotionDefaults.standard(),
    content: @Composable RowScope.() -> Unit,
) {
    KaiButton(
        onClick = onClick,
        colors = colors,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        motion = motion,
        content = content,
    )
}

@Composable
private fun ButtonLabel(
    text: String,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
    motion: KaiButtonMotion,
) {
    ButtonIconSlot(leadingIcon, motion.icon, "buttonLeadingIcon")

    AnimatedButtonContent(text, motion.text, "buttonText") { Text(it) }

    ButtonIconSlot(trailingIcon, motion.icon, "buttonTrailingIcon")
}

@Composable
private fun ButtonIconSlot(
    icon: ImageVector?,
    transition: ButtonContentTransition,
    label: String,
) {
    // icon == null means "no icon", so adding or removing one is animated too
    AnimatedButtonContent(icon, transition, label) { vector ->
        if (vector != null) {
            Icon(
                imageVector = vector,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    KaiBuildTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PrimaryButton(text = "Continue", onClick = {})

            OutlinedButton(text = "View details", onClick = {})

            PrimaryButton(text = "Loading", onClick = {}, loading = true)

            PrimaryButton(
                text = "With trailing icon",
                onClick = {},
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            )

            OutlinedButton(
                text = "Outlined with icon",
                onClick = {},
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            )

            PrimaryButton(text = "Disabled", onClick = {}, enabled = false)
        }
    }
}