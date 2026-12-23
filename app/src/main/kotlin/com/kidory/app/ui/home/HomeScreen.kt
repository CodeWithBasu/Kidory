package com.kidory.app.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.accentColors
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    state: HomeUiState,
    onStoryClick: (String) -> Unit,
    onBeginStory: (String, String?) -> Unit,
    onListenClick: (String) -> Unit,
    onOpenMapClick: (String?) -> Unit,
    onSearchClick: () -> Unit,
    onWorldSelect: (AgeWorld?) -> Unit,
    onLanguageSelect: (StoryLanguage) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTabSelect: (TopTab) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    val stories = state.filteredStories
    val pagerState = rememberPagerState(pageCount = { stories.size })
    var gridView by remember { mutableStateOf(true) }
    val brandCoral = if (palette.isDark) Color(0xFFFF5A5F) else Color(0xFFD9383A)

    LaunchedEffect(state.selectedWorld, stories.size) {
        if (pagerState.currentPage >= stories.size && stories.isNotEmpty()) {
            pagerState.scrollToPage(0)
        }
    }

    val activeStory = stories.getOrNull(pagerState.currentPage) ?: stories.firstOrNull()

    Box(modifier = Modifier.fillMaxSize().background(palette.surfaceBase)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 104.dp),
        ) {
            // 1. Top Brand Header (matching CGV reference header)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Kidory",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.8).sp,
                            ),
                            color = brandCoral,
                        )
                        if (state.kidModeEnabled) {
                            Spacer(Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(8.dp), color = palette.successMint.copy(alpha = 0.20f)) {
                                Text(
                                    "KID",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = palette.successMint,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Quick EN / HI / OR language toggle pill
                        Surface(
                            onClick = {
                                val next = StoryLanguage.entries[(StoryLanguage.entries.indexOf(state.activeLanguage) + 1) % StoryLanguage.entries.size]
                                onLanguageSelect(next)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = palette.surfaceCard,
                            border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                        ) {
                            Text(
                                state.activeLanguage.shortCode,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                        IconButton(onClick = { onOpenMapClick(activeStory?.id) }) {
                            Icon(KidoryIcons.Map, contentDescription = "Story map", tint = palette.textPrimary, modifier = Modifier.size(21.dp))
                        }
                        IconButton(onClick = onSearchClick) {
                            Icon(KidoryIcons.Search, contentDescription = "Search stories", tint = palette.textPrimary, modifier = Modifier.size(21.dp))
                        }
                    }
                }
            }

            // 2. Primary Mode Pill Bar (Stories [active dark pill] | Audio | Story Maps)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (palette.isDark) Color(0xFFF5F2EB) else Color(0xFF1F1A14),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                KidoryIcons.Sparkle,
                                contentDescription = null,
                                tint = if (palette.isDark) Color(0xFF1F1A14) else Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Stories",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (palette.isDark) Color(0xFF1F1A14) else Color.White,
                            )
                        }
                    }
                    Text(
                        "Audio",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.clickable { activeStory?.let { onListenClick(it.id) } ?: onTabSelect(TopTab.AUDIO) }.padding(vertical = 6.dp),
                    )
                    Text(
                        "Story Maps",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.clickable { onOpenMapClick(activeStory?.id) }.padding(vertical = 6.dp),
                    )
                }
            }

            // 3. Horizontal Underline Sub-Tabs (All | Tiny Tales | Wonder | Mythic | After Dark | Explore >)
            item {
                val visibleWorlds = if (state.kidModeEnabled) AgeWorld.entries.filter { it.isKidSafe } else AgeWorld.entries
                Column {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        item {
                            UnderlineTab("All", state.selectedWorld == null) { onWorldSelect(null) }
                        }
                        items(visibleWorlds, key = { it.name }) { world ->
                            val short = when (world) {
                                AgeWorld.TINY_TALES -> "Tiny Tales"
                                AgeWorld.WONDER_SHELF -> "Wonder"
                                AgeWorld.MYTHIC_EPICS -> "Mythic"
                                AgeWorld.AFTER_DARK -> "After Dark"
                            }
                            UnderlineTab(short, state.selectedWorld == world) { onWorldSelect(world) }
                        }
                        item {
                            Text(
                                "Explore ›",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textSecondary,
                                modifier = Modifier.clickable(onClick = onSearchClick).padding(vertical = 10.dp),
                            )
                        }
                    }
                    HorizontalDivider(color = palette.dividerSubtle, thickness = 1.dp)
                }
            }

            // 4. Centerpiece Peeking Story Poster Carousel
            if (stories.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(18.dp))
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 58.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) { page ->
                        val story = stories[page]
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                        val scale = lerp(1f, 0.88f, pageOffset)
                        val alpha = lerp(1f, 0.68f, pageOffset)
                        val isBookmarked = story.id in state.bookmarkedStoryIds

                        CarouselPosterCard(
                            story = story,
                            rank = page + 1,
                            isBookmarked = isBookmarked,
                            onCardClick = { onStoryClick(story.id) },
                            onHeartClick = { onToggleBookmark(story.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.75f)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                    this.alpha = alpha
                                    translationY = pageOffset * 18f
                                },
                        )
                    }
                }

                // Centered Active Story Meta + "Read Now" Pill CTA
                item {
                    AnimatedContent(
                        targetState = activeStory,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "carouselMeta",
                    ) { story ->
                        if (story != null) {
                            val unlocked = state.progressByStory[story.id]?.unlockedEndingIds?.size ?: 0
                            val hasProgress = story.id in state.progressByStory
                            val ageBadge = when (story.world) {
                                AgeWorld.TINY_TALES -> "3+" to Color(0xFF4E8D5E)
                                AgeWorld.WONDER_SHELF -> "8+" to Color(0xFF2EC4B6)
                                AgeWorld.MYTHIC_EPICS -> "13+" to Color(0xFFF5A623)
                                AgeWorld.AFTER_DARK -> "16+" to Color(0xFFE84855)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = story.title.resolve(state.activeLanguage),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Surface(shape = RoundedCornerShape(5.dp), color = ageBadge.second) {
                                        Text(
                                            ageBadge.first,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = "${story.readMinutes} min • $unlocked/${story.totalEndings} Endings • EN / HI / OR",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    onClick = { onBeginStory(story.id, state.progressByStory[story.id]?.currentChapterId) },
                                    shape = CircleShape,
                                    color = palette.surfaceCard,
                                    border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                                ) {
                                    Text(
                                        text = if (hasProgress) "Continue Reading" else "Read Now",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 26.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Story Tiles Header + Grid/List Toggle (matching "리스트형" chip)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "All Stories",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                    )
                    Surface(
                        onClick = { gridView = !gridView },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (gridView) KidoryIcons.ListView else KidoryIcons.Grid,
                                contentDescription = "Toggle layout",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (gridView) "List" else "Grid",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            }

            // 6. Story Tiles BELOW Carousel (2-column Grid or List)
            if (gridView) {
                items(stories.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { story ->
                            StoryGridTile(
                                story = story,
                                lang = state.activeLanguage,
                                unlocked = state.progressByStory[story.id]?.unlockedEndingIds?.size ?: 0,
                                isBookmarked = story.id in state.bookmarkedStoryIds,
                                onClick = { onStoryClick(story.id) },
                                onHeartClick = { onToggleBookmark(story.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(stories, key = { "list_${it.id}" }) { story ->
                    StoryListTile(
                        story = story,
                        lang = state.activeLanguage,
                        unlocked = state.progressByStory[story.id]?.unlockedEndingIds?.size ?: 0,
                        onClick = { onStoryClick(story.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // 7. Cinema Bottom Bar with centered coral Read button
        KidoryBottomBar(
            selectedTab = TopTab.HOME,
            onSelect = onTabSelect,
            onCenterAction = {
                activeStory?.let { onBeginStory(it.id, state.progressByStory[it.id]?.currentChapterId) }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun UnderlineTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = KidoryThemeTokens.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(top = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) palette.textPrimary else palette.textSecondary,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 36.dp else 0.dp)
                .height(2.5.dp)
                .background(if (selected) palette.textPrimary else Color.Transparent, CircleShape),
        )
    }
}

@Composable
private fun CarouselPosterCard(
    story: Story,
    rank: Int,
    isBookmarked: Boolean,
    onCardClick: () -> Unit,
    onHeartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (worldAccent, _) = story.world.accentColors()
    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 14.dp,
        modifier = modifier.clickable(onClick = onCardClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StoryCardArtwork(
                illustrationKey = story.illustrationKey,
                modifier = Modifier.fillMaxSize(),
            )
            // Bottom editorial scrim for crisp rank number and title contrast
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.72f),
                        ),
                    ),
            )
            // Subtle top-right world pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.56f),
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            ) {
                Text(
                    story.world.ageRange,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = worldAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            // Iconic bold cinema rank number (1, 2, 3...)
            Text(
                text = "$rank",
                fontSize = 54.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 6.dp),
            )
            // Heart / Bookmark toggle inside poster bottom-right
            Surface(
                onClick = onHeartClick,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isBookmarked) KidoryIcons.HeartFilled else KidoryIcons.Heart,
                        contentDescription = "Save story",
                        tint = if (isBookmarked) Color(0xFFFF5A5F) else Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryGridTile(
    story: Story,
    lang: StoryLanguage,
    unlocked: Int,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onHeartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    val (worldAccent, _) = story.world.accentColors()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
            ) {
                StoryCardArtwork(story.illustrationKey, modifier = Modifier.fillMaxSize())
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                ) {
                    Text(
                        story.world.ageRange,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = worldAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                IconButton(
                    onClick = onHeartClick,
                    modifier = Modifier.align(Alignment.TopEnd).size(34.dp),
                ) {
                    Icon(
                        if (isBookmarked) KidoryIcons.HeartFilled else KidoryIcons.Heart,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) Color(0xFFFF5A5F) else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    story.title.resolve(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${story.readMinutes} min • $unlocked/${story.totalEndings} Endings",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun StoryListTile(
    story: Story,
    lang: StoryLanguage,
    unlocked: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    val (worldAccent, _) = story.world.accentColors()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            StoryCardArtwork(
                illustrationKey = story.illustrationKey,
                modifier = Modifier.size(width = 68.dp, height = 84.dp).clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(story.world.label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = worldAccent)
                Text(story.title.resolve(lang), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(story.synopsis.resolve(lang), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text("${story.readMinutes} min • $unlocked/${story.totalEndings} Endings", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
            }
        }
    }
}
