package tech.techouse.kaibuild.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexAlignSelf
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexDirection
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme
import tech.techouse.kaibuild.onboarding.PagerIndicator
import tech.techouse.kaibuild.onboarding.R
import tech.techouse.kaibuild.onboarding.presentation.components.OnboardingHeader
import tech.techouse.kaibuild.onboarding.domain.model.OnboardingPage
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.ui.graphics.graphicsLayer
import tech.techouse.kaibuild.core.presentation.utils.adaptive.KaiBuildAdaptivePreviews
import tech.techouse.kaibuild.onboarding.presentation.adaptutil.OnboardingArrangement
import tech.techouse.kaibuild.onboarding.presentation.adaptutil.rememberOnboardingSpec
import tech.techouse.kaibuild.onboarding.presentation.adaptutil.shadowOffset
import tech.techouse.kaibuild.onboarding.presentation.adaptutil.sheetShape
import tech.techouse.kaibuild.onboarding.presentation.components.GlowBackground
import kotlin.math.abs

private const val BloomPage = 1

// -----------------------------------------------------------------------------
// Screen entry point
// -----------------------------------------------------------------------------

@Composable
fun OnBoardingRoute(
    viewModel: OnBoardingViewModel = koinViewModel(),
    toLoginScreen: () -> Unit,
) {
    val pages by viewModel.uiState.collectAsStateWithLifecycle()

    OnBoardingScreen(
        pages = pages,
        onFinished = {
            viewModel.setIsNotFirstTime()
            toLoginScreen()
        },
    )
}

// -----------------------------------------------------------------------------
// Screen content
// -----------------------------------------------------------------------------

