package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme


@Composable
fun AppLogo(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = KaiBuildTheme.spacing.extraLarge),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(tech.techouse.kaibuild.core.R.drawable.kaibuild_img),
            contentDescription = null,
            modifier = Modifier.size(width = 120.dp, height = 25.dp),
            contentScale = ContentScale.Fit,
        )
    }
}
