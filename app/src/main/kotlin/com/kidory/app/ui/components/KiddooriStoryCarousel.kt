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
 * True 120Hz CRED 3D Perspective + Air India Parallax Hero Carousel:
 * - Continuous `pageOffset` driving genuine Y-axis 3D card tilt (±22°), depth scale (0.85 → 1.0),
 *   and elevated drop shadows on peeking side cards
 * - Inner cover illustration glides horizontally at independent parallax speed inside each card
 * - Zero clipped letters or badges on side strips (smooth alpha tied to scroll offset)
 * - Canopi SharedTransitionLayout hero morph into StoryDetailScreen
 * - Dot-free bottom edge + gentle 5-second touch-aware auto-advance
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun KiddooriStoryCarousel(
    stories: List<StoryCarouselItem>,
    activeStoryId: String? = null,
    isAmbientMuted: Boolean = false,
    accentColor: Color = Color(0xFFF5B041),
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
    val heroShape = remember { RoundedCornerShape(28.dp) }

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

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 52.dp),
        pageSpacing = 2.dp,
        flingBehavior = PagerDefaults.flingBehavior(state = pagerState),
        beyondViewportPageCount = 1,
        modifier = modifier
            .fillMaxWidth()
            .height(366.dp),
    ) { page ->
        val story = latestFeatured.getOrNull(page) ?: return@HorizontalPager
        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1.5f, 1.5f)
        val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
        val isCentered = pagerState.currentPage == page
        val isActive = activeStoryId == story.id
        val cardTint = remember(story.tintHex) { Color(story.tintHex) }
        val interaction = remember { MutableInteractionSource() }

        // Smooth continuous badge/text fade so flanking 3D cards never clip letters
        val overlayAlpha = (1f - absOffset * 1.95f).coerceIn(0f, 1f)
        val cardElevation = lerp(20.dp, 4.dp, absOffset)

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
                width = if (isActive) 2.dp else 1.2.dp,
                brush = SolidColor(
                    if (isActive) accentColor.copy(alpha = 0.94f)
                    else Color.White.copy(alpha = lerp(0.28f, 0.12f, absOffset)),
                ),
            ),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // CRED-style unmistakable 3D perspective carousel tilt + depth scaling
                    val s = lerp(1f, 0.85f, absOffset)
                    scaleX = s
                    scaleY = lerp(1f, 0.81f, absOffset)
                    rotationY = (pageOffset * 20f).coerceIn(-26f, 26f)
                    translationX = -pageOffset * 14.dp.toPx()
                    translationY = absOffset * 14.dp.toPx()
                    alpha = lerp(1f, 0.78f, absOffset)
                    cameraDistance = 11f * density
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
                // Tinted backdrop fallback
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    cardTint.copy(alpha = 0.78f),
                                    Color(0xFF15131E),
                                    Color(0xFF0B0A10),
                                ),
                            ),
                        ),
                )

                // Air India-style continuous horizontal parallax glide inside the 3D card frame
                if (story.coverRes != null) {
                    Image(
                        painter = painterResource(story.coverRes),
                        contentDescription = story.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val zoom = 1.22f + absOffset * 0.08f
                                scaleX = zoom
                                scaleY = zoom
                                translationX = pageOffset * 145f
                            },
                    )
                }

                // Tinted cinematic bottom scrim for crisp typography
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    cardTint.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.88f),
                                ),
                            ),
                        ),
                )

                // Top-left World / Reading pill badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .graphicsLayer { alpha = overlayAlpha }
                        .clip(CircleShape)
                        .background(Color(0xBF0B0A10))
                        .border(
                            width = 1.dp,
                            color = if (isActive) accentColor.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.24f),
                            shape = CircleShape,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (isActive) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(13.dp)) {
                            AmbientGlowPulse(color = accentColor, radiusDp = 9.dp)
                            Icon(
                                imageVector = KidoryIcons.Play,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    } else {
                        Icon(
                            imageVector = KidoryIcons.Library,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = if (isActive) "READING" else story.worldBadge.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    )
                }

                // Top-right Audio mute / badge
                if (isCentered && onToggleMute != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .graphicsLayer { alpha = overlayAlpha }
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xBF0C0C10))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = onToggleMute),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isAmbientMuted) KidoryIcons.VolumeOff else KidoryIcons.VolumeOn,
                            contentDescription = if (isAmbientMuted) "Unmute ambient audio" else "Mute ambient audio",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else if (story.hasAudio) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .graphicsLayer { alpha = overlayAlpha }
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0x990C0C10)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = KidoryIcons.Audio,
                            contentDescription = "Audio narration available",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Bottom-left Title & Metadata (glides smoothly opposite parallax)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                        .graphicsLayer {
                            alpha = overlayAlpha
                            translationX = -pageOffset * 38f
                            translationY = absOffset * 20f
                        },
                ) {
                    Text(
                        text = story.title,
                        color = Color.White,
                        fontSize = 20.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = story.subtitle,
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
