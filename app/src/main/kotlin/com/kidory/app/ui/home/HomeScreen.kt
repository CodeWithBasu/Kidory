package com.kidory.app.ui.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.AmbientGlowPulse
import com.kidory.app.ui.components.AnimatedWaveformBar
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.KiddooriStoryCarousel
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.StoryCarouselItem
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.components.staggeredEntrance
import com.kidory.app.ui.components.storyCoverRes
import com.kidory.app.ui.components.tactilePress
import com.kidory.app.ui.theme.KidoryThemeTokens

/**
 * Pure White / AMOLED Black Home Screen featuring:
 * - Half-height luxury illustrated header palette behind the top header & upper HALF of the carousel
 * - Long red/burgundy FEATURED pill bar
 * - Exact Material 3 HorizontalCenteredHeroCarousel (KiddooriStoryCarousel) overlapping halfway
 * - Discover Books, Curated for You, Continue Reading, and Listen Now sections
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onStoryClick: (String) -> Unit,
    onCuratedStoryClick: (String) -> Unit = onStoryClick,
    onBeginStory: (String, String?) -> Unit,
    onListenClick: (String) -> Unit,
    onOpenMapClick: (String?) -> Unit,
    onSearchClick: () -> Unit,
    onWorldSelect: (AgeWorld?) -> Unit,
    onLanguageSelect: (StoryLanguage) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleMute: () -> Unit,
    onTabSelect: (TopTab) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    shareFromCurated: Boolean = false,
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
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 86.dp),
        ) {
            // 1. Half-Height Luxury Illustrated Palette + Greeting + Long Pill Bar + Overlapping Carousel
            item {
                val headerInk = if (palette.isDark) Color(0xFFF8F4EE) else Color(0xFF1F1611)
                val headerSubInk = if (palette.isDark) Color(0xFFD6CEE0) else Color(0xFF473A2F)
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Illustrated camp/forest palette ends right behind the halfway mark of the compact 238.dp card!
                    ExpensiveHeaderPalette(
                        isDark = palette.isDark,
                        modifier = Modifier
                            .matchParentSize()
                            .padding(bottom = 174.dp)
                            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)),
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding(),
                    ) {
                        // Top Greeting Row inside illustrated palette (matching Image 2)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 12.dp, top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onTabSelect(TopTab.LIBRARY) }
                                    .padding(end = 8.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (palette.isDark) Color(0x33F5B041) else Color(0xFFFFF4DE),
                                    border = BorderStroke(1.5.dp, SolidColor(Color(0xFFF5B041).copy(alpha = 0.7f))),
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            KidoryIcons.Library,
                                            contentDescription = "Kidory profile",
                                            tint = if (palette.isDark) Color(0xFFF5B041) else Color(0xFF5D1320),
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Hi, Kidory Reader",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = headerSubInk,
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onSearchClick) {
                                    Icon(KidoryIcons.Search, contentDescription = "Search stories", tint = headerInk, modifier = Modifier.size(21.dp))
                                }
                                IconButton(onClick = { onOpenMapClick(featured?.id) }) {
                                    Icon(KidoryIcons.Bell, contentDescription = "Story map", tint = headerInk, modifier = Modifier.size(22.dp))
                                }
                            }
                        }

                        // Bold editorial 2-line hero headline inside palette (matching Images 2 & 3)
                        Text(
                            text = "Stories waiting\nfor tonight",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 27.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.6).sp,
                            ),
                            color = headerInk,
                            modifier = Modifier.padding(start = 20.dp, end = 120.dp, top = 12.dp, bottom = 12.dp),
                        )

                        // Long Red/Burgundy FEATURED Pill Bar sitting cleanly over the palette
                        if (featured != null) {
                            FeaturedLongPillBar(
                                title = featured.title.resolve(lang),
                                pillColor = if (palette.isDark) Color(0xFF8C1D2E) else Color(0xFF5D1320),
                                onClick = { onBeginStory(featured.id, state.progressByStory[featured.id]?.currentChapterId) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // True CRED 3D Perspective + Air India Parallax Hero Carousel — overlapping halfway!
                        KiddooriStoryCarousel(
                            stories = carouselItems,
                            activeStoryId = state.continueStory?.id,
                            isAmbientMuted = state.isAmbientMuted,
                            accentColor = Color(0xFFF5B041),
                            titleColor = palette.textPrimary,
                            subtitleColor = palette.textSecondary,
                            onOpenStory = { item, _ -> onStoryClick(item.id) },
                            onToggleMute = onToggleMute,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            shareKeyActive = !shareFromCurated,
                        )
                    }
                }
            }

            // 2. Discover Books (4 soft rounded tiles)
            item {
                Column(modifier = Modifier.staggeredEntrance(delayMs = 60)) {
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
            }

            // 3. Curated for You (with Air India scroll-linked cover parallax)
            item {
                val curatedListState = rememberLazyListState()
                Column(modifier = Modifier.staggeredEntrance(delayMs = 130)) {
                    SectionHeader(
                        title = "Curated for You",
                        actionLabel = "See All ›",
                        onAction = onSearchClick,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp),
                    )
                    LazyRow(
                        state = curatedListState,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        itemsIndexed(orderedStories, key = { _, it -> "curated_${it.id}" }) { index, story ->
                            val itemOffset = curatedListState.layoutInfo.visibleItemsInfo
                                .firstOrNull { it.index == index }
                                ?.let { info ->
                                    val vpWidth = curatedListState.layoutInfo.viewportEndOffset.coerceAtLeast(1)
                                    val center = info.offset + info.size / 2f
                                    ((center - vpWidth / 2f) / (vpWidth / 2f)).coerceIn(-1f, 1f)
                                } ?: 0f
                            CuratedCoverCard(
                                story = story,
                                lang = lang,
                                parallaxOffset = itemOffset,
                                onClick = { onCuratedStoryClick(story.id) },
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                shareKeyActive = shareFromCurated,
                            )
                        }
                    }
                }
            }

            // 4. Continue Reading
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

                    Column(modifier = Modifier.staggeredEntrance(delayMs = 200)) {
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
            }

            // 5. Listen Now
            if (listenStory != null) {
                item {
                    Column(modifier = Modifier.staggeredEntrance(delayMs = 260)) {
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
                                AnimatedWaveformBar(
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
        }

        KidoryBottomBar(
            selectedTab = TopTab.HOME,
            onSelect = onTabSelect,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/**
 * Bespoke luxury flat-editorial camping & pine-forest header palette inspired by
 * Images 2, 3, and 4 — adapts seamlessly between Warm Golden Sunset (Light Mode)
 * and Twilight Starlight Indigo (AMOLED Black Mode) with zero bundled bitmap bloat.
 */
