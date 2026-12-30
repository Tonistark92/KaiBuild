
package tech.techouse.kaibuild.features.splash.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
private const val AFTER_LOGO_DELAY_MS = 350L
private const val LOADER_FADE_MS = 300
private const val LOADER_VISIBLE_MS = 800L

private const val START_SCALE = 0.72f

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
    val inPreview = LocalInspectionMode.current

    val progress = remember {
        Animatable(if (inPreview) 1f else 0f)
    }

    var showLoader by remember { mutableStateOf(false) }
    val finished by rememberUpdatedState(onFinished)

    val loaderAlpha by animateFloatAsState(
        targetValue = if (showLoader) 1f else 0f,
        animationSpec = tween(LOADER_FADE_MS),
        label = "loaderAlpha",
    )

    LaunchedEffect(Unit) {
        if (inPreview) return@LaunchedEffect

        delay(START_DELAY_MS.milliseconds)

        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = LOGO_EXPANSION_MS,
                easing = FastOutSlowInEasing,
            ),
        )

        delay(AFTER_LOGO_DELAY_MS.milliseconds)

        showLoader = true

        delay(LOADER_VISIBLE_MS.milliseconds)

        finished()
    }

    // Grows from its own center while going from faded to solid.
    val zoomIn: GraphicsLayerScope.() -> Unit = {
        val scale = START_SCALE + (1f - START_SCALE) * progress.value

        scaleX = scale
        scaleY = scale
        alpha = progress.value
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(KaiBuildTheme.colors.background.screen),
    ) {
        val spec = splashSpec(
            maxWidth = maxWidth,
            maxHeight = maxHeight,
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.graphicsLayer(zoomIn),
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
                        .padding(
                            horizontal = KaiBuildTheme.spacing.large,
                        ),
                    color = KaiBuildTheme.colors.text.body,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(
                modifier = Modifier.height(spec.contentSpacing),
            )

            // Its space is reserved even while invisible.
            CircularProgressIndicator(
                modifier = Modifier
                    .size(spec.loaderSize)
                    .graphicsLayer {
                        alpha = loaderAlpha
                    },
            )
        }

        // Powered by footer
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(vertical = spec.footerPadding)
                .graphicsLayer(zoomIn),
            horizontalArrangement = Arrangement.spacedBy(
                KaiBuildTheme.spacing.extraSmall,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.powered_by),
                style = KaiBuildTheme.typography.bodySmall,
                color = KaiBuildTheme.colors.text.secondary,
            )

            Image(
                painter = painterResource(R.drawable.kaidoc_logo_footer),
                contentDescription = "KAITECH",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(18.dp),
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PreviewSplashContent() {
    KaiBuildTheme {
        SplashContent()
    }
}
