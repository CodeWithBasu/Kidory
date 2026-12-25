package com.kidory.app.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryProgress
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.components.tactilePress
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.accentColors
import kotlin.math.absoluteValue

@Composable
fun ExploreScreen(
    stories: List<Story>,
    progressByStory: Map<String, StoryProgress>,
    activeLanguage: StoryLanguage,
    kidModeEnabled: Boolean,
    onStoryClick: (String) -> Unit,
    onOpenMapClick: (String) -> Unit,
    onTabSelect: (TopTab) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    var query by remember { mutableStateOf("") }
    var worldFilter by remember { mutableStateOf<AgeWorld?>(null) }

    val availableStories = remember(stories, kidModeEnabled) {
        if (kidModeEnabled) stories.filter { it.world.isKidSafe } else stories
    }
    val filtered = remember(availableStories, query, worldFilter, activeLanguage) {
        val q = query.trim().lowercase()
        availableStories.filter { story ->
            val worldOk = worldFilter == null || story.world == worldFilter
            val queryOk = q.isEmpty() ||
                story.title.resolve(activeLanguage).lowercase().contains(q) ||
                story.title.en.lowercase().contains(q) ||
                story.genres.any { it.lowercase().contains(q) } ||
                story.world.label.lowercase().contains(q)
            worldOk && queryOk
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(palette.surfaceBase)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)) {
                Text("Explore", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Browse across worlds, folklore, myths & late-night fiction.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search stories, genres, worlds...") },
                    leadingIcon = { Icon(KidoryIcons.Search, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.surfaceCard,
                        unfocusedContainerColor = palette.surfaceCard,
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.dividerSubtle,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            val worlds = if (kidModeEnabled) AgeWorld.entries.filter { it.isKidSafe } else AgeWorld.entries
            LazyRow(
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    WorldFilterPill("All", worldFilter == null) { worldFilter = null }
                }
                items(worlds, key = { it.name }) { world ->
                    WorldFilterPill(world.label, worldFilter == world) { worldFilter = world }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // CRED-style 3D perspective Featured Deck on Discover tab
                if (query.isBlank() && filtered.size >= 2) {
                    item(key = "cred_3d_deck") {
                        Cred3DFeaturedDeck(
                            stories = filtered,
                            activeLanguage = activeLanguage,
                            onStoryClick = onStoryClick,
                        )
                    }
                }
                items(filtered, key = { it.id }) { story ->
                    val (accent, _) = story.world.accentColors()
                    val unlocked = progressByStory[story.id]?.unlockedEndingIds?.size ?: 0
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                        modifier = Modifier.fillMaxWidth().clickable { onStoryClick(story.id) },
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            StoryCardArtwork(
                                illustrationKey = story.illustrationKey,
                                modifier = Modifier.size(76.dp).clip(RoundedCornerShape(16.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    story.ageRatingLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent,
                                )
                                Text(
                                    story.title.resolve(activeLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${story.readMinutes} min • $unlocked/${story.totalEndings} endings • EN/HI/OR",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                )
                            }
                            IconButton(onClick = { onOpenMapClick(story.id) }) {
                                Icon(KidoryIcons.Map, contentDescription = "Story map", tint = palette.accentPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        KidoryBottomBar(
            selectedTab = TopTab.EXPLORE,
            onSelect = onTabSelect,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun WorldFilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = KidoryThemeTokens.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.accentPrimary else palette.surfaceCard,
        border = BorderStroke(1.dp, SolidColor(if (selected) palette.accentPrimary else palette.dividerSubtle)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) palette.onAccent else palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

/**
 * Inspired by CRED Deal Cards 3D Carousel (21ar/open-ui: Shots 1423).
 * High-perspective 3D tilted deck with inner parallax glide & depth elevation.
 */
@Composable
private fun Cred3DFeaturedDeck(
    stories: List<Story>,
    activeLanguage: StoryLanguage,
    onStoryClick: (String) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { stories.size })
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            text = "3D Spotlight Deck",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = palette.textSecondary,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 48.dp),
            pageSpacing = 4.dp,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxWidth().height(196.dp),
        ) { page ->
            val story = stories[page]
            val (accent, secondary) = story.world.accentColors()
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1.5f, 1.5f)
            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
            val interaction = remember { MutableInteractionSource() }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surfaceCard,
                shadowElevation = lerp(16.dp, 2.dp, absOffset),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = SolidColor(accent.copy(alpha = lerp(0.75f, 0.20f, absOffset))),
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = lerp(1f, 0.84f, absOffset)
                        scaleX = s
                        scaleY = lerp(1f, 0.80f, absOffset)
                        rotationY = (pageOffset * 24f).coerceIn(-28f, 28f)
                        translationX = -pageOffset * 12.dp.toPx()
                        alpha = lerp(1f, 0.72f, absOffset)
                        cameraDistance = 10f * density
                    }
                    .tactilePress(interaction, pressedScale = 0.96f)
                    .clickable(interactionSource = interaction, indication = null) { onStoryClick(story.id) },
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StoryCardArtwork(
                        illustrationKey = story.illustrationKey,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.24f
                                scaleY = 1.24f
                                translationX = pageOffset * 95f
                            },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color.Black.copy(alpha = 0.80f),
                                    0.65f to secondary.copy(alpha = 0.24f),
                                    1f to Color.Transparent,
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                            .graphicsLayer {
                                alpha = (1f - absOffset * 1.6f).coerceIn(0f, 1f)
                                translationX = -pageOffset * 24f
                            },
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, SolidColor(accent.copy(alpha = 0.65f))),
                        ) {
                            Text(
                                text = story.world.label.uppercase(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = story.title.resolve(activeLanguage),
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${story.readMinutes} min • ${story.totalEndings} Endings",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}
