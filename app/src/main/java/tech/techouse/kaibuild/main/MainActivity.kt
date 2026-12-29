package tech.techouse.kaibuild.main

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.rememberNavBackStack
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import org.koin.androidx.viewmodel.ext.android.viewModel
import tech.techouse.kaibuild.R
import tech.techouse.kaibuild.core.presentation.base.AppSnackBarVisuals
import tech.techouse.kaibuild.core.presentation.base.NavigationEvent
import tech.techouse.kaibuild.core.presentation.base.UIMessage
import tech.techouse.kaibuild.core.presentation.base.UIMessageDuration
import tech.techouse.kaibuild.core.presentation.compoenents.dialog.PriorityAlertDialog
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.navigation.AppScaffold
import tech.techouse.kaibuild.navigation.compose.LocalNavigator
import tech.techouse.kaibuild.navigation.navigator.Navigator
import tech.techouse.kaibuild.navigation.navigator.NavigatorImpl
import tech.techouse.kaibuild.designsystem.components.toolbar.LoginNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.PulseNavKey
import tech.techouse.kaibuild.designsystem.components.toolbar.SplashNavKey


class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModel()

    // The navigator created for this Activity's Compose navigation host.
    // onNewIntent() needs access to the same instance.
    private var currentNavigator: Navigator? = null

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // The user can re-enable notifications from system settings.
        }

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            KaiBuildTheme {
                ComposeUiFlags.isMediaQueryIntegrationEnabled = true
                // App UI state
                val isLoading by viewModel.isLoading.collectAsState()
                val snackbarHostState = remember {
                    SnackbarHostState()
                }

                var dialogMessage by remember {
                    mutableStateOf<UIMessage.Dialog?>(null)
                }



                LaunchedEffect(viewModel, snackbarHostState) {
                    viewModel.uiMessages.collectLatest { message ->
                        when (message) {
                            is UIMessage.Dialog -> {
                                dialogMessage = message
                            }

                            is UIMessage.Text -> {
                                snackbarHostState.showSnackbar(
                                    AppSnackBarVisuals(
                                        message.message,
                                        message.type,
                                        message.duration,
                                    )
                                )
                            }

                            is UIMessage.Resource -> {
                                snackbarHostState.showSnackbar(
                                    AppSnackBarVisuals(
                                        getString(message.messageResId),
                                        message.type,
                                        message.duration,
                                    )
                                )
                            }

                            is UIMessage.PluralResource -> {
//                                snackbarHostState.showSnackbar(
//                                    AppSnackBarVisuals(
//                                        message = resources.getQuantityString(
//                                            message.pluralResId,
//                                            message.quantity,
//                                            *message.args.toTypedArray(),
//                                        ),
//                                        type = message.type,
//                                        duration = message.duration,
//                                    )
//                                )
                            }
                        }
                    }

                }
                // Create the Navigation 3 back stack and its navigator.
                val backStack = rememberNavBackStack(SplashNavKey)

                val navigator = remember(backStack) { NavigatorImpl(backStack) }

                // Make this exact navigator available to onNewIntent().
                SideEffect {
                    currentNavigator = navigator
                }


                // Process a notification deferred during the splash screen.
                LaunchedEffect(viewModel, navigator) {
                    snapshotFlow {
                        navigator.backStack.firstOrNull()
                    }.first { key ->
                        key != null && key !is SplashNavKey
                    }

                    val pendingEvent =
                        viewModel.consumePendingNavigationEvent()

                    if (
                        pendingEvent != null &&
                        navigator.backStack.firstOrNull() !is LoginNavKey
                    ) {
                        handleNavigationEvent(
                            event = pendingEvent,
                            navigator = navigator,
                        )
                    }
                }

                // Global dialogs
                dialogMessage?.let { dialog ->
                    PriorityAlertDialog(
                        title = dialog.title ?: stringResource(dialog.titleResId ?: R.string.alert),
                        message = dialog.message ?: stringResource(
                            dialog.messageResId ?: R.string.alert
                        ),
                        buttonText = dialog.positiveButtonText ?: stringResource(R.string.ok),
                        onButtonClick = {
                            dialog.onPositiveAction?.invoke()
                            dialogMessage = null
                        },
                    )
                }

                // Provide the same navigator to the entire navigation UI.
                CompositionLocalProvider(
                    LocalNavigator provides navigator,
                ) {
                    AppScaffold(
                        navigator = navigator,
                        isLoading = isLoading,
                        snackbarHostState = snackbarHostState,
                    )
                }
            }
        }

    }

    private fun handleNavigationEvent(
        event: NavigationEvent,
        navigator: Navigator,
    ) {
        when (event) {
            is NavigationEvent.NavigateToLogin -> {
                navigator.navigateAndClearBackStack(LoginNavKey)
            }

            is NavigationEvent.NavigateToHome -> {
                navigator.navigateAndClearBackStack(PulseNavKey)
            }
        }
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase)
//        super.attachBaseContext(newBase?.let { LocaleHelper.updateLocale(it) })
    }


    override fun onDestroy() {
        currentNavigator = null
        super.onDestroy()
    }

    private fun UIMessageDuration.toSnackbarDuration(): SnackbarDuration =
        when (this) {
            UIMessageDuration.SHORT -> SnackbarDuration.Short
            UIMessageDuration.LONG -> SnackbarDuration.Long
            UIMessageDuration.STICKY -> SnackbarDuration.Indefinite
        }
}