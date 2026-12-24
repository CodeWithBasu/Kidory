package com.kidory.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Immutable UI model for featured stories inside Kidory's Hero Carousel.
 */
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
 * Smooth 120Hz GPU-masked Hero Story Carousel using Material 3 HorizontalCenteredHeroCarousel:
 * - Centered hero framing (maxWidth - 32.dp, 360.dp height, 8.dp peek gap, 28.dp corners)
 * - Dot-free clean bottom edge
 * - Gentle 5-second auto-advance pausing while scrolling
 * - Tap a side peeking card to center it; tap the centered card to open the story
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KiddooriStoryCarousel(
    stories: List<StoryCarouselItem>,
    activeStoryId: String? = null,
    isAmbientMuted: Boolean = false,
    accentColor: Color = Color(0xFFF5B041),
    onOpenStory: (StoryCarouselItem, List<StoryCarouselItem>) -> Unit,
    onToggleMute: (() -> Unit)? = null,
    autoAdvanceMs: Long = 5000L,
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
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
        ) { index ->
            val story = latestFeatured.getOrNull(index) ?: return@HorizontalCenteredHeroCarousel
            val isActive = activeStoryId == story.id
            val isCentered = carouselState.currentItem == index
            val cardTint = remember(story.tintHex) { Color(story.tintHex) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .maskClip(heroShape)
                    .maskBorder(
                        border = BorderStroke(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) accentColor else Color.White.copy(alpha = 0.14f),
                        ),
                        shape = heroShape,
                    )
                    .clickable {
                        if (isCentered) {
                            onOpenStory(story, latestFeatured)
                        } else {
                            scope.launch { carouselState.animateScrollToItem(index) }
                        }
                    },
            ) {
                // Atmospheric fallback gradient shown if coverRes is null
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    cardTint.copy(alpha = 0.72f),
                                    Color(0xFF15131E),
                                    Color(0xFF0B0A10),
                                ),
                            ),
                        ),
                )

                // Bundled WebP cover rendered directly with zero Coil / network dependency
                if (story.coverRes != null) {
                    Image(
                        painter = painterResource(story.coverRes),
                        contentDescription = story.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Bottom cinematic scrim for crisp text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.80f),
                                ),
                            ),
                        ),
                )

                // Top-left World / Reading pill badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA0B0A10))
                        .border(
                            width = 1.dp,
                            color = if (isActive) accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                            shape = CircleShape,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (isActive) KidoryIcons.Play else KidoryIcons.Library,
                        contentDescription = null,
                        tint = if (isActive) accentColor else Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (isActive) "READING" else story.worldBadge.uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    )
                }

                // Top-right Audio icon or Ambient Mute toggle on centered card
                if (isCentered && onToggleMute != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x990C0C10))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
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

                // Bottom-left Title & Metadata (cleanly shown only on centered card so side peek strips stay pure art)
                AnimatedVisibility(
                    visible = isCentered,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                ) {
                    Column {
                        Text(
                            text = story.title,
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = story.subtitle,
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
