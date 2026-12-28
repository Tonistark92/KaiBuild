package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import java.util.Locale

@Composable
fun AnimatedCounter(
    target: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    format: (Float) -> String = CounterFormat.integer,
) {
    val value by rememberChartAnimation(target)
    Text(
        text = format(value),
        modifier = modifier,
        color = color,
        style = style.copy(fontFeatureSettings = "tnum"), // equal-width digits, no jitter
    )
}

object CounterFormat {
    val integer: (Float) -> String = { "%.0f".format(Locale.US, it) }
    val percent: (Float) -> String = { "%.0f%%".format(Locale.US, it) }
    val decimal: (Float) -> String = { "%.2f".format(Locale.US, it) }
    val millions: (Float) -> String = { "%.0fM".format(Locale.US, it) }
}