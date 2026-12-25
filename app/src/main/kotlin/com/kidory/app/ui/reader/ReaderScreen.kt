package com.kidory.app.ui.reader

import android.app.Activity
import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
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
import com.kidory.app.ui.components.AppleBooksMenuPop
import com.kidory.app.ui.components.AppleBooksPageFlipContainer
import com.kidory.app.ui.components.CelebrationBurstCanvas
import com.kidory.app.ui.components.ChapterSceneBanner
import com.kidory.app.ui.components.KidoryIcons
import com.kidory.app.ui.components.MenuPopAction
import com.kidory.app.ui.components.MorphingMixerSlider
import com.kidory.app.ui.components.ParticleCanvas
import com.kidory.app.ui.components.RulerSpeedSlider
import com.kidory.app.ui.components.SpotifySpeedSheet
import com.kidory.app.ui.components.staggeredEntrance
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
    var showQuickMenu by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var pageFlipMode by remember { mutableStateOf(true) }
    var currentPage by remember(chapter.id) { mutableStateOf(0) }
    BackHandler(enabled = showQuickMenu) { showQuickMenu = false }
    val view = LocalView.current
    DisposableEffect(view, targetPalette.isDark) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowInsetsControllerCompat(it, view) }
        val prevLight = controller?.isAppearanceLightStatusBars ?: !targetPalette.isDark
        controller?.isAppearanceLightStatusBars = !targetPalette.isDark
        onDispose { controller?.isAppearanceLightStatusBars = prevLight }
    }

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

        // Main prose area: 3D Apple Books Page Flip (default) or classic vertical Scroll
        val align = when (state.settings.textAlign) {
            TextAlignMode.START -> TextAlign.Start
            TextAlignMode.CENTER -> TextAlign.Center
            TextAlignMode.JUSTIFY -> TextAlign.Justify
        }
        val shownBeats = chapter.beats.take(state.visibleBeatCount.coerceAtLeast(1))
        val hasHiddenBeats = state.settings.beatByBeatMode && shownBeats.size < chapter.beats.size
        // Build balanced book pages: Page 0 = Banner + Title + opening beat(s); middle = 2 beats; last = Choices/Ending
        val beatPages = remember(chapter.id, shownBeats.size) {
            val pages = mutableListOf<List<Pair<Int, StoryBeat>>>()
            if (shownBeats.isEmpty()) {
                pages.add(emptyList())
            } else {
                pages.add(listOf(0 to shownBeats.first()))
                val rest = shownBeats.drop(1).mapIndexed { i, b -> (i + 1) to b }
                rest.chunked(2).forEach { pages.add(it) }
            }
            pages
        }
        val totalBookPages = (beatPages.size + 1).coerceAtLeast(2) // +1 final Choices / Ending page

        AnimatedContent(
            targetState = chapter.id,
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically { it / 16 }) togetherWith fadeOut(tween(180))
            },
            label = "chapterAnim",
            modifier = Modifier.fillMaxSize(),
        ) { _ ->
            if (pageFlipMode && !hasHiddenBeats) {
                val safePage = currentPage.coerceIn(0, totalBookPages - 1)
                val backTint = if (targetPalette.isDark) Color(0xFF17141E) else Color(0xFFEDE6DA)
                AppleBooksPageFlipContainer(
                    pageIndex = safePage,
                    pageCount = totalBookPages,
                    paperColor = bg,
                    backPaperColor = backTint,
                    accentColor = accent,
                    inkColor = ink,
                    reducedMotion = state.settings.reducedMotion || state.settings.bedtimeMode,
                    onPageChange = { currentPage = it },
                    onPageTurnTick = onRulerTick,
                    onCenterTap = onToggleChrome,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(bottom = if (state.chromeVisible && state.showAudioBar && !state.showSettingsSheet) 118.dp else 0.dp),
                ) { idx ->
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 24.dp, end = 24.dp, top = 66.dp, bottom = 52.dp),
                    ) {
                        if (idx == 0) {
                            ChapterSceneBanner(
                                sceneKey = chapter.sceneKey,
                                parallaxPx = 0f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .clip(RoundedCornerShape(22.dp)),
                            )
                            Spacer(Modifier.height(18.dp))
                            if (chapter.isSecret) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                ) {
                                    CelebrationBurstCanvas(
                                        color = accent,
                                        triggerKey = "secret_${chapter.id}",
                                        modifier = Modifier.size(110.dp),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = accent.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, SolidColor(accent.copy(alpha = 0.6f))),
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(KidoryIcons.Sparkle, null, tint = accent, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("SECRET CHAPTER UNLOCKED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
                                        }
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
                            Spacer(Modifier.height(16.dp))
                        }
                        if (idx < beatPages.size) {
                            beatPages[idx].forEach { (beatIdx, beat) ->
                                BeatCard(
                                    beat = beat,
                                    lang = lang,
                                    fontSizeSp = state.settings.fontSizeSp,
                                    textAlign = align,
                                    coReading = state.settings.coReadingMode,
                                    isHighlighted = state.activeNarrationBeat == beatIdx,
                                    palette = targetPalette,
                                    ink = ink,
                                    accent = accent,
                                    onSaveQuote = { onSaveQuote(beat) },
                                )
                                Spacer(Modifier.height(14.dp))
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
                            Text(
                                text = "CHOOSE YOUR PATH",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
                                color = subInk,
                                modifier = Modifier.padding(bottom = 12.dp),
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
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }
            } else {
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
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) {
                            CelebrationBurstCanvas(
                                color = accent,
                                triggerKey = "secret_${chapter.id}",
                                modifier = Modifier.size(120.dp),
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, SolidColor(accent.copy(alpha = 0.6f))),
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(KidoryIcons.Sparkle, null, tint = accent, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("SECRET CHAPTER UNLOCKED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = accent)
                                }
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

                    shownBeats.forEachIndexed { idx, beat ->
                        val isActiveNarration = state.activeNarrationBeat == idx
                        Box(modifier = Modifier.staggeredEntrance(delayMs = (idx * 75).coerceAtMost(380))) {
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
                        }
                        Spacer(Modifier.height(12.dp))
                    }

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
                    Spacer(Modifier.height(140.dp))
                }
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
                        IconButton(onClick = onToggleAudioBar) {
                            Icon(KidoryIcons.Audio, contentDescription = "Audio mixer", tint = if (state.showAudioBar) accent else ink, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(46.dp))
                    }
                }
            }
        }

        // Apple Books staggered floating pill menu overlay for Reader actions
        AnimatedVisibility(
            visible = state.chromeVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 10.dp, end = 12.dp),
        ) {
            AppleBooksMenuPop(
                expanded = showQuickMenu,
                onToggle = { showQuickMenu = !showQuickMenu },
                onDismiss = { showQuickMenu = false },
                triggerBg = targetPalette.surfaceElevated.copy(alpha = 0.92f),
                triggerIcon = KidoryIcons.Settings,
                triggerTint = ink,
                popupSurface = if (targetPalette.isDark) Color(0xF01B1526) else Color(0xF02B1E24),
                actions = listOf(
                    MenuPopAction(
                        label = if (pageFlipMode) "Scroll Mode" else "3D Page Flip",
                        icon = KidoryIcons.Library,
                        tint = Color(0xFF4ADE80),
                        onClick = { pageFlipMode = !pageFlipMode },
                    ),
                    MenuPopAction(
                        label = "Reading Comfort",
                        icon = KidoryIcons.Settings,
                        tint = Color(0xFFF5B041),
                        onClick = onToggleSettings,
                    ),
                    MenuPopAction(
                        label = "Narration Speed",
                        icon = KidoryIcons.Sparkle,
                        tint = Color(0xFFB7B0FF),
                        onClick = { showSpeedSheet = true },
                    ),
                    MenuPopAction(
                        label = if (state.isBookmarked) "Saved" else "Bookmark",
                        icon = if (state.isBookmarked) KidoryIcons.BookmarkFilled else KidoryIcons.Bookmark,
                        tint = Color(0xFFFFA940),
                        onClick = onToggleBookmark,
                    ),
                    MenuPopAction(
                        label = "Story Map",
                        icon = KidoryIcons.Map,
                        tint = Color(0xFF73D2DE),
                        onClick = onOpenMap,
                    ),
                ),
            )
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
                narrationSpeed = state.settings.narrationSpeed,
                isMuted = state.settings.ambientMuted,
                sleepOption = state.sleepOption,
                sleepSeconds = state.sleepSecondsRemaining,
                palette = targetPalette,
                onToggleNarration = onToggleNarration,
                onNarrationVolChange = onNarrationVolumeChange,
                onAmbientVolChange = onAmbientVolumeChange,
                onSpeedClick = { showSpeedSheet = true },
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

        if (showSpeedSheet) {
            SpotifySpeedSheet(
                speed = state.settings.narrationSpeed,
                accentColor = targetPalette.accentPrimary,
                onAccentColor = targetPalette.onAccent,
                containerColor = targetPalette.surfaceElevated,
                inkColor = targetPalette.textPrimary,
                subInkColor = targetPalette.textSecondary,
                onSpeedChange = onNarrationSpeedChange,
                onStepTick = onRulerTick,
                onDismiss = { showSpeedSheet = false },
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
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(92.dp)) {
                CelebrationBurstCanvas(
                    color = color,
                    triggerKey = chapter.id,
                    modifier = Modifier.fillMaxSize(),
                )
                AmbientGlowPulse(color = color, radiusDp = 36.dp, doubleRing = true)
                Icon(
                    KidoryIcons.Sparkle,
                    null,
                    tint = color,
                    modifier = Modifier
                        .size(32.dp)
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
                colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = palette.onAccent),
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
    narrationSpeed: Float,
    isMuted: Boolean,
    sleepOption: SleepTimerOption,
    sleepSeconds: Int?,
    palette: KidoryPalette,
    onToggleNarration: () -> Unit,
    onNarrationVolChange: (Float) -> Unit,
    onAmbientVolChange: (Float) -> Unit,
    onSpeedClick: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleSleep: () -> Unit,
) {
    val speedLabel = "%.2f".format(narrationSpeed).trimEnd('0').trimEnd('.') + "×"
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.surfaceElevated.copy(alpha = 0.97f),
        border = BorderStroke(1.dp, SolidColor(palette.dividerSubtle)),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(onClick = onToggleNarration, shape = CircleShape, color = palette.accentPrimary, modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (isSpeaking) KidoryIcons.Pause else KidoryIcons.Play, contentDescription = "Read aloud", tint = palette.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isSpeaking) "Narrating…" else "Audio Mixer",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = onSpeedClick,
                    shape = CircleShape,
                    color = palette.accentPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SolidColor(palette.accentPrimary.copy(alpha = 0.42f))),
                ) {
                    Text(
                        text = speedLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Spacer(Modifier.width(6.dp))
                IconButton(onClick = onToggleMute, modifier = Modifier.size(32.dp)) {
                    Icon(if (isMuted) KidoryIcons.VolumeOff else KidoryIcons.VolumeOn, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                }
                Surface(onClick = onCycleSleep, shape = CircleShape, color = if (sleepOption != SleepTimerOption.OFF) palette.accentPrimary.copy(alpha = 0.22f) else palette.surfaceCard) {
                    Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(KidoryIcons.Moon, null, tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        val label = sleepSeconds?.let { "${(it + 59) / 60}m" } ?: sleepOption.label
                        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MorphingMixerSlider(
                    label = "Voice",
                    value = narrationVolume,
                    onValueChange = onNarrationVolChange,
                    activeColor = palette.accentPrimary,
                    trackColor = palette.dividerSubtle,
                    textColor = palette.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                MorphingMixerSlider(
                    label = if (isMuted) "Muted" else "Ambient",
                    value = if (isMuted) 0f else ambientVolume,
                    onValueChange = onAmbientVolChange,
                    activeColor = palette.successMint,
                    trackColor = palette.dividerSubtle,
                    textColor = palette.textSecondary,
                    modifier = Modifier.weight(1f),
                )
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
                            Text(lang.nativeLabel, style = MaterialTheme.typography.labelLarge, color = if (active) palette.onAccent else palette.textPrimary)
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
                            Box(contentAlignment = Alignment.Center) { Icon(ic, null, tint = if (settings.textAlign == a) palette.onAccent else palette.textPrimary, modifier = Modifier.size(18.dp)) }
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
