package com.kidory.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidory.app.data.StoryRepository
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryProgress
import com.kidory.app.engine.AmbientAudioEngine
import com.kidory.app.engine.HapticEngine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StoryDetailUiState(
    val story: Story? = null,
    val progress: StoryProgress? = null,
    val activeLanguage: StoryLanguage = StoryLanguage.EN,
    val isBookmarked: Boolean = false,
    val isAmbientPlaying: Boolean = false,
)

class StoryDetailViewModel(
    private val storyId: String,
    private val repository: StoryRepository,
    private val audioEngine: AmbientAudioEngine,
    private val haptics: HapticEngine,
) : ViewModel() {
    private val story = repository.getStory(storyId)

    val uiState: StateFlow<StoryDetailUiState> = combine(
        repository.observeAllProgress(),
        repository.observeBookmarks(),
        repository.readerSettings,
        audioEngine.isPlaying,
        audioEngine.currentMood,
    ) { progressMap, bookmarks, settings, isPlaying, mood ->
        val progress = progressMap[storyId]
        val targetChapter = progress?.currentChapterId ?: story?.startChapterId
        val bookmarked = bookmarks.any { it.storyId == storyId && it.chapterId == targetChapter }
        StoryDetailUiState(
            story = story,
            progress = progress,
            activeLanguage = settings.activeLanguage,
            isBookmarked = bookmarked,
            isAmbientPlaying = isPlaying && mood == story?.defaultAmbient,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StoryDetailUiState(
            story = story,
            activeLanguage = repository.readerSettings.value.activeLanguage,
        ),
    )

    fun setLanguage(lang: StoryLanguage) {
        haptics.subtleTick()
        repository.updateSettings { it.copy(activeLanguage = lang) }
    }

    fun toggleBookmark() {
        val currentStory = story ?: return
        val chapterId = uiState.value.progress?.currentChapterId ?: currentStory.startChapterId
        val currentlyBookmarked = uiState.value.isBookmarked
        haptics.subtleTick()
        viewModelScope.launch {
            repository.toggleBookmark(storyId, chapterId, currentlyBookmarked)
        }
    }

    fun toggleAmbientPreview() {
        val currentStory = story ?: return
        haptics.choiceClick()
        if (uiState.value.isAmbientPlaying) {
            audioEngine.stop()
        } else {
            audioEngine.setVolumeAndMute(repository.readerSettings.value.ambientVolume, false)
            audioEngine.playMood(currentStory.defaultAmbient)
        }
    }

    fun onOpenReader() {
        haptics.chapterTurn()
    }
}