@Composable
fun OnBoardingScreen(
    pages: List<OnboardingPage>,
    onFinished: () -> Unit,
) {
    val spec = rememberOnboardingSpec()

    // Keep state above the arrangement switch.
    // Changing orientation or window size won't recreate the pager state.
    val pagerState = rememberPagerState(
        pageCount = { pages.size },
    )

    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage >= pages.lastIndex
    val layoutDirection = LocalLayoutDirection.current

    val mediaPane: @Composable (Modifier) -> Unit = { modifier ->
        OnboardingMediaPane(
            pages = pages,
            pagerState = pagerState,
            showSkip = !isLastPage,
            onSkip = onFinished,
            horizontalPadding = spec.mediaPadding,
            modifier = modifier,
        )
    }

    val sheet: @Composable (Modifier) -> Unit = { modifier ->
        OnboardingSheet(
            pages = pages,
            currentPage = currentPage,
            isLastPage = isLastPage,
            onAction = {
                if (isLastPage) {
                    onFinished()
                } else {
                    scope.launch {
                        pagerState.animateScrollToPage(currentPage + 1)
                    }
                }
            },
            shape = spec.arrangement.sheetShape(),
            shadowOffset = spec.arrangement.shadowOffset(layoutDirection),
            contentMaxWidth = spec.sheetContentMaxWidth,
            modifier = modifier,
        )
    }

    val rootModifier = Modifier
        .fillMaxSize()
        .background(KaiBuildTheme.colorscheme.background)
        .safeDrawingPadding()

    when (spec.arrangement) {
        OnboardingArrangement.Stacked -> {
            Column(modifier = rootModifier) {
                mediaPane(
                    Modifier
                        .weight(1f - spec.sheetShare)
                        .fillMaxWidth(),
                )

                sheet(
                    Modifier
                        .weight(spec.sheetShare)
                        .fillMaxWidth(),
                )
            }
        }

        OnboardingArrangement.SideBySide -> {
            Row(modifier = rootModifier) {
                mediaPane(
                    Modifier
                        .weight(1f - spec.sheetShare)
                        .fillMaxHeight(),
                )

                sheet(
                    Modifier
                        .weight(spec.sheetShare)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Media pane
// -----------------------------------------------------------------------------

@Composable
private fun OnboardingMediaPane(
    pages: List<OnboardingPage>,
    pagerState: PagerState,
    showSkip: Boolean,
    onSkip: () -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        // Fills the whole pane, so the circles can spill around the image
        BloomGlow(
            pagerState = pagerState,
            modifier = Modifier.matchParentSize(),
        )

        Column(Modifier.fillMaxSize()) {
            OnboardingHeader(
                showSkip = showSkip,
                onSkip = onSkip,
            )

            OnboardingPager(
                pages = pages,
                pagerState = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        horizontal = horizontalPadding,
                        vertical = KaiBuildTheme.spacing.medium,
                    ),
            )
        }
    }
}

@Composable
private fun OnboardingPager(
    pages: List<OnboardingPage>,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val painters = pages.map { painterResource(it.imageRes) }
        val smallestAspectRatio = painters.minOfOrNull { it.aspectRatio() } ?: 1f

        // Fit the pager by both width and height.
        val pagerWidth = minOf(
            maxWidth,
            maxHeight * smallestAspectRatio,
        )
        // The tallest image defines the height, and it never changes while swiping
        val pagerHeight = pagerWidth / smallestAspectRatio

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.size(width = pagerWidth, height = pagerHeight),
            pageSpacing = KaiBuildTheme.spacing.large,
        ) { position ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center, // shorter images sit in the middle
            ) {
                OnboardingImage(painter = painters[position])
            }
        }
    }
}
@Composable
private fun BloomGlow(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val landed = pagerState.settledPage == BloomPage

    // Timed part: blooms slowly after landing, and reverses from wherever
    // it currently is as soon as we leave (retargeting is automatic).
    val entered = animateFloatAsState(
        targetValue = if (landed) 1f else 0f,
        animationSpec = if (landed) {
            tween(durationMillis = 2500, easing = LinearOutSlowInEasing)
        } else {
            tween(durationMillis = 250)
        },
        label = "bloomEntered",
    )

    GlowBackground(
        modifier = modifier,
        bloom = {
            // Gesture part: 1 when exactly on the bloom page, 0 one page away.
            // Read during draw, so swiping doesn't recompose anything.
            val position = pagerState.currentPage + pagerState.currentPageOffsetFraction
            val proximity = (1f - abs(position - BloomPage)).coerceIn(0f, 1f)
            entered.value * proximity
        },
    )
}
@Composable
private fun OnboardingImage(
    painter: Painter,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painter,
        contentDescription = null,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(KaiBuildTheme.spacing.extraLarge)),
        contentScale = ContentScale.FillWidth,
    )
}

private val GlowInset = 24.dp

private fun Painter.aspectRatio(): Float =
    intrinsicSize
        .takeIf { it.isSpecified && it.height > 0f }
        ?.let { it.width / it.height }
        ?: 1f

// -----------------------------------------------------------------------------
// Sheet
// -----------------------------------------------------------------------------

