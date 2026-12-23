package com.kidory.app.data

import com.kidory.app.data.local.BookmarkEntity
import com.kidory.app.data.local.ChoiceHistoryEntity
import com.kidory.app.data.local.KeyStoreCrypto
import com.kidory.app.data.local.KeyStorePrefs
import com.kidory.app.data.local.KidoryDao
import com.kidory.app.data.local.ReadingActivityEntity
import com.kidory.app.data.local.SavedQuoteEntity
import com.kidory.app.data.local.StoryProgressEntity
import com.kidory.app.data.pack.StoryPackLoader
import com.kidory.app.domain.StoryEngine
import com.kidory.app.domain.model.Bookmark
import com.kidory.app.domain.model.ReaderSettings
import com.kidory.app.domain.model.ReadingStats
import com.kidory.app.domain.model.SavedQuote
import com.kidory.app.domain.model.Story
import com.kidory.app.domain.model.StoryLanguage
import com.kidory.app.domain.model.StoryProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
private data class ProgressMatrixPayload(
    val visited: Set<String> = emptySet(),
    val flags: Set<String> = emptySet(),
    val stats: Map<String, Int> = emptyMap(),
    val endings: Set<String> = emptySet(),
)

class StoryRepository(
    private val packLoader: StoryPackLoader,
    private val dao: KidoryDao,
    private val prefs: KeyStorePrefs,
) {
    private val json = Json { ignoreUnknownKeys = true }

    val readerSettings: StateFlow<ReaderSettings> = prefs.settings

    fun getStories(): List<Story> = packLoader.loadStories()

    fun getStory(storyId: String): Story? = getStories().firstOrNull { it.id == storyId }

    fun getGenres(): List<String> {
        val unique = linkedSetOf("All")
        getStories().forEach { unique.addAll(it.genres) }
        return unique.toList()
    }

    fun observeAllProgress(): Flow<Map<String, StoryProgress>> =
        dao.observeAllProgress().map { entities ->
            entities.associate { entity ->
                val payload = decodeMatrix(entity.encryptedMatrixPayload)
                entity.storyId to StoryProgress(
                    storyId = entity.storyId,
                    currentChapterId = entity.currentChapterId,
                    currentBeatIndex = entity.currentBeatIndex,
                    visitedChapterIds = payload.visited,
                    flags = payload.flags,
                    stats = payload.stats,
                    unlockedEndingIds = payload.endings,
                    updatedAtMs = entity.updatedAtMs,
                )
            }
        }.flowOn(Dispatchers.IO)

    fun observeBookmarks(): Flow<List<Bookmark>> =
        dao.observeBookmarks().map { entities ->
            val lang = prefs.settings.value.activeLanguage
            entities.mapNotNull { entity ->
                val story = getStory(entity.storyId) ?: return@mapNotNull null
                val chapter = story.chapterById(entity.chapterId) ?: return@mapNotNull null
                val excerpt = KeyStoreCrypto.decrypt(entity.encryptedExcerpt)
                    .ifBlank { chapter.beats.firstOrNull()?.text?.resolve(lang).orEmpty().take(120) }
                Bookmark(
                    storyId = entity.storyId,
                    chapterId = entity.chapterId,
                    beatIndex = entity.beatIndex,
                    storyTitle = story.title.resolve(lang),
                    chapterTitle = chapter.title.resolve(lang),
                    illustrationKey = story.illustrationKey,
                    excerpt = excerpt,
                    savedAtMs = entity.savedAtMs,
                )
            }
        }.flowOn(Dispatchers.IO)

    fun observeQuotes(): Flow<List<SavedQuote>> =
        dao.observeQuotes().map { entities ->
            val lang = prefs.settings.value.activeLanguage
            entities.mapNotNull { entity ->
                val story = getStory(entity.storyId) ?: return@mapNotNull null
                val quoteText = KeyStoreCrypto.decrypt(entity.encryptedQuote)
                if (quoteText.isBlank()) return@mapNotNull null
                val quoteLang = StoryLanguage.entries.firstOrNull { it.name == entity.language } ?: StoryLanguage.EN
                SavedQuote(
                    id = entity.id,
                    storyId = entity.storyId,
                    storyTitle = story.title.resolve(lang),
                    author = story.author,
                    quoteText = quoteText,
                    language = quoteLang,
                    tintHex = entity.tintHex,
                    createdAtMs = entity.createdAtMs,
                )
            }
        }.flowOn(Dispatchers.IO)

    fun observeReadingStats(): Flow<ReadingStats> =
        combine(dao.observeActivity(), observeAllProgress()) { activity, progressMap ->
            val dates = activity.map { it.dateIso }.toSet()
            val (currentStreak, longestStreak) = StoryEngine.computeStreak(dates)
            val chaptersTotal = activity.sumOf { it.chaptersRead }
            val unlockedEndings = progressMap.values.sumOf { it.unlockedEndingIds.size }
            val totalAvailable = getStories().sumOf { it.totalEndings }
            ReadingStats(
                streakDays = currentStreak,
                longestStreakDays = longestStreak,
                chaptersReadTotal = chaptersTotal,
                endingsUnlockedTotal = unlockedEndings,
                totalEndingsAvailable = totalAvailable,
                activeDatesIso = dates,
            )
        }

    suspend fun ensureStoryStarted(storyId: String): StoryProgress? = withContext(Dispatchers.IO) {
        val story = getStory(storyId) ?: return@withContext null
        val existing = dao.getProgress(storyId)
        if (existing != null) return@withContext decodeProgress(existing)
        val initial = StoryEngine.startOrResetProgress(story, System.currentTimeMillis())
        saveProgress(initial)
        recordReadingActivity()
        initial
    }

    suspend fun restartStory(storyId: String, preserveKnowledge: Boolean = true): StoryProgress? =
        withContext(Dispatchers.IO) {
            val story = getStory(storyId) ?: return@withContext null
            val existing = dao.getProgress(storyId)?.let(::decodeProgress)
            val restarted = StoryEngine.startOrResetProgress(
                story = story,
                nowMs = System.currentTimeMillis(),
                preserveEndings = if (preserveKnowledge) existing?.unlockedEndingIds.orEmpty() else emptySet(),
                preserveVisited = if (preserveKnowledge) existing?.visitedChapterIds.orEmpty() else emptySet(),
            )
            saveProgress(restarted)
            recordReadingActivity()
            restarted
        }

    suspend fun updateBeatIndex(storyId: String, chapterId: String, beatIndex: Int) =
        withContext(Dispatchers.IO) {
            val existing = dao.getProgress(storyId)?.let(::decodeProgress) ?: return@withContext
            if (existing.currentChapterId != chapterId) return@withContext
            saveProgress(existing.copy(currentBeatIndex = beatIndex, updatedAtMs = System.currentTimeMillis()))
        }

    suspend fun selectChoice(
        storyId: String,
        fromChapterId: String,
        choiceId: String,
    ): StoryProgress? = withContext(Dispatchers.IO) {
        val story = getStory(storyId) ?: return@withContext null
        val current = dao.getProgress(storyId)?.let(::decodeProgress)
            ?: StoryEngine.startOrResetProgress(story, System.currentTimeMillis())
        val now = System.currentTimeMillis()
        val updated = StoryEngine.applyChoice(story, current, choiceId, fromChapterId, now)
        if (updated.currentChapterId == current.currentChapterId && updated.flags == current.flags && updated.stats == current.stats) {
            return@withContext current
        }
        saveProgress(updated)
        dao.insertChoice(
            ChoiceHistoryEntity(
                storyId = storyId,
                fromChapterId = fromChapterId,
                choiceId = choiceId,
                toChapterId = updated.currentChapterId,
                chosenAtMs = now,
            ),
        )
        recordReadingActivity()
        updated
    }

    suspend fun jumpToChapter(storyId: String, chapterId: String, beatIndex: Int = 0): StoryProgress? =
        withContext(Dispatchers.IO) {
            val story = getStory(storyId) ?: return@withContext null
            val current = dao.getProgress(storyId)?.let(::decodeProgress)
                ?: StoryEngine.startOrResetProgress(story, System.currentTimeMillis())
            val updated = StoryEngine.jumpToChapter(story, current, chapterId, System.currentTimeMillis(), beatIndex)
            saveProgress(updated)
            recordReadingActivity()
            updated
        }

    suspend fun toggleBookmark(
        storyId: String,
        chapterId: String,
        isCurrentlyBookmarked: Boolean,
        beatIndex: Int = 0,
    ) = withContext(Dispatchers.IO) {
        if (isCurrentlyBookmarked) {
            dao.deleteBookmark(storyId, chapterId)
        } else {
            val story = getStory(storyId) ?: return@withContext
            val chapter = story.chapterById(chapterId) ?: return@withContext
            val lang = prefs.settings.value.activeLanguage
            val excerpt = chapter.beats.getOrNull(beatIndex)?.text?.resolve(lang)
                ?: chapter.beats.firstOrNull()?.text?.resolve(lang).orEmpty()
            dao.upsertBookmark(
                BookmarkEntity(
                    storyId = storyId,
                    chapterId = chapterId,
                    beatIndex = beatIndex,
                    encryptedExcerpt = KeyStoreCrypto.encrypt(excerpt.take(160)),
                    savedAtMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun saveQuote(storyId: String, quoteText: String, language: StoryLanguage) =
        withContext(Dispatchers.IO) {
            val story = getStory(storyId) ?: return@withContext
            val clean = quoteText.trim().take(280)
            if (clean.isEmpty()) return@withContext
            dao.upsertQuote(
                SavedQuoteEntity(
                    id = UUID.randomUUID().toString(),
                    storyId = storyId,
                    language = language.name,
                    tintHex = story.surfaceHex,
                    encryptedQuote = KeyStoreCrypto.encrypt(clean),
                    createdAtMs = System.currentTimeMillis(),
                ),
            )
        }

    suspend fun deleteQuote(quoteId: String) = withContext(Dispatchers.IO) {
        dao.deleteQuote(quoteId)
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        dao.clearProgress()
        dao.clearChoices()
        dao.clearBookmarks()
        dao.clearQuotes()
        dao.clearActivity()
    }

    fun updateSettings(transform: (ReaderSettings) -> ReaderSettings) {
        prefs.update(transform)
    }

    private suspend fun saveProgress(progress: StoryProgress) {
        val payloadJson = json.encodeToString(
            ProgressMatrixPayload(
                visited = progress.visitedChapterIds,
                flags = progress.flags,
                stats = progress.stats,
                endings = progress.unlockedEndingIds,
            ),
        )
        dao.upsertProgress(
            StoryProgressEntity(
                storyId = progress.storyId,
                currentChapterId = progress.currentChapterId,
                currentBeatIndex = progress.currentBeatIndex,
                encryptedMatrixPayload = KeyStoreCrypto.encrypt(payloadJson),
                updatedAtMs = progress.updatedAtMs,
            ),
        )
    }

    private suspend fun recordReadingActivity() {
        val today = StoryEngine.todayIso()
        val existing = dao.getActivity(today)
        dao.upsertActivity(
            ReadingActivityEntity(
                dateIso = today,
                chaptersRead = (existing?.chaptersRead ?: 0) + 1,
            ),
        )
    }

    private fun decodeProgress(entity: StoryProgressEntity): StoryProgress {
        val payload = decodeMatrix(entity.encryptedMatrixPayload)
        return StoryProgress(
            storyId = entity.storyId,
            currentChapterId = entity.currentChapterId,
            currentBeatIndex = entity.currentBeatIndex,
            visitedChapterIds = payload.visited,
            flags = payload.flags,
            stats = payload.stats,
            unlockedEndingIds = payload.endings,
            updatedAtMs = entity.updatedAtMs,
        )
    }

    private fun decodeMatrix(encrypted: String): ProgressMatrixPayload {
        val decrypted = KeyStoreCrypto.decrypt(encrypted)
        if (decrypted.isEmpty()) return ProgressMatrixPayload()
        return runCatching { json.decodeFromString<ProgressMatrixPayload>(decrypted) }
            .getOrDefault(ProgressMatrixPayload())
    }
}