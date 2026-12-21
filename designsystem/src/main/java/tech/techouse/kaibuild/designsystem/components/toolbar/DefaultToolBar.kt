package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import tech.techouse.kaibuild.designsystem.R
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultAppBar(
    state: ToolBarState,
    modifier: Modifier = Modifier,
) {
    if (state is ToolBarState.Hidden) return

    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = state.resolveTitle(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            state.backClick?.let { onBackClick ->
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(
                            if (state is ToolBarState.AuthTitleWithBack) {
                                R.drawable.ic_auth_back
                            } else {
                                R.drawable.ic_back
                            }
                        ),
                        contentDescription = stringResource(
                            R.string.toolbar_back
                        ),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        actions = {
            when (state) {
                is ToolBarState.TitleWithNotification -> {
                    IconButton(onClick = state.onNotificationClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_notification),
                            contentDescription = stringResource(
                                R.string.toolbar_notifications
                            ),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                is ToolBarState.TitleWithBackAndActions -> {
                    state.actions.forEach { action ->
                        when (action) {
                            ToolbarAction.MarkAllNotificationsAsRead -> {
                                ToolbarIconAction(
                                    iconResId = R.drawable.ic_mark_all_read,
                                    contentDescriptionResId =
                                        R.string.toolbar_mark_all_read,
                                    action = action,
                                )
                            }
                        }
                    }
                }

                else -> Unit
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = if (state is ToolBarState.AuthTitleWithBack) {
                MaterialTheme.colorScheme.background
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
    )
}

private val ToolBarState.backClick: (() -> Unit)?
    get() = when (this) {
        is ToolBarState.TitleWithBack -> onBackClick
        is ToolBarState.AuthTitleWithBack -> onBackClick
        is ToolBarState.TitleWithNotification -> onBackClick
        is ToolBarState.TitleWithBackAndActions -> onBackClick
        else -> null
    }

@Composable
private fun ToolBarState.resolveTitle(): String {
    val (title, titleResId) = when (this) {
        is ToolBarState.Title -> title to titleResId
        is ToolBarState.TitleWithBack -> title to titleResId
        is ToolBarState.AuthTitleWithBack -> title to titleResId
        is ToolBarState.TitleWithNotification -> title to titleResId
        is ToolBarState.TitleWithBackAndActions -> title to titleResId
        is ToolBarState.Hidden -> null to null
    }

    return title ?: titleResId?.let { stringResource(it) }.orEmpty()
}

@Preview(showBackground = true)
@Composable
private fun DefaultAppBarPreview() {
    KaiBuildTheme {
        DefaultAppBar(
            state = ToolBarState.AuthTitleWithBack(
                title = "Login",
                onBackClick = {},
            )
        )
    }
}
