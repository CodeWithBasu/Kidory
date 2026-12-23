package com.kidory.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidory.app.data.StoryRepository
import com.kidory.app.domain.model.AgeWorld
import com.kidory.app.domain.model.ReadingStats
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val stories: List<Story> = emptyList(),
    val filteredStories: List<Story> = emptyList(),
    val featuredStory: Story? = null,
    val selectedWorld: AgeWorld? = null,
    val activeLanguage: StoryLanguage = StoryLanguage.EN,
    val kidModeEnabled: Boolean = false,
    val progressByStory: Map<String, StoryProgress> = emptyMap(),
    val bookmarkedStoryIds: Set<String> = emptySet(),
    val isAmbientMuted: Boolean = false,
    val continueStory: Story? = null,
    val continueProgress: StoryProgress? = null,
    val stats: ReadingStats = ReadingStats(),
)

class HomeViewModel(private val repository: StoryRepository) : ViewModel() {
    private val selectedWorld = MutableStateFlow<AgeWorld?>(null)
    private val allStories = repository.getStories()

    val uiState: StateFlow<HomeUiState> = combine(
        selectedWorld,
        repository.observeAllProgress(),
        repository.observeBookmarks(),
        repository.observeReadingStats(),
        repository.readerSettings,
    ) { worldFilter, progressMap, bookmarks, stats, settings ->
        val kidSafePool = if (settings.kidModeEnabled) allStories.filter { it.world.isKidSafe } else allStories
        val filtered = if (worldFilter == null) kidSafePool else kidSafePool.filter { it.world == worldFilter }
        val featured = filtered.firstOrNull { it.world == settings.preferredWorld } ?: filtered.firstOrNull()
        val latestProgress = progressMap.values
            .filter { p -> kidSafePool.any { it.id == p.storyId } }
            .maxByOrNull { it.updatedAtMs }
        val continueStory = latestProgress?.let { p -> kidSafePool.firstOrNull { it.id == p.storyId } }

        HomeUiState(
            stories = kidSafePool,
            filteredStories = filtered,
            featuredStory = featured,
            selectedWorld = worldFilter,
            activeLanguage = settings.activeLanguage,
            kidModeEnabled = settings.kidModeEnabled,
            progressByStory = progressMap,
            bookmarkedStoryIds = bookmarks.map { it.storyId }.toSet(),
            isAmbientMuted = settings.ambientMuted,
            continueStory = continueStory,
            continueProgress = latestProgress,
            stats = stats,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            stories = allStories,
            filteredStories = allStories,
            featuredStory = allStories.firstOrNull(),
        ),
    )

    fun selectWorld(world: AgeWorld?) {
        selectedWorld.value = world
    }

    fun setLanguage(lang: StoryLanguage) {
        repository.updateSettings { it.copy(activeLanguage = lang) }
    }

    fun toggleBookmark(storyId: String) {
        val story = allStories.firstOrNull { it.id == storyId } ?: return
        val chapterId = uiState.value.progressByStory[storyId]?.currentChapterId ?: story.startChapterId
        val currentlyBookmarked = storyId in uiState.value.bookmarkedStoryIds
        viewModelScope.launch {
            repository.toggleBookmark(storyId, chapterId, currentlyBookmarked)
        }
    }

    fun pickRandomStoryId(): String? = uiState.value.stories.randomOrNull()?.id
}
