package com.kidory.app.data.pack

import android.content.Context
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryPack
import kotlinx.serialization.json.Json

/**
 * Loads the bundled zero-latency JSON Start Pack from assets once and caches it in memory.
 */
class StoryPackLoader(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    @Volatile private var cachedStories: List<Story>? = null

    fun loadStories(): List<Story> {
        cachedStories?.let { return it }
        return synchronized(this) {
            cachedStories ?: run {
                val raw = context.assets.open(PACK_ASSET_NAME).bufferedReader().use { it.readText() }
                json.decodeFromString<StoryPack>(raw).stories.also { cachedStories = it }
            }
        }
    }

    companion object {
        private const val PACK_ASSET_NAME = "stories_pack.json"
    }
}
