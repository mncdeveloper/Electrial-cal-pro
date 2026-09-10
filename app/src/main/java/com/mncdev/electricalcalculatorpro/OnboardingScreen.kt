package com.mncdev.electricalcalculatorpro

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.RenderMode
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

private data class OnboardingSlide(
    val rawRes: Int,
    val titleRes: Int,
    val subtitleRes: Int
)

private val onboardingSlides = listOf(
    OnboardingSlide(R.raw.slide_1, R.string.onboarding_slide1_title, R.string.onboarding_slide1_subtitle),
    OnboardingSlide(R.raw.slide_2, R.string.onboarding_slide2_title, R.string.onboarding_slide2_subtitle),
    OnboardingSlide(R.raw.slide_3, R.string.onboarding_slide3_title, R.string.onboarding_slide3_subtitle),
    OnboardingSlide(R.raw.slide_4, R.string.onboarding_slide4_title, R.string.onboarding_slide4_subtitle)
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentSlide by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val screen = rememberScreenInfo()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    BackHandler {
        if (currentSlide > 0) {
            currentSlide--
        } else {
            (context as? Activity)?.finish()
        }
    }

    val isLandscape = screen.isLandscape

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PremiumTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Top Action Slot: Subtle Skip Button (Slides 1..3)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (currentSlide < onboardingSlides.size - 1) {
                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_skip),
                            style = PremiumTheme.typography.body.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PremiumTheme.colors.secondaryText
                            )
                        )
                    }
                }
            }

            if (isLandscape) {
                // Adaptive Landscape Layout
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(max = 240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        HeroAnimationArea(slide = onboardingSlides[currentSlide], isCompact = screen.isCompact)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        SlideTextContent(slide = onboardingSlides[currentSlide], isCompact = screen.isCompact)

                        Spacer(Modifier.height(16.dp))

                        OnboardingPageIndicator(
                            pageCount = onboardingSlides.size,
                            currentPage = currentSlide
                        )

                        Spacer(Modifier.height(20.dp))

                        PremiumGradientButton(
                            isLastSlide = currentSlide == onboardingSlides.size - 1,
                            onClick = {
                                if (currentSlide < onboardingSlides.size - 1) {
                                    currentSlide++
                                } else {
                                    onComplete()
                                }
                            }
                        )
                    }
                }
            } else {
                // Portrait Layout
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(Modifier.height(12.dp))

                    AnimatedContent(
                        targetState = currentSlide,
                        transitionSpec = {
                            val slideDirection = if (targetState > initialState) {
                                if (isRtl) -1 else 1
                            } else {
                                if (isRtl) 1 else -1
                            }
                            (slideInHorizontally { width -> slideDirection * width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -slideDirection * width } + fadeOut()
                            )
                        },
                        label = "OnboardingSlideTransition"
                    ) { targetIndex ->
                        val slide = onboardingSlides[targetIndex]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HeroAnimationArea(slide = slide, isCompact = screen.isCompact)

                            Spacer(Modifier.height(24.dp))

                            SlideTextContent(slide = slide, isCompact = screen.isCompact)
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OnboardingPageIndicator(
                            pageCount = onboardingSlides.size,
                            currentPage = currentSlide
                        )

                        Spacer(Modifier.height(28.dp))

                        PremiumGradientButton(
                            isLastSlide = currentSlide == onboardingSlides.size - 1,
                            onClick = {
                                if (currentSlide < onboardingSlides.size - 1) {
                                    currentSlide++
                                } else {
                                    onComplete()
                                }
                            }
                        )

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroAnimationArea(slide: OnboardingSlide, isCompact: Boolean) {
    val heroHeight = if (isCompact) 230.dp else 270.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight),
        contentAlignment = Alignment.Center
    ) {
        SlideLottieView(slide = slide, isCompact = isCompact)
    }
}

@Composable
private fun SlideLottieView(slide: OnboardingSlide, isCompact: Boolean) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(slide.rawRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    // slide_3.json has special size handling; cap max dimension appropriately
    val maxDimension = if (slide.rawRes == R.raw.slide_3) {
        if (isCompact) 200.dp else 240.dp
    } else {
        if (isCompact) 230.dp else 260.dp
    }

    LottieAnimation(
        composition = composition,
        progress = { progress },
        enableMergePaths = true,
        renderMode = RenderMode.SOFTWARE,
        contentScale = ContentScale.Fit,
        modifier = Modifier.sizeIn(
            maxWidth = maxDimension,
            maxHeight = maxDimension
        )
    )
}

@Composable
private fun SlideTextContent(slide: OnboardingSlide, isCompact: Boolean) {
    val titleSize = if (isCompact) 26.sp else 30.sp
    val subtitleSize = if (isCompact) 15.sp else 16.sp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(0.92f)
    ) {
        Text(
            text = stringResource(slide.titleRes),
            style = PremiumTheme.typography.headline.copy(
                fontSize = titleSize,
                fontWeight = FontWeight.Bold,
                color = PremiumTheme.colors.primaryText,
                lineHeight = (titleSize.value * 1.25f).sp
            ),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = stringResource(slide.subtitleRes),
            style = PremiumTheme.typography.body.copy(
                fontSize = subtitleSize,
                color = PremiumTheme.colors.secondaryText,
                lineHeight = (subtitleSize.value * 1.45f).sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OnboardingPageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    val desc = stringResource(R.string.onboarding_page_indicator, currentPage + 1, pageCount)

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.semantics { contentDescription = desc }
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val activeColor = PremiumBrandColors.ElectricalBlue
            val inactiveColor = PremiumTheme.colors.border

            if (isSelected) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = activeColor,
                    modifier = Modifier
                        .width(24.dp)
                        .height(8.dp)
                ) {}
            } else {
                Surface(
                    shape = CircleShape,
                    color = inactiveColor,
                    modifier = Modifier.size(8.dp)
                ) {}
            }
        }
    }
}

@Composable
private fun PremiumGradientButton(
    isLastSlide: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = if (isLastSlide) {
        stringResource(R.string.action_get_started)
    } else {
        stringResource(R.string.action_next)
    }

    Surface(
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth(0.9f)
            .height(58.dp),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
    ) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(PremiumGradients.Primary)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    text = label,
                    style = PremiumTheme.typography.title.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
