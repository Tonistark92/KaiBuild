package tech.techouse.kaibuild.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.mediaQuery
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import tech.techouse.kaibuild.core.presentation.base.AppSnackBarVisuals
import tech.techouse.kaibuild.core.presentation.base.UIMessageType
import tech.techouse.kaibuild.designsystem.components.adaptive.AppShell
import tech.techouse.kaibuild.designsystem.components.toolbar.BackTopBar
import tech.techouse.kaibuild.designsystem.components.toolbar.LogoTopBar
import tech.techouse.kaibuild.designsystem.components.toolbar.NavScreen
import tech.techouse.kaibuild.designsystem.components.toolbar.TopBarState
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.navigation.navigator.Navigator

@OptIn(ExperimentalMediaQueryApi::class)
@Composable
fun AppScaffold(
    navigator: Navigator,
    isLoading: Boolean,
    snackbarHostState: SnackbarHostState,
) {
    val currentKey: NavKey? = navigator.backStack.lastOrNull()
    val currentScreen = currentKey as? NavScreen

    // Non-null only on a top level tab, so auth and detail screens have no navigation.
    val shell = currentKey?.let { key -> AppShell.entries.firstOrNull { key in it } }

    val isWide = mediaQuery { windowWidth >= 600.dp }
    val suiteType = when {
        shell == null -> NavigationSuiteType.None
        isWide -> NavigationSuiteType.NavigationRail
        else -> NavigationSuiteType.NavigationBar
    }

    val topBar = currentScreen?.topBarState ?: TopBarState.Hidden

    Box(Modifier.fillMaxSize()) {
        NavigationSuiteScaffold(
            navigationSuiteType = suiteType,
            navigationSuiteColors = NavigationSuiteDefaults.colors(
                navigationBarContainerColor = MaterialTheme.colorScheme.surface,
                navigationRailContainerColor = MaterialTheme.colorScheme.surface,
            ),
            navigationItems = {
                shell?.tabs?.forEach { tab ->
                    val selected = tab.navScreen::class == currentKey::class
                    NavigationSuiteItem(
                        navigationSuiteType = suiteType,
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                navigator.popToAndPush(target = shell.home, newKey = tab.navScreen)
                            }
                        },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.title)) },
                    )
                }
            },
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { AppSnackbarHost(snackbarHostState) },
                topBar = {
                    when (topBar) {
                        is TopBarState.Back -> BackTopBar(
                            state = topBar,
                            onBackClick = { navigator.popBackStack() },
                        )

                        TopBarState.Logo -> LogoTopBar()
                        TopBarState.Hidden -> Unit
                    }
                },
            ) { innerPadding ->
                val contentPadding = PaddingValues(
                    top = if (currentScreen?.hasTopPadding == true) {
                        innerPadding.calculateTopPadding()
                    } else 0.dp,
                    bottom = if (currentScreen?.hasBottomPadding == true) {
                        innerPadding.calculateBottomPadding()
                    } else 0.dp,
                )

                Navigation(
                    modifier = Modifier
                        .padding(contentPadding)
                        .consumeWindowInsets(contentPadding)
                        .fillMaxSize(),
                    navigator = navigator,
                )
            }
        }

        if (isLoading) LoadingOverlay()
    }
}

@Composable
private fun AppSnackbarHost(state: SnackbarHostState) {
    SnackbarHost(hostState = state) { data ->
        val status = KaiBuildTheme.colors.status
        val [container, content] = when (
            (data.visuals as? AppSnackBarVisuals)?.type ?: UIMessageType.NORMAL
        ) {
            UIMessageType.SUCCESS -> status.success.container to status.success.onContainer
            UIMessageType.ERROR -> status.error.containerStrong to status.error.onContainer
            UIMessageType.NORMAL -> status.info.containerStrong to status.info.onContainer
            UIMessageType.WARNING -> status.warning.containerStrong to status.warning.onContainer
        }

        Snackbar(
            snackbarData = data,
            containerColor = container,
            contentColor = content,
            shape = RoundedCornerShape(KaiBuildTheme.radius.large),
            modifier = Modifier.padding(horizontal = KaiBuildTheme.spacing.medium),
        )
    }
}

@Composable
private fun LoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.static.black.copy(alpha = 0.3f))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}