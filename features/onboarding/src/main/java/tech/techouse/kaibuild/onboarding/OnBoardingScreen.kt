package tech.techouse.kaibuild.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.Immutable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.core.presentation.utils.adaptive.rememberIsLandscape
import tech.techouse.kaibuild.core.presentation.utils.adaptive.rememberIsMediumOrWider
import tech.techouse.kaibuild.onboarding.components.OnboardingHeader
import tech.techouse.kaibuild.onboarding.components.cornerGlows
import tech.techouse.kaibuild.onboarding.domain.model.OnboardingPage
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import tech.techouse.kaibuild.designsystem.components.text.KaiBuildText
import tech.techouse.kaibuild.designsystem.styles.typography.KaiBuildTextStyles
import tech.techouse.kaibuild.designsystem.theme.DefaultKaiBuildSpacing
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

// ------------------------------------------------------------------------------------------
// 1. DECISIONS: one place that turns "what kind of window is this" into "what layout do I use"
// ------------------------------------------------------------------------------------------

private const val BloomPage = 1

enum class OnboardingArrangement { Stacked, SideBySide }

/** Everything that changes between window sizes lives here, so the composables below stay dumb. */
@Immutable
data class OnboardingSpec(
    val arrangement: OnboardingArrangement,
    val sheetShare: Float,          // share of the main axis taken by the sheet
    val mediaPadding: Dp,           // breathing room around the image pager
    val sheetContentMaxWidth: Dp,   // keeps text/button at a readable width on wide sheets
)

private val PhoneSpec = OnboardingSpec(
    arrangement = OnboardingArrangement.Stacked,
    sheetShare = 0.38f,
    mediaPadding = DefaultKaiBuildSpacing.large,
    sheetContentMaxWidth = 480.dp,
)

private val TabletPortraitSpec = OnboardingSpec(
    arrangement = OnboardingArrangement.Stacked,
    sheetShare = 0.30f,
    mediaPadding = DefaultKaiBuildSpacing.huge,
    sheetContentMaxWidth = 520.dp,
)

private val LandscapeSpec = OnboardingSpec(
    arrangement = OnboardingArrangement.SideBySide,
    sheetShare = 0.42f,
    mediaPadding = DefaultKaiBuildSpacing.extraLarge,
    sheetContentMaxWidth = 480.dp,
)

@Composable
private fun rememberOnboardingSpec(): OnboardingSpec {
    // Both are derived queries: this function only recomposes when one of them flips.
    val landscape =  rememberIsLandscape()
    val mediumOrWider = rememberIsMediumOrWider()
    return when {
        landscape -> LandscapeSpec
        mediumOrWider -> TabletPortraitSpec
        else -> PhoneSpec
    }
}

@Composable
private fun OnboardingArrangement.sheetShape(): RoundedCornerShape = when (this) {
    OnboardingArrangement.Stacked -> RoundedCornerShape(
        topStart = KaiBuildTheme.spacing.extraLarge,
        topEnd = KaiBuildTheme.spacing.medium
    )

    OnboardingArrangement.SideBySide -> RoundedCornerShape(
        topStart = KaiBuildTheme.spacing.extraLarge,
        bottomStart = KaiBuildTheme.spacing.medium
    )
}

private fun OnboardingArrangement.shadowOffset(direction: LayoutDirection): DpOffset = when (this) {
    OnboardingArrangement.Stacked -> DpOffset(0.dp, (-10).dp)
    OnboardingArrangement.SideBySide ->
        DpOffset(if (direction == LayoutDirection.Ltr) (-10).dp else 10.dp, 0.dp)
}

// ------------------------------------------------------------------------------------------
// 2. SCREEN
// ------------------------------------------------------------------------------------------

@Composable
fun OnBoardingScreen(
    viewModel: OnBoardingViewModel = koinViewModel(),
    toLoginScreen: () -> Unit,
) {
    val pages by viewModel.uiState.collectAsStateWithLifecycle()

    OnBoardingContent(
        pages = pages,
        onFinished = {
            viewModel.setIsNotFirstTime()
            toLoginScreen()
        },
    )
}

@Composable
fun OnBoardingContent(
    pages: List<OnboardingPage>,
    onFinished: () -> Unit,
) {
    val spec = rememberOnboardingSpec()
    // State is hoisted ABOVE the arrangement switch, so rotating / resizing keeps the current page.
    val pagerState = rememberPagerState(pageCount = { pages.size })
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
                if (isLastPage) onFinished()
                else scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
            },
            shape = spec.arrangement.sheetShape(),
            shadowOffset = spec.arrangement.shadowOffset(layoutDirection),
            contentMaxWidth = spec.sheetContentMaxWidth,
            modifier = modifier,
        )
    }

    val root = Modifier
        .fillMaxSize()
        .background(KaiBuildTheme.colorscheme.background)
        .safeDrawingPadding() // status bar + nav bar + display cutout (matters in landscape)

    // Column vs Row with weights: no intrinsic measurements, safe with Pager / BoxWithConstraints.
    when (spec.arrangement) {
        OnboardingArrangement.Stacked -> Column(root) {
            mediaPane(
                Modifier
                    .weight(1f - spec.sheetShare)
                    .fillMaxWidth()
            )
            sheet(
                Modifier
                    .weight(spec.sheetShare)
                    .fillMaxWidth()
            )
        }

        OnboardingArrangement.SideBySide -> Row(root) {
            mediaPane(
                Modifier
                    .weight(1f - spec.sheetShare)
                    .fillMaxHeight()
            )
            sheet(
                Modifier
                    .weight(spec.sheetShare)
                    .fillMaxHeight()
            )
        }
    }
}

