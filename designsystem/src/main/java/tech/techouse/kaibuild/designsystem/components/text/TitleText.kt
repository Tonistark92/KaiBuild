package tech.techouse.kaibuild.designsystem.components.text

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme


@Composable
fun TitleText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = KaiBuildTheme.colors.text.heading,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textStyle: TextStyle = KaiBuildTheme.typography.titleMedium,
) {
    Text(
        text = text,
        modifier = modifier,
        style = textStyle,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}