package com.kidory.app.ui.reader

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidory.app.domain.model.Chapter
import com.kidory.app.domain.model.EndingKind
import com.kidory.app.domain.model.EvaluatedChoice
import com.kidory.app.domain.model.ReaderSettings
import com.kidory.app.domain.model.ReadingTheme
import com.kidory.app.domain.model.SleepTimerOption
import com.kidory.app.domain.model.SpeakerRole
import com.kidory.app.domain.model.StoryBeat
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.TextAlignMode
import com.kidory.app.ui.components.AmbientGlowPulse
import com.kidory.app.ui.components.ChapterSceneBanner
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.MorphingMixerSlider
import com.kidory.app.ui.components.ParticleCanvas
import com.kidory.app.ui.components.RulerSpeedSlider
import com.kidory.app.ui.components.tactilePress
import com.kidory.app.ui.theme.KidoryPalette
import com.kidory.app.ui.theme.toPalette
import kotlinx.coroutines.delay

@Composable
fun ReaderScreen(
    state: ReaderUiState,
    onBack: () -> Unit,
    onOpenMap: () -> Unit,
    onToggleChrome: () -> Unit,
    onAdvanceBeat: () -> Unit,
    onChoiceSelected: (EvaluatedChoice) -> Unit,
    onRestart: () -> Unit,
    onToggleNarration: () -> Unit,
    onSaveQuote: (StoryBeat) -> Unit,
    onToggleAudioBar: () -> Unit,
    onToggleSettings: () -> Unit,
    onDismissSettings: () -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onLanguageChange: (StoryLanguage) -> Unit,
    onFontSizeDelta: (Int) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onAlignChange: (TextAlignMode) -> Unit,
    onToggleBeatMode: () -> Unit,
    onToggleCoReading: () -> Unit,
    onNarrationVolumeChange: (Float) -> Unit,
    onNarrationSpeedChange: (Float) -> Unit,
    onRulerTick: () -> Unit,
    onAmbientVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onToggleBookmark: () -> Unit,
    onClearToast: () -> Unit,
) {
    val story = state.story ?: return
    val chapter = state.chapter ?: return
    val targetPalette = state.settings.theme.toPalette()
    val bg by animateColorAsState(targetPalette.surfaceBase, tween(900), label = "readerBg")
    val ink by animateColorAsState(targetPalette.textPrimary, tween(900), label = "readerInk")
    val subInk by animateColorAsState(targetPalette.textSecondary, tween(900), label = "readerSub")
    val accent by animateColorAsState(targetPalette.accentPrimary, tween(900), label = "readerAccent")
    val lang = state.settings.activeLanguage
    val scrollState = rememberScrollState()

    LaunchedEffect(chapter.id) { scrollState.scrollTo(0) }
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2_100L)
            onClearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(bg)) {
        // GPU Ambient Particles behind prose (auto-disabled under Reduced Motion)
        ParticleCanvas(
            kind = chapter.particle,
            reducedMotionOverride = state.settings.reducedMotion || state.settings.bedtimeMode,
            modifier = Modifier.fillMaxSize(),
        )

        // Main scrollable prose area
        AnimatedContent(
            targetState = chapter.id,
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically { it / 16 }) togetherWith fadeOut(tween(180))
            },
            label = "chapterAnim",
            modifier = Modifier.fillMaxSize(),
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleChrome,
                    )
                    .verticalScroll(scrollState)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 68.dp),
            ) {
                ChapterSceneBanner(
                    sceneKey = chapter.sceneKey,
                    parallaxPx = scrollState.value * 0.35f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .graphicsLayer { translationY = (scrollState.value * 0.14f).coerceAtMost(40f) },
                )

                Spacer(Modifier.height(20.dp))

                if (chapter.isSecret) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.20f),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(KidoryIcons.Sparkle, null, tint = accent, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("SECRET CHAPTER", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Text(
                    text = chapter.title.resolve(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(18.dp))

                val align = when (state.settings.textAlign) {
                    TextAlignMode.START -> TextAlign.Start
                    TextAlignMode.CENTER -> TextAlign.Center
                    TextAlignMode.JUSTIFY -> TextAlign.Justify
                }

                val shownBeats = chapter.beats.take(state.visibleBeatCount.coerceAtLeast(1))
                shownBeats.forEachIndexed { idx, beat ->
                    val isActiveNarration = state.activeNarrationBeat == idx
                    BeatCard(
                        beat = beat,
                        lang = lang,
                        fontSizeSp = state.settings.fontSizeSp,
                        textAlign = align,
                        coReading = state.settings.coReadingMode,
                        isHighlighted = isActiveNarration,
                        palette = targetPalette,
                        ink = ink,
                        accent = accent,
                        onSaveQuote = { onSaveQuote(beat) },
                    )
                    Spacer(Modifier.height(12.dp))
                }

                val hasHiddenBeats = state.settings.beatByBeatMode && shownBeats.size < chapter.beats.size
                if (hasHiddenBeats) {
                    Button(
                        onClick = onAdvanceBeat,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.22f), contentColor = accent),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("Next Beat (${shownBeats.size}/${chapter.beats.size})", style = MaterialTheme.typography.labelLarge)
                    }
                } else if (chapter.endingKind != null) {
                    EndingPanel(
                        chapter = chapter,
                        lang = lang,
                        unlocked = state.progress?.unlockedEndingIds?.size ?: 1,
                        total = story.totalEndings,
                        palette = targetPalette,
                        ink = ink,
                        subInk = subInk,
                        accent = accent,
                        onOpenMap = onOpenMap,
                        onRestart = onRestart,
                        onBack = onBack,
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "CHOOSE YOUR PATH",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
                        color = subInk,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                    state.evaluatedChoices.forEach { evaluated ->
                        ChoiceCard(
                            evaluated = evaluated,
                            lang = lang,
                            palette = targetPalette,
                            ink = ink,
                            subInk = subInk,
                            accent = accent,
                            onClick = { onChoiceSelected(evaluated) },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
                Spacer(Modifier.height(92.dp))
            }
        }

        // Auto-hiding Top Bar
        AnimatedVisibility(
            visible = state.chromeVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Surface(color = bg.copy(alpha = 0.90f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(KidoryIcons.Back, contentDescription = "Back", tint = ink, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        chapter.shortLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = subInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                    )
                    Row {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                if (state.isBookmarked) KidoryIcons.BookmarkFilled else KidoryIcons.Bookmark,
                                contentDescription = "Bookmark",
                                tint = if (state.isBookmarked) accent else ink,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        IconButton(onClick = onToggleAudioBar) {
                            Icon(KidoryIcons.Audio, contentDescription = "Audio mixer", tint = if (state.showAudioBar) accent else ink, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onToggleSettings) {
                            Icon(KidoryIcons.Settings, contentDescription = "Reader settings", tint = ink, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Collapsible Dual-Track Audio Mixer Bar matching spec section 5.4
        AnimatedVisibility(
            visible = state.chromeVisible && state.showAudioBar && !state.showSettingsSheet,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            DualTrackAudioBar(
                isSpeaking = state.isNarrationSpeaking,
                narrationVolume = state.settings.narrationVolume,
                ambientVolume = state.settings.ambientVolume,
                isMuted = state.settings.ambientMuted,
                sleepOption = state.sleepOption,
                sleepSeconds = state.sleepSecondsRemaining,
                palette = targetPalette,
                onToggleNarration = onToggleNarration,
                onNarrationVolChange = onNarrationVolumeChange,
                onAmbientVolChange = onAmbientVolumeChange,
                onToggleMute = onToggleMute,
                onCycleSleep = onCycleSleepTimer,
            )
        }

        // Software reading brightness veil
        val dimAlpha = ((1f - state.settings.brightness) * 0.62f).coerceIn(0f, 0.50f)
        if (dimAlpha > 0.01f) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = dimAlpha)))
        }

        // Toast pill
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 62.dp),
        ) {
            Surface(shape = RoundedCornerShape(18.dp), color = targetPalette.surfaceElevated, shadowElevation = 6.dp) {
                Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(KidoryIcons.Sparkle, null, tint = accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(state.toastMessage.orEmpty(), style = MaterialTheme.typography.labelLarge, color = ink)
                }
            }
        }

        // Reader Settings Modal Sheet
        AnimatedVisibility(visible = state.showSettingsSheet, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).clickable(onClick = onDismissSettings))
        }
        AnimatedVisibility(
            visible = state.showSettingsSheet,
            enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it },
            exit = slideOutVertically(tween(200)) { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            ReaderSettingsSheet(
                settings = state.settings,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onFontSizeDelta = onFontSizeDelta,
                onBrightnessChange = onBrightnessChange,
                onAlignChange = onAlignChange,
                onToggleBeatMode = onToggleBeatMode,
                onToggleCoReading = onToggleCoReading,
                onNarrationSpeedChange = onNarrationSpeedChange,
                onRulerTick = onRulerTick,
                onClose = onDismissSettings,
            )
        }
    }
}

