package com.kidory.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryProgress
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.accentColors

@Composable
fun HomeScreen(
    state: HomeUiState,
    onStoryClick: (String) -> Unit,
    onBeginStory: (String, String?) -> Unit,
    onListenClick: (String) -> Unit,
    onWorldSelect: (AgeWorld?) -> Unit,
    onLanguageSelect: (StoryLanguage) -> Unit,
    onShuffleClick: () -> Unit,
    onTabSelect: (TopTab) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    val listState = rememberLazyListState()
    val parallax by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset * -0.22f else -42f
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(palette.surfaceBase)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 104.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Kidory", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                            if (state.kidModeEnabled) {
                                Spacer(Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(10.dp), color = palette.successMint.copy(alpha = 0.2f)) {
                                    Text(
                                        "KID MODE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = palette.successMint,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                        if (state.stats.streakDays > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(KidoryIcons.Flame, null, tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${state.stats.streakDays} day streak", style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary)
                            }
                        } else {
                            Text("Pocket storytelling theater", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                    }

                    Surface(
                        onClick = onShuffleClick,
                        shape = CircleShape,
                        color = palette.surfaceCard,
                        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(KidoryIcons.Shuffle, contentDescription = "Surprise story", tint = palette.textPrimary, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }

            // World & Language chips
            item {
                val visibleWorlds = if (state.kidModeEnabled) AgeWorld.entries.filter { it.isKidSafe } else AgeWorld.entries
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChipPill("All", state.selectedWorld == null) { onWorldSelect(null) }
                    }
                    items(visibleWorlds, key = { it.name }) { world ->
                        FilterChipPill(world.label, state.selectedWorld == world) { onWorldSelect(world) }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(KidoryIcons.Globe, null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
                    StoryLanguage.entries.forEach { lang ->
                        val active = lang == state.activeLanguage
                        Surface(
                            onClick = { onLanguageSelect(lang) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCard,
                            border = BorderStroke(1.dp, SolidColor(if (active) palette.accentPrimary else palette.dividerSubtle)),
                        ) {
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                                color = if (active) palette.accentPrimary else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Tonight's Featured Full-Bleed Parallax Hero
            state.featuredStory?.let { featured ->
                item {
                    FeaturedHeroCard(
                        story = featured,
                        lang = state.activeLanguage,
                        parallaxPx = parallax,
                        onBegin = { onBeginStory(featured.id, state.progressByStory[featured.id]?.currentChapterId) },
                        onListen = { onListenClick(featured.id) },
                        onOpenDetail = { onStoryClick(featured.id) },
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    )
                }
            }

            // Continue Reading
            val continueStory = state.continueStory
            val continueProgress = state.continueProgress
            if (continueStory != null && continueProgress != null) {
                item {
                    Text(
                        "Continue Reading",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                    )
                    ContinueCard(
                        story = continueStory,
                        progress = continueProgress,
                        lang = state.activeLanguage,
                        onClick = { onBeginStory(continueStory.id, continueProgress.currentChapterId) },
                        modifier = Modifier.padding(horizontal = 22.dp),
                    )
                }
            }

            // Story Shelf
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tonight's Stories", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text("${state.filteredStories.size} tales", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(state.filteredStories, key = { it.id }) { story ->
                        StoryShelfCard(
                            story = story,
                            lang = state.activeLanguage,
                            unlockedEndings = state.progressByStory[story.id]?.unlockedEndingIds?.size ?: 0,
                            onClick = { onStoryClick(story.id) },
                        )
                    }
                }
            }
        }

        KidoryBottomBar(
            selectedTab = TopTab.HOME,
            onSelect = onTabSelect,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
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
            color = if (selected) Color(0xFF14110D) else palette.textSecondary,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun FeaturedHeroCard(
    story: Story,
    lang: StoryLanguage,
    parallaxPx: Float,
    onBegin: () -> Unit,
    onListen: () -> Unit,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    val (worldAccent, _) = story.world.accentColors()
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        modifier = modifier
            .fillMaxWidth()
            .height(274.dp)
            .clickable(onClick = onOpenDetail),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StoryCardArtwork(
                illustrationKey = story.illustrationKey,
                parallaxPx = parallaxPx,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.14f),
                            0.55f to Color(0xFF0B0A10).copy(alpha = 0.56f),
                            1f to Color(0xFF0B0A10).copy(alpha = 0.94f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = worldAccent.copy(alpha = 0.24f)) {
                    Text(
                        text = "TONIGHT'S FEATURED • ${story.world.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                        color = worldAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = story.title.resolve(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${story.readMinutes} min • ${story.totalEndings} Endings • EN / HI / OR",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.80f),
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onBegin,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = Color(0xFF14110D)),
                        modifier = Modifier.height(42.dp),
                    ) {
                        Icon(KidoryIcons.Play, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Begin", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onListen,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SolidColor(Color.White.copy(alpha = 0.45f))),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.height(42.dp),
                    ) {
                        Icon(KidoryIcons.Audio, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Listen", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueCard(
    story: Story,
    progress: StoryProgress,
    lang: StoryLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    val chapter = story.chapterById(progress.currentChapterId)
    val pct = ((progress.visitedChapterIds.size.toFloat() / story.chapters.size.coerceAtLeast(1)) * 100).toInt().coerceIn(5, 100)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            StoryCardArtwork(
                illustrationKey = story.illustrationKey,
                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(story.title.resolve(lang), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${chapter?.shortLabel ?: "Chapter 1"} • $pct% explored", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
            }
            Surface(shape = CircleShape, color = palette.accentPrimary, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(KidoryIcons.Play, contentDescription = "Continue", tint = Color(0xFF14110D), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun StoryShelfCard(
    story: Story,
    lang: StoryLanguage,
    unlockedEndings: Int,
    onClick: () -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    val (worldAccent, _) = story.world.accentColors()
    Column(
        modifier = Modifier
            .width(164.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(176.dp).clip(RoundedCornerShape(20.dp))) {
            StoryCardArtwork(story.illustrationKey, modifier = Modifier.fillMaxSize())
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
            ) {
                Text(
                    story.world.ageRange,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = worldAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            if (unlockedEndings > 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                ) {
                    Text(
                        "$unlockedEndings/${story.totalEndings}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(story.title.resolve(lang), style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${story.readMinutes} min • ${story.totalEndings} Endings", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
    }
}
