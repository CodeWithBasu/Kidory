package com.kidory.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Immutable
data class StoryCarouselItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val worldBadge: String,
    @param:DrawableRes val coverRes: Int? = null,
    val hasAudio: Boolean = false,
    val tintHex: Long = 0xFFF5B041,
)

/**
 * Compact Air India Maharaja Club–sized 3D Hero Carousel:
 * - Compact square-ish card (~236.dp tall, 58.dp side padding) with clean peeking side strips
 * - Uncluttered artwork card + bold centered title & muted subtitle BELOW the card
 * - Continuous CRED 3D Y-axis tilt (±18°) + Air India horizontal inner-image parallax
 * - Canopi SharedTransitionLayout hero morph + zero clipped badges + 5s auto-advance
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun KiddooriStoryCarousel(
    stories: List<StoryCarouselItem>,
    activeStoryId: String? = null,
    isAmbientMuted: Boolean = false,
    accentColor: Color = Color(0xFFF5B041),
    titleColor: Color = Color(0xFF1A1012),
    subtitleColor: Color = Color(0xFF675A57),
    onOpenStory: (StoryCarouselItem, List<StoryCarouselItem>) -> Unit,
    onToggleMute: (() -> Unit)? = null,
    autoAdvanceMs: Long = 5000L,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    shareKeyActive: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val featured = remember(stories) { stories.take(20) }
    if (featured.isEmpty()) return
    val latestFeatured by rememberUpdatedState(featured)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { latestFeatured.size })
    val scope = rememberCoroutineScope()
    val heroShape = remember { RoundedCornerShape(22.dp) }

    LaunchedEffect(pagerState, featured.size, autoAdvanceMs) {
        if (autoAdvanceMs <= 0L) return@LaunchedEffect
        while (true) {
            delay(autoAdvanceMs)
            val size = latestFeatured.size
            if (size > 1 && !pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 58.dp),
            pageSpacing = 10.dp,
            flingBehavior = PagerDefaults.flingBehavior(state = pagerState),
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxWidth()
                .height(238.dp),
        ) { page ->
            val story = latestFeatured.getOrNull(page) ?: return@HorizontalPager
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1.5f, 1.5f)
            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
            val isCentered = pagerState.currentPage == page
            val isActive = activeStoryId == story.id
            val cardTint = remember(story.tintHex) { Color(story.tintHex) }
            val interaction = remember { MutableInteractionSource() }

            val overlayAlpha = (1f - absOffset * 2.0f).coerceIn(0f, 1f)
            val cardElevation = lerp(14.dp, 3.dp, absOffset)

            val sharedCoverMod = if (
                shareKeyActive && isCentered &&
                sharedTransitionScope != null && animatedVisibilityScope != null
            ) {
                with(sharedTransitionScope) {
                    Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "story_hero_${story.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = { _, _ -> spring(stiffness = 340f, dampingRatio = 0.84f) },
                    )
                }
            } else {
                Modifier
            }

            Surface(
                shape = heroShape,
                color = Color(0xFF12101A),
                shadowElevation = cardElevation,
                border = BorderStroke(
                    width = if (isActive) 1.8.dp else 1.dp,
                    brush = SolidColor(
                        if (isActive) accentColor.copy(alpha = 0.92f)
                        else Color.White.copy(alpha = lerp(0.24f, 0.10f, absOffset)),
                    ),
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = lerp(1f, 0.86f, absOffset)
                        scaleX = s
                        scaleY = lerp(1f, 0.84f, absOffset)
                        rotationY = (pageOffset * 18f).coerceIn(-24f, 24f)
                        translationX = pageOffset * 28.dp.toPx()
                        translationY = absOffset * 8.dp.toPx()
                        alpha = lerp(1f, 0.72f, absOffset)
                        cameraDistance = 12f * density
                    }
                    .then(sharedCoverMod)
                    .tactilePress(interaction, pressedScale = 0.96f)
                    .clickable(interactionSource = interaction, indication = null) {
                        if (isCentered) {
                            onOpenStory(story, latestFeatured)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        cardTint.copy(alpha = 0.76f),
                                        Color(0xFF15131E),
                                        Color(0xFF0B0A10),
                                    ),
                                ),
                            ),
                    )

                    // Air India continuous horizontal parallax glide inside the clean compact frame
                    if (story.coverRes != null) {
                        Image(
                            painter = painterResource(story.coverRes),
                            contentDescription = story.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val zoom = 1.20f + absOffset * 0.08f
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = pageOffset * 110f
                                },
                        )
                    }

                    // Minimal top-left World / Reading pill (zero text clutter at bottom)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .graphicsLayer { alpha = overlayAlpha }
                            .clip(CircleShape)
                            .background(Color(0xB80B0A10))
                            .border(
                                width = 1.dp,
                                color = if (isActive) accentColor.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.22f),
                                shape = CircleShape,
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (isActive) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(11.dp)) {
                                AmbientGlowPulse(color = accentColor, radiusDp = 8.dp)
                                Icon(
                                    imageVector = KidoryIcons.Play,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(10.dp),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = KidoryIcons.Library,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                        Text(
                            text = if (isActive) "READING" else story.worldBadge.uppercase(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                        )
                    }

                    if (isCentered && onToggleMute != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .graphicsLayer { alpha = overlayAlpha }
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(0xB80C0C10))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                                .clickable(onClick = onToggleMute),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isAmbientMuted) KidoryIcons.VolumeOff else KidoryIcons.VolumeOn,
                                contentDescription = if (isAmbientMuted) "Unmute ambient audio" else "Mute ambient audio",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    } else if (story.hasAudio) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .graphicsLayer { alpha = overlayAlpha }
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0x990C0C10)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = KidoryIcons.Audio,
                                contentDescription = "Audio narration available",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }

        // Clean centered caption BELOW the card matching Air India Maharaja Club reference
        val currentStory = latestFeatured.getOrNull(pagerState.currentPage.coerceIn(0, latestFeatured.lastIndex))
        if (currentStory != null) {
            Spacer(Modifier.height(12.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp)
                    .clickable { onOpenStory(currentStory, latestFeatured) },
            ) {
                Text(
                    text = currentStory.title.uppercase(),
                    color = titleColor,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = currentStory.subtitle,
                    color = subtitleColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