@Composable
private fun BeatCard(
    beat: StoryBeat,
    lang: StoryLanguage,
    fontSizeSp: Int,
    textAlign: TextAlign,
    coReading: Boolean,
    isHighlighted: Boolean,
    palette: KidoryPalette,
    ink: Color,
    accent: Color,
    onSaveQuote: () -> Unit,
) {
    val roleColor = when (beat.speakerRole) {
        SpeakerRole.ELDER -> Color(0xFFF5B041)
        SpeakerRole.CHILD -> Color(0xFF73D2DE)
        SpeakerRole.CHARACTER -> palette.accentSecondary
        SpeakerRole.NARRATOR -> palette.textSecondary
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isHighlighted) accent.copy(alpha = 0.14f) else Color.Transparent,
        border = if (isHighlighted) BorderStroke(1.dp, SolidColor(accent.copy(alpha = 0.55f))) else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = if (isHighlighted) 12.dp else 2.dp, vertical = if (isHighlighted) 10.dp else 2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (coReading || beat.speakerRole != SpeakerRole.NARRATOR) {
                    Surface(shape = RoundedCornerShape(8.dp), color = roleColor.copy(alpha = 0.18f)) {
                        Text(
                            text = beat.speakerRole.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = roleColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                IconButton(onClick = onSaveQuote, modifier = Modifier.size(28.dp)) {
                    Icon(KidoryIcons.Quote, contentDescription = "Save quote", tint = palette.textSecondary.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                }
            }
            Text(
                text = beat.text.resolve(lang),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.72f).sp,
                ),
                color = ink.copy(alpha = 0.94f),
                textAlign = textAlign,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ChoiceCard(
    evaluated: EvaluatedChoice,
    lang: StoryLanguage,
    palette: KidoryPalette,
    ink: Color,
    subInk: Color,
    accent: Color,
    onClick: () -> Unit,
) {
    val unlocked = evaluated.isUnlocked
    val isSecret = evaluated.choice.isSecretRoute
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = if (unlocked) palette.surfaceCard else palette.surfaceCard.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (isSecret && unlocked) 1.5.dp else 1.dp,
            brush = SolidColor(if (isSecret && unlocked) accent else palette.dividerSubtle),
        ),
        modifier = Modifier.fillMaxWidth().tactilePress(interaction),
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    evaluated.choice.label.resolve(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) ink else subInk,
                )
                val sub = if (unlocked) evaluated.choice.subtitle.resolve(lang) else evaluated.lockReason.orEmpty()
                if (sub.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(sub, style = MaterialTheme.typography.labelMedium, color = subInk)
                }
            }
            Spacer(Modifier.width(10.dp))
            Icon(
                if (unlocked) KidoryIcons.ChevronRight else KidoryIcons.Lock,
                contentDescription = null,
                tint = if (unlocked) accent else subInk,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun EndingPanel(
    chapter: Chapter,
    lang: StoryLanguage,
    unlocked: Int,
    total: Int,
    palette: KidoryPalette,
    ink: Color,
    subInk: Color,
    accent: Color,
    onOpenMap: () -> Unit,
    onRestart: () -> Unit,
    onBack: () -> Unit,
) {
    val color = when (chapter.endingKind) {
        EndingKind.SECRET -> accent
        EndingKind.GOLDEN -> palette.successMint
        else -> palette.accentSecondary
    }
    // Spotify Wrapped-inspired staggered unlock reveal choreography
    var revealed by remember(chapter.id) { mutableStateOf(false) }
    LaunchedEffect(chapter.id) {
        delay(80L)
        revealed = true
    }
    val cardScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.90f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 320f),
        label = "endingCardScale",
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.3f,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 280f),
        label = "endingBadgeScale",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.5.dp, SolidColor(color.copy(alpha = 0.68f))),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
                alpha = if (revealed) 1f else 0.2f
            },
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                AmbientGlowPulse(color = color, radiusDp = 32.dp)
                Icon(
                    KidoryIcons.Sparkle,
                    null,
                    tint = color,
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer {
                            scaleX = badgeScale
                            scaleY = badgeScale
                        },
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(chapter.endingKind?.displayName?.uppercase() ?: "ENDING", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp), color = color)
            Spacer(Modifier.height(4.dp))
            Text(chapter.endingTitle?.resolve(lang) ?: chapter.shortLabel, style = MaterialTheme.typography.headlineSmall, color = ink, textAlign = TextAlign.Center)
            chapter.endingNote?.resolve(lang)?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = subInk, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(10.dp))
            Text("$unlocked / $total Endings Unlocked", style = MaterialTheme.typography.labelLarge, color = color)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onOpenMap,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color(0xFF14110D)),
                modifier = Modifier.fillMaxWidth().height(46.dp),
            ) {
                Icon(KidoryIcons.Map, null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("View Story Map")
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onRestart, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Icon(KidoryIcons.Replay, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Replay")
                }
                OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                    Text("Done")
                }
            }
        }
    }
}