// ------------------------------------------------------------------------------------------
// 3. MEDIA PANE: header + image pager, sized by the space THIS pane actually gets
// ------------------------------------------------------------------------------------------

@Composable
private fun OnboardingMediaPane(
    pages: List<OnboardingPage>,
    pagerState: PagerState,
    showSkip: Boolean,
    onSkip: () -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        OnboardingHeader(showSkip = showSkip, onSkip = onSkip)

        // BoxWithConstraints answers "how much room does this component have?".
        // That's different from mediaQuery's "how big is the window?": in split-screen or a
        // list-detail pane, the pane can be much smaller than the window.
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = KaiBuildTheme.spacing.medium),
            contentAlignment = Alignment.Center,
        ) {
            val painters = pages.map { painterResource(it.imageRes) }
            val tallestRatio = painters.minOfOrNull { it.aspectRatio() } ?: 1f

            // Fit by width AND height: the tallest page must never be taller than the pane.
            val pagerWidth = minOf(maxWidth, maxHeight * tallestRatio)

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.width(pagerWidth),
                pageSpacing = KaiBuildTheme.spacing.large,
            ) { position ->
                BloomingImage(
                    painter = painters[position],
                    bloomActive = position == BloomPage && pagerState.settledPage == BloomPage,
                )
            }
        }
    }
}

@Composable
private fun BloomingImage(
    painter: Painter,
    bloomActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val bloom = remember { Animatable(0f) }
    LaunchedEffect(bloomActive) {
        if (bloomActive) {
            bloom.animateTo(0.8f, tween(durationMillis = 1500, easing = LinearOutSlowInEasing))
        } else {
            bloom.snapTo(0f)
        }
    }
    Image(
        painter = painter,
        contentDescription = null,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(KaiBuildTheme.spacing.extraLarge))
            .cornerGlows(progress = { bloom.value }, imageAspectRatio = painter.aspectRatio()),
        contentScale = ContentScale.FillWidth,
    )
}

private fun Painter.aspectRatio(): Float =
    intrinsicSize.takeIf { it.isSpecified && it.height > 0f }?.let { it.width / it.height } ?: 1f

// ------------------------------------------------------------------------------------------
// 4. SHEET: texts + footer, scrollable fallback for tiny windows / large font scale
// ------------------------------------------------------------------------------------------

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
                radius = 32.dp,
                spread = 0.dp,
                color = Color.Black.copy(alpha = 0.25f),
                offset = shadowOffset,
            ),
        ),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = KaiBuildTheme.colors.background.card),
    ) {
        // "Centered when it fits, scrolls when it doesn't": min height = the space we were given.
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val minHeight = maxHeight
            Column(
                modifier = Modifier
                    .widthIn(max = contentMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minHeight)
                    .padding(horizontal =KaiBuildTheme.spacing.large, vertical =KaiBuildTheme.spacing.medium),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                OnboardingTexts(pages = pages, currentPage = currentPage)
                Spacer(Modifier.height(KaiBuildTheme.spacing.large))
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

@Composable
private fun OnboardingTexts(pages: List<OnboardingPage>, currentPage: Int) {
    Box(contentAlignment = Alignment.TopCenter) {
        // Invisible copies reserve the height of the LONGEST page, so the dots and button never jump.
        // This replaces the hard-coded heightIn(min = 100.dp): it adapts to font scale and language.
        pages.forEach { page ->
            OnboardingText(
                page, Modifier
                    .alpha(0f)
                    .clearAndSetSemantics { })
        }
        Crossfade(
            targetState = currentPage,
            animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            label = "onboarding_text",
        ) { index ->
            pages.getOrNull(index)?.let { OnboardingText(it) }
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
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(page.titleResId),
            style = typography.titleMedium,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(spacing.small))

        Text(
            text = stringResource(page.descriptionResId),
            style = typography.bodyMedium,
            color = KaiBuildTheme.colorscheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(spacing.small))


        KaiBuildText("Hello", style = KaiBuildTextStyles.titleMedium)
    }
}

// ------------------------------------------------------------------------------------------
// 5. FOOTER: the FlexBox showcase
//    Narrow sheet  -> dots above a full-width button   (Column)
//    Roomy sheet   -> dots beside a growing button      (Row)
//    `config` runs in the LAYOUT phase and exposes this container's own `constraints`, so the
//    switch happens without recomposition and without any window-level query.
// ------------------------------------------------------------------------------------------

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
            val roomy = constraints.maxWidth >= 420.dp.roundToPx()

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
        ) {
            Text(
                text = stringResource(
                    if (isLastPage) {
                        R.string.onboarding_get_started
                    } else {
                        R.string.onboarding_next
                    }
                )
            )
        }
    }
}

// ------------------------------------------------------------------------------------------
// 6. PREVIEWS: one function, four window sizes
// ------------------------------------------------------------------------------------------

@Preview(name = "Phone portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Preview(name = "Phone landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Preview(name = "Tablet portrait", widthDp = 800, heightDp = 1280, showBackground = true)
@Preview(name = "Tablet landscape", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
private fun OnBoardingContentPreview() {
        KaiBuildTheme {
            OnBoardingContent(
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