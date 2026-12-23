package com.kidory.app.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingKey : NavKey

@Serializable
data object HomeKey : NavKey

@Serializable
data object ExploreKey : NavKey

@Serializable
data class AudioTheaterKey(val storyId: String? = null) : NavKey

@Serializable
data class StoryDetailKey(val storyId: String) : NavKey

@Serializable
data class ReaderKey(val storyId: String, val chapterId: String? = null, val beatIndex: Int = 0) : NavKey

@Serializable
data class StoryMapKey(val storyId: String? = null) : NavKey

@Serializable
data object LibraryKey : NavKey
