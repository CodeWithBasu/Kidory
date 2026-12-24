package com.kidory.app.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidory.app.data.StoryRepository
import com.kidory.app.domain.StoryEngine
import com.kidory.app.domain.model.AmbientMood
import com.kidory.app.domain.model.Chapter
import com.kidory.app.domain.model.EvaluatedChoice
import com.kidory.app.domain.model.ReaderSettings
import com.kidory.app.domain.model.ReadingTheme
import com.kidory.app.domain.model.SleepTimerOption
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryBeat
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryProgress
import com.kidory.app.domain.model.TextAlignMode
import com.kidory.app.engine.AmbientAudioEngine
import com.kidory.app.engine.HapticEngine
import com.kidory.app.engine.NarrationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReaderUiState(
    val story: Story? = null,
    val chapter: Chapter? = null,
    val progress: StoryProgress? = null,
    val evaluatedChoices: List<EvaluatedChoice> = emptyList(),
    val settings: ReaderSettings = ReaderSettings(),
    val visibleBeatCount: Int = Int.MAX_VALUE,
    val activeNarrationBeat: Int? = null,
    val isNarrationSpeaking: Boolean = false,
    val isAmbientPlaying: Boolean = false,
    val activeAmbientMood: AmbientMood = AmbientMood.FLUTE,
    val sleepOption: SleepTimerOption = SleepTimerOption.OFF,
    val sleepSecondsRemaining: Int? = null,
    val showSettingsSheet: Boolean = false,
    val showAudioBar: Boolean = true,
    val chromeVisible: Boolean = true,
    val isBookmarked: Boolean = false,
    val toastMessage: String? = null,
)

