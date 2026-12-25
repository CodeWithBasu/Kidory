package com.kidory.app.ui.library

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.kidory.app.domain.StoryEngine
import com.kidory.app.domain.model.Bookmark
import com.kidory.app.domain.model.ReaderSettings
import com.kidory.app.domain.model.ReadingStats
import com.kidory.app.domain.model.ReadingTheme
import com.kidory.app.domain.model.SavedQuote
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.ParentalGateDialog
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.theme.KidoryThemeTokens
import com.kidory.app.ui.theme.parseHexColor

private enum class LibraryTab(val label: String) {
    BOOKMARKS("Bookmarks"),
    QUOTES("Quotes"),
    SETTINGS("Profile"),
}

@Composable
fun LibraryScreen(
    bookmarks: List<Bookmark>,
    quotes: List<SavedQuote>,
    stats: ReadingStats,
    settings: ReaderSettings,
    onOpenBookmark: (storyId: String, chapterId: String, beatIndex: Int) -> Unit,
    onRemoveBookmark: (storyId: String, chapterId: String) -> Unit,
    onShareQuote: (SavedQuote) -> Unit,
    onDeleteQuote: (String) -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onFollowSystemThemeChange: (Boolean) -> Unit,
    onLanguageChange: (StoryLanguage) -> Unit,
    onKidModeChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onBedtimeModeChange: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onReplayIntro: () -> Unit = {},
    onTabSelect: (TopTab) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    var tab by remember { mutableStateOf(LibraryTab.BOOKMARKS) }
    var showParentalGate by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(palette.surfaceBase)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)) {
                Text("Library", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LibraryTab.entries.forEach { t ->
                        val active = t == tab
                        Surface(
                            onClick = { tab = t },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) palette.accentPrimary else palette.surfaceCard,
                            border = BorderStroke(1.dp, SolidColor(if (active) palette.accentPrimary else palette.dividerSubtle)),
                        ) {
                            Text(
                                t.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) palette.onAccent else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 6.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                when (tab) {
                    LibraryTab.BOOKMARKS -> {
                        if (bookmarks.isEmpty()) {
                            item { EmptyHint("No bookmarks yet", "Tap the ribbon icon inside any story chapter to save your spot.") }
                        } else {
                            items(bookmarks, key = { "${it.storyId}_${it.chapterId}" }) { bm ->
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.surfaceCard,
                                    border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                                    modifier = Modifier.fillMaxWidth().clickable { onOpenBookmark(bm.storyId, bm.chapterId, bm.beatIndex) },
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StoryCardArtwork(bm.illustrationKey, modifier = Modifier.size(62.dp).clip(RoundedCornerShape(14.dp)))
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(bm.storyTitle, style = MaterialTheme.typography.labelSmall, color = palette.accentPrimary, maxLines = 1)
                                            Text(bm.chapterTitle, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(bm.excerpt, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                        IconButton(onClick = { onRemoveBookmark(bm.storyId, bm.chapterId) }) {
                                            Icon(KidoryIcons.BookmarkFilled, null, tint = palette.accentPrimary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LibraryTab.QUOTES -> {
                        if (quotes.isEmpty()) {
                            item { EmptyHint("No saved quotes yet", "Tap the quote icon beside any story line to save and export a 9:16 PNG card.") }
                        } else {
                            items(quotes, key = { it.id }) { q ->
                                val tint = parseHexColor(q.tintHex, palette.surfaceElevated)
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = tint.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("“${q.quoteText}”", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                                        Spacer(Modifier.height(10.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("${q.storyTitle} • ${q.language.shortCode}", style = MaterialTheme.typography.labelMedium, color = palette.accentPrimary)
                                            Row {
                                                IconButton(onClick = { onShareQuote(q) }) {
                                                    Icon(KidoryIcons.Share, contentDescription = "Export 9:16 quote card PNG", tint = Color.White, modifier = Modifier.size(19.dp))
                                                }
                                                IconButton(onClick = { onDeleteQuote(q.id) }) {
                                                    Icon(KidoryIcons.Close, contentDescription = "Delete quote", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LibraryTab.SETTINGS -> {
                        // Streak & Endings card
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = CircleShape, color = palette.accentPrimary, modifier = Modifier.size(42.dp)) {
                                            Box(contentAlignment = Alignment.Center) { Icon(KidoryIcons.Flame, null, tint = palette.onAccent, modifier = Modifier.size(20.dp)) }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("${stats.streakDays} Day Streak", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                            Text("${stats.endingsUnlockedTotal}/${stats.totalEndingsAvailable} Endings • Best ${stats.longestStreakDays}d", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        StoryEngine.recentDaysIso(7).forEach { (iso, initial) ->
                                            val active = iso in stats.activeDatesIso
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier.size(26.dp).background(if (active) palette.accentPrimary else palette.surfaceElevated, CircleShape),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (active) Icon(KidoryIcons.Check, null, tint = palette.onAccent, modifier = Modifier.size(13.dp))
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Text(initial, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Themes & Language
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = palette.surfaceCard,
                                border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Reading Theme", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                                    ToggleLine("Match Phone Dark Mode", "White in light mode • AMOLED black in dark mode", settings.followSystemTheme, onFollowSystemThemeChange)
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ReadingTheme.entries.forEach { t ->
                                            val sel = t == settings.theme
                                            Surface(
                                                onClick = { onThemeChange(t) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (sel) palette.accentPrimary else palette.surfaceElevated,
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                                                    Text(t.displayName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) palette.onAccent else palette.textPrimary)
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text("Default Language", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StoryLanguage.entries.forEach { l ->
                                            val sel = l == settings.activeLanguage
                                            Surface(
                                                onClick = { onLanguageChange(l) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (sel) palette.accentPrimary else palette.surfaceElevated,
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                                                    Text(l.nativeLabel, style = MaterialTheme.typography.labelMedium, color = if (sel) palette.onAccent else palette.textPrimary)
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    ToggleLine("Kid Mode (3–12 Safe)", "Hides After Dark & locks mature shelves", settings.kidModeEnabled) { next ->
                                        if (settings.kidModeEnabled && !next) {
                                            showParentalGate = true
                                        } else {
                                            onKidModeChange(next)
                                        }
                                    }
                                    ToggleLine("Haptic Feedback", "Tactile ticks on choices & unlocks", settings.hapticsEnabled, onHapticsChange)
                                    ToggleLine("Reduced Motion", "Disables particles & heavy transitions", settings.reducedMotion, onReducedMotionChange)
                                    ToggleLine("Bedtime Quiet Mode", "Silences haptics & softens particles", settings.bedtimeMode, onBedtimeModeChange)
                                }
                            }
                        }

                        // Privacy & Rights
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = palette.successMint.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, SolidColor(palette.successMint.copy(alpha = 0.35f))),
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                    Icon(KidoryIcons.Shield, null, tint = palette.successMint, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("Privacy-First & Play Store Ready", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            "Zero ads, zero trackers, zero network permissions. Encrypted on-device with Android KeyStore AES-256-GCM. Original & Public Domain stories tracked in ASSETS_LICENSES.md.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary,
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                TextButton(onClick = onReplayIntro) {
                                    Text("Replay Welcome Intro", color = palette.accentPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                TextButton(onClick = { confirmReset = true }) {
                                    Text("Reset Reading Progress", color = palette.accentSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        KidoryBottomBar(
            selectedTab = TopTab.LIBRARY,
            onSelect = onTabSelect,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showParentalGate) {
        ParentalGateDialog(
            reason = "Please solve this quick check to turn off Kid Mode.",
            onSuccess = {
                showParentalGate = false
                onKidModeChange(false)
            },
            onDismiss = { showParentalGate = false },
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = palette.surfaceElevated,
            title = { Text("Reset all progress?", color = palette.textPrimary) },
            text = { Text("Clears unlocked endings, bookmarks, saved quotes, and reading streaks on this device.", color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; onResetProgress() }) {
                    Text("Reset", color = palette.accentSecondary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel", color = palette.textSecondary) }
            },
        )
    }
}

@Composable
private fun EmptyHint(title: String, subtitle: String) {
    val palette = KidoryThemeTokens.palette
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
    }
}

@Composable
private fun ToggleLine(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = KidoryThemeTokens.palette
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.accentPrimary),
        )
    }
}
