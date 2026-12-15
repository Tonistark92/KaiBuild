package tech.techouse.kaibuild.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import tech.techouse.kaibuild.designsystem.KaiBuildTheme
import tech.techouse.kaibuild.onboarding.components.SkipButton
import tech.techouse.kaibuild.onboarding.domain.model.OnboardingPage

private val SheetShape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)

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
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage >= pages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top bar. Fixed height so the image does not jump when Skip disappears on the last page.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            if (!isLastPage) SkipButton(onFinished)
        }

        // Pages. The bottom padding leaves a free, unclipped strip above the card:
        // the card's shadow is drawn into this space.
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 24.dp),
            contentPadding = PaddingValues(horizontal = 24.dp),
            pageSpacing = 16.dp,
        ) { position ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = pages[position].imageRes),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        // Bottom sheet: title, subtitle, dots, button.
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = SheetShape,
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.25f),
                ),
            shape = SheetShape,
            // The shadow comes from Modifier.shadow above. Card elevation 0 avoids a second, blurry one.
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(
                contentColor = KaiBuildTheme.colorScheme.onBackground,
                containerColor = KaiBuildTheme.colorScheme.background,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Minimum height keeps the dots and the button still when the texts differ in length.
                Box(
                    modifier = Modifier.heightIn(min = 96.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Crossfade(targetState = currentPage, label = "onboarding_text") { index ->
                        pages.getOrNull(index)?.let { page ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(page.titleResId),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = stringResource(page.descriptionResId),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KaiBuildTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                PagerIndicator(
                    pageCount = pages.size,
                    currentPage = currentPage,
                    activeColor = MaterialTheme.colorScheme.primary,
                    spacing = 3.dp,
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinished()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(currentPage + 1) }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (isLastPage) R.string.onboarding_get_started else R.string.onboarding_next,
                        ),
                    )
                }
            }
        }
    }
}

@Preview(name = "Onboarding Content", showBackground = true, showSystemUi = true)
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