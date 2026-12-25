package com.kidory.app.ui.audio

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kidory.app.domain.model.AmbientMood
import com.kidory.app.domain.model.SleepTimerOption
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.ui.components.KidoryBottomBar
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.MorphingMixerSlider
import com.kidory.app.ui.components.RulerSpeedSlider
import com.kidory.app.ui.components.SpotifySpeedSheet
import com.kidory.app.ui.components.StoryCardArtwork
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.theme.KidoryThemeTokens

@Composable
fun AudioTheaterScreen(
    story: Story,
    activeLanguage: StoryLanguage,
    activeMood: AmbientMood,
    isAmbientPlaying: Boolean,
    isNarrationPlaying: Boolean,
    ambientVolume: Float,
    narrationVolume: Float,
    narrationSpeed: Float,
    sleepOption: SleepTimerOption,
    sleepSecondsRemaining: Int?,
    onMoodSelect: (AmbientMood) -> Unit,
    onToggleNarration: () -> Unit,
    onSkipBeat: (Int) -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onNarrationVolumeChange: (Float) -> Unit,
    onNarrationSpeedChange: (Float) -> Unit,
    onRulerTick: () -> Unit,
    onSleepOptionSelect: (SleepTimerOption) -> Unit,
    onBedtimeDimToggle: (Boolean) -> Unit,
    onTabSelect: (TopTab) -> Unit,
) {
    val palette = KidoryThemeTokens.palette
    var dimmed by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    val speedLabel = "%.2f".format(narrationSpeed).trimEnd('0').trimEnd('.') + "×"

    val transition = rememberInfiniteTransition(label = "audioGlow")
    val pulse by transition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2_400)),
        label = "glowScale",
    )

    Box(modifier = Modifier.fillMaxSize().background(palette.surfaceBase)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 104.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Audio Theater", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Surface(
                    onClick = {
                        dimmed = !dimmed
                        onBedtimeDimToggle(dimmed)
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceCard,
                    border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(KidoryIcons.Moon, null, tint = palette.accentPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Bedtime", style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Breathing cover ring
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(214.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2f
                    drawCircle(
                        color = palette.accentPrimary.copy(alpha = if (isAmbientPlaying || isNarrationPlaying) 0.16f else 0.08f),
                        radius = r * (if (isAmbientPlaying || isNarrationPlaying) pulse else 0.88f),
                    )
                    drawCircle(
                        color = palette.accentPrimary.copy(alpha = 0.42f),
                        radius = r * 0.82f,
                        style = Stroke(3f),
                    )
                }
                StoryCardArtwork(
                    illustrationKey = story.illustrationKey,
                    modifier = Modifier.size(148.dp).clip(CircleShape),
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(story.title.resolve(activeLanguage), style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary, textAlign = TextAlign.Center)
            Text(
                text = if (isNarrationPlaying) "Narrating • Ambient ducked (-4 dB)" else "${activeMood.displayName} • Crossfade DSP ready",
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentPrimary,
            )

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                IconButton(onClick = { onSkipBeat(-1) }) {
                    Icon(KidoryIcons.SkipBack, contentDescription = "Previous beat", tint = palette.textPrimary, modifier = Modifier.size(26.dp))
                }
                Surface(
                    onClick = onToggleNarration,
                    shape = CircleShape,
                    color = palette.accentPrimary,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isNarrationPlaying) KidoryIcons.Pause else KidoryIcons.Play,
                            contentDescription = "Play or pause narration",
                            tint = palette.onAccent,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                IconButton(onClick = { onSkipBeat(1) }) {
                    Icon(KidoryIcons.SkipForward, contentDescription = "Next beat", tint = palette.textPrimary, modifier = Modifier.size(26.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
            // Spotify-style tappable Speed Pill -> opens dedicated Speed Ruler Bottom Sheet
            Surface(
                onClick = {
                    onRulerTick()
                    showSpeedSheet = true
                },
                shape = CircleShape,
                color = palette.accentPrimary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, SolidColor(palette.accentPrimary.copy(alpha = 0.45f))),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(KidoryIcons.Sparkle, null, tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                    Text(
                        text = "$speedLabel Speed",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentPrimary,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Dual-Track Mixer Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MorphingMixerSlider(
                        label = "Narration Voice",
                        value = narrationVolume,
                        onValueChange = onNarrationVolumeChange,
                        activeColor = palette.accentPrimary,
                        trackColor = palette.dividerSubtle,
                        textColor = palette.textPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    MorphingMixerSlider(
                        label = "Ambient World",
                        value = ambientVolume,
                        onValueChange = onAmbientVolumeChange,
                        activeColor = palette.successMint,
                        trackColor = palette.dividerSubtle,
                        textColor = palette.textPrimary,
                    )
                    Spacer(Modifier.height(14.dp))
                    RulerSpeedSlider(
                        value = narrationSpeed,
                        onValueChange = onNarrationSpeedChange,
                        onStepTick = onRulerTick,
                        accentColor = palette.accentPrimary,
                        inkColor = palette.textPrimary,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Ambient Soundscapes", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 2.dp), modifier = Modifier.fillMaxWidth()) {
                items(AmbientMood.entries, key = { it.name }) { mood ->
                    val selected = mood == activeMood && isAmbientPlaying
                    Surface(
                        onClick = { onMoodSelect(mood) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) palette.accentPrimary else palette.surfaceCard,
                        border = BorderStroke(1.dp, SolidColor(if (selected) palette.accentPrimary else palette.dividerSubtle)),
                    ) {
                        Text(
                            mood.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) palette.onAccent else palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Sleep Timer", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                if (sleepSecondsRemaining != null) {
                    val m = sleepSecondsRemaining / 60
                    val s = sleepSecondsRemaining % 60
                    Text("%d:%02d left".format(m, s), style = MaterialTheme.typography.labelLarge, color = palette.accentPrimary)
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                items(SleepTimerOption.entries, key = { it.name }) { opt ->
                    val selected = opt == sleepOption
                    Surface(
                        onClick = { onSleepOptionSelect(opt) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.accentSecondary else palette.surfaceCard,
                        border = BorderStroke(1.dp, SolidColor(if (selected) palette.accentSecondary else palette.dividerSubtle)),
                    ) {
                        Text(
                            opt.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) palette.onAccent else palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        KidoryBottomBar(
            selectedTab = TopTab.AUDIO,
            onSelect = onTabSelect,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        // Spotify Speed Slider Bottom Sheet
        if (showSpeedSheet) {
            SpotifySpeedSheet(
                speed = narrationSpeed,
                accentColor = palette.accentPrimary,
                onAccentColor = palette.onAccent,
                containerColor = palette.surfaceElevated,
                inkColor = palette.textPrimary,
                subInkColor = palette.textSecondary,
                onSpeedChange = onNarrationSpeedChange,
                onStepTick = onRulerTick,
                onDismiss = { showSpeedSheet = false },
            )
        }

        // Screen-dim Bedtime Lock overlay (tap anywhere to wake)
        if (dimmed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.90f))
                    .clickable {
                        dimmed = false
                        onBedtimeDimToggle(false)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(KidoryIcons.Moon, null, tint = palette.accentPrimary.copy(alpha = 0.5f), modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Bedtime dim active • Tap to wake", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.45f))
                }
            }
        }
    }
}
