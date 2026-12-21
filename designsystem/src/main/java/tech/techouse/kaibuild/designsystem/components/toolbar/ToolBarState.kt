package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

@Immutable
sealed interface ToolBarState {

    data object Hidden : ToolBarState

    data class Title(
        val title: String? = null,
        @StringRes val titleResId: Int? = null,
    ) : ToolBarState

    data class TitleWithBack(
        val title: String? = null,
        @StringRes val titleResId: Int? = null,
        val onBackClick: () -> Unit,
    ) : ToolBarState

    data class AuthTitleWithBack(
        val title: String? = null,
        @StringRes val titleResId: Int? = null,
        val onBackClick: () -> Unit,
    ) : ToolBarState

    data class TitleWithNotification(
        val title: String? = null,
        @StringRes val titleResId: Int? = null,
        val onNotificationClick: () -> Unit,
        val onBackClick: (() -> Unit)? = null,
    ) : ToolBarState

    data class TitleWithBackAndActions(
        val title: String? = null,
        @StringRes val titleResId: Int? = null,
        val onBackClick: () -> Unit,
        val actions: List<ToolbarAction> = emptyList(),
    ) : ToolBarState
}
