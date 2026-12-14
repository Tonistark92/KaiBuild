package tech.techouse.kaibuild.features.splash

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel

private const val START_DELAY_MS = 350L
private const val LOGO_EXPANSION_MS = 2_600
private const val LOGO_FADE_MS = 1200
private const val AFTER_LOGO_DELAY_MS = 350L
private const val LOADER_FADE_MS = 300
private const val LOADER_VISIBLE_MS = 800L

@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(),
    toLoginScreen: () -> Unit,
    toOnBoardingScreen: () -> Unit,
    toHomeScreen: () -> Unit,
) {
    val splashDestination by viewModel.route.collectAsStateWithLifecycle()
    var uiFinished by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    SplashContent(
        onFinished = { uiFinished = true }
    )

    LaunchedEffect(splashDestination, uiFinished) {
        if (!uiFinished || hasNavigated) return@LaunchedEffect

        when (splashDestination) {
            SplashDestination.OnBoarding -> {
                hasNavigated = true
                toOnBoardingScreen()
            }

            SplashDestination.Auth -> {
                hasNavigated = true
                toLoginScreen()
            }

            SplashDestination.Home -> {
                hasNavigated = true
                toHomeScreen()
            }

            SplashDestination.Loading -> Unit
        }
    }
}

@Composable
fun SplashContent(
    onFinished: () -> Unit = {},
) {
    val logoState = remember {
        MutableTransitionState(false)
    }

    var showLoader by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current

    SideEffect {
        (context as? ComponentActivity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView)
                .isAppearanceLightStatusBars = true
        }
    }

    LaunchedEffect(Unit) {
        // 1. Small initial delay.
        delay(START_DELAY_MS)

        // 2. Start logo and footer animations.
        logoState.targetState = true

        // 3. Wait until the animation has actually completed.
        snapshotFlow {
            logoState.currentState && logoState.isIdle
        }.first { it }

        // 4. Give the completed logo a little breathing room.
        delay(AFTER_LOGO_DELAY_MS)

        // 5. Show the loader.
        showLoader = true

        // 6. Keep the loader visible briefly.
        delay(LOADER_VISIBLE_MS)

        // 7. Tell SplashScreen that the UI is ready.
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Logo expands from the center outwards.
            AnimatedVisibility(
                visibleState = logoState,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = LOGO_FADE_MS,
                    )
                ) + expandHorizontally(
                    animationSpec = tween(
                        durationMillis = LOGO_EXPANSION_MS,
                        easing = FastOutSlowInEasing,
                    ),
                    expandFrom = Alignment.CenterHorizontally,
                ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.kaidoc_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .width(310.dp)
                            .height(90.dp),
                    )

                    Text(
                        text = stringResource(R.string.keep_every_project_moving),
                        color = Color.Black,
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W500,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Reserve space to prevent the layout from jumping.
            AnimatedVisibility(
                visible = showLoader,
                enter = fadeIn(
                    animationSpec = tween(LOADER_FADE_MS),
                ),
            ) {
                CircularProgressIndicator()
            }
        }

        // Footer follows the same visibility state as the logo.
        AnimatedVisibility(
            visibleState = logoState,
            enter = fadeIn(
                animationSpec = tween(LOGO_FADE_MS),
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.kaidoc_logo_footer),
                contentDescription = null,
                modifier = Modifier
                    .width(210.dp)
                    .height(50.dp),
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PreviewSplashContent() {
    SplashContent()
}
