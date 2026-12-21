package tech.techouse.kaibuild.core.presentation.utils.adaptive


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private object PreviewWindowSize {
    val PhoneWidth = 360.dp
    val PhoneHeight = 800.dp

    val SmallPhoneWidth = 320.dp
    val SmallPhoneHeight = 720.dp

    val TabletWidth = 800.dp
    val TabletHeight = 1280.dp

    val LandscapeWidth = 800.dp
    val LandscapeHeight = 360.dp
}

@Composable
fun PreviewAtPreviewSize(
    width: Dp = PreviewWindowSize.PhoneWidth,
    height: Dp = PreviewWindowSize.PhoneHeight,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(height),
    ) {
        content()
    }
}

@Composable
fun PreviewAtSmallPhoneSize(
    content: @Composable () -> Unit,
) {
    PreviewAtPreviewSize(
        width = PreviewWindowSize.SmallPhoneWidth,
        height = PreviewWindowSize.SmallPhoneHeight,
        content = content,
    )
}

@Composable
fun PreviewAtTabletSize(
    content: @Composable () -> Unit,
) {
    PreviewAtPreviewSize(
        width = PreviewWindowSize.TabletWidth,
        height = PreviewWindowSize.TabletHeight,
        content = content,
    )
}

@Composable
fun PreviewAtLandscapeSize(
    content: @Composable () -> Unit,
) {
    PreviewAtPreviewSize(
        width = PreviewWindowSize.LandscapeWidth,
        height = PreviewWindowSize.LandscapeHeight,
        content = content,
    )
}
