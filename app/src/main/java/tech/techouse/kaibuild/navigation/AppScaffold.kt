package tech.techouse.kaibuild.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import tech.techouse.kaibuild.core.presentation.base.AppSnackBarVisuals
import tech.techouse.kaibuild.core.presentation.base.UIMessageType
import tech.techouse.kaibuild.designsystem.components.bottombar.BottomAppBar
import tech.techouse.kaibuild.designsystem.components.toolbar.DefaultAppBar
import tech.techouse.kaibuild.designsystem.components.toolbar.NavScreen
import tech.techouse.kaibuild.designsystem.components.toolbar.PulseNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.ToolBarState
import tech.techouse.kaibuild.designsystem.components.toolbar.bottomBarItems
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.navigation.navigator.Navigator

@Composable
fun AppScaffold(
    navigator: Navigator,
    isLoading: Boolean,
    snackbarHostState: SnackbarHostState,
) {
//    "Is011_*&!@#"
    val currentKey: NavKey? = navigator.backStack.lastOrNull()
    val currentScreen = currentKey as? NavScreen

    val showBottomBar = currentKey != null &&
            bottomBarItems.any { item ->
                item.navScreen::class == currentKey::class
            }

    val toolbar = currentScreen?.toolBarState
        ?: ToolBarState.Hidden

    // Supply the default back action only when the state allows an optional one.
    val resolvedToolbar = when (toolbar) {
        is ToolBarState.TitleWithNotification -> {
            toolbar.copy(
                onBackClick = toolbar.onBackClick
                    ?: { navigator.popBackStack() }
            )
        }

        else -> toolbar
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),

            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState
                ) { data ->
                    val type = (data.visuals as? AppSnackBarVisuals)
                        ?.type ?: UIMessageType.NORMAL

                    val container = when (type) {
                        UIMessageType.SUCCESS ->
                            KaiBuildTheme.colors.status.success.container

                        UIMessageType.ERROR ->
                            KaiBuildTheme.colors.status.error.containerStrong

                        UIMessageType.NORMAL ->
                            KaiBuildTheme.colors.status.info.containerStrong

                        UIMessageType.WARNING ->
                            KaiBuildTheme.colors.status.warning.containerStrong

                    }

                    val onContainer = when (type) {
                        UIMessageType.SUCCESS ->
                            KaiBuildTheme.colors.status.success.onContainer

                        UIMessageType.ERROR ->
                            KaiBuildTheme.colors.status.error.onContainer

                        UIMessageType.NORMAL ->
                            KaiBuildTheme.colors.status.info.onContainer

                        UIMessageType.WARNING ->
                            KaiBuildTheme.colors.status.warning.onContainer

                    }

                    Snackbar(
                        snackbarData = data,
                        containerColor = container,
                        shape = RoundedCornerShape(16.dp),
                        contentColor = onContainer,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            },

            topBar = {
                if (resolvedToolbar !is ToolBarState.Hidden) {
                    DefaultAppBar(resolvedToolbar)
                }
            },

            bottomBar = {
                if (showBottomBar && currentScreen != null) {
                    BottomAppBar(
                        currentKey = currentScreen,
                        items = bottomBarItems
                    ) { item ->
                        navigator.popToAndPush(
                            target = PulseNavKey,
                            newKey = item.navScreen
                        )
                    }
                }
            }
        ) { innerPadding ->

            val contentPadding = PaddingValues(
                top = if (currentScreen?.hasTopPadding == true) {
                    innerPadding.calculateTopPadding()
                } else {
                    0.dp
                },
                bottom = if (currentScreen?.hasBottomPadding == true) {
                    innerPadding.calculateBottomPadding()
                } else {
                    0.dp
                }
            )

            Navigation(
                modifier = Modifier
                    .padding(contentPadding)
                    .fillMaxSize(),
                navigator = navigator
            )
        }

        // Global loading overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(KaiBuildTheme.colors.static.black.copy(alpha = 0.3f))
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { change ->
                                    change.consume()
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}