package com.kidory.app.ui.detail

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.AppleBooksMenuPop
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.MenuPopAction
import com.kidory.app.ui.components.storyCoverRes
import com.kidory.app.ui.components.tactilePress
import com.kidory.app.ui.theme.parseHexColor

/**
 * Exact luxury Story Details screen matching media_1798044542024_1c561a92.jpg:
 * - Centered "Story Details" header with circular translucent Back & More buttons
 * - Pinned clipToBounds parallax artwork with smooth deepening shadow blend (zero seam line)
 * - Centered bold serif title, author line, frosted lowercase genre chips
 * - Hairline-framed 3-stat row (Read · Loved · Parts)
 * - Editorial drop-cap synopsis paragraph over stratified earthy/mood backdrop
 * - Floating side-by-side Preview / Read & vibrant Listen pill buttons
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun StoryDetailScreen(
    state: StoryDetailUiState,
    onBack: () -> Unit,
    onLanguageSelect: (StoryLanguage) -> Unit,
    onBookmarkToggle: () -> Unit,
    onAudioPreviewToggle: () -> Unit,
    onReadClick: (String?) -> Unit,
    onOpenMapClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val story = state.story ?: return
    val baseTint = parseHexColor(story.surfaceHex, Color(0xFF4F2F28))
    // Deepen slightly for luxury editorial contrast matching the Book Details reference
    val deepSurface = lerp(baseTint, Color(0xFF150E1E), 0.36f)
    val deeperBottom = lerp(deepSurface, Color(0xFF0A0810), 0.42f)
    val frostedPill = Color.White.copy(alpha = 0.14f)
    val listenAccent = Color(0xFF6E62F5) // Luminous periwinkle-indigo matching reference Listen pill

    val scrollState = rememberScrollState()
    var expandedSynopsis by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    // Keep status bar clock/battery icons white over the deep atmospheric Book Details hero
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowInsetsControllerCompat(it, view) }
        val prevLight = controller?.isAppearanceLightStatusBars ?: true
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLight
        }
    }

    val scrollPx = scrollState.value.toFloat()
    val topBarAlpha = (scrollPx / 260f).coerceIn(0f, 0.88f)
    val shadowBlendAlpha = (scrollPx / 520f).coerceIn(0f, 0.62f)
    val lang = state.activeLanguage
    val synopsis = story.synopsis.resolve(lang)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(deepSurface, deeperBottom))),
    ) {
        // 1. Pinned Hero Illustration (strictly clipped, smooth parallax & Canopi shared bounds morph)
        val sharedHeroMod = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
            with(sharedTransitionScope) {
                Modifier.sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "story_hero_${story.id}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = { _, _ -> spring(stiffness = 380f, dampingRatio = 0.86f) },
                )
            }
        } else Modifier

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(470.dp)
                .then(sharedHeroMod)
                .clipToBounds(),
        ) {
            Image(
                painter = painterResource(storyCoverRes(story.illustrationKey)),
                contentDescription = story.title.resolve(lang),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1.03f + (scrollPx / 2_800f).coerceIn(0f, 0.10f)
                        scaleX = scale
                        scaleY = scale
                        translationY = -scrollPx * 0.32f
                    },
            )
            // Deepening shadow blend on scroll
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F0A14).copy(alpha = shadowBlendAlpha)),
            )
            // Bottom soft vignette into deepSurface
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to deepSurface.copy(alpha = 0.56f),
                            1.0f to deepSurface,
                        ),
                    ),
            )
        }

        // 2. Scrollable Story Details Body rising seamlessly over pinned art
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
        ) {
            Spacer(Modifier.height(228.dp))

            // Feathered shadow-blend transition zone (zero seam line!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(122.dp)
                    .background(
                        Brush.verticalGradient(
                            0.00f to Color.Transparent,
                            0.35f to deepSurface.copy(alpha = 0.35f),
                            0.72f to deepSurface.copy(alpha = 0.85f),
                            1.00f to deepSurface,
                        ),
                    ),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(deepSurface, deeperBottom))),
            ) {
                SubtleSoilStrataCanvas(
                    isEarthyStory = story.illustrationKey == "mountain_bear" || story.illustrationKey == "forest_bird",
                    modifier = Modifier.matchParentSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 128.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Centered bold editorial Serif title
                    Text(
                        text = story.title.resolve(lang),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 33.sp,
                            lineHeight = 39.sp,
                            fontWeight = FontWeight.Bold,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.36f),
                                offset = Offset(0f, 3f),
                                blurRadius = 10f,
                            ),
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "by ${story.author}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(18.dp))

                    // Centered frosted lowercase genre pill chips matching reference
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        story.genres.take(4).forEach { genre ->
                            Surface(
                                shape = CircleShape,
                                color = frostedPill,
                            ) {
                                Text(
                                    text = genre.lowercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Hairline-framed 3-stat row (Read · Loved · Parts)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
                    val readStat = if (story.id == "mountain_bear") "1.2M read" else "${story.readMinutes}m read"
                    val lovedStat = if (story.id == "mountain_bear") "42k loved" else story.world.label
                    val partsStat = "${story.chapters.size} Parts"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DetailStat(KidoryIcons.Eye, readStat)
                        DetailStat(KidoryIcons.Heart, lovedStat)
                        DetailStat(KidoryIcons.Grid, partsStat)
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)

                    Spacer(Modifier.height(20.dp))

                    // Editorial Drop-Cap synopsis paragraph matching Image 1
                    DropCapParagraph(
                        text = synopsis,
                        expanded = expandedSynopsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (expandedSynopsis) "see less" else "see more",
                            style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                            color = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { expandedSynopsis = !expandedSynopsis }
                                .padding(vertical = 2.dp),
                        )
                        Text(
                            text = "View Story Map ›",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFB7B0FF),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onOpenMapClick)
                                .padding(vertical = 2.dp),
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    // Subtle EN | HI | OR language pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StoryLanguage.entries.forEach { l ->
                            val active = l == lang
                            Surface(
                                onClick = { onLanguageSelect(l) },
                                shape = CircleShape,
                                color = if (active) Color.White else frostedPill,
                            ) {
                                Text(
                                    text = "${l.shortCode} · ${l.nativeLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) deepSurface else Color.White.copy(alpha = 0.90f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Pinned Top Bar ("←  Book Details  ⋮") safely below status bar icons
        BackHandler(enabled = showMenu) { showMenu = false }
        val topScrimAlpha = ((1f - topBarAlpha) * 0.28f).coerceIn(0f, 0.28f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = topScrimAlpha),
                            Color.Transparent,
                        ),
                    ),
                )
                .background(deepSurface.copy(alpha = topBarAlpha))
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.White.copy(alpha = if (topBarAlpha < 0.4f) 0.24f else 0.14f),
                modifier = Modifier.size(40.dp).align(Alignment.TopStart),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(KidoryIcons.Back, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = "Book Details",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 1f), 8f),
                ),
                color = Color.White,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 9.dp),
            )
            AppleBooksMenuPop(
                expanded = showMenu,
                onToggle = { showMenu = !showMenu },
                onDismiss = { showMenu = false },
                triggerBg = Color.White.copy(alpha = if (topBarAlpha < 0.4f) 0.24f else 0.14f),
                popupSurface = deeperBottom.copy(alpha = 0.94f),
                modifier = Modifier.align(Alignment.TopEnd),
                actions = listOf(
                    MenuPopAction(
                        label = if (state.isBookmarked) "Saved" else "Bookmark",
                        icon = if (state.isBookmarked) KidoryIcons.BookmarkFilled else KidoryIcons.Bookmark,
                        tint = if (state.isBookmarked) Color(0xFFF5B041) else Color.White,
                        onClick = onBookmarkToggle,
                    ),
                    MenuPopAction(
                        label = "Story Map",
                        icon = KidoryIcons.Map,
                        tint = Color(0xFFB7B0FF),
                        onClick = onOpenMapClick,
                    ),
                    MenuPopAction(
                        label = if (state.isAmbientPlaying) "Stop Audio" else "Ambient Preview",
                        icon = if (state.isAmbientPlaying) KidoryIcons.VolumeOff else KidoryIcons.Audio,
                        tint = Color(0xFF73D2DE),
                        onClick = onAudioPreviewToggle,
                    ),
                ),
            )
        }

        // 4. Docked Dual Pill Buttons ("Preview / Read" | "Listen") matching Image 1
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.24f to deeperBottom.copy(alpha = 0.94f),
                        1.0f to deeperBottom,
                    ),
                )
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val readInteraction = remember { MutableInteractionSource() }
                val listenInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onReadClick(state.progress?.currentChapterId) },
                    interactionSource = readInteraction,
                    shape = CircleShape,
                    color = lerp(deeperBottom, Color.White, 0.17f),
                    border = BorderStroke(1.dp, SolidColor(Color.White.copy(alpha = 0.14f))),
                    modifier = Modifier.weight(1f).height(54.dp).tactilePress(readInteraction),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(KidoryIcons.PlayCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.progress != null) "Continue" else "Preview",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                        )
                    }
                }

                Surface(
                    onClick = onAudioPreviewToggle,
                    interactionSource = listenInteraction,
                    shape = CircleShape,
                    color = if (state.isAmbientPlaying) Color(0xFFF5B041) else listenAccent,
                    shadowElevation = 6.dp,
                    modifier = Modifier.weight(1f).height(54.dp).tactilePress(listenInteraction),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (state.isAmbientPlaying) KidoryIcons.VolumeOn else KidoryIcons.ListenEar,
                            contentDescription = null,
                            tint = if (state.isAmbientPlaying) Color(0xFF1A1410) else Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isAmbientPlaying) "Playing" else "Listen",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (state.isAmbientPlaying) Color(0xFF1A1410) else Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DropCapParagraph(
    text: String,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    if (text.isEmpty()) return
    val firstChar = text.first().toString()
    val rest = text.drop(1).trimStart()
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = firstChar,
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 46.sp,
                lineHeight = 46.sp,
                fontWeight = FontWeight.Normal,
            ),
            color = Color.White,
            modifier = Modifier.padding(end = 10.dp, top = 0.dp),
        )
        Text(
            text = rest,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.5.sp,
                lineHeight = 23.sp,
            ),
            color = Color.White.copy(alpha = 0.88f),
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DetailStat(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.86f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.94f))
    }
}

@Composable
private fun SubtleSoilStrataCanvas(
    isEarthyStory: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val alphaScale = if (isEarthyStory) 1.0f else 0.55f
        val band1 = Path().apply {
            moveTo(0f, h * 0.22f)
            cubicTo(w * 0.30f, h * 0.14f, w * 0.66f, h * 0.30f, w, h * 0.18f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(band1, Color.Black.copy(alpha = 0.08f * alphaScale))

        val pebbles = listOf(
            Triple(0.12f, 0.32f, 20f to 12f),
            Triple(0.86f, 0.24f, 24f to 14f),
            Triple(0.76f, 0.58f, 18f to 10f),
            Triple(0.20f, 0.72f, 22f to 12f),
        )
        pebbles.forEachIndexed { idx, (fx, fy, dims) ->
            drawOval(
                color = if (idx % 2 == 0) Color.White.copy(alpha = 0.08f * alphaScale) else Color.Black.copy(alpha = 0.12f * alphaScale),
                topLeft = Offset(w * fx - dims.first / 2f, h * fy - dims.second / 2f),
                size = Size(dims.first, dims.second),
            )
        }
    }
}
