package tech.techouse.kaibuild.auth.presentation.components

import tech.techouse.kaibuild.designsystem.components.animation.RollingDigit
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun RollingNumberText(
    value: Int,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    style: TextStyle = KaiBuildTheme.typography.labelSmall,
    color: Color = KaiBuildTheme.colors.text.body,
    enterDurationMillis: Int = 220,
    exitDurationMillis: Int = 120,
) {
    val digits = value.coerceAtLeast(0).toString()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (prefix.isNotEmpty()) {
            Text(
                text = prefix,
                style = style,
                color = color,
            )
        }

        digits.forEachIndexed { index, digit ->
            // Keep the animation state attached to the digit's position
            // from the right, so the units digit remains stable.
            key(digits.length - index) {
                RollingDigit(
                    digit = digit,
                    style = style,
                    color = color,
                    enterDurationMillis = enterDurationMillis,
                    exitDurationMillis = exitDurationMillis,
                )
            }
        }

        if (suffix.isNotEmpty()) {
            Text(
                text = suffix,
                style = style,
                color = color,
            )
        }
    }
}

@Preview(name = "Rolling Number Text", showBackground = true)
@Composable
private fun RollingNumberTextPreview() {
    KaiBuildTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            RollingNumberText(
                value = 45,
                prefix = "Resend in ",
                suffix = "s",
                style = KaiBuildTheme.typography.titleMedium,
            )

            RollingNumberText(
                value = 3,
                prefix = "Incorrect code, ",
                suffix = " attempts left",
                style = KaiBuildTheme.typography.bodyMedium,
                color = KaiBuildTheme.colors.status.error.main,
            )

            RollingNumberText(
                value = 128,
                style = KaiBuildTheme.typography.headlineLarge,
            )
        }
    }
}