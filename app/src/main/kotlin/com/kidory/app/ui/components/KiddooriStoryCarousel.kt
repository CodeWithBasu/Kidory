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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
 * 120Hz GPU-masked Hero Story Carousel combining:
 * - Material 3 HorizontalCenteredHeroCarousel (dot-free clean hero framing)
 * - Air India inner-image horizontal parallax (21ar/open-ui Shots 0743)
 * - CRED subtle 3D Y-axis card tilt on side cards (21ar/open-ui Shots 1423)
 * - Canopi SharedTransitionLayout hero morph into StoryDetailScreen
 * - Tactile spring press bounce + 5-second touch-aware auto-advance
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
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
    modifier: Modifier = Modifier,
) {
    val featured = remember(stories) { stories.take(20) }
    if (featured.isEmpty()) return
    val latestFeatured by rememberUpdatedState(featured)
    val carouselState = rememberCarouselState { latestFeatured.size }
    val scope = rememberCoroutineScope()
    val storyKeys = remember(featured) { featured.map { it.id } }
    val heroShape = remember { RoundedCornerShape(28.dp) }

    LaunchedEffect(carouselState, storyKeys, autoAdvanceMs) {
        if (carouselState.currentItem >= latestFeatured.size) {
            carouselState.scrollToItem(0)
        }
        if (autoAdvanceMs <= 0L) return@LaunchedEffect
        while (true) {
            delay(autoAdvanceMs)
            val size = latestFeatured.size
            if (size > 1 && !carouselState.isScrollInProgress) {
                val next = (carouselState.currentItem + 1) % size
                carouselState.animateScrollToItem(next)
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val heroMaxWidth = (maxWidth - 32.dp).coerceAtLeast(240.dp)
        HorizontalCenteredHeroCarousel(
            state = carouselState,
            maxItemWidth = heroMaxWidth,
            itemSpacing = 8.dp,
            flingBehavior = CarouselDefaults.singleAdvanceFlingBehavior(carouselState),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
        ) { index ->
            val story = latestFeatured.getOrNull(index) ?: return@HorizontalCenteredHeroCarousel
            val isActive = activeStoryId == story.id
            val isCentered = carouselState.currentItem == index
            val cardTint = remember(story.tintHex) { Color(story.tintHex) }
            val interaction = remember { MutableInteractionSource() }

            // Compute focus ratio (0 = fully collapsed side card, 1 = centered hero)
            val maxItemSize = carouselItemDrawInfo.maxSize.coerceAtLeast(1f)
            val shrink = (1f - (carouselItemDrawInfo.size / maxItemSize)).coerceIn(0f, 1f)
            // Fade badges & text smoothly to zero before side cards narrow (prevents clipped letters like "F")
            val overlayAlpha = (1f - shrink * 2.6f).coerceIn(0f, 1f)
            val sign = when {
                index < carouselState.currentItem -> -1f
                index > carouselState.currentItem -> 1f
                else -> 0f
            }

            val sharedCoverMod = if (isCentered && sharedTransitionScope != null && animatedVisibilityScope != null) {
                with(sharedTransitionScope) {
                    Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "story_hero_${story.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = { _, _ -> spring(stiffness = 360f, dampingRatio = 0.84f) },
                    )
                }
            } else {
                Modifier
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // CRED-style unmistakable 3D perspective tilt & depth on flanking cards
                        rotationY = -sign * shrink * 16f
                        scaleY = 1f - shrink * 0.06f
                        cameraDistance = 10f * density
                    }
                    .then(sharedCoverMod)
                    .maskClip(heroShape)
                    .maskBorder(
                        border = BorderStroke(
                            width = if (isActive) 1.8.dp else 1.2.dp,
                            color = if (isActive) accentColor.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.22f),
                        ),
                        shape = heroShape,
                    )
                    .tactilePress(interaction, pressedScale = 0.96f)
                    .clickable(interactionSource = interaction, indication = null) {
                        if (isCentered) {
                            onOpenStory(story, latestFeatured)
                        } else {
                            scope.launch { carouselState.animateScrollToItem(index) }
                        }
                    },
            ) {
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

                // Air India-style cinematic inner-image horizontal parallax inside masked frame
                if (story.coverRes != null) {
                    Image(
                        painter = painterResource(story.coverRes),
                        contentDescription = story.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val zoom = 1.24f - (1f - shrink) * 0.14f
                                scaleX = zoom
                                scaleY = zoom
                                translationX = sign * shrink * 115f
                            },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    cardTint.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.86f),
                                ),
                            ),
                        ),
                )

                // Top-left World / Reading pill badge (fades out cleanly on peeking strips)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .graphicsLayer { alpha = overlayAlpha }
                        .clip(CircleShape)
                        .background(Color(0xB80B0A10))
                        .border(
                            width = 1.dp,
                            color = if (isActive) accentColor.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.22f),
                            shape = CircleShape,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (isActive) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(13.dp)) {
                            AmbientGlowPulse(color = accentColor, radiusDp = 8.dp)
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

                if (isCentered && onToggleMute != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .graphicsLayer { alpha = overlayAlpha }
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xB80C0C10))
                            .border(1.dp, Color.White.copy(alpha = 0.26f), CircleShape)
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

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                        .graphicsLayer {
                            alpha = overlayAlpha
                            translationY = shrink * 24f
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
                        color = Color.White.copy(alpha = 0.85f),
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
