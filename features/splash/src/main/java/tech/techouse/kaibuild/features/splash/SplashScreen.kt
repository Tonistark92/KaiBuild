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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

private const val START_DELAY_MS = 250L
private const val LOGO_EXPANSION_MS = 2_400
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
    var animFinished by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    SplashContent(
        onFinished = { animFinished = true }
    )

    LaunchedEffect(splashDestination, animFinished) {
        if (!animFinished || hasNavigated) return@LaunchedEffect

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
        delay(START_DELAY_MS.milliseconds)

        logoState.targetState = true

        snapshotFlow {
            logoState.currentState && logoState.isIdle
        }.first { it }

        delay(AFTER_LOGO_DELAY_MS.milliseconds)

        showLoader = true

        delay(LOADER_VISIBLE_MS.milliseconds)

        onFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
    ) {
        // Adapt dimensions according to available screen space.
        val isCompactHeight = maxHeight < 600.dp
        val isCompactWidth = maxWidth < 360.dp

        // Main logo: responsive width with a maximum size.
        val mainLogoWidth = minOf(
            maxWidth * if (isCompactWidth) 0.68f else 0.72f,
            280.dp,
        )

        // Footer logo: independently responsive.
        val footerLogoWidth = minOf(
            maxWidth * 0.48f,
            210.dp,
        )

        val contentSpacing = if (isCompactHeight) 16.dp else 24.dp
        val footerBottomPadding = if (isCompactHeight) 12.dp else 24.dp

        // Main content stays centered.
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedVisibility(
                visibleState = logoState,
                enter = fadeIn(
                    animationSpec = tween(LOGO_FADE_MS),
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
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(mainLogoWidth)
                            .aspectRatio(3.14f),
                    )

                    Text(
                        text = stringResource(R.string.keep_every_project_moving),
                        color = Color.Black,
                        style = TextStyle(
                            fontSize = if (isCompactWidth) 16.sp else 18.sp,
                            fontWeight = FontWeight.W500,
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(contentSpacing),
            )

            // Reserve space to prevent layout movement.
                AnimatedVisibility(
                    visible = showLoader,
                    enter = fadeIn(
                        animationSpec = tween(LOADER_FADE_MS),
                    ),
                ) {
                    CircularProgressIndicator()
                }
        }

        // Footer remains anchored to the bottom.
        AnimatedVisibility(
            visibleState = logoState,
            enter = fadeIn(
                animationSpec = tween(LOGO_FADE_MS),
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = footerBottomPadding),
        ) {
            Image(
                painter = painterResource(R.drawable.kaidoc_logo_footer),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(footerLogoWidth)
                    .aspectRatio(4.5f),
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PreviewSplashContent() {
    SplashContent()
}
