package tech.techouse.kaibuild.navigation


import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import tech.techouse.kaibuild.navigation.navigator.Navigator
import tech.techouse.kaibuild.navigation.utils.rememberResultStore


@Composable
fun Navigation(
    modifier: Modifier = Modifier,
    navigator: Navigator,
) {
    val resultStore = rememberResultStore()

    NavDisplay(
        modifier = modifier,
        backStack = navigator.backStack,
        onBack = {
            navigator.popBackStack()
        },
        transitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        },
        popTransitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        },
        predictivePopTransitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            appNavigationEntries(resultStore)
        },
    )
}