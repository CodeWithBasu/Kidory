package com.kidory.app.ui.explore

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
            color = if (selected) Color(0xFF14110D) else palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}
