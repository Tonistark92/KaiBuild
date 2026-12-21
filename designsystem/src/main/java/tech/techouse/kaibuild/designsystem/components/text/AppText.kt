package tech.techouse.kaibuild.designsystem.components.text

import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.foundation.style.styleResolver
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import tech.techouse.kaibuild.designsystem.styles.KaiBuildStyleLocals
import tech.techouse.kaibuild.designsystem.styles.KaiBuildStyleProperties
import tech.techouse.kaibuild.designsystem.styles.typography.KaiBuildTextStyles

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun KaiBuildText(
    text: String,
    modifier: Modifier = Modifier,
    style: CommonStyle = KaiBuildTextStyles.bodyMedium,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
) {
    val resolver = remember(style) { StyleResolver(style) }
    val textStyle = resolver.resolve { KaiBuildStyleLocals.typoStyleProperty.value }
    Text(
        text = text,
        modifier = modifier.styleResolver(resolver),
        style = textStyle,
        color = color,
        textAlign = textAlign,
    )
}
