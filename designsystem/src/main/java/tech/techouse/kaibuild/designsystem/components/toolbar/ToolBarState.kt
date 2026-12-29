package tech.techouse.kaibuild.designsystem.components.toolbar

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

/** What the top bar shows. Data only: clicks are passed to KaiTopBar. */
@Immutable
sealed interface TopBarState {

    data object Hidden : TopBarState

    data class Back(
        val title: String? = null,
        @StringRes val titleResId: Int? = null,
        val subtitle: String? = null,
    ) : TopBarState

    data object Logo : TopBarState
}