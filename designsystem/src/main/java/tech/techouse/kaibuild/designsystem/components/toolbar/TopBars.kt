package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import tech.techouse.kaibuild.designsystem.R

@Composable
fun HomeTopBar(
    initials: String,
    notificationCount: Int,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
) {
    CenterAlignedTopAppBar(
        title = { AppLogo() },
        modifier = modifier,
        navigationIcon = { ProfileButton(initials, onProfileClick, imageUrl = imageUrl) },
        actions = { NotificationButton(notificationCount, onNotificationClick) },
        colors = barColors(),
    )
}

@Composable
fun BackTopBar(
    state: TopBarState.Back,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = state.title ?: state.titleResId?.let { stringResource(it) }.orEmpty(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                state.subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(tech.techouse.kaibuild.core.R.drawable.ic_back_arrow),
                    contentDescription = stringResource(R.string.toolbar_back),
                )
            }
        },
        actions = actions,
        colors = barColors(),
    )
}

@Composable
fun LogoTopBar(modifier: Modifier = Modifier) {
    TopAppBar(title = { AppLogo() }, modifier = modifier, colors = barColors())
}


@Composable
private fun barColors() =
    TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)