@Composable
private fun DualTrackAudioBar(
    isSpeaking: Boolean,
    narrationVolume: Float,
    ambientVolume: Float,
    isMuted: Boolean,
    sleepOption: SleepTimerOption,
    sleepSeconds: Int?,
    palette: KidoryPalette,
    onToggleNarration: () -> Unit,
    onNarrationVolChange: (Float) -> Unit,
    onAmbientVolChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onCycleSleep: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceElevated.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(onClick = onToggleNarration, shape = CircleShape, color = palette.accentPrimary, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (isSpeaking) KidoryIcons.Pause else KidoryIcons.Play, contentDescription = "Read aloud", tint = Color(0xFF14110D), modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            MorphingMixerSlider(
                label = "Voice",
                value = narrationVolume,
                onValueChange = onNarrationVolChange,
                activeColor = palette.accentPrimary,
                trackColor = palette.dividerSubtle,
                textColor = palette.textSecondary,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            MorphingMixerSlider(
                label = if (isMuted) "Muted" else "Ambient",
                value = if (isMuted) 0f else ambientVolume,
                onValueChange = onAmbientVolChange,
                activeColor = palette.successMint,
                trackColor = palette.dividerSubtle,
                textColor = palette.textSecondary,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onToggleMute, modifier = Modifier.size(34.dp)) {
                Icon(if (isMuted) KidoryIcons.VolumeOff else KidoryIcons.VolumeOn, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
            }
            Surface(onClick = onCycleSleep, shape = RoundedCornerShape(12.dp), color = if (sleepOption != SleepTimerOption.OFF) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCard) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(KidoryIcons.Moon, null, tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    val label = sleepSeconds?.let { "${(it + 59) / 60}m" } ?: sleepOption.label
                    Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun ReaderSettingsSheet(
    settings: ReaderSettings,
    onThemeChange: (ReadingTheme) -> Unit,
    onLanguageChange: (StoryLanguage) -> Unit,
    onFontSizeDelta: (Int) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onAlignChange: (TextAlignMode) -> Unit,
    onToggleBeatMode: () -> Unit,
    onToggleCoReading: () -> Unit,
    onNarrationSpeedChange: (Float) -> Unit,
    onRulerTick: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = settings.theme.toPalette()
    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = palette.surfaceElevated,
        shadowElevation = 16.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 22.dp, vertical = 18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Reading Comfort", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                IconButton(onClick = onClose) { Icon(KidoryIcons.Close, null, tint = palette.textSecondary, modifier = Modifier.size(20.dp)) }
            }

            // Brightness
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(KidoryIcons.Sun, null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                Slider(value = settings.brightness, onValueChange = onBrightnessChange, valueRange = 0.25f..1f, modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                Icon(KidoryIcons.Sun, null, tint = palette.accentPrimary, modifier = Modifier.size(20.dp))
            }

            // 4 Theme Swatches (Obsidian, Sepia, Daylight, OLED)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReadingTheme.entries.forEach { t ->
                    val tp = t.toPalette()
                    val selected = t == settings.theme
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tp.surfaceBase)
                            .border(if (selected) 2.dp else 1.dp, if (selected) palette.accentPrimary else palette.dividerSubtle, RoundedCornerShape(12.dp))
                            .clickable { onThemeChange(t) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(t.displayName, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = tp.textPrimary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Language row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StoryLanguage.entries.forEach { lang ->
                    val active = lang == settings.activeLanguage
                    Surface(
                        onClick = { onLanguageChange(lang) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) palette.accentPrimary else palette.surfaceCard,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(lang.nativeLabel, style = MaterialTheme.typography.labelLarge, color = if (active) Color(0xFF14110D) else palette.textPrimary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Font stepper & alignment
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(onClick = { onFontSizeDelta(-2) }, shape = RoundedCornerShape(10.dp), color = palette.surfaceCard, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) { Text("−", fontSize = 20.sp, color = palette.textPrimary) }
                    }
                    Text("${settings.fontSizeSp}sp", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Surface(onClick = { onFontSizeDelta(+2) }, shape = RoundedCornerShape(10.dp), color = palette.surfaceCard, modifier = Modifier.size(40.dp)) {
                        Box(contentAlignment = Alignment.Center) { Text("+", fontSize = 20.sp, color = palette.textPrimary) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(TextAlignMode.START to KidoryIcons.AlignLeft, TextAlignMode.CENTER to KidoryIcons.AlignCenter, TextAlignMode.JUSTIFY to KidoryIcons.AlignJustify).forEach { (a, ic) ->
                        Surface(onClick = { onAlignChange(a) }, shape = RoundedCornerShape(10.dp), color = if (settings.textAlign == a) palette.accentPrimary else palette.surfaceCard, modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) { Icon(ic, null, tint = if (settings.textAlign == a) Color(0xFF14110D) else palette.textPrimary, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            RulerSpeedSlider(
                value = settings.narrationSpeed,
                onValueChange = onNarrationSpeedChange,
                onStepTick = onRulerTick,
                accentColor = palette.accentPrimary,
                inkColor = palette.textPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Beat-by-Beat Flow", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                Switch(checked = settings.beatByBeatMode, onCheckedChange = { onToggleBeatMode() }, colors = SwitchDefaults.colors(checkedTrackColor = palette.accentPrimary))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Co-Reading Role Pills", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                Switch(checked = settings.coReadingMode, onCheckedChange = { onToggleCoReading() }, colors = SwitchDefaults.colors(checkedTrackColor = palette.accentPrimary))
            }
        }
    }
}