@Composable
private fun OnboardingSheet(
    pages: List<OnboardingPage>,
    currentPage: Int,
    isLastPage: Boolean,
    onAction: () -> Unit,
    shape: RoundedCornerShape,
    shadowOffset: DpOffset,
    contentMaxWidth: Dp,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = KaiBuildTheme.radius.extraLarge,
                spread = 0.dp,
                color = KaiBuildTheme.colors.static.black.copy(alpha = 0.25f),
                offset = shadowOffset,
            ),
        ),
        shape = shape,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
        ),
        colors = CardDefaults.cardColors(
            containerColor = KaiBuildTheme.colors.background.card,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            val minHeight = maxHeight

            Column(
                modifier = Modifier
                    .widthIn(max = contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minHeight)
                    .padding(
                        horizontal = KaiBuildTheme.spacing.small,
                        vertical = KaiBuildTheme.spacing.medium,
                    ),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                OnboardingTexts(
                    pages = pages,
                    currentPage = currentPage,
                )

                Spacer(
                    Modifier.height(KaiBuildTheme.spacing.large),
                )

                OnboardingFooter(
                    pageCount = pages.size,
                    currentPage = currentPage,
                    isLastPage = isLastPage,
                    onAction = onAction,
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Onboarding text
// -----------------------------------------------------------------------------

@Composable
private fun OnboardingTexts(
    pages: List<OnboardingPage>,
    currentPage: Int,
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Reserve the height of the longest page.
        pages.forEach { page ->
            OnboardingText(
                page = page,
                modifier = Modifier
                    .alpha(0f)
                    .clearAndSetSemantics {},
            )
        }

        Crossfade(
            targetState = currentPage,
            animationSpec = tween(
                durationMillis = 1100,
                easing = FastOutSlowInEasing,
            ),
            label = "onboarding_text",
        ) { index ->
            pages.getOrNull(index)?.let { page ->
                OnboardingText(page)
            }
        }
    }
}

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
private fun OnboardingText(
    page: OnboardingPage,
    modifier: Modifier = Modifier,
) {
    val typography = KaiBuildTheme.typography
    val spacing = KaiBuildTheme.spacing

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(page.titleResId),
            style = typography.titleMedium,
            textAlign = TextAlign.Center,
        )

        Spacer(
            Modifier.height(spacing.small),
        )

        Text(
            text = stringResource(page.descriptionResId),
            style = typography.bodyLarge,
            color = KaiBuildTheme.colorscheme.onBackground.copy(
                alpha = 0.7f,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

// -----------------------------------------------------------------------------
// Footer
// -----------------------------------------------------------------------------

@Composable
private fun OnboardingFooter(
    pageCount: Int,
    currentPage: Int,
    isLastPage: Boolean,
    onAction: () -> Unit,
) {
    val spacing = KaiBuildTheme.spacing

    FlexBox(
        modifier = Modifier.fillMaxWidth(),
        config = {
//            val roomy = constraints.maxWidth >= 420.dp.roundToPx()

            direction(FlexDirection.Column)

            alignItems(FlexAlignItems.Center)
            gap(spacing.large)
        },
    ) {
        PagerIndicator(
            pageCount = pageCount,
            currentPage = currentPage,
            activeColor = MaterialTheme.colorScheme.primary,
            spacing = spacing.extraSmall,
        )

        Button(
            onClick = onAction,
            modifier = Modifier
                .height(52.dp)
                .flex {
                    grow(1f)
                    alignSelf(FlexAlignSelf.Stretch)
                },
            shape = RoundedCornerShape(spacing.small),
        )  {
            AnimatedContent(
                targetState = isLastPage,
                transitionSpec = {
                    (fadeIn(tween(220, delayMillis = 90)) +
                            slideInVertically(tween(220, delayMillis = 90)) { it / 2 })
                        .togetherWith(
                            fadeOut(tween(90)) +
                                    slideOutVertically(tween(90)) { -it / 2 }
                        )
                },
                label = "onboarding_button_text",
            ) { last ->
                Text(
                    text = stringResource(
                        if (last) R.string.onboarding_get_started else R.string.onboarding_next,
                    ),
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Previews
// -----------------------------------------------------------------------------

@KaiBuildAdaptivePreviews
@Composable
private fun OnBoardingScreenPreview() {
    KaiBuildTheme {
        OnBoardingScreen(
            pages = listOf(
                OnboardingPage(
                    titleResId = R.string.onboarding_documents_title,
                    descriptionResId = R.string.onboarding_documents_subtitle,
                    imageRes = R.drawable.onboarding_1,
                ),
                OnboardingPage(
                    titleResId = R.string.onboarding_approval_title,
                    descriptionResId = R.string.onboarding_approval_subtitle,
                    imageRes = R.drawable.onboarding_2,
                ),
                OnboardingPage(
                    titleResId = R.string.onboarding_progress_title,
                    descriptionResId = R.string.onboarding_progress_subtitle,
                    imageRes = R.drawable.onboarding_3,
                ),
            ),
            onFinished = {},
        )
    }
}
