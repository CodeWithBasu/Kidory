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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.accentColors
import com.kidory.app.ui.theme.parseHexColor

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
    val (worldAccent, _) = story.world.accentColors()
    val tintSurface = parseHexColor(story.surfaceHex, palette.surfaceCard)
    val scrollState = rememberScrollState()
    var expandedSynopsis by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(tintSurface)) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
            Box(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                StoryCardArtwork(
                    illustrationKey = story.illustrationKey,
                    parallaxPx = scrollState.value * 0.28f,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.5f to Color.Transparent,
                                1f to tintSurface,
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onBack) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f), modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(KidoryIcons.Back, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    IconButton(onClick = onBookmarkToggle) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.55f), modifier = Modifier.size(40.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isBookmarked) KidoryIcons.BookmarkFilled else KidoryIcons.Bookmark,
                                    contentDescription = "Bookmark",
                                    tint = if (state.isBookmarked) palette.accentPrimary else Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-26).dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 6.dp),
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = worldAccent.copy(alpha = 0.22f)) {
                    Text(
                        story.ageRatingLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = worldAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(story.title.resolve(state.activeLanguage), style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text("by ${story.author}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.78f))
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        onClick = onAudioPreviewToggle,
                        shape = CircleShape,
                        color = if (state.isAmbientPlaying) palette.accentPrimary else Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.size(54.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (state.isAmbientPlaying) KidoryIcons.VolumeOn else KidoryIcons.Audio,
                                contentDescription = "Preview ambient sound",
                                tint = if (state.isAmbientPlaying) Color(0xFF14110D) else Color.White,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                val unlocked = state.progress?.unlockedEndingIds?.size ?: 0
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetaPill("${story.readMinutes} min")
                    MetaPill("Audio Ready")
                    MetaPill("$unlocked/${story.totalEndings} Endings")
                }

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoryLanguage.entries.forEach { lang ->
                        val active = lang == state.activeLanguage
                        Surface(
                            onClick = { onLanguageSelect(lang) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color.White else Color.White.copy(alpha = 0.14f),
                        ) {
                            Text(
                                "${lang.shortCode} • ${lang.nativeLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) tintSurface else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    "Ambient World: ${story.defaultAmbient.displayName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = worldAccent,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = story.synopsis.resolve(state.activeLanguage),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = if (expandedSynopsis) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (expandedSynopsis) "see less" else "see more",
                    style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
                    color = worldAccent,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { expandedSynopsis = !expandedSynopsis },
                )

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { onReadClick(state.progress?.currentChapterId) },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = Color(0xFF14110D)),
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) {
                    Icon(KidoryIcons.Play, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (state.progress != null) "Continue Reading & Listening" else "Read & Listen",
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

                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(KidoryIcons.Shield, null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(story.contentRights, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
                }
            }
        }
    }
}

@Composable
private fun MetaPill(label: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.14f)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}
