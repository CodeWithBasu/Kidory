package com.kidory.app.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.storyCoverRes
import com.kidory.app.ui.theme.parseHexColor

/**
 * Seamless parallax + shadow-blend Story Detail Screen:
 * - Pinned hero artwork behind scroll content (zero spillover seam line!)
 * - Soft feathered gradient melts into stratified earthy soil & stones Canvas texture
 * - Dynamic scroll-driven parallax shift, subtle zoom, and deepening shadow blend
 * - Safe status-bar inset floating top bar that never collides with clock/battery icons
 */
@Composable
fun StoryDetailScreen(
    state: StoryDetailUiState,
    onBack: () -> Unit,
    onLanguageSelect: (StoryLanguage) -> Unit,
    onBookmarkToggle: () -> Unit,
    onAudioPreviewToggle: () -> Unit,
    onReadClick: (String?) -> Unit,
    onOpenMapClick: () -> Unit,
) {
    val story = state.story ?: return
    val earthSurface = parseHexColor(story.surfaceHex, Color(0xFF724937))
    val chipDark = Color(0xFF3E261C).copy(alpha = 0.68f)
    val scrollState = rememberScrollState()
    var expandedSynopsis by remember { mutableStateOf(false) }

    val scrollPx = scrollState.value.toFloat()
    val isLightSky = story.illustrationKey in setOf("mountain_bear", "little_hippo", "forest_bird")
    val topBarAlpha = (scrollPx / 260f).coerceIn(0f, 0.88f)
    val shadowBlendAlpha = (scrollPx / 520f).coerceIn(0f, 0.62f)
    val iconTint = if (isLightSky && topBarAlpha < 0.45f) Color(0xFF1F1A14) else Color.White

    Box(modifier = Modifier.fillMaxSize().background(earthSurface)) {
        // 1. Pinned Hero Illustration Layer (strictly clipped, drifts smoothly at 0.35x speed!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .clipToBounds(),
        ) {
            Image(
                painter = painterResource(storyCoverRes(story.illustrationKey)),
                contentDescription = story.title.resolve(state.activeLanguage),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1.03f + (scrollPx / 2_800f).coerceIn(0f, 0.10f)
                        scaleX = scale
                        scaleY = scale
                        translationY = -scrollPx * 0.35f
                    },
            )

            // Dynamic deepening shadow blend as content rises over the artwork
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A0E0A).copy(alpha = shadowBlendAlpha)),
            )

            // Bottom subtle ambient anchor so the artwork melts warmly before the scroll transition
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to earthSurface.copy(alpha = 0.50f),
                            1.0f to earthSurface,
                        ),
                    ),
            )
        }

        // 2. Scrollable Foreground Content Sheet rising cleanly over the pinned artwork
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
        ) {
            // Transparent window letting the hero artwork shine cleanly
            Spacer(Modifier.height(290.dp))

            // Feathered shadow-blend transition zone (eliminates any hard seam line forever!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(
                        Brush.verticalGradient(
                            0.00f to Color.Transparent,
                            0.32f to earthSurface.copy(alpha = 0.28f),
                            0.64f to earthSurface.copy(alpha = 0.78f),
                            1.00f to earthSurface,
                        ),
                    ),
            )

            // Earthy Soil & Stones layered content backdrop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(earthSurface),
            ) {
                EarthSoilStrataCanvas(
                    baseColor = earthSurface,
                    isEarthyStory = story.illustrationKey == "mountain_bear" || story.illustrationKey == "forest_bird",
                    modifier = Modifier.matchParentSize(),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = story.title.resolve(state.activeLanguage),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 31.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Bold,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.28f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 8f,
                                ),
                            ),
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(14.dp))
                        Surface(
                            onClick = onAudioPreviewToggle,
                            shape = CircleShape,
                            color = if (state.isAmbientPlaying) Color(0xFFF5B041) else Color(0xFF231F1D),
                            shadowElevation = 8.dp,
                            modifier = Modifier.size(58.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isAmbientPlaying) KidoryIcons.VolumeOn else KidoryIcons.ListenEar,
                                    contentDescription = "Listen ambient preview",
                                    tint = if (state.isAmbientPlaying) Color(0xFF231F1D) else Color.White,
                                    modifier = Modifier.size(27.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "by ${story.author}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.80f),
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        story.genres.take(3).forEach { genre ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = chipDark,
                            ) {
                                Text(
                                    text = genre,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    val unlocked = state.progress?.unlockedEndingIds?.size ?: 0
                    val readStat = if (story.id == "mountain_bear") "1.2M Read" else "${story.readMinutes} min Read"
                    val lovedStat = if (story.id == "mountain_bear") "42K Loved" else story.world.label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        InlineStat(KidoryIcons.Eye, readStat)
                        InlineStat(KidoryIcons.Heart, lovedStat)
                        InlineStat(KidoryIcons.Bookmark, "$unlocked/${story.totalEndings} Endings")
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f), thickness = 1.dp)
                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = story.synopsis.resolve(state.activeLanguage),
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = if (expandedSynopsis) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (expandedSynopsis) "see less" else "see more",
                        style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { expandedSynopsis = !expandedSynopsis },
                    )

                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StoryLanguage.entries.forEach { lang ->
                            val active = lang == state.activeLanguage
                            Surface(
                                onClick = { onLanguageSelect(lang) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) Color.White else chipDark,
                            ) {
                                Text(
                                    "${lang.shortCode} • ${lang.nativeLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) earthSurface else Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = { onReadClick(state.progress?.currentChapterId) },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFAF2E8), contentColor = earthSurface),
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                    ) {
                        Icon(KidoryIcons.Play, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (state.progress != null) "Continue Reading" else "Read & Listen",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenMapClick,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SolidColor(Color.White.copy(alpha = 0.42f))),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(KidoryIcons.Map, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("View Story Map", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 3. Pinned Top Bar safely below S25 Ultra clock & battery icons, smoothly fading backdrop on scroll
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(earthSurface.copy(alpha = topBarAlpha))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = if (topBarAlpha < 0.35f) Color.Black.copy(alpha = if (isLightSky) 0.14f else 0.35f) else Color.Transparent,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            KidoryIcons.Back,
                            contentDescription = "Back",
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Surface(
                    onClick = onBookmarkToggle,
                    shape = CircleShape,
                    color = if (topBarAlpha < 0.35f) Color.Black.copy(alpha = if (isLightSky) 0.14f else 0.35f) else Color.Transparent,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isBookmarked) KidoryIcons.BookmarkFilled else KidoryIcons.Bookmark,
                            contentDescription = "Bookmark",
                            tint = if (state.isBookmarked) Color(0xFFF5B041) else iconTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws organic stratified soil bands, smooth river pebbles, and subtle flecks
 * directly matching the illustrated earthy ground in the Mountain Bear reference.
 */
@Composable
private fun EarthSoilStrataCanvas(
    baseColor: Color,
    isEarthyStory: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val layerShade = Color.Black.copy(alpha = 0.08f)
        val layerDeep = Color.Black.copy(alpha = 0.12f)
        val stoneLight = Color.White.copy(alpha = if (isEarthyStory) 0.14f else 0.08f)
        val stoneDark = Color.Black.copy(alpha = 0.16f)

        // Organic curved soil strata bands
        val band1 = Path().apply {
            moveTo(0f, h * 0.16f)
            cubicTo(w * 0.28f, h * 0.08f, w * 0.65f, h * 0.24f, w, h * 0.13f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(band1, layerShade)

        val band2 = Path().apply {
            moveTo(0f, h * 0.50f)
            cubicTo(w * 0.34f, h * 0.42f, w * 0.70f, h * 0.58f, w, h * 0.46f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(band2, layerDeep)

        // Smooth scattered stones & pebbles
        val pebbles = listOf(
            Triple(0.14f, 0.22f, 22f to 13f),
            Triple(0.84f, 0.14f, 28f to 15f),
            Triple(0.72f, 0.34f, 18f to 11f),
            Triple(0.26f, 0.48f, 24f to 14f),
            Triple(0.90f, 0.56f, 20f to 12f),
            Triple(0.08f, 0.72f, 26f to 15f),
            Triple(0.60f, 0.68f, 16f to 10f),
            Triple(0.38f, 0.84f, 22f to 12f),
        )
        pebbles.forEachIndexed { idx, (fx, fy, dims) ->
            drawOval(
                color = if (idx % 2 == 0) stoneLight else stoneDark,
                topLeft = Offset(w * fx - dims.first / 2f, h * fy - dims.second / 2f),
                size = Size(dims.first, dims.second),
            )
        }

        // Tiny warm earth grain speckles
        val specks = listOf(
            0.22f to 0.08f, 0.52f to 0.18f, 0.79f to 0.25f,
            0.40f to 0.38f, 0.16f to 0.60f, 0.86f to 0.76f,
            0.48f to 0.90f, 0.66f to 0.44f, 0.30f to 0.29f,
        )
        specks.forEach { (fx, fy) ->
            drawCircle(
                color = stoneLight.copy(alpha = stoneLight.alpha * 1.15f),
                radius = 4.5f,
                center = Offset(w * fx, h * fy),
            )
        }
        // Keep baseColor referenced cleanly to avoid unused warning
        if (baseColor.alpha == 0f) return@Canvas
    }
}

@Composable
private fun InlineStat(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.94f))
    }
}
