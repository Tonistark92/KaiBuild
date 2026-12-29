package tech.techouse.kaibuild.features.splash.presentation

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.core.domain.model.UserRole
import tech.techouse.kaibuild.designsystem.components.text.TitleText
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.features.splash.R
import tech.techouse.kaibuild.features.splash.presentation.adaptutil.splashSpec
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
    toPulseScreen: () -> Unit,
    toHome: (Set<UserRole>) -> Unit,
) {
    val splashDestination by viewModel.route.collectAsStateWithLifecycle()

    var animFinished by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    SplashContent(
        onFinished = {
            animFinished = true
        },
    )

    SideEffect(splashDestination, animFinished) {
        if (!animFinished || hasNavigated) return@SideEffect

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
                toPulseScreen()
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
        animationSpec = tween(
            durationMillis = LOGO_EXPANSION_MS,
            easing = FastOutSlowInEasing,
        ),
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
            WindowCompat.getInsetsController(
                window,
                window.decorView,
            ).isAppearanceLightStatusBars = true
        }
    }

    LaunchedEffect(Unit) {
        delay(START_DELAY_MS.milliseconds)
        logoVisible = true

        delay(
            maxOf(
                LOGO_FADE_MS,
                LOGO_EXPANSION_MS,
            ).milliseconds,
        )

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
        val spec = splashSpec(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
                    // Logo and tagline.
                    Column(
                        modifier = Modifier
                            .drawWithContent {
                                val inset =
                                    size.width * (1f - logoProgress) / 2f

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
                                .width(spec.mainLogoWidth)
                                .aspectRatio(3.14f),
                        )
                        TitleText(
                            text = stringResource(R.string.keep_every_project_moving),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = KaiBuildTheme.spacing.large),
                            color = KaiBuildTheme.colors.text.body,
                            textAlign = TextAlign.Center,
                        )

                    }

                    Spacer(
                        modifier = Modifier.height(spec.contentSpacing),
                    )

                    // Loader: its space is reserved even when invisible.
                    Box(
                        modifier = Modifier.size(spec.loaderSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(spec.loaderSize)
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
                        .padding(vertical = spec.footerPadding)
                        .size(
                            width = spec.footerLogoWidth,
                            height = spec.footerLogoWidth / 4.5f,
                        )
                        .graphicsLayer {
                            alpha = logoProgress
                        },
                ) {
                    Image(
                        painter = painterResource(
                            R.drawable.kaidoc_logo_footer,
                        ),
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