package com.kidory.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.KiddooriStoryCarousel
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.StoryCarouselItem
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.components.storyCoverRes
import com.kidory.app.ui.theme.KidoryThemeTokens

/**
 * White / AMOLED Black Home Screen featuring:
 * - Long red Featured Story pill bar
 * - Exact Material 3 HorizontalCenteredHeroCarousel (KiddooriStoryCarousel)
 * - Discover Books, Curated for You, Continue Reading, and Listen Now sections
 */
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
    onToggleMute: () -> Unit,
    onTabSelect: (TopTab) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    val burgundy = if (palette.isDark) Color(0xFFB5283C) else Color(0xFF5D1320)
    val stories = state.filteredStories
    val lang = state.activeLanguage

    val featured = state.featuredStory ?: stories.firstOrNull()
    val continueStory = state.continueStory ?: stories.firstOrNull { it.id == "mountain_bear" } ?: featured
    val continueProgress = continueStory?.let { state.progressByStory[it.id] }
    val listenStory = stories.firstOrNull { it.id == "yamuna_flute" } ?: stories.lastOrNull() ?: featured

    val orderedStories = remember(stories) {
        listOfNotNull(
            stories.firstOrNull { it.id == "lantern_cuttack" },
            stories.firstOrNull { it.id == "mountain_bear" },
            stories.firstOrNull { it.id == "yamuna_flute" },
            stories.firstOrNull { it.id == "observatory_midnight" },
            stories.firstOrNull { it.id == "forest_bird" },
            stories.firstOrNull { it.id == "little_hippo" },
        ) + stories.filter {
            it.id !in setOf(
                "lantern_cuttack",
                "mountain_bear",
                "yamuna_flute",
                "observatory_midnight",
                "forest_bird",
                "little_hippo",
            )
        }
    }

    val carouselItems = remember(orderedStories, lang) {
        orderedStories.map { story ->
            val tint = runCatching {
                android.graphics.Color.parseColor(story.accentHex).toLong() and 0xFFFFFFFFL
            }.getOrDefault(0xFFF5B041L)
            StoryCarouselItem(
                id = story.id,
                title = story.title.resolve(lang),
                subtitle = "${story.genres.firstOrNull() ?: story.world.label} • ${story.readMinutes} min • ${story.totalEndings} Endings",
                worldBadge = story.world.label,
                coverRes = storyCoverRes(story.illustrationKey),
                hasAudio = true,
                tintHex = tint,
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(palette.surfaceBase)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 86.dp),
        ) {
            // 1. Top Header: Open-book mark + KIDORY | Bell + User icons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = KidoryIcons.Library,
                            contentDescription = null,
                            tint = burgundy,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = "KIDORY",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                fontSize = 20.sp,
                            ),
                            color = palette.textPrimary,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onOpenMapClick(featured?.id) }) {
                            Icon(
                                KidoryIcons.Bell,
                                contentDescription = "Story map",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                        Surface(
                            onClick = { onTabSelect(TopTab.LIBRARY) },
                            shape = CircleShape,
                            color = palette.surfaceElevated,
                            modifier = Modifier.padding(end = 6.dp).size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    KidoryIcons.User,
                                    contentDescription = "Profile & library",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Long Red Featured Story Pill Bar (replacing the tall book card)
            if (featured != null) {
                item {
                    FeaturedLongPillBar(
                        title = featured.title.resolve(lang),
                        pillColor = if (palette.isDark) Color(0xFF7D1928) else Color(0xFF5D1320),
                        onClick = { onBeginStory(featured.id, state.progressByStory[featured.id]?.currentChapterId) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }

            // 3. Exact Material 3 HorizontalCenteredHeroCarousel (KiddooriStoryCarousel)
            item {
                Spacer(Modifier.height(10.dp))
                KiddooriStoryCarousel(
                    stories = carouselItems,
                    activeStoryId = state.continueStory?.id,
                    isAmbientMuted = state.isAmbientMuted,
                    accentColor = Color(0xFFF5B041),
                    onOpenStory = { item, _ -> onStoryClick(item.id) },
                    onToggleMute = onToggleMute,
                )
            }

            // 4. Discover Books (4 soft rounded tiles)
            item {
                SectionHeader(
                    title = "Discover Books",
                    actionLabel = "See All ›",
                    onAction = onSearchClick,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DiscoverTile(KidoryIcons.Library, "Ebooks", { onSearchClick() }, Modifier.weight(1f))
                    DiscoverTile(KidoryIcons.Audio, "Audiobooks", { listenStory?.let { onListenClick(it.id) } }, Modifier.weight(1f))
                    DiscoverTile(KidoryIcons.Layers, "Collections", { onOpenMapClick(featured?.id) }, Modifier.weight(1f))
                    DiscoverTile(KidoryIcons.Bookmark, "My Library", { onTabSelect(TopTab.LIBRARY) }, Modifier.weight(1f))
                }
            }

            // 5. Curated for You (vertical painted cover row with serif title overlays)
            item {
                SectionHeader(
                    title = "Curated for You",
                    actionLabel = "See All ›",
                    onAction = onSearchClick,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(orderedStories, key = { "curated_${it.id}" }) { story ->
                        CuratedCoverCard(
                            story = story,
                            lang = lang,
                            onClick = { onStoryClick(story.id) },
                        )
                    }
                }
            }

            // 6. Continue Reading
            if (continueStory != null) {
                item {
                    val totalChapters = continueStory.chapters.size.coerceAtLeast(1)
                    val visitedCount = continueProgress?.visitedChapterIds?.size ?: 1
                    val pct = if (continueProgress != null) {
                        ((visitedCount.toFloat() / totalChapters) * 100f).toInt().coerceIn(8, 100)
                    } else 40
                    val chapterLabel = if (continueProgress != null) {
                        "Chapter ${visitedCount.coerceAtMost(totalChapters)} of $totalChapters"
                    } else {
                        "Chapter 1 of $totalChapters"
                    }

                    Text(
                        text = "Continue Reading",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp),
                    )
                    Surface(
                        onClick = { onBeginStory(continueStory.id, continueProgress?.currentChapterId) },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surfaceCard,
                        shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryCardArtwork(
                                illustrationKey = continueStory.illustrationKey,
                                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = continueStory.title.resolve(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = chapterLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(palette.surfaceElevated),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(pct / 100f)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(burgundy),
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = palette.textSecondary,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Surface(
                                shape = CircleShape,
                                color = burgundy,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(KidoryIcons.Play, contentDescription = "Continue reading", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 7. Listen Now
            if (listenStory != null) {
                item {
                    Text(
                        text = "Listen Now",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
                    )
                    Surface(
                        onClick = { onListenClick(listenStory.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surfaceCard,
                        shadowElevation = if (palette.isDark) 0.dp else 2.dp,
                        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StoryCardArtwork(
                                illustrationKey = listenStory.illustrationKey,
                                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = listenStory.title.resolve(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Audiobook • ${listenStory.readMinutes} min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary,
                                )
                            }
                            AudioWaveformStrip(
                                color = burgundy,
                                modifier = Modifier.width(68.dp).height(26.dp).padding(end = 8.dp),
                            )
                            Surface(
                                shape = CircleShape,
                                color = burgundy,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(KidoryIcons.Play, contentDescription = "Listen now", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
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
private fun FeaturedLongPillBar(
    title: String,
    pillColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = pillColor,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SolidColor(Color.White.copy(alpha = 0.35f))),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            KidoryIcons.Sparkle,
                            contentDescription = null,
                            tint = Color(0xFFF5B041),
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "FEATURED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                fontSize = 10.sp,
                            ),
                            color = Color.White,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFFFFF7EE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Read",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFE7C8),
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    KidoryIcons.ArrowRight,
                    contentDescription = null,
                    tint = Color(0xFFFFE7C8),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary,
        )
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textSecondary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 4.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun DiscoverTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = KidoryThemeTokens.palette
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        modifier = modifier.height(78.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.textPrimary,
                modifier = Modifier.size(23.dp),
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CuratedCoverCard(
    story: Story,
    lang: StoryLanguage,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .width(114.dp)
            .aspectRatio(0.72f)
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StoryCardArtwork(
                illustrationKey = story.illustrationKey,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.56f),
                            1f to Color.Transparent,
                        ),
                    ),
            )
            Text(
                text = story.title.resolve(lang),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 15.sp,
                ),
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun AudioWaveformStrip(color: Color, modifier: Modifier = Modifier) {
    val heights = floatArrayOf(0.28f, 0.52f, 0.34f, 0.78f, 0.96f, 0.48f, 0.85f, 0.60f, 0.38f, 0.72f, 0.40f, 0.25f)
    Canvas(modifier = modifier) {
        val barWidth = 3.2.dp.toPx()
        val gap = (size.width - barWidth * heights.size) / (heights.size - 1).coerceAtLeast(1)
        val centerY = size.height / 2f
        heights.forEachIndexed { idx, frac ->
            val bh = size.height * frac
            val x = idx * (barWidth + gap)
            drawRoundRect(
                color = color.copy(alpha = if (idx in 3..7) 0.85f else 0.38f),
                topLeft = Offset(x, centerY - bh / 2f),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(barWidth, barWidth),
            )
        }
    }
}
