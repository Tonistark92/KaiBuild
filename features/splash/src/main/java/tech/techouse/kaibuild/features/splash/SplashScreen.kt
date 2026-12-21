package tech.techouse.kaibuild.features.splash

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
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
    var logoVisible by remember { mutableStateOf(false) }
    var showLoader by remember { mutableStateOf(false) }

    val logoProgress by animateFloatAsState(
        targetValue = if (logoVisible) 1f else 0f,
        animationSpec = tween(LOGO_EXPANSION_MS, easing = FastOutSlowInEasing),
        label = "logoProgress",
    )
    val loaderAlpha by animateFloatAsState(
        targetValue = if (showLoader) 1f else 0f,
        animationSpec = tween(LOADER_FADE_MS),
        label = "loaderAlpha",
    )

    val context = LocalContext.current

    SideEffect {
        (context as? ComponentActivity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView)
                .isAppearanceLightStatusBars = true
        }
    }

    LaunchedEffect(Unit) {
        delay(START_DELAY_MS.milliseconds)
        logoVisible = true

        // Wait for the logo animation to finish
        delay(maxOf(LOGO_FADE_MS, LOGO_EXPANSION_MS).milliseconds)
        delay(AFTER_LOGO_DELAY_MS.milliseconds)

        showLoader = true
        delay(LOADER_VISIBLE_MS.milliseconds)

        onFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val isCompactHeight = maxHeight < 480.dp
        val isCompactWidth = maxWidth < 360.dp
        val isExpandedWidth = maxWidth >= 600.dp

        // Limited by width AND height, so landscape doesn't get a huge logo
        val mainLogoWidth = minOf(
            maxWidth * 0.72f,
            maxHeight * 0.8f,
            if (isExpandedWidth) 360.dp else 280.dp,
        )
        val footerLogoWidth = minOf(
            maxWidth * 0.48f,
            maxHeight * 0.45f,
            if (isExpandedWidth) 240.dp else 210.dp,
        )

        val contentSpacing = if (isCompactHeight) 12.dp else 24.dp
        val footerPadding = if (isCompactHeight) 8.dp else 24.dp
        val loaderSize = if (isCompactHeight) 32.dp else 40.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Takes the space left above the footer, so they never overlap

            Box(
                modifier = Modifier.fillMaxSize(),
            ) {
                // Main content: centered relative to the full available screen.
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Logo and tagline: existing animation preserved.
                    Column(
                        modifier = Modifier
                            .drawWithContent {
                                val inset = size.width * (1f - logoProgress) / 2f

                                clipRect(
                                    left = inset,
                                    right = size.width - inset,
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                            .graphicsLayer {
                                alpha = logoProgress
                            },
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
                            fontSize = if (isCompactWidth) 16.sp else 18.sp,
                            fontWeight = FontWeight.W500,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        )
                    }

                    Spacer(Modifier.height(contentSpacing))

                    // Loader: its space is reserved even when invisible.
                    Box(
                        modifier = Modifier.size(loaderSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(loaderSize)
                                .graphicsLayer {
                                    alpha = loaderAlpha
                                },
                        )
                    }
                }

                // Footer: independently anchored to the bottom.
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(vertical = footerPadding)
                        .size(
                            width = footerLogoWidth,
                            height = footerLogoWidth / 4.5f,
                        )
                        .graphicsLayer {
                            alpha = logoProgress
                        },
                ) {
                    Image(
                        painter = painterResource(R.drawable.kaidoc_logo_footer),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PreviewSplashContent() {
    SplashContent()
}