class ReaderViewModel(
    private val storyId: String,
    initialChapterId: String?,
    private val repository: StoryRepository,
    private val audioEngine: AmbientAudioEngine,
    private val narrationEngine: NarrationEngine,
    private val haptics: HapticEngine,
) : ViewModel() {
    private val story = repository.getStory(storyId)
    private val showSettings = MutableStateFlow(false)
    private val showAudioBar = MutableStateFlow(true)
    private val chromeVisible = MutableStateFlow(true)
    private val manualMood = MutableStateFlow<AmbientMood?>(null)
    private val toastMessage = MutableStateFlow<String?>(null)
    private val beatCursor = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            val progress = if (initialChapterId != null) {
                repository.jumpToChapter(storyId, initialChapterId)
            } else {
                repository.ensureStoryStarted(storyId)
            }
            val startChapter = progress?.let { story?.chapterById(it.currentChapterId) }
            beatCursor.value = progress?.currentBeatIndex ?: 0
            val prefs = repository.readerSettings.value
            haptics.enabled = prefs.hapticsEnabled
            haptics.bedtimeSilent = prefs.bedtimeMode
            narrationEngine.setVolume(prefs.narrationVolume)
            narrationEngine.setSpeed(prefs.narrationSpeed)
            audioEngine.setVolumeAndMute(prefs.ambientVolume, prefs.ambientMuted)
            val mood = startChapter?.ambient ?: story?.defaultAmbient ?: AmbientMood.FLUTE
            if (!prefs.ambientMuted) audioEngine.playMood(mood)
        }
    }

    val uiState: StateFlow<ReaderUiState> = combine(
        combine(
            repository.observeAllProgress(),
            repository.observeBookmarks(),
            repository.readerSettings,
            beatCursor,
        ) { p, b, s, cursor -> Quad(p, b, s, cursor) },
        combine(
            showSettings,
            showAudioBar,
            chromeVisible,
            manualMood,
            toastMessage,
        ) { sheet, bar, chrome, mood, toast -> Quint(sheet, bar, chrome, mood, toast) },
        combine(
            narrationEngine.activeBeatIndex,
            narrationEngine.isSpeaking,
            audioEngine.isPlaying,
            audioEngine.sleepOption,
            audioEngine.sleepSecondsRemaining,
        ) { nBeat, nSpeak, ambPlay, sleepOpt, sleepSec ->
            Quint(nBeat, nSpeak, ambPlay, sleepOpt, sleepSec)
        },
    ) { (progressMap, bookmarks, settings, cursor), (sheet, bar, chrome, moodOverride, toast), (nBeat, nSpeak, ambPlay, sleepOpt, sleepSec) ->
        val progress = progressMap[storyId]
        val chapter = progress?.let { story?.chapterById(it.currentChapterId) }
            ?: story?.let { it.chapterById(it.startChapterId) }
        val choices = if (chapter != null) {
            StoryEngine.evaluateChoices(chapter, progress?.flags.orEmpty(), progress?.stats.orEmpty())
        } else emptyList()
        val visibleCount = if (settings.beatByBeatMode && chapter != null) {
            (cursor + 1).coerceIn(1, chapter.beats.size)
        } else {
            chapter?.beats?.size ?: 0
        }
        val activeMood = moodOverride ?: chapter?.ambient ?: story?.defaultAmbient ?: AmbientMood.FLUTE
        val bookmarked = chapter != null && bookmarks.any { it.storyId == storyId && it.chapterId == chapter.id }
        ReaderUiState(
            story = story,
            chapter = chapter,
            progress = progress,
            evaluatedChoices = choices,
            settings = settings,
            visibleBeatCount = visibleCount,
            activeNarrationBeat = nBeat,
            isNarrationSpeaking = nSpeak,
            isAmbientPlaying = ambPlay,
            activeAmbientMood = activeMood,
            sleepOption = sleepOpt,
            sleepSecondsRemaining = sleepSec,
            showSettingsSheet = sheet,
            showAudioBar = bar,
            chromeVisible = chrome,
            isBookmarked = bookmarked,
            toastMessage = toast,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReaderUiState(
            story = story,
            chapter = story?.let { it.chapterById(it.startChapterId) },
            settings = repository.readerSettings.value,
        ),
    )

    fun toggleChrome() {
        if (!uiState.value.showSettingsSheet) {
            chromeVisible.value = !chromeVisible.value
        }
    }

    fun advanceBeat() {
        val chapter = uiState.value.chapter ?: return
        val next = (beatCursor.value + 1).coerceAtMost(chapter.beats.lastIndex)
        if (next != beatCursor.value) {
            beatCursor.value = next
            haptics.subtleTick()
            viewModelScope.launch { repository.updateBeatIndex(storyId, chapter.id, next) }
        }
    }

    fun choose(evaluated: EvaluatedChoice) {
        if (!evaluated.isUnlocked) {
            haptics.subtleTick()
            toastMessage.value = evaluated.lockReason
            return
        }
        val currentChapter = uiState.value.chapter ?: return
        val currentStory = story ?: return
        val target = currentStory.chapterById(evaluated.choice.nextChapterId)
        narrationEngine.stop()
        beatCursor.value = 0

        if (target?.isSecret == true) {
            haptics.secretUnlock()
            toastMessage.value = "Secret chapter unlocked!"
        } else if (target?.endingKind != null) {
            haptics.endingChord()
            audioEngine.notifyChapterEnded()
            toastMessage.value = "${target.endingKind.displayName} unlocked"
        } else {
            haptics.choiceClick()
            toastMessage.value = evaluated.choice.statDeltaKey?.let { "+${evaluated.choice.statDeltaValue} ${it.replaceFirstChar(Char::uppercase)}" }
                ?: evaluated.choice.setsFlag?.let { "Memory kept" }
        }

        viewModelScope.launch {
            val updated = repository.selectChoice(storyId, currentChapter.id, evaluated.choice.id)
            val nextChapter = updated?.let { currentStory.chapterById(it.currentChapterId) }
            if (nextChapter != null && manualMood.value == null) {
                audioEngine.playMood(nextChapter.ambient)
            }
        }
    }

    fun restartStory() {
        haptics.chapterTurn()
        narrationEngine.stop()
        manualMood.value = null
        beatCursor.value = 0
        viewModelScope.launch {
            val restarted = repository.restartStory(storyId, preserveKnowledge = true)
            val start = restarted?.let { story?.chapterById(it.currentChapterId) }
            if (start != null) audioEngine.playMood(start.ambient)
            toastMessage.value = "Fresh run — unlocked endings kept"
        }
    }

    fun toggleNarration() {
        val chapter = uiState.value.chapter ?: return
        haptics.subtleTick()
        if (narrationEngine.isSpeaking.value) {
            narrationEngine.stop()
        } else {
            narrationEngine.setVolume(repository.readerSettings.value.narrationVolume)
            narrationEngine.start(chapter.beats, repository.readerSettings.value.activeLanguage, 0)
        }
    }

    fun saveQuoteFromBeat(beat: StoryBeat) {
        val lang = repository.readerSettings.value.activeLanguage
        val text = beat.text.resolve(lang)
        haptics.choiceClick()
        viewModelScope.launch {
            repository.saveQuote(storyId, text, lang)
            toastMessage.value = "Saved to Quotes"
        }
    }

    fun toggleAudioBar() { showAudioBar.value = !showAudioBar.value }
    fun toggleSettingsSheet() { haptics.subtleTick(); showSettings.value = !showSettings.value }
    fun dismissSettingsSheet() { showSettings.value = false }
    fun setTheme(theme: ReadingTheme) { haptics.subtleTick(); repository.updateSettings { it.copy(theme = theme, followSystemTheme = false) } }
    fun setLanguage(lang: StoryLanguage) { haptics.subtleTick(); repository.updateSettings { it.copy(activeLanguage = lang) } }
    fun changeFontSize(delta: Int) { haptics.subtleTick(); repository.updateSettings { it.copy(fontSizeSp = (it.fontSizeSp + delta).coerceIn(15, 26)) } }
    fun setBrightness(value: Float) { repository.updateSettings { it.copy(brightness = value.coerceIn(0.25f, 1f)) } }
    fun setTextAlign(align: TextAlignMode) { haptics.subtleTick(); repository.updateSettings { it.copy(textAlign = align) } }
    fun toggleBeatMode() { haptics.subtleTick(); repository.updateSettings { it.copy(beatByBeatMode = !it.beatByBeatMode) } }
    fun toggleCoReading() { haptics.subtleTick(); repository.updateSettings { it.copy(coReadingMode = !it.coReadingMode) } }

    fun setNarrationVolume(vol: Float) {
        val c = vol.coerceIn(0f, 1f)
        repository.updateSettings { it.copy(narrationVolume = c) }
        narrationEngine.setVolume(c)
    }

    fun setNarrationSpeed(speed: Float) {
        val c = speed.coerceIn(0.75f, 1.50f)
        repository.updateSettings { it.copy(narrationSpeed = c) }
        narrationEngine.setSpeed(c)
    }

    fun onRulerTick() {
        haptics.subtleTick()
    }

    fun setAmbientVolume(vol: Float) {
        val c = vol.coerceIn(0f, 1f)
        repository.updateSettings { it.copy(ambientVolume = c) }
        audioEngine.setVolumeAndMute(c, repository.readerSettings.value.ambientMuted)
    }

    fun toggleAmbientMute() {
        haptics.subtleTick()
        val next = !repository.readerSettings.value.ambientMuted
        repository.updateSettings { it.copy(ambientMuted = next) }
        audioEngine.setVolumeAndMute(repository.readerSettings.value.ambientVolume, next)
        if (!next) audioEngine.playMood(uiState.value.activeAmbientMood)
    }

    fun cycleSleepTimer() {
        haptics.subtleTick()
        val options = SleepTimerOption.entries
        val next = options[(options.indexOf(audioEngine.sleepOption.value) + 1) % options.size]
        audioEngine.setSleepTimer(next)
        toastMessage.value = if (next == SleepTimerOption.OFF) "Sleep timer off" else "Sleep timer: ${next.label}"
    }

    fun toggleBookmark() {
        val chapter = uiState.value.chapter ?: return
        val currently = uiState.value.isBookmarked
        haptics.subtleTick()
        viewModelScope.launch {
            repository.toggleBookmark(storyId, chapter.id, currently, beatCursor.value)
            toastMessage.value = if (currently) "Bookmark removed" else "Chapter bookmarked"
        }
    }

    fun clearToast() { toastMessage.value = null }

    override fun onCleared() {
        narrationEngine.stop()
        super.onCleared()
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
private data class Quint<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
