package tech.techouse.kaibuild.designsystem.components.text

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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


@Preview(
    name = "Title Text - Ellipsis",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun TitleTextPreview() {
    KaiBuildTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaiBuildTheme.colors.background.card)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TitleText(
                    text = "Normal title with enough space",
                )
                PreviewLabel("Default")
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TitleText(
                    text = "This is a very long title that should demonstrate how ellipsis works",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                PreviewLabel("One line with ellipsis")
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TitleText(
                    text = "This is a very long title that should demonstrate how ellipsis works",
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                PreviewLabel("Two lines with ellipsis")
            }

            Column(
                modifier = Modifier.width(180.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TitleText(
                    text = "A long title inside a narrow container",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                PreviewLabel("Constrained width (180dp)")
            }
        }
    }
}

@Composable
private fun PreviewLabel(text: String) {
    Text(
        text = text,
        style = KaiBuildTheme.typography.bodySmall,
        color = KaiBuildTheme.colors.text.secondary,
    )
}