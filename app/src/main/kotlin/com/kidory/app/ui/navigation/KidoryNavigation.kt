package com.kidory.app.ui.navigation

import android.content.Intent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.kidory.app.KidoryApplication
import com.kidory.app.domain.model.AmbientMood
import com.kidory.app.domain.model.ReadingStats
import com.kidory.app.engine.QuoteCardExporter
import com.kidory.app.ui.audio.AudioTheaterScreen
import com.kidory.app.ui.components.TopTab
import com.kidory.app.ui.detail.StoryDetailScreen
import com.kidory.app.ui.detail.StoryDetailViewModel
import com.kidory.app.ui.explore.ExploreScreen
import com.kidory.app.ui.home.HomeScreen
import com.kidory.app.ui.home.HomeViewModel
import com.kidory.app.ui.library.LibraryScreen
import com.kidory.app.ui.map.StoryMapScreen
import com.kidory.app.ui.onboarding.OnboardingScreen
import com.kidory.app.ui.reader.ReaderScreen
import com.kidory.app.ui.reader.ReaderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun KidoryNavigation(app: KidoryApplication) {
    val settings by app.repository.readerSettings.collectAsStateWithLifecycle()
    val startKey: NavKey = remember { if (settings.onboardingDone) HomeKey else OnboardingKey }
    val backStack = rememberNavBackStack(startKey)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var shareFromCurated by remember { mutableStateOf(false) }

    val stories = remember { app.repository.getStories() }
    val allProgress by app.repository.observeAllProgress().collectAsStateWithLifecycle(emptyMap())
    val bookmarks by app.repository.observeBookmarks().collectAsStateWithLifecycle(emptyList())
    val quotes by app.repository.observeQuotes().collectAsStateWithLifecycle(emptyList())
    val stats by app.repository.observeReadingStats().collectAsStateWithLifecycle(
        ReadingStats(totalEndingsAvailable = stories.sumOf { it.totalEndings }),
    )
    val ambientPlaying by app.audioEngine.isPlaying.collectAsStateWithLifecycle()
    val ambientMood by app.audioEngine.currentMood.collectAsStateWithLifecycle()
    val sleepOption by app.audioEngine.sleepOption.collectAsStateWithLifecycle()
    val sleepSeconds by app.audioEngine.sleepSecondsRemaining.collectAsStateWithLifecycle()
    val narrationSpeaking by app.narrationEngine.isSpeaking.collectAsStateWithLifecycle()

    val onTabSelect: (TopTab) -> Unit = { tab ->
        app.hapticEngine.subtleTick()
        val dest: NavKey = when (tab) {
            TopTab.HOME -> HomeKey
            TopTab.EXPLORE -> ExploreKey
            TopTab.AUDIO -> AudioTheaterKey(null)
            TopTab.LIBRARY -> LibraryKey
        }
        switchRootTab(backStack, dest)
    }

    SharedTransitionLayout {
        val sharedScope = this
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            popTransitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            entryProvider = entryProvider {
            entry<OnboardingKey> {
                OnboardingScreen(
                    onComplete = { world, languages, active ->
                        app.hapticEngine.choiceClick()
                        app.repository.updateSettings {
                            it.copy(
                                onboardingDone = true,
                                preferredWorld = world,
                                preferredLanguages = languages,
                                activeLanguage = active,
                            )
                        }
                        backStack.clear()
                        backStack.add(HomeKey)
                    },
                    onSkip = {
                        app.repository.updateSettings { it.copy(onboardingDone = true) }
                        backStack.clear()
                        backStack.add(HomeKey)
                    },
                )
            }

            entry<HomeKey> {
                val vm: HomeViewModel = viewModel(factory = simpleFactory { HomeViewModel(app.repository) })
                val state by vm.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    onStoryClick = { id ->
                        shareFromCurated = false
                        app.hapticEngine.subtleTick()
                        backStack.add(StoryDetailKey(id))
                    },
                    onCuratedStoryClick = { id ->
                        shareFromCurated = true
                        app.hapticEngine.subtleTick()
                        backStack.add(StoryDetailKey(id))
                    },
                    onBeginStory = { id, ch ->
                        app.hapticEngine.chapterTurn()
                        backStack.add(ReaderKey(id, ch))
                    },
                    onListenClick = { id ->
                        app.hapticEngine.choiceClick()
                        backStack.add(AudioTheaterKey(id))
                    },
                    onOpenMapClick = { id ->
                        app.hapticEngine.subtleTick()
                        backStack.add(StoryMapKey(id))
                    },
                    onSearchClick = {
                        app.hapticEngine.subtleTick()
                        switchRootTab(backStack, ExploreKey)
                    },
                    onWorldSelect = { world ->
                        app.hapticEngine.subtleTick()
                        vm.selectWorld(world)
                    },
                    onLanguageSelect = { lang ->
                        app.hapticEngine.subtleTick()
                        vm.setLanguage(lang)
                    },
                    onToggleBookmark = { id ->
                        app.hapticEngine.subtleTick()
                        vm.toggleBookmark(id)
                    },
                    onToggleMute = {
                        app.hapticEngine.subtleTick()
                        val nextMuted = !settings.ambientMuted
                        app.repository.updateSettings { it.copy(ambientMuted = nextMuted) }
                        app.audioEngine.setVolumeAndMute(settings.ambientVolume, nextMuted)
                    },
                    onTabSelect = onTabSelect,
                    sharedTransitionScope = sharedScope,
                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                    shareFromCurated = shareFromCurated,
                )
            }

            entry<ExploreKey> {
                ExploreScreen(
                    stories = stories,
                    progressByStory = allProgress,
                    activeLanguage = settings.activeLanguage,
                    kidModeEnabled = settings.kidModeEnabled,
                    onStoryClick = { id ->
                        app.hapticEngine.subtleTick()
                        backStack.add(StoryDetailKey(id))
                    },
                    onOpenMapClick = { id ->
                        app.hapticEngine.subtleTick()
                        backStack.add(StoryMapKey(id))
                    },
                    onTabSelect = onTabSelect,
                )
            }

            entry<AudioTheaterKey> { key ->
                val storyPool = if (settings.kidModeEnabled) stories.filter { it.world.isKidSafe } else stories
                val story = key.storyId?.let { id -> storyPool.firstOrNull { it.id == id } }
                    ?: storyPool.firstOrNull()
                    ?: stories.first()
                val chapter = allProgress[story.id]?.let { story.chapterById(it.currentChapterId) }
                    ?: story.chapterById(story.startChapterId)
                    ?: story.chapters.first()
                AudioTheaterScreen(
                    story = story,
                    activeLanguage = settings.activeLanguage,
                    activeMood = ambientMood ?: story.defaultAmbient,
                    isAmbientPlaying = ambientPlaying,
                    isNarrationPlaying = narrationSpeaking,
                    ambientVolume = settings.ambientVolume,
                    narrationVolume = settings.narrationVolume,
                    narrationSpeed = settings.narrationSpeed,
                    sleepOption = sleepOption,
                    sleepSecondsRemaining = sleepSeconds,
                    onMoodSelect = { mood ->
                        app.hapticEngine.choiceClick()
                        app.repository.updateSettings { it.copy(ambientMuted = false) }
                        app.audioEngine.setVolumeAndMute(settings.ambientVolume, false)
                        app.audioEngine.playMood(mood)
                    },
                    onToggleNarration = {
                        app.hapticEngine.subtleTick()
                        if (narrationSpeaking) {
                            app.narrationEngine.stop()
                        } else {
                            app.narrationEngine.setVolume(settings.narrationVolume)
                            app.narrationEngine.start(chapter.beats, settings.activeLanguage, 0)
                            if (!settings.ambientMuted) app.audioEngine.playMood(ambientMood ?: AmbientMood.FLUTE)
                        }
                    },
                    onSkipBeat = { delta ->
                        app.hapticEngine.subtleTick()
                        app.narrationEngine.skipDelta(delta)
                    },
                    onAmbientVolumeChange = { v ->
                        app.repository.updateSettings { it.copy(ambientVolume = v, ambientMuted = false) }
                        app.audioEngine.setVolumeAndMute(v, false)
                    },
                    onNarrationVolumeChange = { v ->
                        app.repository.updateSettings { it.copy(narrationVolume = v) }
                        app.narrationEngine.setVolume(v)
                    },
                    onNarrationSpeedChange = { speed ->
                        app.repository.updateSettings { it.copy(narrationSpeed = speed) }
                        app.narrationEngine.setSpeed(speed)
                    },
                    onRulerTick = { app.hapticEngine.subtleTick() },
                    onSleepOptionSelect = { opt ->
                        app.hapticEngine.subtleTick()
                        app.audioEngine.setSleepTimer(opt)
                    },
                    onBedtimeDimToggle = { dim ->
                        app.hapticEngine.bedtimeSilent = dim || settings.bedtimeMode
                    },
                    onTabSelect = onTabSelect,
                )
            }

            entry<StoryDetailKey> { key ->
                val vm: StoryDetailViewModel = viewModel(
                    key = "detail_${key.storyId}",
                    factory = simpleFactory {
                        StoryDetailViewModel(key.storyId, app.repository, app.audioEngine, app.hapticEngine)
                    },
                )
                val state by vm.uiState.collectAsStateWithLifecycle()
                StoryDetailScreen(
                    state = state,
                    onBack = { backStack.removeLastOrNull() },
                    onLanguageSelect = vm::setLanguage,
                    onBookmarkToggle = vm::toggleBookmark,
                    onAudioPreviewToggle = vm::toggleAmbientPreview,
                    onReadClick = { chapterId ->
                        vm.onOpenReader()
                        backStack.add(ReaderKey(key.storyId, chapterId))
                    },
                    onOpenMapClick = {
                        app.hapticEngine.subtleTick()
                        backStack.add(StoryMapKey(key.storyId))
                    },
                    sharedTransitionScope = sharedScope,
                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                )
            }

            entry<ReaderKey> { key ->
                val vm: ReaderViewModel = viewModel(
                    key = "reader_${key.storyId}_${key.chapterId.orEmpty()}_${key.beatIndex}",
                    factory = simpleFactory {
                        ReaderViewModel(
                            storyId = key.storyId,
                            initialChapterId = key.chapterId,
                            repository = app.repository,
                            audioEngine = app.audioEngine,
                            narrationEngine = app.narrationEngine,
                            haptics = app.hapticEngine,
                        )
                    },
                )
                val state by vm.uiState.collectAsStateWithLifecycle()
                ReaderScreen(
                    state = state,
                    onBack = { backStack.removeLastOrNull() },
                    onOpenMap = { backStack.add(StoryMapKey(key.storyId)) },
                    onToggleChrome = vm::toggleChrome,
                    onAdvanceBeat = vm::advanceBeat,
                    onChoiceSelected = vm::choose,
                    onRestart = vm::restartStory,
                    onToggleNarration = vm::toggleNarration,
                    onSaveQuote = vm::saveQuoteFromBeat,
                    onToggleAudioBar = vm::toggleAudioBar,
                    onToggleSettings = vm::toggleSettingsSheet,
                    onDismissSettings = vm::dismissSettingsSheet,
                    onThemeChange = vm::setTheme,
                    onLanguageChange = vm::setLanguage,
                    onFontSizeDelta = vm::changeFontSize,
                    onBrightnessChange = vm::setBrightness,
                    onAlignChange = vm::setTextAlign,
                    onToggleBeatMode = vm::toggleBeatMode,
                    onToggleCoReading = vm::toggleCoReading,
                    onNarrationVolumeChange = vm::setNarrationVolume,
                    onNarrationSpeedChange = vm::setNarrationSpeed,
                    onRulerTick = vm::onRulerTick,
                    onAmbientVolumeChange = vm::setAmbientVolume,
                    onToggleMute = vm::toggleAmbientMute,
                    onCycleSleepTimer = vm::cycleSleepTimer,
                    onToggleBookmark = vm::toggleBookmark,
                    onClearToast = vm::clearToast,
                )
            }

            entry<StoryMapKey> { key ->
                val pool = if (settings.kidModeEnabled) stories.filter { it.world.isKidSafe } else stories
                StoryMapScreen(
                    stories = pool,
                    progressByStory = allProgress,
                    activeLanguage = settings.activeLanguage,
                    initialStoryId = key.storyId,
                    onBack = { backStack.removeLastOrNull() },
                    onJumpToChapter = { storyId, chapterId ->
                        app.hapticEngine.chapterTurn()
                        backStack.add(ReaderKey(storyId, chapterId))
                    },
                )
            }

            entry<LibraryKey> {
                LibraryScreen(
                    bookmarks = bookmarks,
                    quotes = quotes,
                    stats = stats,
                    settings = settings,
                    onOpenBookmark = { sid, cid, bIdx ->
                        app.hapticEngine.chapterTurn()
                        backStack.add(ReaderKey(sid, cid, bIdx))
                    },
                    onRemoveBookmark = { sid, cid ->
                        app.hapticEngine.subtleTick()
                        scope.launch { app.repository.toggleBookmark(sid, cid, true) }
                    },
                    onShareQuote = { quote ->
                        app.hapticEngine.choiceClick()
                        val intent = QuoteCardExporter.renderAndCreateShareIntent(context, quote)
                        context.startActivity(Intent.createChooser(intent, "Share Kidory Quote Card"))
                    },
                    onDeleteQuote = { id ->
                        app.hapticEngine.subtleTick()
                        scope.launch { app.repository.deleteQuote(id) }
                    },
                    onThemeChange = { theme ->
                        app.hapticEngine.subtleTick()
                        app.repository.updateSettings { it.copy(theme = theme, followSystemTheme = false) }
                    },
                    onFollowSystemThemeChange = { follow ->
                        app.hapticEngine.subtleTick()
                        app.repository.updateSettings { it.copy(followSystemTheme = follow) }
                    },
                    onLanguageChange = { lang ->
                        app.hapticEngine.subtleTick()
                        app.repository.updateSettings { it.copy(activeLanguage = lang) }
                    },
                    onKidModeChange = { enabled ->
                        app.hapticEngine.choiceClick()
                        app.repository.updateSettings { it.copy(kidModeEnabled = enabled) }
                    },
                    onHapticsChange = { enabled ->
                        app.hapticEngine.enabled = enabled
                        app.hapticEngine.subtleTick()
                        app.repository.updateSettings { it.copy(hapticsEnabled = enabled) }
                    },
                    onReducedMotionChange = { reduced ->
                        app.hapticEngine.subtleTick()
                        app.repository.updateSettings { it.copy(reducedMotion = reduced) }
                    },
                    onBedtimeModeChange = { bedtime ->
                        app.hapticEngine.bedtimeSilent = bedtime
                        app.hapticEngine.subtleTick()
                        app.repository.updateSettings { it.copy(bedtimeMode = bedtime) }
                    },
                    onResetProgress = {
                        app.hapticEngine.choiceClick()
                        scope.launch { app.repository.resetAllData() }
                    },
                    onReplayIntro = {
                        app.hapticEngine.subtleTick()
                        backStack.add(OnboardingKey)
                    },
                    onTabSelect = onTabSelect,
                )
            }
        },
    )
    }
}

private fun switchRootTab(backStack: NavBackStack<NavKey>, destination: NavKey) {
    if (backStack.lastOrNull() == destination) return
    while (backStack.size > 1) backStack.removeLastOrNull()
    if (destination != HomeKey) {
        if (backStack.firstOrNull() != HomeKey) {
            backStack.clear()
            backStack.add(HomeKey)
        }
        backStack.add(destination)
    } else if (backStack.firstOrNull() != HomeKey) {
        backStack.clear()
        backStack.add(HomeKey)
    }
}

private inline fun <reified T : ViewModel> simpleFactory(crossinline create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = create() as VM
    }
