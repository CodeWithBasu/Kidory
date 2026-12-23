package com.kidory.app.ui.detail

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.parseHexColor

/**
 * Exact warm earthy illustrated Story Detail Screen matching the user's
 * Mountain Bear reference UI (media_1798036130196_c160b52d.jpg).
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
    val palette = KidoryThemeTokens.palette
    val earthSurface = parseHexColor(story.surfaceHex, Color(0xFF724937))
    val chipDark = Color(0xFF3E261C).copy(alpha = 0.65f)
    val scrollState = rememberScrollState()
    var expandedSynopsis by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(earthSurface)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
            // Full-bleed painted hero art with subtle seamless gradient transition into soil/surface tint
            Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                StoryCardArtwork(
                    illustrationKey = story.illustrationKey,
                    parallaxPx = scrollState.value * 0.25f,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to earthSurface,
                            ),
                        ),
                )
                // Clean minimal top icons adapted to light vs dark sky artwork
                val topIconTint = if (story.illustrationKey in setOf("mountain_bear", "little_hippo", "forest_bird")) {
                    Color(0xFF1F1A14)
                } else {
                    Color.White
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            KidoryIcons.Back,
                            contentDescription = "Back",
                            tint = topIconTint,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    IconButton(onClick = onBookmarkToggle) {
                        Icon(
                            imageVector = if (state.isBookmarked) KidoryIcons.BookmarkFilled else KidoryIcons.Bookmark,
                            contentDescription = "Bookmark",
                            tint = if (state.isBookmarked) Color(0xFFF5B041) else topIconTint,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            // Warm earthy content block directly beneath hero artwork
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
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
                        ),
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(14.dp))
                    // Iconic circular dark Listen / Ear button
                    Surface(
                        onClick = onAudioPreviewToggle,
                        shape = CircleShape,
                        color = if (state.isAmbientPlaying) Color(0xFFF5B041) else Color(0xFF231F1D),
                        shadowElevation = 6.dp,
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

                // Rounded dark cocoa genre pills matching Fantasy | Fiction | Mystery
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

                Spacer(Modifier.height(20.dp))

                // Inline 3-stat row (Read | Loved | Saved/Endings) matching reference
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

                Spacer(Modifier.height(16.dp))

                Text(
                    text = story.synopsis.resolve(state.activeLanguage),
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                    color = Color.White.copy(alpha = 0.90f),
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

                Spacer(Modifier.height(16.dp))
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

                Spacer(Modifier.height(18.dp))
            }
        }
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