@Composable
private fun ExpensiveHeaderPalette(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Sky gradient
        val skyColors = if (isDark) {
            listOf(Color(0xFF1F193B), Color(0xFF2E224C), Color(0xFF1A1530))
        } else {
            listOf(Color(0xFFF6DCAE), Color(0xFFFAEAD0), Color(0xFFD5E2A0))
        }
        drawRect(Brush.verticalGradient(skyColors))

        // Diagonal editorial spotlight beam (inspired by Image 2)
        val beam = Path().apply {
            moveTo(w * 0.56f, 0f)
            lineTo(w * 0.90f, 0f)
            lineTo(w * 1.04f, h * 0.78f)
            lineTo(w * 0.36f, h * 0.78f)
            close()
        }
        drawPath(
            beam,
            color = if (isDark) Color(0x1CF5B041) else Color(0x38FFFFFF),
        )

        if (isDark) {
            // Subtle twilight stars & crescent moon positioned clear of Search/Bell icons
            listOf(
                0.44f to 0.14f, 0.56f to 0.36f, 0.72f to 0.34f,
                0.86f to 0.36f, 0.48f to 0.28f, 0.69f to 0.14f,
            ).forEach { (fx, fy) ->
                drawCircle(Color(0xFFFFE599).copy(alpha = 0.72f), 2.8f, Offset(w * fx, h * fy))
            }
            drawCircle(Color(0xFFFFEAC0), w * 0.050f, Offset(w * 0.62f, h * 0.29f))
            drawCircle(Color(0xFF282047), w * 0.044f, Offset(w * 0.602f, h * 0.275f))
        } else {
            // Soft sunlit drifting cloud puffs clear of Search & Bell icons
            val cloud = Color.White.copy(alpha = 0.58f)
            drawCircle(cloud, w * 0.052f, Offset(w * 0.58f, h * 0.35f))
            drawCircle(cloud, w * 0.068f, Offset(w * 0.64f, h * 0.335f))
            drawCircle(cloud, w * 0.048f, Offset(w * 0.70f, h * 0.355f))
        }

        // Far layered sage / twilight hills
        val farHillColor = if (isDark) Color(0xFF25324B) else Color(0xFFB5C470)
        val nearHillColor = if (isDark) Color(0xFF172736) else Color(0xFF8CA64A)
        val farHill = Path().apply {
            moveTo(0f, h * 0.56f)
            cubicTo(w * 0.28f, h * 0.45f, w * 0.52f, h * 0.53f, w * 0.74f, h * 0.39f)
            cubicTo(w * 0.86f, h * 0.32f, w * 0.94f, h * 0.38f, w, h * 0.42f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(farHill, farHillColor)

        val nearHill = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.32f, h * 0.52f, w * 0.64f, h * 0.66f, w, h * 0.49f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(nearHill, nearHillColor)

        // Stylized layered pine trees positioned cleanly below headline & header icons
        val pineDark = if (isDark) Color(0xFF11212B) else Color(0xFF4F6B2C)
        val pineMid = if (isDark) Color(0xFF1A313D) else Color(0xFF6B8A39)
        drawPineTree(w * 0.92f, h * 0.56f, w * 0.12f, h * 0.24f, pineDark)
        drawPineTree(w * 0.66f, h * 0.53f, w * 0.075f, h * 0.18f, pineMid)
        drawPineTree(w * 0.045f, h * 0.65f, w * 0.08f, h * 0.17f, pineMid)

        // Cozy terracotta camping tent perched on right hillside (matching Images 3 & 4)
        val tentX = w * 0.78f
        val tentBaseY = h * 0.51f
        val tentW = w * 0.18f
        val tentH = h * 0.16f
        val tentBody = Path().apply {
            moveTo(tentX - tentW * 0.5f, tentBaseY)
            quadraticTo(tentX, tentBaseY - tentH * 1.45f, tentX + tentW * 0.5f, tentBaseY)
            close()
        }
        drawPath(tentBody, if (isDark) Color(0xFFA84C2B) else Color(0xFFD66A36))

        // Glowing tent door lantern light
        val tentDoor = Path().apply {
            moveTo(tentX - tentW * 0.18f, tentBaseY)
            quadraticTo(tentX, tentBaseY - tentH * 0.95f, tentX + tentW * 0.18f, tentBaseY)
            close()
        }
        drawPath(tentDoor, if (isDark) Color(0xFFFFC15E) else Color(0xFF5D2A1A))

        // Cozy campfire glow accent
        val fireX = w * 0.63f
        val fireY = h * 0.52f
        drawCircle(
            color = Color(0xFFFFA940).copy(alpha = if (isDark) 0.42f else 0.28f),
            radius = 22f,
            center = Offset(fireX, fireY),
        )
        drawCircle(
            color = Color(0xFFFFE599),
            radius = 6f,
            center = Offset(fireX, fireY),
        )
    }
}

private fun DrawScope.drawPineTree(cx: Float, baseY: Float, width: Float, height: Float, color: Color) {
    val trunkH = height * 0.18f
    drawLine(
        color = Color(0xFF4A2E20),
        start = Offset(cx, baseY),
        end = Offset(cx, baseY - trunkH),
        strokeWidth = width * 0.12f,
        cap = StrokeCap.Round,
    )
    val tiers = 3
    for (i in 0 until tiers) {
        val ratio = i.toFloat() / tiers
        val tw = width * (1f - ratio * 0.28f)
        val tyBottom = baseY - trunkH - height * 0.22f * i
        val tyTop = tyBottom - height * 0.36f
        val p = Path().apply {
            moveTo(cx, tyTop)
            lineTo(cx - tw / 2f, tyBottom)
            lineTo(cx + tw / 2f, tyBottom)
            close()
        }
        drawPath(p, color)
    }
}

@Composable
private fun FeaturedLongPillBar(
    title: String,
    pillColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, SolidColor(Color(0xFFF5B041).copy(alpha = 0.36f))),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .tactilePress(interaction, pressedScale = 0.97f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            pillColor,
                            Color(
                                red = (pillColor.red * 1.18f).coerceAtMost(1f),
                                green = (pillColor.green * 1.08f).coerceAtMost(1f),
                                blue = (pillColor.blue * 1.12f).coerceAtMost(1f),
                            ),
                            pillColor.copy(alpha = 0.96f),
                        ),
                    ),
                )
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
                    border = BorderStroke(1.dp, SolidColor(Color(0xFFF5B041).copy(alpha = 0.48f))),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(16.dp)) {
                            AmbientGlowPulse(color = Color(0xFFF5B041), radiusDp = 12.dp)
                            Icon(
                                KidoryIcons.Sparkle,
                                contentDescription = null,
                                tint = Color(0xFFF5B041),
                                modifier = Modifier.size(11.dp),
                            )
                        }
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
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = if (palette.isDark) BorderStroke(1.dp, SolidColor(palette.dividerSubtle)) else null,
        modifier = modifier
            .height(78.dp)
            .tactilePress(interaction),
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CuratedCoverCard(
    story: Story,
    lang: StoryLanguage,
    parallaxOffset: Float = 0f,
    onClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    shareKeyActive: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val sharedMod = if (shareKeyActive && sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "story_hero_${story.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = { _, _ -> spring(stiffness = 340f, dampingRatio = 0.84f) },
            )
        }
    } else Modifier

    Surface(
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .width(114.dp)
            .aspectRatio(0.72f)
            .then(sharedMod)
            .tactilePress(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            StoryCardArtwork(
                illustrationKey = story.illustrationKey,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.18f
                        scaleY = 1.18f
                        translationX = parallaxOffset * 26f
                    },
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
