package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Actions a route can put in [ToolBarState.TitleWithBackAndActions]. */
enum class ToolbarAction { MarkAllNotificationsAsRead }

/**
 * The top bar is drawn by `AppScaffold`, outside the screen's ViewModel scope, so a route's action can't
 * call the screen's ViewModel. It reports the click here; the screen collects [clicks] and handles it.
 * The screen also decides when an action shows ([setVisible]); actions are hidden until it does.
 */
object ToolbarActionClicks {
    private val _clicks = MutableSharedFlow<ToolbarAction>(extraBufferCapacity = 1)
    val clicks: SharedFlow<ToolbarAction> = _clicks.asSharedFlow()

    private val _visible = MutableStateFlow<Set<ToolbarAction>>(emptySet())
    val visible: StateFlow<Set<ToolbarAction>> = _visible.asStateFlow()

    fun click(action: ToolbarAction) {
        _clicks.tryEmit(action)
    }

    fun setVisible(action: ToolbarAction, visible: Boolean) {
        _visible.update { if (visible) it + action else it - action }
    }
}

@Composable
fun ToolbarIconAction(
    @DrawableRes iconResId: Int,
    @StringRes contentDescriptionResId: Int,
    action: ToolbarAction,
) {
    val visible by ToolbarActionClicks.visible.collectAsState()
    if (action !in visible) return

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .padding(end = 12.dp)
            .size(36.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable { ToolbarActionClicks.click(action) },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = stringResource(contentDescriptionResId),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}